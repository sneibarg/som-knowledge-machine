(ns som.km.shop-goal-test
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

(defn- scenario [forms]
  (let [named (on loaded "(*PlayerA has (instance-of (Som-Agentic-Player)))")]
    (assert-in named "*PlayerA" forms)))

(defn- shop [id room trade]
  (str "(" id " has (instance-of (Som-Trade-Shop)) (som-shop-name (\"" id "\"))"
       (when (some? room) (str " (som-shop-room (" room "))"))
       (when (some? trade) (str " (som-shop-trade (" trade "))"))
       ")"))

(defn- offer [id name shop-id level price count]
  (str "(" id " has (instance-of (Som-Shop-Offer))"
       " (som-offer-name (\"" name "\"))"
       " (som-offer-shop (" shop-id "))"
       " (som-offer-level (" level "))"
       " (som-offer-price (" price "))"
       " (som-offer-count (" count ")))"))

(def ^:private market
  ["(*Market has (instance-of (Som-Explored-Room)) (som-place-name (\"Market\")))"
   "(*Square has (instance-of (Som-Explored-Room)) (som-place-name (\"Square\")))"
   (shop "*Smith" "*Market" "(:seq weapon armor)")
   (shop "*Mage" "*Square" "(:seq magic)")
   (shop "*Yard" "*Market" "(:seq boat general)")
   (shop "*Pets" "*Square" "(:seq pet)")
   (shop "*Bare" nil "(:seq weapon)")
   (shop "*Open" "*Market" nil)
   (offer "*Sword" "a long sword" "*Smith" 5 100 "unlimited")
   (offer "*Potion" "a yellow potion" "*Mage" 1 40 2)
   (offer "*Dog" "a dog" "*Pets" 5 250 1)
   (offer "*Blade" "a long sword" "*Open" 2 80 "unlimited")
   "(*Loose has (instance-of (Som-Shop-Offer)) (som-offer-name (\"a chipped blade\")) (som-offer-shop (*Open)))"
   "(*PlayerA has (som-known-trade ((:seq *Smith *Mage *Yard *Pets *Bare *Open)))
                  (som-known-offer ((:seq *Sword *Potion *Dog *Blade *Loose))))"])

(deftest trade-vocabulary-is-fluent
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (scenario ["(*Ask has (instance-of (Som-Shop-View)))"])]
    (answer state "*PlayerA" "(the superclasses of Som-Trade-Shop)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Shop-Offer)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Shop-View)" "(Thing)")
    (doseq [slot ["som-shop-trade" "som-known-trade" "som-offer-name" "som-offer-shop"
                  "som-known-offer" "som-sought-name" "som-sought-shop" "som-sought-trade"
                  "som-open-trade" "som-priced-offer" "som-item-offer" "som-item-shop"
                  "som-shops-of-trade" "som-trade-gap"]]
      (answer state "*PlayerA" (str "(the fluent-status of " slot ")") "(*Fluent)"))))

(deftest a-named-shop-sells-the-sought-item
  (let [state (scenario (conj market
                              "(*Ask has (instance-of (Som-Shop-View)) (som-sought-name (\"a long sword\")) (som-sought-shop (*Smith)))"
                              "(*Any has (instance-of (Som-Shop-View)) (som-sought-name (\"a long sword\")))"
                              "(*Miss has (instance-of (Som-Shop-View)) (som-sought-name (\"a long sword\")) (som-sought-shop (*Mage)))"
                              "(*Gone has (instance-of (Som-Shop-View)) (som-sought-name (\"a long sword\")) (som-sought-shop (*Other)))"
                              "(*Blank has (instance-of (Som-Shop-View)) (som-sought-name (\"\")))"
                              "(*OpenQ has (instance-of (Som-Shop-View)))"))]
    (answer state "*PlayerA" "(the som-item-offer of *Ask)" "((:seq *Sword))")
    (answer state "*PlayerA" "(the som-item-shop of *Ask)" "((:seq *Smith))")
    (answer state "*PlayerA" "(the som-item-offer of *Any)" "((:seq *Sword *Blade))")
    (answer state "*PlayerA" "(the som-item-shop of *Any)" "((:seq *Smith *Open))")
    (answer state "*PlayerA" "(the som-item-offer of *Miss)" "((:seq))")
    (answer state "*PlayerA" "(the som-item-shop of *Miss)" "((:seq))")
    (answer state "*PlayerA" "(the som-item-offer of *Gone)" "nil")
    (answer state "*PlayerA" "(the som-item-shop of *Gone)" "nil")
    (answer state "*PlayerA" "(the som-item-offer of *Blank)" "nil")
    (answer state "*PlayerA" "(the som-item-offer of *OpenQ)" "nil")))

(deftest each-trade-names-the-open-shops-of-that-kind
  (let [state (scenario (conj market
                              "(*Weapon has (instance-of (Som-Shop-View)) (som-sought-trade (weapon)))"
                              "(*Armor has (instance-of (Som-Shop-View)) (som-sought-trade (armor)))"
                              "(*Magic has (instance-of (Som-Shop-View)) (som-sought-trade (magic)))"
                              "(*Boat has (instance-of (Som-Shop-View)) (som-sought-trade (boat)))"
                              "(*General has (instance-of (Som-Shop-View)) (som-sought-trade (general)))"
                              "(*Pet has (instance-of (Som-Shop-View)) (som-sought-trade (pet)))"
                              "(*Other has (instance-of (Som-Shop-View)) (som-sought-trade (food)))"
                              "(*Quiet has (instance-of (Som-Shop-View)))"))]
    (answer state "*PlayerA" "(the som-shops-of-trade of *Weapon)" "((:seq *Smith))")
    (answer state "*PlayerA" "(the som-shops-of-trade of *Armor)" "((:seq *Smith))")
    (answer state "*PlayerA" "(the som-shops-of-trade of *Magic)" "((:seq *Mage))")
    (answer state "*PlayerA" "(the som-shops-of-trade of *Boat)" "((:seq *Yard))")
    (answer state "*PlayerA" "(the som-shops-of-trade of *General)" "((:seq *Yard))")
    (answer state "*PlayerA" "(the som-shops-of-trade of *Pet)" "((:seq *Pets))")
    (answer state "*PlayerA" "(the som-item-offer of *Pet)" "nil")
    (answer state "*PlayerA" "(the som-shops-of-trade of *Other)" "((:seq))")
    (answer state "*PlayerA" "(the som-shops-of-trade of *Quiet)" "nil")
    (answer state "*PlayerA" "(the som-item-offer of *Pet)" "nil")))

(deftest gaps-keep-a-priced-line-visible
  (let [state (scenario (conj market
                              "(*Ask has (instance-of (Som-Shop-View)) (som-sought-name (\"a long sword\")) (som-sought-shop (*Bare)))"))]
    (answer state "*PlayerA" "(the som-open-trade of *Ask)" "((:seq *Smith *Mage *Yard *Pets *Open))")
    (answer state "*PlayerA" "(the som-priced-offer of *Ask)" "((:seq *Sword *Potion *Dog *Blade))")
    (answer state "*PlayerA" "(the som-trade-gap of *Ask)" "((:seq *Loose *Bare *Open))")
    (answer state "*PlayerA" "(the som-item-offer of *Ask)" "((:seq))")
    (answer state "*PlayerA" "(the som-item-shop of *Ask)" "((:seq))")))

(deftest an-empty-catalog-is-a-shop-with-nothing-to-sell
  (let [state (scenario ["(*Market has (instance-of (Som-Explored-Room)) (som-place-name (\"Market\")))"
                         (shop "*Smith" "*Market" "(:seq weapon)")
                         "(*PlayerA has (som-known-trade ((:seq *Smith))) (som-known-offer ((:seq))))"
                         "(*Ask has (instance-of (Som-Shop-View)) (som-sought-name (\"a long sword\")) (som-sought-shop (*Smith)))"])]
    (answer state "*PlayerA" "(the som-item-offer of *Ask)" "((:seq))")
    (answer state "*PlayerA" "(the som-item-shop of *Ask)" "((:seq))")
    (answer state "*PlayerA" "(the som-trade-gap of *Ask)" "((:seq))")
    (answer state "*PlayerA" "(the som-shops-of-trade of *Ask)" "nil")))

(deftest a-keeper-who-is-not-a-shopkeeper-closes-the-shop
  (let [state (scenario ["(*Market has (instance-of (Som-Explored-Room)) (som-place-name (\"Market\")))"
                         "(*Baker has (instance-of (Som-Npc)) (som-npc-name (\"baker\")) (som-consider-mark (shopkeeper)))"
                         "(*Goblin has (instance-of (Som-Npc)) (som-npc-name (\"goblin\")) (som-consider-mark (mobile)))"
                         "(*Smith has (instance-of (Som-Trade-Shop)) (som-shop-name (\"smith\")) (som-shop-room (*Market)) (som-shop-trade ((:seq weapon))) (som-shop-keeper (*Baker)))"
                         "(*Den has (instance-of (Som-Trade-Shop)) (som-shop-name (\"den\")) (som-shop-room (*Market)) (som-shop-trade ((:seq weapon))) (som-shop-keeper (*Goblin)))"
                         (offer "*Sword" "a long sword" "*Smith" 5 100 "unlimited")
                         (offer "*Club" "a club" "*Den" 1 10 1)
                         "(*PlayerA has (som-known-npc ((:seq *Baker *Goblin))) (som-known-trade ((:seq *Smith *Den))) (som-known-offer ((:seq *Sword *Club))))"
                         "(*Ask has (instance-of (Som-Shop-View)) (som-sought-name (\"a club\")))"])]
    (answer state "*PlayerA" "(the som-open-trade of *Ask)" "((:seq *Smith))")
    (answer state "*PlayerA" "(the som-item-offer of *Ask)" "((:seq))")
    (answer state "*PlayerA" "(the som-trade-gap of *Ask)" "((:seq *Club *Den))")))

(deftest players-keep-shop-answers-separate
  (let [named (reduce on loaded
                      ["(*PlayerA has (instance-of (Som-Agentic-Player)))"
                       "(*PlayerB has (instance-of (Som-Agentic-Player)))"])
        state (assert-in named "*PlayerA" (conj market
                                                "(*Ask has (instance-of (Som-Shop-View)) (som-sought-name (\"a dog\")) (som-sought-shop (*Pets)))"))
        other (in state "*PlayerB" "(*Ask has (instance-of (Som-Shop-View)) (som-sought-name (\"a dog\")) (som-sought-shop (*Pets)))")]
    (answer other "*PlayerA" "(the som-item-offer of *Ask)" "((:seq *Dog))")
    (answer other "*PlayerB" "(the som-item-offer of *Ask)" "nil")))

(deftest a-read-shop-keeps-its-answer
  (let [state (scenario (conj market
                              "(*Ask has (instance-of (Som-Shop-View)) (som-sought-name (\"a long sword\")) (som-sought-shop (*Smith)))"
                              "(*Later has (instance-of (Som-Shop-View)) (som-sought-name (\"a long sword\")) (som-sought-shop (*Smith)))"))
        read (answer state "*PlayerA" "(the som-item-offer of *Ask)" "((:seq *Sword))")
        changed (in read "*PlayerA" "(*Sword now-has (som-offer-name (\"a dagger\")))")]
    (answer changed "*PlayerA" "(the som-item-offer of *Ask)" "((:seq *Sword))")
    (answer changed "*PlayerA" "(the som-item-offer of *Later)" "((:seq))")))
