(ns som.km.safe-room-goal-test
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

(defn- area [id]
  (str "(" id " has (instance-of (Som-Area)))"))

(defn- room [id area-id safe]
  (str "(" id " has (instance-of (Som-Explored-Room))"
       (when (some? area-id) (str " (som-room-in-area (" area-id "))"))
       (when (some? safe) (str " (som-safe-room (" safe "))"))
       ")"))

(defn- scenario [forms]
  (let [named (on loaded "(*PlayerA has (instance-of (Som-Agentic-Player)))")]
    (assert-in named "*PlayerA" forms)))

(def ^:private charted
  [(area "*Grove")
   (area "*Warren")
   (area "*Empty")
   (room "*Temple" "*Grove" "t")
   (room "*Square" "*Grove" "f")
   (room "*Shop" "*Grove" nil)
   (room "*Altar" "*Grove" "t")
   (room "*Pit" "*Warren" "t")
   (room "*Crypt" "*Warren" nil)
   (room "*Cellar" "*Warren" "t")
   (room "*Lane" nil "t")
   (str "(*PlayerA has (som-explored-room ((:seq *Temple *Square *Shop *Altar"
        " *Pit *Crypt *Lane))))")
   "(*Grove-ask has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Grove)))"
   "(*Warren-ask has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Warren)))"
   "(*Empty-ask has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Empty)))"
   "(*Areas has (instance-of (Som-Safe-Room-View)))"])

(deftest safe-room-vocabulary-loads-with-fluent-caller-facts
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (scenario [(area "*Grove")
                         (room "*Temple" "*Grove" "t")
                         "(*PlayerA has (som-explored-room ((:seq *Temple))))"
                         "(*Ask has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Grove)))"])]
    (answer state "*PlayerA" "(the superclasses of Som-Safe-Room-View)" "(Thing)")
    (answer state "*PlayerA" "(the fluent-status of som-safe-room)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-safe-room-area)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-safe-room-in-area)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-safe-area)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-safe-room-needs-evidence)" "(*Fluent)")
    (answer state "*PlayerA" "(the som-safe-room of *Temple)" "(t)")))

(deftest indexed-safe-rooms-are-listed-by-area
  (let [state (scenario charted)]
    (answer state "*PlayerA" "(the som-safe-room-in-area of *Grove-ask)"
            "((:seq *Temple *Altar))")
    (answer state "*PlayerA" "(the som-safe-room-in-area of *Warren-ask)"
            "((:seq *Pit))")
    (answer state "*PlayerA" "(the som-safe-room-in-area of *Empty-ask)"
            "((:seq))")
    (answer state "*PlayerA" "(the som-safe-room-in-area of *Areas)" "nil")
    (answer state "*PlayerA" "(the som-safe-area of *Areas)"
            "((:seq *Grove *Warren))")
    (answer state "*PlayerA" "(the som-safe-area of *Grove-ask)"
            "((:seq *Grove *Warren))")
    (answer state "*PlayerA" "(the som-safe-room-needs-evidence of *Areas)"
            "((:seq *Lane))")))

(deftest missing-and-empty-room-indexes-list-no-safe-rooms
  (let [missing (scenario [(area "*Grove")
                           "(*Ask has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Grove)))"
                           "(*Areas has (instance-of (Som-Safe-Room-View)))"])
        empty-index (scenario [(area "*Grove")
                               "(*PlayerA has (som-explored-room ((:seq))))"
                               "(*Ask has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Grove)))"
                               "(*Areas has (instance-of (Som-Safe-Room-View)))"])]
    (answer missing "*PlayerA" "(the som-safe-room-in-area of *Ask)" "((:seq))")
    (answer missing "*PlayerA" "(the som-safe-area of *Areas)" "((:seq))")
    (answer missing "*PlayerA" "(the som-safe-room-needs-evidence of *Areas)" "((:seq))")
    (answer empty-index "*PlayerA" "(the som-safe-room-in-area of *Ask)" "((:seq))")
    (answer empty-index "*PlayerA" "(the som-safe-area of *Areas)" "((:seq))")
    (answer empty-index "*PlayerA" "(the som-safe-room-needs-evidence of *Areas)" "((:seq))")))

(deftest players-keep-safe-room-answers-separate
  (let [first-player (scenario charted)
        second-player (on first-player "(*PlayerB has (instance-of (Som-Agentic-Player)))")
        both (assert-in second-player "*PlayerB"
                        [(area "*Haven")
                         (room "*Inn" "*Haven" "t")
                         "(*PlayerB has (som-explored-room ((:seq *Inn))))"
                         "(*Haven-ask has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Haven)))"
                         "(*Areas-b has (instance-of (Som-Safe-Room-View)))"])]
    (answer both "*PlayerA" "(the som-safe-room-in-area of *Grove-ask)"
            "((:seq *Temple *Altar))")
    (answer both "*PlayerB" "(the som-safe-room-in-area of *Haven-ask)"
            "((:seq *Inn))")
    (answer both "*PlayerB" "(the som-safe-area of *Areas-b)" "((:seq *Haven))")
    (answer both "*PlayerB" "(the som-safe-room of *Temple)" "nil")))

(deftest a-new-safe-room-view-sees-a-room-marked-safe
  (let [state (scenario [(area "*Grove")
                         (area "*Warren")
                         (room "*Temple" "*Grove" "t")
                         (room "*Square" "*Grove" "f")
                         (room "*Pit" "*Warren" nil)
                         "(*PlayerA has (som-explored-room ((:seq *Temple *Square *Pit))))"
                         "(*Ask has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Grove)))"
                         "(*Areas has (instance-of (Som-Safe-Room-View)))"])
        asked (answer state "*PlayerA" "(the som-safe-room-in-area of *Ask)"
                      "((:seq *Temple))")
        placed (answer asked "*PlayerA" "(the som-safe-area of *Areas)"
                       "((:seq *Grove))")
        marked (assert-in placed "*PlayerA"
                          ["(*Square now-has (som-safe-room (t)))"
                           "(*Pit now-has (som-safe-room (t)))"])
        later (assert-in marked "*PlayerA"
                         ["(*Later has (instance-of (Som-Safe-Room-View)) (som-safe-room-area (*Grove)))"
                          "(*Later-areas has (instance-of (Som-Safe-Room-View)))"])]
    (answer marked "*PlayerA" "(the som-safe-room-in-area of *Ask)" "((:seq *Temple))")
    (answer marked "*PlayerA" "(the som-safe-area of *Areas)" "((:seq *Grove))")
    (answer later "*PlayerA" "(the som-safe-room-in-area of *Later)"
            "((:seq *Temple *Square))")
    (answer later "*PlayerA" "(the som-safe-area of *Later-areas)"
            "((:seq *Grove *Warren))")))
