(ns clojure-api.handlers.user.find-users-handler
  (:require [clojure-api.models.user.user-model :as model]
            [clojure-api.models.validator :as validator]
            [clojure-api.services.user.user-service :as user-service]))


(defn list-users [req]
  (let [ds (:ds req)]
    (try
      (let [{:keys [ok error]} (user-service/find-all-users ds {})]
        (if error
          {:status 400 :body {:errors error}}
          {:status 200 :body ok}))
      (catch Exception e
        (println "list-users error:" e)
        {:status 500 :body {:error "internal server error"}}))))