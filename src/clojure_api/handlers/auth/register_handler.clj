(ns clojure-api.handlers.auth.register-handler
  (:require [clojure-api.models.user.user-model :as model]
            [clojure-api.models.validator :as validator]
            [clojure-api.services.auth.auth-service :as auth-service]))

(defn register [req]
  (let [ds (:ds req)
        body (:body-params req)
        {:keys [ok error]} (validator/validate model/CreateUserDto body)]
    (if error
      {:status 400 :body {:errors error}}
      (let [{:keys [ok error]} (auth-service/register-user ds ok)]
        (if error
          {:status 400 :body {:errors error}}
          {:status 201 :body {:user ok}})))))