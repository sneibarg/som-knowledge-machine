(ns som.km.social-goal-test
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

(defn- room [id name safe]
  (str "(" id " has (instance-of (Som-Explored-Room)) (som-place-name (\"" name "\"))"
       (when (some? safe) (str " (som-safe-room (" safe "))"))
       ")"))

(defn- other [id name count mark]
  (str "(" id " has (instance-of (Som-Other-Player))"
       (when (some? name) (str " (som-other-name (\"" name "\"))"))
       (when (some? count) (str " (som-hostile-count (" count "))"))
       (when (some? mark) (str " (som-trust-mark (" mark "))"))
       ")"))

(defn- view [id room-id player-id]
  (str "(" id " has (instance-of (Som-Social-View))"
       (when (some? room-id) (str " (som-social-room (" room-id "))"))
       (when (some? player-id) (str " (som-entered-player (" player-id "))"))
       ")"))

(def ^:private yard
  [(room "*Alley" "Alley" "f")
   (room "*Temple" "Temple" "t")
   (room "*Square" "Square" nil)
   (other "*Rival" "Rival" 1 "untrustworthy")
   (other "*Friend" "Friend" 0 "trusted")
   (other "*Wary" "Wary" 2 "uncertain")
   (other "*Blank" nil nil nil)
   "(*PlayerA has (som-explored-room ((:seq *Alley *Temple *Square)))
                  (som-known-player ((:seq *Rival *Friend *Wary *Blank))))"])

(deftest trust-vocabulary-is-fluent
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (scenario [(view "*Ask" "*Alley" "*Rival")])]
    (answer state "*PlayerA" "(the superclasses of Som-Other-Player)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Murder-Attempt)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Social-View)" "(Thing)")
    (doseq [slot ["som-other-name" "som-hostile-count" "som-trust-mark" "som-known-player"
                  "som-attempt-at" "som-player-attempt" "som-player-attempt-of"
                  "som-social-room" "som-entered-player" "som-room-stance" "som-social-gap"]]
      (answer state "*PlayerA" (str "(the fluent-status of " slot ")") "(*Fluent)"))
    (answer state "*PlayerA" "(the inverse of som-known-player)" "(som-known-player-of)")
    (answer state "*PlayerA" "(the inverse of som-player-attempt)" "(som-player-attempt-of)")
    (answer state "*PlayerA" "(the range of som-player-attempt)" "(Som-Murder-Attempt)")
    (answer state "*PlayerA" "(the original-slot of som-social-room)" "nil")
    (answer state "*PlayerA" "(the original-slot of som-entered-player)" "nil")))

(deftest an-untrustworthy-attacker-leaves-attacks-or-stands
  (let [state (scenario [(room "*Alley" "Alley" "f")
                         (other "*One" "One" 1 "untrustworthy")
                         (other "*Two" "Two" 2 "untrustworthy")
                         (other "*Three" "Three" 3 "untrustworthy")
                         (other "*Four" "Four" 4 "untrustworthy")
                         (other "*Blank" nil nil nil)
                         "(*PlayerA has (som-explored-room ((:seq *Alley))) (som-known-player ((:seq *One *Two *Three *Four *Blank))))"
                         (view "*Once" "*Alley" "*One")
                         (view "*Twice" "*Alley" "*Two")
                         (view "*Thrice" "*Alley" "*Three")
                         (view "*More" "*Alley" "*Four")])]
    (answer state "*PlayerA" "(the som-room-stance of *Once)" "(stand)")
    (answer state "*PlayerA" "(the som-room-stance of *Twice)" "(attack)")
    (answer state "*PlayerA" "(the som-room-stance of *Thrice)" "(leave)")
    (answer state "*PlayerA" "(the som-room-stance of *More)" "(leave)")
    (answer state "*PlayerA" "(the som-social-gap of *Once)" "((:seq *Blank))")))

(deftest a-safe-or-trusted-room-needs-no-stance
  (let [state (scenario (conj yard
                              (view "*Safe" "*Temple" "*Rival")
                              (view "*Kind" "*Alley" "*Friend")
                              (view "*Wary" "*Alley" "*Wary")
                              (view "*Open" "*Square" "*Rival")
                              (view "*Odd" "*Alley" "*Rival")))]
    (answer state "*PlayerA" "(the som-room-stance of *Safe)" "((:seq))")
    (answer state "*PlayerA" "(the som-room-stance of *Kind)" "((:seq))")
    (answer state "*PlayerA" "(the som-room-stance of *Wary)" "((:seq))")
    (answer state "*PlayerA" "(the som-room-stance of *Open)" "nil")
    (answer state "*PlayerA" "(the som-social-gap of *Open)" "((:seq *Blank *Square))")
    (answer state "*PlayerA" "(the som-social-gap of *Safe)" "((:seq *Blank))")))

(deftest a-mark-that-disagrees-with-the-count-stays-open
  (let [state (scenario [(room "*Alley" "Alley" "f")
                         (other "*Rival" "Rival" 0 "untrustworthy")
                         (other "*Named" "" 1 "untrustworthy")
                         "(*PlayerA has (som-explored-room ((:seq *Alley))) (som-known-player ((:seq *Rival *Named))))"
                         (view "*Ask" "*Alley" "*Rival")])]
    (answer state "*PlayerA" "(the som-room-stance of *Ask)" "nil")
    (answer state "*PlayerA" "(the som-social-gap of *Ask)" "((:seq *Rival *Named))")))

(deftest a-missing-index-is-not-a-decision
  (let [state (scenario [(room "*Alley" "Alley" "f")
                         (other "*Rival" "Rival" 3 "untrustworthy")
                         "(*PlayerA has (som-explored-room ((:seq))))"
                         (view "*Ask" "*Alley" "*Rival")
                         (view "*Quiet" nil nil)])]
    (answer state "*PlayerA" "(the som-room-stance of *Ask)" "nil")
    (answer state "*PlayerA" "(the som-social-gap of *Ask)" "nil")
    (answer state "*PlayerA" "(the som-social-gap of *Quiet)" "nil"))
  (let [state (scenario ["(*PlayerA has (som-explored-room ((:seq))) (som-known-player ((:seq))))"
                         (view "*Ask" nil nil)])]
    (answer state "*PlayerA" "(the som-room-stance of *Ask)" "nil")
    (answer state "*PlayerA" "(the som-social-gap of *Ask)" "((:seq))")))

(deftest players-keep-trust-answers-separate
  (let [named (reduce on loaded
                      ["(*PlayerA has (instance-of (Som-Agentic-Player)))"
                       "(*PlayerB has (instance-of (Som-Agentic-Player)))"])
        state (assert-in named "*PlayerA" (conj yard (view "*Ask" "*Alley" "*Rival")))
        other-player (in state "*PlayerB" (view "*Ask" "*Alley" "*Rival"))]
    (answer other-player "*PlayerA" "(the som-room-stance of *Ask)" "(stand)")
    (answer other-player "*PlayerB" "(the som-room-stance of *Ask)" "nil")))

(deftest a-read-stance-keeps-its-answer
  (let [state (scenario (conj yard
                              (view "*Ask" "*Alley" "*Rival")
                              (view "*Later" "*Alley" "*Rival")))
        read (answer state "*PlayerA" "(the som-room-stance of *Ask)" "(stand)")
        changed (in read "*PlayerA" "(*Rival now-has (som-hostile-count (3)))")]
    (answer changed "*PlayerA" "(the som-room-stance of *Ask)" "(stand)")
    (answer changed "*PlayerA" "(the som-room-stance of *Later)" "(leave)")))
