(ns absint.nil.abstract-interpreter
  (:require [absint.domain-maps :as ast-fields]
            [absint.nil.abstract-environment :as ae]
            [absint.nil.shared :as sh])
  (:import (clojure.lang RT)))

(declare interpret)

(defn abstract
  "Takes a concrete value and returns the most precise abstract value for it in
  the domain (either nil or not nil in this case)"
  [value]
  (if (nil? value) sh/absint-nil sh/absint-not-nil))

(defn indicate-exprs [e] {:op :CUSTOM/exprs, :content e})

(defn indicate-bindings [b] {:op :CUSTOM/bindings, :content b})

(defn update-hits!
  [context hit-type where]
  (swap! (:hits context)
         conj
         {:type hit-type, :where where}))

(defn children
  [node-map father children-op]
  (let [xs (get (:by-parent node-map) [(:id father) children-op])]
    (if (contains? ast-fields/vector-roles children-op) xs (first xs))))

(defn by-id
  [node-map id]
  (get-in node-map [:by-id id]))

(defn interpret-exprs
  "Checks if any expression throws upon being evaluated; otherwise,
  returns the exprs interpreted abstractly"
  [node-map node context]
  (loop [content (:content node)
         abs-exprs []]
    (if (empty? content)
      abs-exprs
      (let [expr (interpret node-map (first content) context)]
        (if (sh/bottom? expr)
          sh/bottom
          (recur (rest content) (conj abs-exprs expr)))))))

(defn interpret-static-call
  [node-map node context]
  (let [args (interpret node-map
                        (indicate-exprs (children node-map node :args))
                        context)
        f (ae/make-abstract-function (:class node)
                                     (:method node)
                                     (:hits context))]
    (if (sh/bottom? args) sh/bottom (f args))))

(defn interpret-quote
  [node-map node context]
  (interpret node-map (children node-map node :expr) context))

(defn interpret-const [node] (abstract (:val node)))

(defn interpret-let
  "Propagates bottom upwards; otherwise, interprets its body with
  the context + its own bindings"
  [node-map node context]
  (let [bindings (interpret node-map
                            (indicate-bindings
                              (children node-map node :bindings))
                            context)]
    (if (sh/bottom? bindings)
      sh/bottom
      (interpret node-map (children node-map node :body) bindings))))

(defn interpret-bindings
  "Checks if any binding throws upon being evaluated; otherwise,
  returns the new context with the bindings interpreted abstractly"
  [node-map node context]
  (loop [content (:content node)
         cur-ctx context]
    (if (empty? content)
      cur-ctx
      (let [current (first content)
            current-init
              (interpret node-map (children node-map current :init) cur-ctx)]
        (if (sh/bottom? current-init)
          sh/bottom
          (recur
            (rest content)
            (assoc-in cur-ctx [:ctx-values (:name current)] current-init)))))))

(defn interpret-local
  [node context]
  (get-in context [:ctx-values (:name node)]))

(defn interpret-if
  "First we check if the test condition throws (:if does as well).
  Then, if the test is a constant or certainly nil, we check if it's truthy or
  falsey, because then only one branch can run. Otherwise, we join both
  branches."
  [node-map node context]
  (let [test (children node-map node :test)
        then (children node-map node :then)
        else (children node-map node :else)
        test-v (interpret node-map test context)]
    (cond (sh/bottom? test-v) sh/bottom
          (sh/absint-nil? test-v) (interpret node-map else context)
          (sh/const? test) (if (:val test)
                             (interpret node-map then context)
                             (interpret node-map else context))
          :else (sh/join (interpret node-map then context)
                         (interpret node-map else context)))))

(defn interpret-do
  [node-map node context]
  (if (sh/bottom? (interpret node-map
                             (indicate-exprs
                               (children node-map node :statements))
                             context))
    sh/bottom
    (interpret node-map (children node-map node :ret) context)))

(defn interpret-map
  "Interleaves the keys and values and loops over them to mimic Clojure's
  evaluation process. If we reach an illegal key or value, we stop and return
  bottom. Otherwise, it's a map (not nil)"
  [node-map node context]
  (if (sh/bottom? (interpret node-map
                             (indicate-exprs (interleave
                                               (children node-map node :keys)
                                               (children node-map node :vals)))
                             context))
    sh/bottom
    sh/absint-not-nil))

(defn interpret-vector-and-set
  "Loops over the items to make sure that no members of the vector/set are
  illegal, e.g. [1 2 (throw (Exception. msg)) 4]. Otherwise, it's a vector/set
  (not nil)"
  [node-map node context]
  (if (sh/bottom? (interpret node-map
                             (indicate-exprs (children node-map node :items))
                             context))
    sh/bottom
    sh/absint-not-nil))

(defn interpret-with-meta
  "First checks if either metadata or the value throws; if not, returns not-nil
  (let [a 10] ^{:key (throw (Exception. msg))} [a])
  (let [a 10] ^{:key true} [(throw (Exception. msg))])"
  [node-map node context]
  (if (or (sh/bottom?
            (interpret node-map (children node-map node :expr) context))
          (sh/bottom?
            (interpret node-map (children node-map node :meta) context)))
    sh/bottom
    sh/absint-not-nil))

(defn interpret-instance-call
  [node-map node context]
  (let [instance
          (interpret node-map (children node-map node :instance) context)]
    (cond (sh/bottom? instance) sh/bottom
          (sh/bottom? (interpret node-map
                                 (indicate-exprs (children node-map node :args))
                                 context))
            sh/bottom
          (sh/absint-nil? instance) sh/bottom
          ; todo: instance-call table
          :else sh/top)))

(defn interpret-user-defined-fn
  [node-map node context args]
    (let [methods (children node-map node :methods)
          number-of-args (count args)
          selected-method (first (filter #(= number-of-args
                                   (:fixed-arity %))
                               methods))]
      (if (nil? selected-method)
        sh/bottom
        (interpret node-map
                   (children node-map selected-method :body)
                   (-> context
                       (assoc :recurs (atom []))
                       (assoc :ctx-values
                              (merge (:ctx-values context)
                                     (as-> (children node-map
                                                     selected-method
                                                     :params) p
                                           (mapv :name p)
                                           (zipmap p args)))))))))

(defn interpret-first-class-function
  [node-map context superposition args]
  (loop [to-be-eval (vec superposition)
         join-of-all-possible-values-of-f-invoked #{}]
    (if (empty? to-be-eval)
      join-of-all-possible-values-of-f-invoked
      (cond
        (= :nil (first to-be-eval))
        (recur (rest to-be-eval)
               (sh/join sh/bottom
                        join-of-all-possible-values-of-f-invoked))
        (= :not-nil (first to-be-eval))
        (recur (rest to-be-eval)
                    (sh/join sh/top
                             join-of-all-possible-values-of-f-invoked))
        (uuid? (first to-be-eval))
        (recur (rest to-be-eval)
               (sh/join (interpret-user-defined-fn node-map
                                                   (by-id node-map
                                                          (first to-be-eval))
                                                   context
                                                   args)
                        join-of-all-possible-values-of-f-invoked))))))

(defn update-hits-by-superposition!
  [superposition fn-node context]
  (cond (sh/absint-nil? superposition)
        (update-hits! context :hard/confirmed (:id fn-node))
        (sh/could-be-nil? superposition)
        (update-hits! context :hard/maybe (:id fn-node))))

(defn interpret-invoke
  [node-map node context]
  (let [fn-node (children node-map node :fn)
        superposition (if (sh/is-var? fn-node)
                        (ae/make-abstract-function (:var fn-node) (:hits context))
                        (interpret node-map fn-node context))]
    (if (sh/bottom? superposition)
      sh/bottom
      (let [args (interpret node-map
                            (indicate-exprs (children node-map node :args))
                            context)]
      (cond
        (sh/bottom? args) sh/bottom
        (sh/is-var? fn-node) (superposition args)
        (set? superposition) (do
                               (update-hits-by-superposition! superposition
                                                              fn-node
                                                              context)
                               (interpret-first-class-function node-map
                                                             context
                                                             superposition
                                                             args)))))))

; good candidate for a future analysis:
; missing members of target for host-interop
; i.e. what if the method or the field is missing from the target class
(defn interpret-host-interop
  [node-map node context]
  (if (contains? #{sh/absint-nil sh/bottom}
                 (interpret node-map (children node-map node :target) context))
    sh/bottom
    sh/top))

; good candidate for a future analysis:
; passing the wrong arguments to the constructor of the Java class
(defn interpret-new
  [node-map node context]
  (if (sh/bottom? (interpret node-map
                             (indicate-exprs (children node-map node :args))
                             context))
    sh/bottom
    sh/absint-not-nil))

(defn interpret-static-field
  [node]
  (if (contains? sh/primitive-set
                 (.getType (.getField (:class node) (name (:field node)))))
    sh/absint-not-nil
    sh/top))

(defn interpret-instance-field
  [node-map node context]
  (let [instance
          (interpret node-map (children node-map node :instance) context)]
    (cond (contains? #{sh/absint-nil sh/bottom} instance) sh/bottom
          (contains? sh/primitive-set
                     (.getType (.getField (:class node) (name (:field node)))))
            sh/absint-not-nil
          :else sh/top)))

(defn interpret-method-value
  "Guaranteed not to be nil by the compiler"
  []
  sh/absint-not-nil)

(defn interpret-import "Value unused by this domain" [] sh/top)

(defn interpret-throw
  [node-map node context]
  (interpret node-map (children node-map node :exception) context)
  sh/bottom)


(defn interpret-var
  [node]
  (if (contains? ae/abstract-environment (keyword (symbol (:var node))))
    sh/absint-not-nil
    sh/top))

(defn interpret-the-var
  "Guaranteed not to be nil by the compiler"
  []
  sh/absint-not-nil)

(defn interpret-recur
  "always returns bottom. Updates the recurs atom if the arguments are
  not bottom (which is the way we track recurs)"
  [node-map node context]
  (let [args (as-> (children node-map node :exprs) exprs
               (indicate-exprs exprs)
               (interpret node-map exprs context))]
    (when (not (sh/bottom? args)) (swap! (:recurs context) conj args))
    sh/bottom))

(defn interpret-loop
  "Finds the loop's least fixpoint using Kleene's iteration"
  [node-map node context]
  (let [bindings (children node-map node :bindings)
        names (mapv :name bindings)
        initial-context
          (interpret node-map (indicate-bindings bindings) context)]
    (if (sh/bottom? initial-context)
      sh/bottom
      (loop [values (mapv (:ctx-values initial-context) names)]
        (let [pass (-> context
                       (assoc :ctx-values (merge (:ctx-values initial-context)
                                                    (zipmap names values)))
                       (assoc :recurs (atom []))
                       (assoc :hits (atom [])))
              ; statefully updates recurs and hits
              result (interpret node-map (children node-map node :body) pass)
              ; joins the current abstract value of a given loop binding
              ; with the new one
              next-values
                (reduce #(mapv sh/join %1 %2) values (deref (:recurs pass)))]
          (if (= next-values values)
            (do (swap! (:hits context) into (deref (:hits pass))) result)
            (recur next-values)))))))

(defn interpret-keyword-invoke
  [node-map node context]
  (let [args (interpret node-map
                        (indicate-exprs [(children node-map node :target)
                                         (children node-map node :keyword)])
                        context)
        get-fn (ae/make-abstract-function RT 'get (:hits context))]
    (if (sh/bottom? args) sh/bottom (get-fn args))))

(defn interpret-instance?
  [node-map node context]
  (if (sh/bottom? (interpret node-map (children node-map node :target) context))
    sh/bottom
    sh/absint-not-nil))

(defn interpret-case
  [node-map node context]
  (if (sh/bottom? (interpret node-map (children node-map node :test) context))
    sh/bottom
    (reduce sh/join
      sh/bottom
      (conj (mapv #(interpret node-map % context)
              (children node-map node :thens))
            (interpret node-map (children node-map node :default) context)))))

(defn interpret-case-then
  [node-map node context]
  (interpret node-map (children node-map node :then) context))

(defn interpret-try
  "Bottom doesn't say what was thrown (for now), so we interpret all the catches
  and join that with the interpretation of the body. Big precision loss (for
  now)"
  [node-map node context]
  (let [body (interpret node-map (children node-map node :body) context)
        catches (mapv #(interpret node-map % context)
                  (children node-map node :catches))
        finally-node (children node-map node :finally)]
    (if (and finally-node
             (sh/bottom? (interpret node-map finally-node context)))
      sh/bottom
      (reduce sh/join body catches))))

(defn interpret-catch
  "Interprets the catch body with the caught exception bound, which is never
  nil"
  [node-map node context]
  (interpret node-map
             (children node-map node :body)
             (assoc-in context
               [:ctx-values (:name (children node-map node :local))]
               sh/absint-not-nil)))

(defn interpret-fn [node]
  #{(:id node)})

(defn interpret
  [node-map node context]
  (let [op (:op node)]
    (case op
      :vector (interpret-vector-and-set node-map node context)
      :map (interpret-map node-map node context)
      :set (interpret-vector-and-set node-map node context)
      :with-meta (interpret-with-meta node-map node context)
      :const (interpret-const node)
      :quote (interpret-quote node-map node context)
      :if (interpret-if node-map node context)
      :CUSTOM/exprs (interpret-exprs node-map node context)
      :CUSTOM/bindings (interpret-bindings node-map node context)
      :static-call (interpret-static-call node-map node context)
      :instance-call (interpret-instance-call node-map node context)
      :host-interop (interpret-host-interop node-map node context)
      :new (interpret-new node-map node context)
      :static-field (interpret-static-field node)
      :instance-field (interpret-instance-field node-map node context)
      :method-value (interpret-method-value)
      :import (interpret-import)
      :local (interpret-local node context)
      :let (interpret-let node-map node context)
      :do (interpret-do node-map node context)
      :throw (interpret-throw node-map node context)
      :var (interpret-var node)
      :the-var (interpret-the-var)
      (:invoke :prim-invoke) (interpret-invoke node-map node context)
      :keyword-invoke (interpret-keyword-invoke node-map node context)
      :loop (interpret-loop node-map node context)
      :recur (interpret-recur node-map node context)
      :instance? (interpret-instance? node-map node context)
      :case (interpret-case node-map node context)
      :case-then (interpret-case-then node-map node context)
      :try (interpret-try node-map node context)
      :catch (interpret-catch node-map node context)
      :fn (interpret-fn node)
      ; :var (interpret-var node-map node context)
      (throw (ex-info (str "unidentified operator key (:op) " op)
                      {:interpreter/error true, :op op})))))
