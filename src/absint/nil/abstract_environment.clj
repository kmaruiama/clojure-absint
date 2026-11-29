(ns absint.nil.abstract-environment
  "Registry of Java methods and Clojure functions over the nil abstract domain"
  (:require [absint.nil.shared :as sh]))

(def global-hits (atom []))

(def abstract-environment
  " @llm
   the entries of each clojure.core function / arbitrarily chosen java
   methods.
   Neutral is kept for future validation purposes, but it isn't required
   I will manually check these in the future, and flag the ones are still
   unverified"
  {:clojure.lang.Util/equiv
     {:hard #{}, :soft #{}, :neutral :all, :returns sh/absint-not-nil},

   :clojure.lang.Util/identical
     {:hard #{}, :soft #{}, :neutral :all, :returns sh/absint-not-nil},

   :clojure.lang.RT/get
     {:hard #{}, :soft #{0}, :neutral #{1 2}, :returns sh/top},

   :clojure.lang.RT/count
     {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/inc
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/dec
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/add
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/minus
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/multiply
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/divide
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_inc
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_dec
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_add
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_minus
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/unchecked_multiply
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/lt
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/gt
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/lte
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/gte
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/equiv
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/isZero
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/isPos
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.lang.Numbers/isNeg
     {:hard :all, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   ; clojure
   :clojure.core/str
     {:hard #{}, :soft :all, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/=
     {:hard #{}, :soft #{}, :neutral :all, :returns sh/absint-not-nil},

   :clojure.core/assoc
     {:hard #{}, :soft #{0}, :neutral #{{:from 1}}, :returns sh/absint-not-nil},

   :clojure.core/first {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/top},

   :clojure.core/not
     {:hard #{}, :soft #{}, :neutral #{0}, :returns sh/absint-not-nil},

   :clojure.core/get-in
     {:hard #{}, :soft #{0 1}, :neutral #{2}, :returns sh/top},

   :clojure.core/merge
     {:hard #{},
      :soft :all,
      :neutral #{},
      :returns sh/top,
      :arities {1 {:soft #{}, :neutral #{0}, :returns {:same-as 0}}}},

   :clojure.core/into {:hard #{},
                       :soft :all,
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
                    :neutral :all,
                    :returns sh/absint-not-nil,
                    :arities {1 {:returns {:same-as 0}}}},

   :clojure.core/seq {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/top},

   :clojure.core/vec
     {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/assoc-in
     {:hard #{}, :soft #{0}, :neutral #{1 2}, :returns sh/absint-not-nil},

   :clojure.core/empty?
     {:hard #{}, :soft #{0}, :neutral #{}, :returns sh/absint-not-nil},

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
     {:hard #{}, :soft #{}, :neutral :all, :returns sh/absint-nil},

   :clojure.core/select-keys
     {:hard #{}, :soft :all, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/contains?
     {:hard #{}, :soft #{0}, :neutral #{1}, :returns sh/absint-not-nil},

   :clojure.core/name
     {:hard #{0}, :soft #{}, :neutral #{}, :returns sh/absint-not-nil},

   :clojure.core/format
     {:hard #{0}, :soft #{}, :neutral #{{:from 1}}, :returns sh/absint-not-nil},

   :clojure.core/ex-info
     {:hard #{}, :soft #{1}, :neutral #{0 2}, :returns sh/absint-not-nil}})

(defn filter-victims
  [i-args rule]
  (let [from-key (first (filter map? rule))
        final-victims (if (nil? from-key)
                        rule
                        (into rule
                              (range (get from-key :from) (count i-args))))]
    (filter #(contains? final-victims (key %)) i-args)))

(defn indexed-vector
  [v]
  (reduce-kv (fn [init index value] (assoc init index value)) {} v))

(defn resolve-hard!
  "Resolves and statefully updates the hit atom
  based on the keywords and positions of the map"
  [rule args where expected-result]
  (let [i-args (indexed-vector args)
        victims (cond (= rule :all) i-args
                      (set? rule) (filter-victims i-args rule))
        hard-hits (filter #(sh/absint-nil? (val %)) victims)]
    (if (empty? hard-hits)
      expected-result
      (do (doseq [[k _] hard-hits]
            (swap! global-hits conj {:type :hard, :where where, :position k}))
          sh/bottom))))

(defn resolve-soft!
  [rule args where]
  (let [i-args (indexed-vector args)
        victims (cond (= rule :all) i-args
                      (set? rule) (filter-victims i-args rule))
        hits (filter #(sh/absint-nil? (val %)) victims)]
    (doseq [[k v] hits]
      (swap! global-hits conj {:type :soft, :where where, :position k}))))

(defn look-up
  [class method args]
  (let [key (keyword (str (.getName class) "/" method))
        entry (get abstract-environment key)]
    (resolve-soft! (:soft entry) args key)
    (resolve-hard! (:hard entry) args key (:returns entry sh/top))))
