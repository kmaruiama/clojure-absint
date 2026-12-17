(ns absint.nil.abstract-interpreter-test
  (:require [clojure.test :refer [deftest is testing]]
            [clojure.set :as s]
            [absint.nil.abstract-interpreter :as absi]
            [absint.nil.shared :as sh]
            [absint.prepare-interpretation :as prei]))

(defn run
  "Returns the abstract value of the form and the hits it left behind,
  each hit as [type where position]"
  [code]
  (let [nodes (prei/form-to-cleansed-list code)
        context {:ctx-values {}, :recurs nil, :hits (atom [])}
        lookup {:by-parent (prei/index-by-parent-and-role nodes)
                :by-id (prei/index-by-id nodes)}
        value (absi/interpret lookup
                              (first nodes)
                              context)]
    [value (mapv (juxt :type :where :position) @(:hits context))]))

(defn check
  "Each case is [form expected-value expected-hits], hits default to []"
  [cases]
  (doseq [[form value hits] cases]
    (testing (pr-str form)
      (let [[v h] (run form)]
        (is (= value v))
        (is (= (or hits []) h))))))

(defn check-against-eval
  "Soundness: whatever the form concretely returns must be covered by its
  abstract value, and bottom must really throw"
  [forms]
  (doseq [form forms]
    (testing (pr-str form)
      (let [[v _] (run form)
            [outcome result] (try [:returned (eval form)]
                                  (catch Throwable _ [:threw]))]
        (if (sh/bottom? v)
          (is (= :threw outcome))
          (when (= :returned outcome)
            (is (s/subset? (absi/abstract result) v))))))))

(deftest leaves
  (check [['1 sh/absint-not-nil] ['nil sh/absint-nil]
          ['(quote nil) sh/absint-nil] ['Long/MAX_VALUE sh/absint-not-nil]
          ['(Math/abs 1) sh/top]]))

; DEPENDS ON [leaves]
(deftest bottom-propagates
  (check [['(throw (Exception. "boom")) sh/bottom]
          ['[1 (throw (Exception. "boom"))] sh/bottom]
          ['{:a (throw (Exception. "boom"))} sh/bottom]
          ['#{(throw (Exception. "boom"))} sh/bottom]
          ['^{:m (throw (Exception. "boom"))} [1] sh/bottom]
          ['(do (throw (Exception. "boom")) 1) sh/bottom]
          ['(let [a (throw (Exception. "boom"))] 1) sh/bottom]
          ['(if (throw (Exception. "boom")) 1 2) sh/bottom]
          ['(String. (throw (Exception. "boom"))) sh/bottom]]))

; DEPENDS ON [leaves]
(deftest branches-and-locals
  (check [['(if nil 1 2) sh/absint-not-nil] ['(if true nil 1) sh/absint-nil]
          ['(if (< 1 2) 1 nil) sh/top] ['(let [a nil b a] b) sh/absint-nil]
          ['(let [a nil] (if a 1 nil)) sh/absint-nil]]))

; DEPENDS ON [leaves branches-and-locals]
(deftest nil-targets
  (check [['(.length nil) sh/bottom] ['(let [s nil] (.toString s)) sh/bottom]
          ['(.length "abc") sh/top]]))

; DEPENDS ON [leaves branches-and-locals]
(deftest hits
  (check [['(+ 1 nil) sh/bottom [[:hard/confirmed :clojure.lang.Numbers/add 1]]]
          ['(+ nil nil) sh/bottom
           [[:hard/confirmed :clojure.lang.Numbers/add 0]
            [:hard/confirmed :clojure.lang.Numbers/add 1]]]
          ['(count nil) sh/absint-not-nil
           [[:nil-punning :clojure.lang.RT/count 0]]]
          ['(get nil :a) sh/top [[:nil-punning :clojure.lang.RT/get 0]]]
          ['(let [x (if (< 1 2) nil 1)] (inc x)) sh/absint-not-nil
           [[:hard/maybe :clojure.lang.Numbers/inc 0]]]]))

; DEPENDS ON [leaves hits]
(deftest arities
  (check [['(str) sh/absint-not-nil]
          ['(str "a" nil) sh/absint-not-nil
           [[:nil-punning :clojure.core/str 1]]] ['(= nil) sh/absint-not-nil]
          ['(+ nil) sh/absint-nil] ['(conj nil) sh/absint-nil]
          ['(merge nil) sh/absint-nil] ['(merge {:a 1}) sh/top]
          ['(into) sh/absint-not-nil] ['(into [] [1]) sh/absint-not-nil]
          ['(into nil [1]) sh/top [[:nil-punning :clojure.core/into 0]]]
          ['(keyword nil) sh/absint-nil] ['(keyword "a") sh/top]
          ['(dissoc nil :a) sh/absint-nil
           [[:nil-punning :clojure.core/dissoc 0]]]
          ['(format nil) sh/bottom [[:hard/confirmed :clojure.core/format 0]]]
          ['(identity) sh/top]]))

; DEPENDS ON [leaves bottom-propagates hits]
(deftest evaluation-order
  (check [['((throw (Exception. "f")) (+ 1 nil)) sh/bottom]
          ['(let [f nil] (f (+ 1 nil))) sh/bottom
           [[:hard/confirmed :clojure.lang.Numbers/add 1]]]
          ['(let [^String s nil] (.substring s (+ 1 nil))) sh/bottom
           [[:hard/confirmed :clojure.lang.Numbers/add 1]]]]))

; DEPENDS ON [leaves bottom-propagates branches-and-locals hits]
(deftest loops
  (check
    [['(loop [i 0] (if (< i 3) (recur (inc i)) i)) sh/absint-not-nil]
     ['(loop [x nil] (if (< 1 2) (recur 1) x)) sh/top]
     ['(loop
        [x 0 acc nil]
        (if
         (= x 0)
         (recur 1 [])
         (if (= x 1) (recur 2 (conj acc x)) (if (= x 2) (recur 3 nil) acc))))
      sh/top]
     ['(let [y nil] (loop [x 1] (if (< 1 2) (recur 2) y))) sh/absint-nil]
     ['(loop [x nil] (loop [y x] (if (< 1 2) (recur 1) y))) sh/top]
     ['(loop [a (throw (Exception. "boom"))] a) sh/bottom]
     ; the first pass's :hard/confirmed is discarded, only the last pass
     ; reports
     ['(loop [x nil] (if (< 1 2) (recur 1) (inc x))) sh/absint-not-nil
      [[:hard/maybe :clojure.lang.Numbers/inc 0]]]
     ['(loop [x 1 y nil] (if (< 1 2) (recur y x) (+ x 1))) sh/absint-not-nil
      [[:hard/maybe :clojure.lang.Numbers/add 0]]]])
  (check-against-eval
    '[(loop [i 0] (if (< i 3) (recur (inc i)) i))
      (loop [x nil i 0] (if (< i 2) (recur i (inc i)) x))
      (loop [m nil i 0] (if (< i 3) (recur (assoc m :a i) (inc i)) (count m)))
      (loop
       [x 0 acc nil]
       (if
        (= x 0)
        (recur 1 [])
        (if (= x 1) (recur 2 (conj acc x)) (if (= x 2) (recur 3 nil) acc))))]))

; DEPENDS ON [leaves bottom-propagates branches-and-locals nil-targets hits]
(deftest complex-forms-against-eval
  (check-against-eval
    '[(+ 1 (+ 2 nil)) (let [x nil] (* 2 (- 3 x))) (let [a nil] [1 (inc a)])
      (get nil (+ 1 nil)) (if (zero? nil) 1 2) (let [x nil] (.toString x))
      (let [m nil] [(count m) (get m :k)]) (let [m {:a nil}] (get m :a))
      (let [v [1 nil]] (get v 1)) (do (count nil) (get nil :a))
      (let [a nil b (if a 1 2)] (+ b 1)) (let [a 1 b nil] (if (< a 2) b a))
      (let [a (get {:a 1} :a)] (if a (inc a) 0))
      (let [s nil] (if s (.length s) 0)) (let [a nil] {:k (if a a :default)})
      (.length (String. "abc")) (Math/abs (count nil))]))

(defn run-tests
  []
  (leaves)
  (bottom-propagates)
  (branches-and-locals)
  (nil-targets)
  (hits)
  (arities)
  (evaluation-order)
  (complex-forms-against-eval)
  (loops))
