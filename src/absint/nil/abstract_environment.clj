(ns absint.nil.abstract-environment
  "Registry of Java methods and Clojure functions over the nil abstract domain"
  (:require [absint.nil.shared :as sh]))

(def abstract-environment
  " @llm
   the entries of each clojure.core function / arbitrarily chosen java
   methods.
   Neutral is kept for future validation purposes, but it isn't required
   I will manually check these in the future, and flag the ones are still
   unverified"
  {:clojure.lang.Util/equiv {:arities {2 {:hard #{},
                                          :soft #{},
                                          :neutral #{0 1},
                                          :returns (constantly
                                                     sh/absint-not-nil)}}},

   :clojure.lang.Util/identical {:arities {2 {:hard #{},
                                              :soft #{},
                                              :neutral #{0 1},
                                              :returns (constantly
                                                         sh/absint-not-nil)}}},

   :clojure.lang.RT/get
     {:arities
        {2 {:hard #{}, :soft #{0}, :neutral #{1}, :returns (constantly sh/top)},
         3 {:hard #{},
            :soft #{0},
            :neutral #{1 2},
            :returns (constantly sh/top)}}},

   :clojure.lang.RT/count {:arities {1 {:hard #{},
                                        :soft #{0},
                                        :neutral #{},
                                        :returns (constantly
                                                   sh/absint-not-nil)}}},

   :clojure.lang.Numbers/inc {:arities {1 {:hard #{0},
                                           :soft #{},
                                           :neutral #{},
                                           :returns (constantly
                                                      sh/absint-not-nil)}}},

   :clojure.lang.Numbers/dec {:arities {1 {:hard #{0},
                                           :soft #{},
                                           :neutral #{},
                                           :returns (constantly
                                                      sh/absint-not-nil)}}},

   :clojure.lang.Numbers/add {:arities {2 {:hard #{0 1},
                                           :soft #{},
                                           :neutral #{},
                                           :returns (constantly
                                                      sh/absint-not-nil)}}},

   :clojure.lang.Numbers/minus
     {:arities {1 {:hard #{0},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)},
                2 {:hard #{0 1},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.lang.Numbers/multiply
     {:arities {2 {:hard #{0 1},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.lang.Numbers/divide {:arities {2 {:hard #{0 1},
                                              :soft #{},
                                              :neutral #{},
                                              :returns (constantly
                                                         sh/absint-not-nil)}}},

   :clojure.lang.Numbers/unchecked_inc
     {:arities {1 {:hard #{0},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.lang.Numbers/unchecked_dec
     {:arities {1 {:hard #{0},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.lang.Numbers/unchecked_add
     {:arities {2 {:hard #{0 1},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.lang.Numbers/unchecked_minus
     {:arities {1 {:hard #{0},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)},
                2 {:hard #{0 1},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.lang.Numbers/unchecked_multiply
     {:arities {2 {:hard #{0 1},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.lang.Numbers/lt {:arities {2 {:hard #{0 1},
                                          :soft #{},
                                          :neutral #{},
                                          :returns (constantly
                                                     sh/absint-not-nil)}}},

   :clojure.lang.Numbers/gt {:arities {2 {:hard #{0 1},
                                          :soft #{},
                                          :neutral #{},
                                          :returns (constantly
                                                     sh/absint-not-nil)}}},

   :clojure.lang.Numbers/lte {:arities {2 {:hard #{0 1},
                                           :soft #{},
                                           :neutral #{},
                                           :returns (constantly
                                                      sh/absint-not-nil)}}},

   :clojure.lang.Numbers/gte {:arities {2 {:hard #{0 1},
                                           :soft #{},
                                           :neutral #{},
                                           :returns (constantly
                                                      sh/absint-not-nil)}}},

   :clojure.lang.Numbers/equiv {:arities {2 {:hard #{0 1},
                                             :soft #{},
                                             :neutral #{},
                                             :returns (constantly
                                                        sh/absint-not-nil)}}},

   :clojure.lang.Numbers/isZero {:arities {1 {:hard #{0},
                                              :soft #{},
                                              :neutral #{},
                                              :returns (constantly
                                                         sh/absint-not-nil)}}},

   :clojure.lang.Numbers/isPos {:arities {1 {:hard #{0},
                                             :soft #{},
                                             :neutral #{},
                                             :returns (constantly
                                                        sh/absint-not-nil)}}},

   :clojure.lang.Numbers/isNeg {:arities {1 {:hard #{0},
                                             :soft #{},
                                             :neutral #{},
                                             :returns (constantly
                                                        sh/absint-not-nil)}}},

   ; clojure
   :clojure.core/str {:arities {{:from 0} {:hard #{},
                                           :soft #{{:from 0}},
                                           :neutral #{},
                                           :returns (constantly
                                                      sh/absint-not-nil)}}},

   :clojure.core/= {:arities {{:from 1} {:hard #{},
                                         :soft #{},
                                         :neutral #{{:from 0}},
                                         :returns (constantly
                                                    sh/absint-not-nil)}}},

   :clojure.core/assoc {:arities {{:from 3} {:hard #{},
                                             :soft #{0},
                                             :neutral #{{:from 1}},
                                             :returns (constantly
                                                        sh/absint-not-nil)}}},

   :clojure.core/first {:arities {1 {:hard #{},
                                     :soft #{0},
                                     :neutral #{},
                                     :returns (constantly sh/top)}}},

   :clojure.core/not {:arities {1 {:hard #{},
                                   :soft #{},
                                   :neutral #{0},
                                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.core/get-in {:arities {2 {:hard #{},
                                      :soft #{0 1},
                                      :neutral #{},
                                      :returns (constantly sh/top)},
                                   3 {:hard #{},
                                      :soft #{0 1},
                                      :neutral #{2},
                                      :returns (constantly sh/top)}}},

   :clojure.core/merge
     {:arities
        {0 {:hard #{}, :soft #{}, :neutral #{}, :returns (constantly sh/top)},
         ; not first: (merge false) is nil
         1 {:hard #{},
            :soft #{},
            :neutral #{0},
            :returns (fn [[x]]
                       (if (contains? x :not-nil) sh/top sh/absint-nil))},
         {:from 2} {:hard #{},
                    :soft #{{:from 0}},
                    :neutral #{},
                    :returns (constantly sh/top)}}},

   :clojure.core/into
     {:arities
        {0 {:hard #{},
            :soft #{},
            :neutral #{},
            :returns (constantly sh/absint-not-nil)},
         1 {:hard #{}, :soft #{}, :neutral #{0}, :returns first},
         2 {:hard #{},
            :soft #{0 1},
            :neutral #{},
            :returns (fn [[to]]
                       (if (contains? to :nil) sh/top sh/absint-not-nil))},
         3 {:hard #{1},
            :soft #{0 2},
            :neutral #{},
            :returns (fn [[to]]
                       (if (contains? to :nil) sh/top sh/absint-not-nil))}}},

   :clojure.core/conj
     {:arities {0 {:hard #{},
                   :soft #{},
                   :neutral #{},
                   :returns (constantly sh/absint-not-nil)},
                1 {:hard #{}, :soft #{}, :neutral #{0}, :returns first},
                {:from 2} {:hard #{},
                           :soft #{0},
                           :neutral #{{:from 1}},
                           :returns (constantly sh/absint-not-nil)}}},

   :clojure.core/keyword
     {:arities {1 {:hard #{},
                   :soft #{},
                   :neutral #{0},
                   :returns
                     (fn [[x]]
                       (if (contains? x :not-nil) sh/top sh/absint-nil))},
                2 {:hard #{1},
                   :soft #{},
                   :neutral #{0},
                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.core/+ {:arities
                      {0 {:hard #{},
                          :soft #{},
                          :neutral #{},
                          :returns (constantly sh/absint-not-nil)},
                       1 {:hard #{}, :soft #{}, :neutral #{0}, :returns first},
                       {:from 2} {:hard #{{:from 0}},
                                  :soft #{},
                                  :neutral #{},
                                  :returns (constantly sh/absint-not-nil)}}},

   :clojure.core/seq {:arities {1 {:hard #{},
                                   :soft #{0},
                                   :neutral #{},
                                   :returns (constantly sh/top)}}},

   :clojure.core/vec {:arities {1 {:hard #{},
                                   :soft #{0},
                                   :neutral #{},
                                   :returns (constantly sh/absint-not-nil)}}},

   :clojure.core/assoc-in {:arities {3 {:hard #{},
                                        :soft #{0},
                                        :neutral #{1 2},
                                        :returns (constantly
                                                   sh/absint-not-nil)}}},

   :clojure.core/empty? {:arities {1 {:hard #{},
                                      :soft #{0},
                                      :neutral #{},
                                      :returns (constantly
                                                 sh/absint-not-nil)}}},

   :clojure.core/dissoc
     {:arities
        {1 {:hard #{}, :soft #{}, :neutral #{0}, :returns first},
         {:from 2}
           {:hard #{}, :soft #{0}, :neutral #{{:from 1}}, :returns first}}},

   :clojure.core/rest {:arities {1 {:hard #{},
                                    :soft #{0},
                                    :neutral #{},
                                    :returns (constantly sh/absint-not-nil)}}},

   :clojure.core/identity
     {:arities {1 {:hard #{}, :soft #{}, :neutral #{0}, :returns first}}},

   :clojure.core/keys {:arities {1 {:hard #{},
                                    :soft #{0},
                                    :neutral #{},
                                    :returns (constantly sh/top)}}},

   :clojure.core/vals {:arities {1 {:hard #{},
                                    :soft #{0},
                                    :neutral #{},
                                    :returns (constantly sh/top)}}},

   :clojure.core/println {:arities {{:from 0} {:hard #{},
                                               :soft #{},
                                               :neutral #{{:from 0}},
                                               :returns (constantly
                                                          sh/absint-nil)}}},

   :clojure.core/select-keys {:arities {2 {:hard #{},
                                           :soft #{0 1},
                                           :neutral #{},
                                           :returns (constantly
                                                      sh/absint-not-nil)}}},

   :clojure.core/contains? {:arities {2 {:hard #{},
                                         :soft #{0},
                                         :neutral #{1},
                                         :returns (constantly
                                                    sh/absint-not-nil)}}},

   :clojure.core/name {:arities {1 {:hard #{0},
                                    :soft #{},
                                    :neutral #{},
                                    :returns (constantly sh/absint-not-nil)}}},

   :clojure.core/format {:arities {{:from 1} {:hard #{0},
                                              :soft #{},
                                              :neutral #{{:from 1}},
                                              :returns (constantly
                                                         sh/absint-not-nil)}}},

   :clojure.core/ex-info {:arities {2 {:hard #{},
                                       :soft #{1},
                                       :neutral #{0},
                                       :returns (constantly sh/absint-not-nil)},
                                    3 {:hard #{},
                                       :soft #{1},
                                       :neutral #{0 2},
                                       :returns (constantly
                                                  sh/absint-not-nil)}}}})

(defn filter-for
  "Compose the args we're interested in based on the rule set"
  [rules args]
  (let [args-length (count args)
        indexed-args (map-indexed vector args)
        last-arg (when (contains? rules :last) [(dec args-length)])
        from (when-let [n (some :from rules)] (range n args-length))
        numbers (filter number? rules)
        wanted (set (concat last-arg from numbers))]
    (filterv #(contains? wanted (nth % 0)) indexed-args)))

(defn rules-for
  [k args]
  (let [arities (get-in abstract-environment [k :arities])]
    (or (get arities (count args))
        (some (fn [[arity-key rules]]
                (when (and (map? arity-key) (<= (:from arity-key) (count args)))
                  rules))
              arities))))

; todo: hofs
(defn abstract-fn-for
  [k violations-atom]
  (fn [args]
    (let [rules (rules-for k args)
          args-hard (filter-for (:hard rules) args)
          args-soft (filter-for (:soft rules) args)
          confirmed-hard (filterv #(sh/absint-nil? (second %)) args-hard)
          maybe-hard (filterv #(sh/could-be-nil? (second %)) args-hard)
          confirmed-soft (filterv #(sh/absint-nil? (second %)) args-soft)
          result-if-correct (:returns rules)]
      (if (nil? rules)
        sh/top
        (do (doseq [v confirmed-soft]
              (swap! violations-atom conj
                {:type :nil-punning, :where k, :position (first v)}))
            (doseq [v maybe-hard]
              (swap! violations-atom conj
                {:type :hard/maybe, :where k, :position (first v)}))
            (if (seq confirmed-hard)
              (do (doseq [v confirmed-hard]
                    (swap! violations-atom conj
                      {:type :hard/confirmed, :where k, :position (first v)}))
                  sh/bottom)
              (result-if-correct args)))))))

(defn make-abstract-function
  "Returns a closure over the var provided by the user and the atom he wants
  to push the scan to"
  ([var violations-atom]
   (abstract-fn-for (keyword (symbol var)) violations-atom))
  ([class method violations-atom]
   (abstract-fn-for (keyword (.getName class) (name method)) violations-atom)))