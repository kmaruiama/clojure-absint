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
  {:clojure.lang.Util/equiv
     {:hard #{}, :soft #{}, :neutral #{{:from 0}}, :returns sh/absint-not-nil},

   :clojure.lang.Util/identical
     {:hard #{}, :soft #{}, :neutral #{{:from 0}}, :returns sh/absint-not-nil},

   :clojure.lang.RT/get
     {:hard #{}, :soft #{0}, :neutral #{1 2}, :returns sh/top},

   :clojure.lang.RT/count
     {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/inc
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/dec
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/add
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/minus
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/multiply
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/divide
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_inc
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_dec
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_add
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_minus
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_multiply
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/lt
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/gt
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/lte
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/gte
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/equiv
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/isZero
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/isPos
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/isNeg
     {:hard #{{:from 0}}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   ; clojure
   :clojure.core/str
     {:hard #{}, :soft #{{:from 0}}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/=
     {:hard #{}, :soft #{}, :neutral #{{:from 0}}, :returns sh/absint-not-nil},

   :clojure.core/assoc
     {:hard #{}, :soft #{0}, :neutral #{{:from 1}}, :returns sh/absint-not-nil},

   :clojure.core/first {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/top},

   :clojure.core/not
     {:hard #{}, :soft #{}, :neutral #{0}, :returns sh/absint-not-nil},

   :clojure.core/get-in
     {:hard #{}, :soft #{0 1}, :neutral #{2}, :returns sh/top},

   :clojure.core/merge
     {:hard #{},
      :soft #{{:from 0}},
      :neutral #{},
      :returns sh/top,
      :arities {1 {:soft #{}, :neutral #{0}, :returns {:same-as 0}}}},

   :clojure.core/into {:hard #{},
                       :soft #{{:from 0}},
                       :neutral #{},
                       :returns {:when {0 :nil}, :then :top, :else :not-nil},
                       :arities
                         {0 {:returns sh/absint-not-nil},
                          1 {:soft #{}, :neutral #{0}, :returns {:same-as 0}},
                          3 {:hard #{1}, :soft #{0 2}, :neutral #{}}}},

   :clojure.core/conj {:hard #{},
                       :soft #{0},
                       :neutral #{{:from 1}},
                       :returns sh/absint-not-nil,
                       :arities
                         {1 {:soft #{}, :neutral #{0}, :returns {:same-as 0}}}},

   :clojure.core/keyword {:hard #{1},
                          :soft #{},
                          :neutral #{0},
                          :returns :maybe-nil,
                          :arities {2 {:returns sh/absint-not-nil}}},

   :clojure.core/+ {:hard #{},
                    :soft #{},
                    :neutral #{{:from 0}},
                    :returns sh/absint-not-nil,
                    :arities {1 {:returns {:same-as 0}}}},

   :clojure.core/seq {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/top},

   :clojure.core/vec
     {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/assoc-in
     {:hard #{}, :soft #{0}, :neutral #{1 2}, :returns sh/absint-not-nil},

   :clojure.core/empty?
     {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/absint-not-nil},

   ; todo: fix the wrong format the llm provided
   :clojure.core/dissoc
     {:hard #{},
      :soft #{0},
      :neutral #{{:from 1}},
      :returns {:when {0 :nil}, :then :nil, :else :not-nil},
      :arities {1 {:soft #{}, :neutral #{0}, :returns {:same-as 0}}}},

   :clojure.core/rest
     {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/identity
     {:hard #{}, :soft #{}, :neutral #{0}, :returns {:same-as 0}},

   :clojure.core/keys {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/top},

   :clojure.core/vals {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/top},

   :clojure.core/println
     {:hard #{}, :soft #{}, :neutral #{{:from 0}}, :returns sh/absint-nil},

   :clojure.core/select-keys
     {:hard #{}, :soft #{{:from 0}}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/contains?
     {:hard #{}, :soft #{0}, :neutral #{1}, :returns sh/absint-not-nil},

   :clojure.core/name
     {:hard #{0}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/format
     {:hard #{0}, :soft #{}, :neutral #{{:from 1}}, :returns sh/absint-not-nil},

   :clojure.core/ex-info
     {:hard #{}, :soft #{1}, :neutral #{0 2}, :returns sh/absint-not-nil}})

(defn filter-for
  "Compose the args we're interested in based on the rule set"
  [rules args]
  (let [args-length (count args)
        indexed-args (map-indexed vector args)
        last-arg (when (contains? rules :last) [(dec args-length)])
        from (when-let [n (some :from rules)] (range (inc n) args-length))
        numbers (filter number? rules)
        wanted (set (concat last-arg from numbers))]
    (filterv #(contains? wanted (nth % 0)) indexed-args)))

; todo: arities, hofs, functions behaviorally dependent on arg position
(defn- abstract-fn-for
  [k violations-atom]
  (fn [args]
    (let [rules (get abstract-environment k)
          args-hard (filter-for (:hard rules) args)
          args-soft (filter-for (:soft rules) args)
          confirmed-hard (filterv #(= sh/absint-nil (second %)) args-hard)
          maybe-hard (filterv #(= sh/top (second %)) args-hard)
          confirmed-soft (filterv #(= sh/absint-nil (second %)) args-soft)
          result-if-correct (if-let [same (get-in rules [:returns :same-as])]
                              (nth args same)
                              (:returns rules))]
      (if (nil? rules)
        sh/top
        (do
      (doseq [v confirmed-soft]
        (swap! violations-atom conj
          {:type :nil-punning, :where k, :position (first v)}))
      (doseq [v maybe-hard]
        (swap! violations-atom conj
          {:type :hard/maybe, :where k, :position (first v)}))
      (if (seq confirmed-hard) ; confirmed hard violations halt execution
        (do (doseq [v confirmed-hard]
              (swap! violations-atom conj
                {:type :hard/confirmed, :where k, :position (first v)}))
            sh/bottom)
        result-if-correct))))))

(defn make-abstract-function
  "Returns a closure over the var provided by the user and the atom he wants
  to push the scan to"
  ([var violations-atom]
   (abstract-fn-for (keyword (symbol var)) violations-atom))
  ([class method violations-atom]
   (abstract-fn-for (keyword (.getName class) (name method)) violations-atom)))