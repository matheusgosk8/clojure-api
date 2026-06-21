(ns clojure-api.models.validator
  (:require [malli.core :as m]
            [malli.error :as me]))


(defn validate [schema data]
  (if (m/validate schema data)
    {:ok data}
    {:error (me/humanize
             (m/explain schema data)
             {:errors (-> me/default-errors
                          (assoc ::m/missing-key
                                 {:error/fn (fn [{:keys [in]} _]
                                              (str (name (last in)) " é obrigatório"))})
                          (assoc 'string?
                                 {:error/message "deve ser uma string"})
                          (assoc 'int?
                                 {:error/message "deve ser um número inteiro"}))})}))