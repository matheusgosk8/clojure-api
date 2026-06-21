(ns clojure-api.models.user.user-model)

(def CreateUserDto
  [:map
   [:name string?]
   [:age int?]
   [:email string?]
   [:password string?]])



