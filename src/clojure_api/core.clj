(ns clojure-api.core
  (:require [clojure-api.system :as system])
  (:gen-class))

(defn -main [& args]
  (system/start!))