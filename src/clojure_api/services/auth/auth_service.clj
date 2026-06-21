(ns clojure-api.services.auth.auth-service
  (:require [buddy.hashers :as hashers]
            [clojure-api.repositories.users.users-repository :as user-repo]))

(defn register-user [ds user]
  (let [{:keys [email password]} user]
    (if (user-repo/find-by-email ds email)
      {:error {:email ["email já cadastrado"]}}
      (let [hashed (hashers/derive password)]
        {:ok (user-repo/create-user ds (assoc user :password hashed))}))))

