(defproject clojure-api "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "https://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :resource-paths ["resources"]
  :dependencies [[org.clojure/clojure "1.12.0"]

                ; HTTP server (equivale ao net/http do Go)
                 [ring/ring-jetty-adapter "1.12.0"]

                ; Reitit — equivale ao Gin/Fiber
                 [metosin/reitit "0.7.2"]

                ; JSON serialization (já vem integrado no reitit)
                 [metosin/muuntaja "0.6.10"]

                ; Malli para DTOs
                 [metosin/malli "0.16.2"]

                ; Banco
                 [com.github.seancorfield/next.jdbc "1.3.909"]
                 [org.postgresql/postgresql "42.7.3"]

                 [buddy/buddy-hashers "2.0.167"]
                 ;Hash e bcrypt

                 [migratus/migratus "1.5.5"]
                 ;;Migrações

                 [integrant/integrant "0.8.1"]
                 [com.zaxxer/HikariCP "5.1.0"]
                 ;DB connection and pooling control

                ; Env vars
                 [environ "1.2.0"]]
  :main ^:skip-aot clojure-api.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
