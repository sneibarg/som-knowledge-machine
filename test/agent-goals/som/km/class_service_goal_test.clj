(ns som.km.class-service-goal-test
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

(defn- answer [state player expression expected]
  (let [result (in state player expression)]
    (is (= expected (print/km-format (:value result))) expression)
    result))

(defn- scenario [forms]
  (let [named (on loaded "(*PlayerA has (instance-of (Som-Agentic-Player)))")]
    (reduce #(in %1 "*PlayerA" %2) named forms)))

(deftest service-vocabulary-is-fluent
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (scenario ["(*Lock has (instance-of (Som-Service-View)) (som-service-name (pick-lock)))"])]
    (answer state "*PlayerA" "(the superclasses of Som-Service-View)" "(Thing)")
    (answer state "*PlayerA" "(the fluent-status of som-service-name)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-service-class)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-buff-name)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-buff-class)" "(*Fluent)")))

(deftest services-name-thief-cleric-and-mage
  (let [state (scenario ["(*Lock has (instance-of (Som-Service-View)) (som-service-name (pick-lock)))"
                         "(*Heal has (instance-of (Som-Service-View)) (som-service-name (heal)))"
                         "(*Buff has (instance-of (Som-Service-View)) (som-service-name (buff)))"
                         "(*Other has (instance-of (Som-Service-View)) (som-service-name (warrior)))"
                         "(*Open has (instance-of (Som-Service-View)))"])]
    (answer state "*PlayerA" "(the som-service-class of *Lock)" "((:seq thief))")
    (answer state "*PlayerA" "(the som-service-class of *Heal)" "((:seq cleric))")
    (answer state "*PlayerA" "(the som-service-class of *Buff)" "((:seq cleric mage))")
    (answer state "*PlayerA" "(the som-service-class of *Other)" "((:seq))")
    (answer state "*PlayerA" "(the som-service-class of *Open)" "nil")))

(deftest a-buff-name-narrows-the-class
  (let [state (scenario ["(*Bless has (instance-of (Som-Service-View)) (som-buff-name (bless)))"
                         "(*Haste has (instance-of (Som-Service-View)) (som-buff-name (haste)))"
                         "(*Sanctuary has (instance-of (Som-Service-View)) (som-buff-name (sanctuary)))"
                         "(*Shield has (instance-of (Som-Service-View)) (som-buff-name (shield)))"
                         "(*Mass has (instance-of (Som-Service-View)) (som-buff-name (mass-invis)))"
                         "(*Sight has (instance-of (Som-Service-View)) (som-buff-name (infravision)))"
                         "(*Asked has (instance-of (Som-Service-View)) (som-service-name (buff)) (som-buff-name (haste)))"
                         "(*Plain has (instance-of (Som-Service-View)) (som-service-name (buff)))"
                         "(*Other has (instance-of (Som-Service-View)) (som-buff-name (warrior)))"
                         "(*Open has (instance-of (Som-Service-View)))"])]
    (answer state "*PlayerA" "(the som-buff-class of *Bless)" "((:seq cleric))")
    (answer state "*PlayerA" "(the som-buff-class of *Haste)" "((:seq mage))")
    (answer state "*PlayerA" "(the som-buff-class of *Sanctuary)" "((:seq cleric mage))")
    (answer state "*PlayerA" "(the som-buff-class of *Shield)" "((:seq mage cleric))")
    (answer state "*PlayerA" "(the som-buff-class of *Mass)" "((:seq mage))")
    (answer state "*PlayerA" "(the som-buff-class of *Sight)" "((:seq mage))")
    (answer state "*PlayerA" "(the som-service-class of *Asked)" "((:seq mage))")
    (answer state "*PlayerA" "(the som-service-class of *Plain)" "((:seq cleric mage))")
    (answer state "*PlayerA" "(the som-buff-class of *Other)" "((:seq))")
    (answer state "*PlayerA" "(the som-buff-class of *Open)" "nil")))
