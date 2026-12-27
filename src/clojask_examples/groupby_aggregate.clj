(ns clojask-examples.groupby-aggregate
  (:require [clojask.dataframe :as ck]
            [clojask.api.aggregate :as agg]
            [clojask.api.gb-aggregate :as gb-agg]))

;; Content Below

;; An aggregate that only needs a value per group as the rows go by: the
;; difference between the largest and the smallest value. A group-by with
;; nothing but such functions (the given max, min, sum, count and mean are of
;; this kind too) keeps no rows, so its groups may be larger than memory.
(def spread
  (gb-agg/running-aggregate
   {:first  (fn [x] [x x])
    :step   (fn [[low high] x] [(min low x) (max high x)])
    :result (fn [[low high]] (- high low))}))

(defn -main
  []
  ;; groupby aggregate
  (def df (ck/dataframe "resources/employees.csv"))
  (ck/set-type df "UpdateDate" "date:yyyy/MM/dd")
  (ck/set-type df "Salary" "int")
  (ck/group-by df "Department")
  (ck/aggregate df gb-agg/max "UpdateDate")
  ;; can aggregate on multiple columns in a group; the last argument names the
  ;; output column (the default name comes from the function: max(UpdateDate)
  ;; above, and fn(Salary) for an anonymous function)
  (ck/aggregate df #(reduce + %) "Salary" "sum(Salary)")
  (ck/compute df 8 "outputs/gb-agg.csv")

  ;; groupby aggregate that keeps no rows
  (def df (ck/dataframe "resources/employees.csv"))
  (ck/set-type df "Salary" "int")
  (ck/group-by df "Department")
  (ck/aggregate df gb-agg/mean "Salary")
  (ck/aggregate df spread "Salary" "spread(Salary)")
  (ck/compute df 8 "outputs/gb-running.csv")

  ;; direct aggregate
  (def df (ck/dataframe "resources/employees.csv"))
  (ck/set-type df "UpdateDate" "date:yyyy/MM/dd")
  (ck/set-type df "Salary" "int")
  (ck/aggregate df agg/max "UpdateDate")
  (ck/aggregate df agg/min "UpdateDate") ;; can aggregate on multiple columns
  ;; the functions of gb-aggregate that keep a running value work here too
  (ck/aggregate df gb-agg/mean "Salary")
  (ck/compute df 8 "outputs/agg.csv"))