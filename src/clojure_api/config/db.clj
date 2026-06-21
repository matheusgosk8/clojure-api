(ns clojure-api.config.db
  (:require [environ.core :refer [env]]))

(def db-spec
  {:dbtype   "postgresql"
   :host     (or (env :db-host) "localhost")
   :port     (Integer/parseInt (or (env :db-port) "5434"))
   :dbname   (or (env :db-name) "clojure-api-db")
   :user     (or (env :db-user) "postgres")
   :password (or (env :db-pass) "clojure")})