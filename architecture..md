# Clojure REST API — Receita de Bolo

Stack: **Ring + Reitit + Muuntaja + Malli + next.jdbc + PostgreSQL**

---

## 1. Criar o projeto

```cmd
lein new app minha-api
cd minha-api
```

---

## 2. `project.clj`

```clojure
(defproject minha-api "0.1.0-SNAPSHOT"
  :dependencies [[org.clojure/clojure "1.12.0"]

                 ; HTTP server
                 [ring/ring-jetty-adapter "1.12.0"]

                 ; Reitit — rotas, middlewares (equivale ao Gin/Fiber do Go)
                 [metosin/reitit "0.7.2"]

                 ; JSON serialization — integrado ao Reitit
                 [metosin/muuntaja "0.6.10"]

                 ; DTOs e validação — integrado ao Reitit
                 [metosin/malli "0.16.2"]

                 ; Banco
                 [seancorfield/next.jdbc "1.3.939"]
                 [org.postgresql/postgresql "42.7.3"]

                 ; Env vars
                 [environ "1.2.0"]]

  :main ^:skip-aot minha-api.core
  :profiles {:uberjar {:aot :all}})
```

```cmd
lein deps
```

---

## 3. Estrutura de pastas

```
src/minha_api/
├── core.clj                   ← entrada, sobe o servidor
├── routes.clj                 ← define todas as rotas
├── handlers/
│   └── user_handler.clj       ← camada HTTP (req/res)
├── services/
│   └── user_service.clj       ← regras de negócio / use cases
├── repositories/
│   └── user_repository.clj    ← queries ao banco
├── models/
│   └── user.clj               ← DTOs com Malli
└── db.clj                     ← conexão com PostgreSQL
```

---

## 4. Camadas — responsabilidades

```
request
   ↓
handler    → valida DTO de entrada, monta response
   ↓
service    → regras de negócio, orquestra o fluxo
   ↓
repository → queries SQL, fala com o banco
   ↓
response
```

---

## 5. `db.clj` — conexão PostgreSQL

```clojure
(ns minha-api.db
  (:require [next.jdbc :as jdbc]
            [environ.core :refer [env]]))

(def db-spec
  {:dbtype   "postgresql"
   :host     (or (env :db-host) "localhost")
   :port     5432
   :dbname   (or (env :db-name) "minha_api")
   :user     (or (env :db-user) "postgres")
   :password (or (env :db-pass) "senha")})

(def ds (jdbc/get-datasource db-spec))
```

---

## 6. `models/user.clj` — DTOs com Malli

```clojure
(ns minha-api.models.user
  (:require [malli.core :as m]
            [malli.error :as me]))

(def CreateUserDTO
  [:map
   [:name  string?]
   [:email string?]
   [:age   {:optional true} int?]])

(def UserResponseDTO
  [:map
   [:id    int?]
   [:name  string?]
   [:email string?]])

(defn validate [schema data]
  (if (m/validate schema data)
    {:ok data}
    {:error (me/humanize (m/explain schema data))}))
```

---

## 7. `repositories/user_repository.clj`

```clojure
(ns minha-api.repositories.user-repository
  (:require [next.jdbc :as jdbc]
            [next.jdbc.result-set :as rs]
            [minha-api.db :refer [ds]]))

(defn find-all []
  (jdbc/execute! ds
    ["SELECT * FROM users"]
    {:builder-fn rs/as-unqualified-maps}))

(defn find-by-id [id]
  (jdbc/execute-one! ds
    ["SELECT * FROM users WHERE id = ?" id]
    {:builder-fn rs/as-unqualified-maps}))

(defn insert! [data]
  (jdbc/execute-one! ds
    ["INSERT INTO users (name, email) VALUES (?, ?) RETURNING *"
     (:name data) (:email data)]
    {:builder-fn rs/as-unqualified-maps}))
```

---

## 8. `services/user_service.clj`

```clojure
(ns minha-api.services.user-service
  (:require [minha-api.repositories.user-repository :as repo]))

(defn list-users []
  (repo/find-all))

(defn get-user [id]
  (repo/find-by-id id))

(defn create-user [data]
  (repo/insert! data))
```

---

## 9. `handlers/user_handler.clj`

```clojure
(ns minha-api.handlers.user-handler
  (:require [minha-api.models.user :as model]
            [minha-api.services.user-service :as service]))

(defn list-users [_req]
  {:status 200
   :body   (service/list-users)})

(defn get-user [req]
  (let [id   (-> req :path-params :id Integer/parseInt)
        user (service/get-user id)]
    (if user
      {:status 200 :body user}
      {:status 404 :body {:error "não encontrado"}})))

(defn create-user [req]
  (let [body (:body-params req)
        {:keys [ok error]} (model/validate model/CreateUserDTO body)]
    (if error
      {:status 400 :body {:errors error}}
      {:status 201 :body (service/create-user ok)})))
```

---

## 10. `routes.clj`

```clojure
(ns minha-api.routes
  (:require [minha-api.handlers.user-handler :as h]
            [muuntaja.core :as m]
            [reitit.ring :as ring]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [reitit.ring.coercion :as rrc]
            [reitit.coercion.malli :as malli-coercion]))

(def app
  (ring/ring-handler
    (ring/router
      [["/users"
        {:get  {:handler h/list-users}
         :post {:parameters {:body CreateUserDTO}
                :handler    h/create-user}}]
       ["/users/:id"
        {:get {:handler h/get-user}}]]

      {:data {:muuntaja   m/instance
              :coercion   malli-coercion/coercion
              :middleware [muuntaja/format-middleware
                           rrc/coerce-exceptions-middleware
                           rrc/coerce-request-middleware
                           rrc/coerce-response-middleware]}})))
```

---

## 11. `core.clj` — sobe o servidor

```clojure
(ns minha-api.core
  (:require [ring.adapter.jetty :as jetty]
            [minha-api.routes :refer [app]])
  (:gen-class))

(defn -main [& args]
  (println "Servidor rodando na porta 3000")
  (jetty/run-jetty app {:port  3000
                        :join? true}))
```

---

## 12. Rodar

```cmd
lein run
```

---

## Endpoints

| Método | Rota        | Handler        |
|--------|-------------|----------------|
| GET    | `/users`    | `list-users`   |
| GET    | `/users/:id`| `get-user`     |
| POST   | `/users`    | `create-user`  |

---

## Stack resumida

| Responsabilidade | Lib                  | Equivalente Go     |
|------------------|----------------------|--------------------|
| Servidor HTTP    | Jetty + Ring         | `net/http`         |
| Rotas/Middleware | Reitit               | Gin / Fiber        |
| JSON             | Muuntaja             | `encoding/json`    |
| DTOs / Validação | Malli                | structs + validate |
| Banco            | next.jdbc            | `database/sql`     |
| Driver PG        | postgresql           | `lib/pq`           |
| Env vars         | environ              | `os.Getenv`        |
