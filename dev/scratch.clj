(ns dev.scratch
  (:require [clojure-api.system :as sys]
            [clojure-api.repositories.users.users-repository :as user-repo]))

(sys/start!)

(def ds (:clojure-api.system/db @sys/system))

;; fica aqui seus testes rápidos
(user-repo/find-all ds)
(user-repo/find-by-email ds "m@ex.com")
(user-repo/create-user ds {:name "Matheus" :email "m@ex.com" :age 29 :password "123"})