(ns clojure-api.routes
  (:require [reitit.ring :as ring]
            [muuntaja.core :as m]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [clojure-api.handlers.auth.register-handler :as register]
            [clojure-api.handlers.user.find-users-handler :as users]
            [clojure-api.handlers.health.health-handler :as health]
            [clojure-api.services.auth.auth-service :as auth-service]))



(defn make-app
  "Return a Ring `app` given a datasource `ds`. The handlers will receive
   the datasource in the request map as `:ds`. This allows the system to
   inject the datasource when starting the server via Integrant." [ds]
  (let [db-middleware (fn [handler]
                        (fn [req]
                          (handler (assoc req :ds ds))))]
    (ring/ring-handler
     (ring/router
      [["/health"
        {:get {:handler health/health}}]
       ["/auth"
        {:middleware [db-middleware]}
        ["/register"
         {:post {:handler (fn [req]
                            ;; delegate to handler, injecting ds already present in req
                            (register/register req))}}]]

       ["/users"
        {:middleware [db-middleware]
        :get {:handler users/list-users}}]

      ]

      {:data {:muuntaja   m/instance
              :middleware [muuntaja/format-middleware]}}))))