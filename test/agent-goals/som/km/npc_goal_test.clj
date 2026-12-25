(ns som.km.npc-goal-test
  (:require [clojure.test :refer [deftest is]]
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

(defn- npc [id name mark type]
  (str "(" id " has (instance-of (Som-Npc))"
       (when (some? name) (str " (som-npc-name (\"" name "\"))"))
       (when (some? mark) (str " (som-consider-mark (" mark "))"))
       (when (some? type) (str " (som-npc-type (" type "))"))
       ")"))

(defn- shop [id room keeper vessels]
  (str "(" id " has (instance-of (Som-Provision-Shop))"
       (when (some? room) (str " (som-shop-room (" room "))"))
       (when (some? keeper) (str " (som-shop-keeper (" keeper "))"))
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

(def ^:private considered
  [(npc "*Baker" "baker" "shopkeeper" nil)
   (npc "*Healer" "healer" "mota" "healer")
   (npc "*Adept" "adept" "mota" nil)
   (npc "*Wrong" "wrong" "mota" "shopkeeper")
   (npc "*Clash" "clash" "shopkeeper" "healer")
   (npc "*Goblin" "goblin" "mobile" nil)
   (npc "*Tagged" "tagged" "mobile" "healer")
   (npc "*Kitten" "kitten" "pet" nil)
   (npc "*Hound" "hound" "pet" "healer")
   (npc "*Slave" "slave" "charmed" nil)
   (npc "*Guard" "guard" "room" nil)
   (npc "*Quiet" "quiet" "refused" nil)
   (npc "*Blank" "" "shopkeeper" nil)
   (npc "*Trainer" "trainer" "mota" "trainer")
   (npc "*Guild" "guild" "mota" "practitioner")
   (npc "*Changer" "changer" "mota" "changer")
   (npc "*Unmarked" "unmarked" nil nil)
   (str "(*PlayerA has (som-known-npc ((:seq *Baker *Healer *Adept *Wrong *Clash"
        " *Goblin *Tagged *Kitten *Hound *Slave *Guard *Quiet *Blank *Trainer"
        " *Guild *Changer *Unmarked))))")
   "(*Roles has (instance-of (Som-Npc-View)))"])

(def ^:private stocked
  ["(*Market has (instance-of (Som-Explored-Room)))"
   "(*Fountain has (instance-of (Som-Explored-Room)))"
   (npc "*Keeper" "baker" "shopkeeper" "shopkeeper")
   (npc "*Vendor" "vendor" "shopkeeper" nil)
   (npc "*Nurse" "nurse" "mota" "healer")
   (npc "*Thug" "thug" "mobile" nil)
   (npc "*Brute" "brute" "mobile" nil)
   (npc "*Minter" "minter" "mota" "changer")
   (npc "*Stranger" "stranger" "shopkeeper" nil)
   (shop "*Baker" "*Market" "*Keeper" "((:seq \"waterskin\"))")
   (shop "*Stall" "*Market" "*Vendor" nil)
   (shop "*Clinic" "*Market" "*Nurse" "((:seq \"vial\"))")
   (shop "*Wild" "*Market" "*Thug" nil)
   (shop "*Plain" "*Market" nil nil)
   (shop "*Hidden" "*Market" "*Stranger" nil)
   (shop "*Exchange" "*Market" "*Minter" nil)
   (food "*Bread" "*Baker")
   (food "*Roll" "*Stall")
   (food "*Bandage" "*Clinic")
   (food "*Meat" "*Wild")
   (food "*Pie" "*Plain")
   (food "*Crust" "*Hidden")
   (food "*Token" "*Exchange")
   (drink "*Ale" "buy" "*Baker" nil nil)
   (drink "*Tonic" "buy" "*Clinic" nil nil)
   (drink "*Water" "fill" nil "*Fountain" "waterskin")
   (str "(*PlayerA has (som-known-npc ((:seq *Keeper *Vendor *Nurse *Thug *Brute *Minter))))")
   (str "(*PlayerA has (som-known-shop ((:seq *Baker *Stall *Clinic *Wild *Plain"
        " *Hidden *Exchange))))")
   (str "(*PlayerA has (som-known-food ((:seq *Bread *Roll *Bandage *Meat *Pie"
        " *Crust *Token))))")
   "(*PlayerA has (som-known-drink ((:seq *Ale *Tonic *Water))))"
   "(*Stock has (instance-of (Som-Provision-View)))"])

(deftest npc-vocabulary-loads-with-fluent-player-owned-relations
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (scenario [(npc "*Baker" "baker" "shopkeeper" nil)
                         "(*PlayerA has (som-known-npc ((:seq *Baker))))"])]
    (answer state "*PlayerA" "(the superclasses of Som-Npc)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Npc-View)" "(Thing)")
    (answer state "*PlayerA" "(the fluent-status of som-known-npc)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-consider-mark)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-npc-type)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-shop-keeper)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-unattackable)" "(*Fluent)")
    (answer state "*PlayerA" "(the inverse of som-known-npc)" "(som-known-npc-of)")
    (answer state "*PlayerA" "(the inverse of som-shop-keeper)" "(som-shop-keeper-of)")
    (answer state "*PlayerA" "(the som-consider-mark of *Baker)" "(shopkeeper)")))

(deftest consider-marks-split-unattackable-beings-from-mobiles
  (let [state (scenario considered)]
    (answer state "*PlayerA" "(the som-unattackable of *Roles)"
            (str "((:seq *Baker *Healer *Adept *Wrong *Clash *Kitten *Hound"
                 " *Slave *Trainer *Guild *Changer))"))
    (answer state "*PlayerA" "(the som-attackable of *Roles)"
            "((:seq *Goblin *Tagged))")
    (answer state "*PlayerA" "(the som-npc-needs-evidence of *Roles)"
            (str "((:seq *Adept *Wrong *Clash *Tagged *Hound *Guard *Quiet"
                 " *Blank *Unmarked))"))))

(deftest missing-and-empty-npc-indexes-are-empty-sequences
  (let [missing (scenario ["(*Roles has (instance-of (Som-Npc-View)))"])
        empty-index (scenario ["(*PlayerA has (som-known-npc ((:seq))))"
                               "(*Roles has (instance-of (Som-Npc-View)))"])]
    (answer missing "*PlayerA" "(the som-unattackable of *Roles)" "((:seq))")
    (answer missing "*PlayerA" "(the som-attackable of *Roles)" "((:seq))")
    (answer missing "*PlayerA" "(the som-npc-needs-evidence of *Roles)" "((:seq))")
    (answer empty-index "*PlayerA" "(the som-unattackable of *Roles)" "((:seq))")
    (answer empty-index "*PlayerA" "(the som-attackable of *Roles)" "((:seq))")
    (answer empty-index "*PlayerA" "(the som-npc-needs-evidence of *Roles)" "((:seq))")))

(deftest players-keep-npc-answers-separate
  (let [first-player (scenario considered)
        second-player (on first-player "(*PlayerB has (instance-of (Som-Agentic-Player)))")
        both (assert-in second-player "*PlayerB"
                        [(npc "*Goblin" "goblin" "mobile" nil)
                         "(*PlayerB has (som-known-npc ((:seq *Goblin))))"
                         "(*Roles has (instance-of (Som-Npc-View)))"])]
    (answer both "*PlayerA" "(the som-attackable of *Roles)" "((:seq *Goblin *Tagged))")
    (answer both "*PlayerB" "(the som-unattackable of *Roles)" "((:seq))")
    (answer both "*PlayerB" "(the som-attackable of *Roles)" "((:seq *Goblin))")
    (answer both "*PlayerB" "(the som-npc-name of *Baker)" "nil")))

(deftest a-new-npc-view-sees-a-settled-mota-type
  (let [state (scenario considered)
        asked (answer state "*PlayerA" "(the som-npc-needs-evidence of *Roles)"
                      (str "((:seq *Adept *Wrong *Clash *Tagged *Hound *Guard *Quiet"
                           " *Blank *Unmarked))"))
        revised (assert-in asked "*PlayerA"
                           ["(*Adept now-has (som-npc-type (healer)))"
                            "(*Later has (instance-of (Som-Npc-View)))"])]
    (answer revised "*PlayerA" "(the som-npc-needs-evidence of *Roles)"
            (str "((:seq *Adept *Wrong *Clash *Tagged *Hound *Guard *Quiet"
                 " *Blank *Unmarked))"))
    (answer revised "*PlayerA" "(the som-unattackable of *Roles)"
            (str "((:seq *Baker *Healer *Adept *Wrong *Clash *Kitten *Hound"
                 " *Slave *Trainer *Guild *Changer))"))
    (answer revised "*PlayerA" "(the som-npc-needs-evidence of *Later)"
            "((:seq *Wrong *Clash *Tagged *Hound *Guard *Quiet *Blank *Unmarked))")
    (answer revised "*PlayerA" "(the som-unattackable of *Later)"
            (str "((:seq *Baker *Healer *Adept *Wrong *Clash *Kitten *Hound"
                 " *Slave *Trainer *Guild *Changer))"))))

(deftest a-shopkeeper-keeper-opens-the-shop-and-other-keepers-do-not
  (let [state (scenario stocked)]
    (answer state "*PlayerA" "(the som-open-shop of *Stock)"
            "((:seq *Baker *Stall *Plain))")
    (answer state "*PlayerA" "(the som-food-supply of *Stock)"
            "((:seq *Bread *Roll *Pie))")
    (answer state "*PlayerA" "(the som-drink-supply of *Stock)"
            "((:seq *Ale *Water))")
    (answer state "*PlayerA" "(the som-provision-needs-evidence of *Stock)"
            (str "((:seq *Bandage *Meat *Crust *Token *Tonic *Clinic *Wild"
                 " *Hidden *Exchange))"))))

(deftest a-new-provision-view-sees-a-keeper-that-consider-rejects
  (let [state (scenario stocked)
        asked (answer state "*PlayerA" "(the som-food-supply of *Stock)"
                      "((:seq *Bread *Roll *Pie))")
        revised (assert-in asked "*PlayerA"
                           ["(*Plain now-has (som-shop-keeper (*Brute)))"
                            "(*Later has (instance-of (Som-Provision-View)))"])]
    (answer revised "*PlayerA" "(the som-food-supply of *Stock)"
            "((:seq *Bread *Roll *Pie))")
    (answer revised "*PlayerA" "(the som-food-supply of *Later)"
            "((:seq *Bread *Roll))")
    (answer revised "*PlayerA" "(the som-provision-needs-evidence of *Later)"
            (str "((:seq *Bandage *Meat *Pie *Crust *Token *Tonic *Clinic *Wild"
                 " *Plain *Hidden *Exchange))"))))
