(ns clojure-api.services.user.user-service
  (:require [buddy.hashers :as hashers]
            [clojure-api.repositories.users.users-repository :as user-repo]))

(defn find-all-users [ds query]
  (println "Retriving all users")
  (let [users (user-repo/find-all ds)]
    {:ok (map #(dissoc % :password) users)}))