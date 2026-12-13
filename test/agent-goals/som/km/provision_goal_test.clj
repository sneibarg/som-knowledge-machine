(ns som.km.provision-goal-test
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [som.km.engine :as engine]
            [som.km.print :as print]))

(def ^:private loaded
  (engine/evaluate
   "(load-lib \"src/resources/som-component-library\" :silent t)"
   (engine/session)))

(defn- on [state expression]
  (let [result (engine/evaluate expression state)]
    (is (:ok result) (pr-str (select-keys result [:error :message])))
    (is (empty? (:errors result)) (pr-str (:errors result)))
    result))

(defn- in [state player expression]
  (on state (str "(in-situation " player " " expression ")")))

(defn- assert-in [state player expressions]
  (reduce #(in %1 player %2) state expressions))

(defn- answer [state player expression expected]
  (let [result (in state player expression)]
    (is (= expected (print/km-format (:value result))) expression)
    result))

(defn- shop [id room vessels]
  (str "(" id " has (instance-of (Som-Provision-Shop))"
       (when (some? room) (str " (som-shop-room (" room "))"))
       (when (some? vessels) (str " (som-shop-vessel " vessels ")"))
       ")"))

(defn- food [id shop]
  (str "(" id " has (instance-of (Som-Food-Source)) (som-food-name (\"" id "\"))"
       (when (some? shop) (str " (som-supply-shop (" shop "))"))
       ")"))

(defn- drink [id means shop fountain vessel]
  (str "(" id " has (instance-of (Som-Drink-Source)) (som-drink-name (\"" id "\"))"
       (when (some? means) (str " (som-drink-means (" means "))"))
       (when (some? shop) (str " (som-supply-shop (" shop "))"))
       (when (some? fountain) (str " (som-fountain-room (" fountain "))"))
       (when (some? vessel) (str " (som-drink-vessel (\"" vessel "\"))"))
       ")"))

(defn- scenario [forms]
  (let [named (on loaded "(*PlayerA has (instance-of (Som-Agentic-Player)))")]
    (assert-in named "*PlayerA" forms)))

(def ^:private catalog
  ["(*Market has (instance-of (Som-Explored-Room)))"
   "(*Square has (instance-of (Som-Explored-Room)))"
   "(*Fountain-room has (instance-of (Som-Explored-Room)))"
   (shop "*Baker" "*Market" "((:seq \"waterskin\"))")
   (shop "*Tavern" "*Square" "((:seq))")
   (shop "*Lost-shop" nil nil)
   (shop "*Unlisted" "*Market" nil)
   (food "*Bread" "*Baker")
   (food "*Pie" "*Lost-shop")
   (food "*Cake" "*Unlisted")
   (drink "*Ale" "buy" "*Tavern" nil nil)
   (drink "*Water" "fill" nil "*Fountain-room" "waterskin")
   (drink "*Wine" "buy" "*Lost-shop" nil nil)
   (drink "*Dry" "fill" nil "*Fountain-room" "canteen")
   (drink "*Mystery" nil nil nil nil)
   (drink "*Blank" "fill" nil "*Fountain-room" "")
   "(*PlayerA has (som-known-shop ((:seq *Baker *Tavern *Lost-shop))))"
   "(*PlayerA has (som-known-food ((:seq *Bread *Pie *Cake))))"
   "(*PlayerA has (som-known-drink ((:seq *Ale *Water *Wine *Dry *Mystery *Blank))))"
   "(*Stock has (instance-of (Som-Provision-View)))"])

(deftest provision-vocabulary-loads-with-fluent-player-owned-relations
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (scenario [(shop "*Baker" "*Market" "((:seq \"waterskin\"))")
                         "(*PlayerA has (som-known-shop ((:seq *Baker))))"])]
    (answer state "*PlayerA" "(the superclasses of Som-Provision-Shop)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Food-Source)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Drink-Source)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Provision-View)" "(Thing)")
    (answer state "*PlayerA" "(the fluent-status of som-known-shop)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-known-food)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-known-drink)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-supply-shop)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-shop-vessel)" "(*Fluent)")
    (answer state "*PlayerA" "(the inverse of som-known-shop)" "(som-known-shop-of)")
    (answer state "*PlayerA" "(the inverse of som-known-food)" "(som-known-food-of)")
    (answer state "*PlayerA" "(the inverse of som-known-drink)" "(som-known-drink-of)")
    (answer state "*PlayerA" "(the inverse of som-supply-shop)" "(som-supply-shop-of)")
    (answer state "*PlayerA" "(the inverse of som-shop-room)" "(som-shop-room-of)")
    (answer state "*PlayerA" "(the inverse of som-fountain-room)" "(som-fountain-room-of)")
    (answer state "*PlayerA" "(the som-shop-room of *Baker)" "(*Market)")
    (answer state "*PlayerA" "(the som-shop-vessel of *Baker)" "((:seq \"waterskin\"))")))

(deftest complete-sources-keep-caller-order-and-incomplete-records-stay-listed
  (let [state (scenario catalog)]
    (answer state "*PlayerA" "(the som-food-supply of *Stock)" "((:seq *Bread))")
    (answer state "*PlayerA" "(the som-drink-supply of *Stock)" "((:seq *Ale *Water))")
    (answer state "*PlayerA" "(the som-provision-needs-evidence of *Stock)"
            "((:seq *Pie *Cake *Wine *Dry *Mystery *Blank *Lost-shop))")
    (answer state "*PlayerA" "(the som-shop-room of *Tavern)" "(*Square)")
    (answer state "*PlayerA" "(the som-shop-vessel of *Tavern)" "((:seq))")))

(deftest missing-indexes-and-empty-indexes-are-empty-sequences
  (let [missing (scenario ["(*Stock has (instance-of (Som-Provision-View)))"])
        empty-indexes (scenario ["(*PlayerA has (som-known-shop ((:seq))))"
                                 "(*PlayerA has (som-known-food ((:seq))))"
                                 "(*PlayerA has (som-known-drink ((:seq))))"
                                 "(*Stock has (instance-of (Som-Provision-View)))"])]
    (answer missing "*PlayerA" "(the som-food-supply of *Stock)" "((:seq))")
    (answer missing "*PlayerA" "(the som-drink-supply of *Stock)" "((:seq))")
    (answer missing "*PlayerA" "(the som-provision-needs-evidence of *Stock)" "((:seq))")
    (answer empty-indexes "*PlayerA" "(the som-food-supply of *Stock)" "((:seq))")
    (answer empty-indexes "*PlayerA" "(the som-drink-supply of *Stock)" "((:seq))")
    (answer empty-indexes "*PlayerA" "(the som-provision-needs-evidence of *Stock)" "((:seq))")))

(deftest players-keep-provision-answers-separate
  (let [first-player (scenario catalog)
        second-player (on first-player "(*PlayerB has (instance-of (Som-Agentic-Player)))")
        both (assert-in second-player "*PlayerB"
                        [(shop "*Tavern" "*Square" "((:seq))")
                         (drink "*Ale" "buy" "*Tavern" nil nil)
                         "(*PlayerB has (som-known-shop ((:seq *Tavern))))"
                         "(*PlayerB has (som-known-drink ((:seq *Ale))))"
                         "(*Stock has (instance-of (Som-Provision-View)))"])]
    (answer both "*PlayerA" "(the som-food-supply of *Stock)" "((:seq *Bread))")
    (answer both "*PlayerA" "(the som-drink-supply of *Stock)" "((:seq *Ale *Water))")
    (answer both "*PlayerB" "(the som-food-supply of *Stock)" "((:seq))")
    (answer both "*PlayerB" "(the som-drink-supply of *Stock)" "((:seq *Ale))")
    (answer both "*PlayerB" "(the som-provision-needs-evidence of *Stock)" "((:seq))")
    (answer both "*PlayerB" "(the som-known-food of *PlayerA)" "nil")
    (answer both "*PlayerB" "(the som-shop-room of *Baker)" "nil")))

(deftest a-new-provision-view-sees-a-replaced-container-sequence
  (let [state (scenario catalog)
        asked (answer state "*PlayerA" "(the som-drink-supply of *Stock)"
                      "((:seq *Ale *Water))")
        gaps (answer asked "*PlayerA" "(the som-provision-needs-evidence of *Stock)"
                     "((:seq *Pie *Cake *Wine *Dry *Mystery *Blank *Lost-shop))")
        revised (assert-in gaps "*PlayerA"
                           ["(*Tavern now-has (som-shop-vessel ((:seq \"canteen\"))))"
                            "(*Later has (instance-of (Som-Provision-View)))"])]
    (answer revised "*PlayerA" "(the som-drink-supply of *Stock)" "((:seq *Ale *Water))")
    (answer revised "*PlayerA" "(the som-provision-needs-evidence of *Stock)"
            "((:seq *Pie *Cake *Wine *Dry *Mystery *Blank *Lost-shop))")
    (answer revised "*PlayerA" "(the som-drink-supply of *Later)"
            "((:seq *Ale *Water *Dry))")
    (answer revised "*PlayerA" "(the som-provision-needs-evidence of *Later)"
            "((:seq *Pie *Cake *Wine *Mystery *Blank *Lost-shop))")
    (answer revised "*PlayerA" "(the som-food-supply of *Later)" "((:seq *Bread))")))

(deftest provision-files-do-not-name-hunger-or-thirst
  (doseq [file (->> (io/file "src/resources/som-component-library/provision")
                    file-seq
                    (filter #(and (.isFile %) (str/ends-with? (.getName %) ".km"))))
          :let [text (slurp file)]]
    (is (not (str/includes? text "som-hungry")) (.getName file))
    (is (not (str/includes? text "som-thirsty")) (.getName file))
    (is (not (str/includes? (str/lower-case text) "lambda")) (.getName file))))
