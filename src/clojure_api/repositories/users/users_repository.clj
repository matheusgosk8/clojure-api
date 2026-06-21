(ns clojure-api.repositories.users.users-repository
  (:require [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]))

(defn find-by-email [ds email]
  (jdbc/execute-one! ds
                     ["SELECT * FROM users WHERE email = ?" email]
                     {:builder-fn rs/as-unqualified-maps}))

(defn create-user [ds user]
  (jdbc/execute-one! ds
                     ["INSERT INTO users (name, email, age, password) VALUES (?, ?, ?, ?) RETURNING *"
                      (:name user) (:email user) (:age user) (:password user)]
                     {:builder-fn rs/as-unqualified-maps}))

(defn find-all [ds]
  (jdbc/execute! ds
                 ["SELECT * FROM users"]
                 {:builder-fn rs/as-unqualified-maps}))