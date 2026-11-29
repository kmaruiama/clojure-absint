(ns absint.nil.shared
  (:require [clojure.set :as s]))

(def soft-question ". Are you sure you wanted to do this?")

(def hard-nil-affirmation ". It's gonna blow!")

(def hard-top-affirmation ". It may blow!")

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

(defn top? [v] (= v top))

(defn is-var? [f] (= (:op f) :var))

(defn join [a b] (s/union a b))

(defn meet [a b] (s/intersection a b))
