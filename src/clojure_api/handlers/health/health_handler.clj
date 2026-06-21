(ns clojure-api.handlers.health.health-handler)

(defn health [_req]
  {:status 200
   :body {:status "Server health ok!"} }
  )