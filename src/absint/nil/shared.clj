(ns absint.nil.shared
  (:require [clojure.set :as s]))

(def primitive-set
  #{Long/TYPE Integer/TYPE Double/TYPE Boolean/TYPE Character/TYPE Byte/TYPE
    Short/TYPE Float/TYPE})

(def absint-nil #{:nil})

(def absint-not-nil #{:not-nil})

(def bottom #{})

(def top #{:nil :not-nil})

(defn const? [n] (= :const (:op n)))

(defn bottom? [n] (= n bottom))

(defn absint-nil? [n] (= n absint-nil))

(defn absint-not-nil? [n] (= n absint-not-nil))

(defn is-var? [f] (= (:op f) :var))

(defn join [a b] (s/union a b))

(defn meet [a b] (s/intersection a b))

(defn anything-not-nil?
  [n]
  (-> n
      (s/difference #{:nil})
      (count)
      (not= 0)))

(defn could-be-nil?
  [n]
  (and (contains? n :nil)
       (anything-not-nil? n)))