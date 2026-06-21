
(ns clojure-api.system
  (:require [integrant.core :as ig]
            [next.jdbc :as jdbc]
            [clojure-api.config.db :refer [db-spec]]
            
            [ring.adapter.jetty :as jetty])
  (:import [com.zaxxer.hikari HikariDataSource HikariConfig]))

(def config
  {::db     {}
   ::server {:port 3000
             :ds   (ig/ref ::db)}})

; ── DB ──────────────────────────────────────────
(defmethod ig/init-key ::db [_ _]
  (let [cfg (doto (HikariConfig.)
              (.setJdbcUrl  (str "jdbc:postgresql://"
                                 (:host db-spec) ":"
                                 (:port db-spec) "/"
                                 (:dbname db-spec)))
              (.setUsername (:user db-spec))
              (.setPassword (:password db-spec))
              (.setMaximumPoolSize 10))]
    (println "DB conectado com Hikari")
    (HikariDataSource. cfg)))

(defmethod ig/halt-key! ::db [_ ds]
  (.close ds)
  (println "DB desconectado"))

; ── SERVER ──────────────────────────────────────
(defmethod ig/init-key ::server [_ {:keys [port ds]}]
  ;; require routes lazily and build the app with injected ds
  (require 'clojure-api.routes)
  (let [make-app (requiring-resolve 'clojure-api.routes/make-app)
        app      (make-app ds)]
    (println "Servidor rodando na porta" port)
    (jetty/run-jetty app {:port port :join? false})))

(defmethod ig/halt-key! ::server [_ server]
  (.stop server)
  (println "Servidor parado"))

; ── lifecycle ───────────────────────────────────
(defonce system (atom nil))

(defn start! []
  (reset! system (ig/init config)))

(defn stop! []
  (ig/halt! @system)
  (reset! system nil))

(defn restart! []
  (stop!)
  (start!))