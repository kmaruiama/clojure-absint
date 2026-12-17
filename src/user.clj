(ns user
  (:require [absint.concrete-interpreter :as coni]
            [absint.nil.abstract-interpreter :as absi]
            [absint.prepare-interpretation :as prei]
            [absint.helpers.tree-printer :as tp]))

(defn print-tree
  "Prints a single s-expr"
  [code]
  (tp/print-recursively (prei/form-to-cleansed-list code)))

(defn print-list [code] (prei/form-to-cleansed-list code))

(defn con-interpret
  "Interprets a single s-expr concretely
  Example:
  (con-interpret '(let [a 1] (+ a 1)))
  => 2"
  [code]
  (let [nodes (prei/form-to-cleansed-list code)
        root (nth nodes 0)
        parent-child-lookup (prei/index-by-parent-and-role nodes)]
    (coni/interpret parent-child-lookup root {})))

(defn abs-interpret
  "Interprets a single s-expr abstractly, returning its abstract value and the
  hits raised along the way
  Example:
  (abs-interpret '(let [a nil] (+ 1 a)))
  => {:value #{},
      :hits [{:type :hard/confirmed,
              :where :clojure.lang.Numbers/add,
              :position 1}]}"
  [code]
  (let [nodes (prei/form-to-cleansed-list code)
        root (nth nodes 0)
        lookup {:by-parent (prei/index-by-parent-and-role nodes)
                :by-id (prei/index-by-id nodes)}
        context {:ctx-values {}, :recurs nil, :hits (atom [])}]
    {:value (absi/interpret lookup root context),
     :hits (deref (:hits context))}))