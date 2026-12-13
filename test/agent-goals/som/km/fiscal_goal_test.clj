(ns som.km.fiscal-goal-test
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
    (is (empty? (:errors result)) (pr-str [expression (:errors result)]))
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

(defn- coins
  [gold silver]
  (str "(*PlayerA has (som-gold (" gold ")) (som-silver (" silver ")))"))

(defn- room
  [id]
  (str "(" id " has (instance-of (Som-Explored-Room)))"))

(defn- jeweler
  [id shop-room]
  (str "(" id " has (instance-of (Som-Jewel-Shop))"
       (when shop-room (str " (som-shop-room (" shop-room "))"))
       ")"))

(defn- slot-value
  [name value]
  (when (some? value) (str " (" name " (" value "))")))

(defn- gem
  [id worth weight price shop held]
  (str "(" id " has (instance-of (Som-Gemstone))"
       (slot-value "som-gem-worth" worth)
       (slot-value "som-gem-weight" weight)
       (slot-value "som-gem-price" price)
       (slot-value "som-gem-shop" shop)
       (slot-value "som-gem-held" held)
       ")"))

(defn- indexes
  [gems jewelers]
  (str "(*PlayerA has (som-known-gem (" gems ")) (som-known-jeweler (" jewelers ")))"))

(defn- view
  [goal]
  (str "(*View has (instance-of (Som-Fiscal-View))"
       (when goal (str " (som-fiscal-goal (" goal "))"))
       ")"))

(defn- goal
  [id target ceiling]
  (str "(" id " has (instance-of (Som-Fiscal-Goal))"
       (when target (str " (som-wealth-target (" target "))"))
       (when ceiling (str " (som-weight-ceiling (" ceiling "))"))
       ")"))

(defn- purse-of
  [value]
  (scenario [(str "(*Purse has (instance-of (Som-Purse)) (som-purse-value (" value ")))")
             (view nil)]))

(deftest fiscal-vocabulary-loads
  (is (empty? (:errors loaded)) (pr-str (:errors loaded)))
  (let [state (scenario [(coins 0 0) (view nil)])]
    (answer state "*PlayerA" "(the superclasses of Som-Fiscal-View)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Jewel-Shop)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Gemstone)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Floor)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Purse)" "(Thing)")
    (answer state "*PlayerA" "(the fluent-status of som-gold)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-silver)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-light-gem)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-coin-weight)" "(*Fluent)")
    (answer state "*PlayerA" "(the inverse of som-known-jeweler)" "(som-known-jeweler-of)")
    (answer state "*PlayerA" "(the inverse of som-known-gem)" "(som-known-gem-of)")
    (answer state "*PlayerA" "(the inverse of som-gem-shop)" "(som-gem-shop-of)")
    (answer state "*PlayerA" "(the inverse of som-fiscal-goal)" "(som-fiscal-goal-of)")
    (answer state "*PlayerA" "(the range of som-known-jeweler)" "(Som-Jewel-Shop)")
    (answer state "*PlayerA" "(the range of som-known-shop)" "(Som-Provision-Shop)")))

(deftest floor-quotients-match-carried-coin-counts
  (let [state (scenario ["(*Ten has (instance-of (Som-Floor)) (som-floor-numerator (25)) (som-floor-divisor (10)) (som-floor-low (0)) (som-floor-bit (1048576)))"
                         "(*Six has (instance-of (Som-Floor)) (som-floor-numerator (6)) (som-floor-divisor (5)) (som-floor-low (0)) (som-floor-bit (1048576)))"
                         "(*Two has (instance-of (Som-Floor)) (som-floor-numerator (2)) (som-floor-divisor (5)) (som-floor-low (0)) (som-floor-bit (1048576)))"
                         "(*Zero has (instance-of (Som-Floor)) (som-floor-numerator (0)) (som-floor-divisor (10)) (som-floor-low (0)) (som-floor-bit (1048576)))"
                         "(*Hundred has (instance-of (Som-Floor)) (som-floor-numerator (150)) (som-floor-divisor (100)) (som-floor-low (0)) (som-floor-bit (1048576)))"])]
    (answer state "*PlayerA" "(the som-floor-quotient of *Ten)" "(2)")
    (answer state "*PlayerA" "(the som-floor-quotient of *Six)" "(1)")
    (answer state "*PlayerA" "(the som-floor-quotient of *Two)" "(0)")
    (answer state "*PlayerA" "(the som-floor-quotient of *Zero)" "(0)")
    (answer state "*PlayerA" "(the som-floor-quotient of *Hundred)" "(1)")))

(deftest a-purse-normalizes-the-silver-remainder
  (let [state (purse-of 150)]
    (answer state "*PlayerA" "(the som-purse-gold of *Purse)" "(1)")
    (answer state "*PlayerA" "(the som-purse-silver of *Purse)" "(50)")
    (answer state "*PlayerA" "(the som-purse-weight of *Purse)" "(5)")))

(deftest asserted-coins-keep-their-own-weight
  (let [loose (scenario [(coins 0 250) (view nil)])
        mixed (scenario [(coins 2 50) (view nil)])
        one (scenario [(coins 1 0) (view nil)])
        three (scenario [(coins 3 0) (view nil)])
        five (scenario [(coins 5 0) (view nil)])
        empty-purse (scenario [(coins 0 0) (view nil)])]
    (answer loose "*PlayerA" "(the som-coin-silver of *View)" "(250)")
    (answer loose "*PlayerA" "(the som-coin-weight of *View)" "(25)")
    (answer loose "*PlayerA" "(the som-wealth-silver of *View)" "(250)")
    (answer loose "*PlayerA" "(the som-wealth-weight of *View)" "(25)")
    (answer loose "*PlayerA" "(the som-wealth-met of *View)" "(t)")
    (answer loose "*PlayerA" "(the som-weight-met of *View)" "(t)")
    (answer loose "*PlayerA" "(the som-light-gem of *View)" "((:seq))")
    (answer loose "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq))")
    (answer mixed "*PlayerA" "(the som-coin-silver of *View)" "(250)")
    (answer mixed "*PlayerA" "(the som-coin-weight of *View)" "(5)")
    (answer one "*PlayerA" "(the som-coin-weight of *View)" "(0)")
    (answer one "*PlayerA" "(the som-coin-silver of *View)" "(100)")
    (answer three "*PlayerA" "(the som-coin-weight of *View)" "(1)")
    (answer five "*PlayerA" "(the som-coin-weight of *View)" "(2)")
    (answer empty-purse "*PlayerA" "(the som-coin-silver of *View)" "(0)")
    (answer empty-purse "*PlayerA" "(the som-coin-weight of *View)" "(0)")
    (answer empty-purse "*PlayerA" "(the som-wealth-weight of *View)" "(0)")))

(deftest a-lighter-gem-keeps-the-silver-value
  (let [state (scenario [(coins 0 250)
                         (room "*Square")
                         (jeweler "*Jeweller" "*Square")
                         (gem "*Light" 100 1 100 "*Jeweller" nil)
                         (gem "*Mid" 100 12 100 "*Jeweller" nil)
                         (indexes "(:seq *Light *Mid)" "(:seq *Jeweller)")
                         (view nil)])]
    (answer state "*PlayerA" "(the som-light-gem of *View)" "((:seq *Light *Mid))")
    (answer state "*PlayerA" "(the som-wealth-silver of *View)" "(250)")
    (answer state "*PlayerA" "(the som-wealth-weight of *View)" "(25)")
    (answer state "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq))")))

(deftest a-heavier-or-unaffordable-gem-stays-out
  (let [state (scenario [(coins 0 250)
                         (room "*Square")
                         (jeweler "*Jeweller" "*Square")
                         (gem "*Heavy" 100 30 100 "*Jeweller" nil)
                         (gem "*Dear" 300 1 300 "*Jeweller" nil)
                         (gem "*Same" 10 1 10 "*Jeweller" nil)
                         (indexes "(:seq *Heavy *Dear)" "(:seq *Jeweller)")
                         (view nil)])
        tied (scenario [(coins 0 10)
                        (room "*Square")
                        (jeweler "*Jeweller" "*Square")
                        (gem "*Same" 10 1 10 "*Jeweller" nil)
                        (indexes "(:seq *Same)" "(:seq *Jeweller)")
                        (view nil)])]
    (answer state "*PlayerA" "(the som-light-gem of *View)" "((:seq))")
    (answer state "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq))")
    (answer tied "*PlayerA" "(the som-coin-weight of *View)" "(1)")
    (answer tied "*PlayerA" "(the som-light-gem of *View)" "((:seq))")))

(deftest a-wealth-target-and-a-weight-ceiling-narrow-the-offers
  (let [kept (scenario [(coins 0 250)
                        (room "*Square")
                        (jeweler "*Jeweller" "*Square")
                        (gem "*Opal" 100 1 100 "*Jeweller" nil)
                        (gem "*Thin" 50 1 100 "*Jeweller" nil)
                        (indexes "(:seq *Opal *Thin)" "(:seq *Jeweller)")
                        (goal "*Books" 250 nil)
                        (view "*Books")])
        open (scenario [(coins 0 250)
                        (room "*Square")
                        (jeweler "*Jeweller" "*Square")
                        (gem "*Thin" 50 1 100 "*Jeweller" nil)
                        (indexes "(:seq *Thin)" "(:seq *Jeweller)")
                        (view nil)])
        capped (scenario [(coins 0 250)
                          (room "*Square")
                          (jeweler "*Jeweller" "*Square")
                          (gem "*Opal" 100 1 100 "*Jeweller" nil)
                          (gem "*Mid" 100 12 100 "*Jeweller" nil)
                          (indexes "(:seq *Opal *Mid)" "(:seq *Jeweller)")
                          (goal "*Books" nil 10)
                          (view "*Books")])
        short (scenario [(coins 0 200)
                         (goal "*Books" 250 nil)
                         (view "*Books")])
        heavy (scenario [(coins 0 250)
                         (goal "*Books" nil 20)
                         (view "*Books")])]
    (answer kept "*PlayerA" "(the som-light-gem of *View)" "((:seq *Opal))")
    (answer kept "*PlayerA" "(the som-wealth-met of *View)" "(t)")
    (answer open "*PlayerA" "(the som-light-gem of *View)" "((:seq *Thin))")
    (answer capped "*PlayerA" "(the som-light-gem of *View)" "((:seq *Opal))")
    (answer capped "*PlayerA" "(the som-weight-met of *View)" "nil")
    (answer short "*PlayerA" "(the som-wealth-silver of *View)" "(200)")
    (answer short "*PlayerA" "(the som-wealth-met of *View)" "nil")
    (answer heavy "*PlayerA" "(the som-wealth-weight of *View)" "(25)")
    (answer heavy "*PlayerA" "(the som-weight-met of *View)" "nil")
    (answer heavy "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq))")))

(deftest a-zero-price-is-complete-and-left-out
  (let [state (scenario [(coins 0 250)
                         (room "*Square")
                         (jeweler "*Jeweller" "*Square")
                         (gem "*Free" 0 1 0 "*Jeweller" nil)
                         (indexes "(:seq *Free)" "(:seq *Jeweller)")
                         (view nil)])]
    (answer state "*PlayerA" "(the som-light-gem of *View)" "((:seq))")
    (answer state "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq))")))

(deftest incomplete-offers-stay-listed-beside-a-light-gem
  (let [state (scenario [(coins 0 250)
                         (room "*Square")
                         (jeweler "*Jeweller" "*Square")
                         (jeweler "*Booth" nil)
                         (gem "*Opal" 100 1 100 "*Jeweller" nil)
                         (gem "*Bare" nil nil nil nil nil)
                         (indexes "(:seq *Opal *Bare)" "(:seq *Jeweller *Booth)")
                         (view nil)])]
    (answer state "*PlayerA" "(the som-light-gem of *View)" "((:seq *Opal))")
    (answer state "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq *Bare *Booth))")))

(deftest a-held-gem-counts-in-wealth-and-is-not-an-offer
  (let [state (scenario [(coins 0 250)
                         (room "*Square")
                         (jeweler "*Jeweller" "*Square")
                         (gem "*Stone" 40 2 nil nil "t")
                         (gem "*Opal" 100 1 100 "*Jeweller" nil)
                         (indexes "(:seq *Stone *Opal)" "(:seq *Jeweller)")
                         (view nil)])]
    (answer state "*PlayerA" "(the som-held-worth of *View)" "(40)")
    (answer state "*PlayerA" "(the som-held-weight of *View)" "(2)")
    (answer state "*PlayerA" "(the som-wealth-silver of *View)" "(290)")
    (answer state "*PlayerA" "(the som-wealth-weight of *View)" "(27)")
    (answer state "*PlayerA" "(the som-light-gem of *View)" "((:seq *Opal))")
    (answer state "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq))")))

(deftest an-incomplete-held-gem-leaves-wealth-empty
  (let [state (scenario [(coins 0 250)
                         (room "*Square")
                         (jeweler "*Jeweller" "*Square")
                         (gem "*Stone" 40 nil nil nil "t")
                         (gem "*Opal" 100 1 100 "*Jeweller" nil)
                         (indexes "(:seq *Stone *Opal)" "(:seq *Jeweller)")
                         (view nil)])]
    (answer state "*PlayerA" "(the som-held-worth of *View)" "nil")
    (answer state "*PlayerA" "(the som-wealth-silver of *View)" "nil")
    (answer state "*PlayerA" "(the som-wealth-weight of *View)" "nil")
    (answer state "*PlayerA" "(the som-light-gem of *View)" "nil")
    (answer state "*PlayerA" "(the som-wealth-met of *View)" "nil")
    (answer state "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq *Stone))")))

(deftest missing-coins-are-named-and-wealth-stays-empty
  (let [no-gold (scenario ["(*PlayerA has (som-silver (250)))" (view nil)])
        negative (scenario [(coins 0 -1)
                            (room "*Square")
                            (jeweler "*Jeweller" "*Square")
                            (gem "*Opal" -5 1 100 "*Jeweller" nil)
                            (indexes "(:seq *Opal)" "(:seq *Jeweller)")
                            (view nil)])
        unlisted (scenario [(coins 0 250)
                            (room "*Square")
                            (jeweler "*Jeweller" "*Square")
                            (gem "*Opal" 100 1 100 "*Jeweller" nil)
                            (indexes "(:seq *Opal)" "(:seq)")
                            (view nil)])]
    (answer no-gold "*PlayerA" "(the som-coin-silver of *View)" "nil")
    (answer no-gold "*PlayerA" "(the som-light-gem of *View)" "nil")
    (answer no-gold "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq gold))")
    (answer negative "*PlayerA" "(the som-coin-silver of *View)" "nil")
    (answer negative "*PlayerA" "(the som-light-gem of *View)" "nil")
    (answer negative "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq silver *Opal))")
    (answer unlisted "*PlayerA" "(the som-light-gem of *View)" "((:seq))")
    (answer unlisted "*PlayerA" "(the som-fiscal-needs-evidence of *View)" "((:seq *Opal))")))

(deftest a-new-view-sees-a-replaced-purse
  (let [state (scenario [(coins 0 250) (view nil)])
        asked (answer state "*PlayerA" "(the som-coin-silver of *View)" "(250)")
        weighed (answer asked "*PlayerA" "(the som-coin-weight of *View)" "(25)")
        revised (assert-in weighed "*PlayerA"
                           ["(*PlayerA now-has (som-silver (50)))"
                            "(*Later has (instance-of (Som-Fiscal-View)))"])]
    (answer revised "*PlayerA" "(the som-coin-silver of *View)" "(250)")
    (answer revised "*PlayerA" "(the som-coin-weight of *View)" "(25)")
    (answer revised "*PlayerA" "(the som-coin-silver of *Later)" "(50)")
    (answer revised "*PlayerA" "(the som-coin-weight of *Later)" "(5)")))

(deftest players-keep-fiscal-answers-separate
  (let [named (reduce on loaded
                      ["(*PlayerA has (instance-of (Som-Agentic-Player)))"
                       "(*PlayerB has (instance-of (Som-Agentic-Player)))"])
        state (assert-in named "*PlayerA"
                         [(coins 0 250)
                          "(*View has (instance-of (Som-Fiscal-View)))"])
        split (assert-in state "*PlayerB"
                         ["(*PlayerB has (som-gold (1)) (som-silver (0)))"
                          "(*Other has (instance-of (Som-Fiscal-View)))"])]
    (answer split "*PlayerA" "(the som-coin-silver of *View)" "(250)")
    (answer split "*PlayerA" "(the som-coin-weight of *View)" "(25)")
    (answer split "*PlayerB" "(the som-coin-silver of *Other)" "(100)")
    (answer split "*PlayerB" "(the som-coin-weight of *Other)" "(0)")
    (answer split "*PlayerB" "(the som-gold of *PlayerA)" "nil")
    (answer split "*PlayerA" "(the som-silver of *PlayerB)" "nil")))

(deftest fiscal-files-do-not-use-refused-forms
  (let [files (->> (io/file "src/resources/som-component-library/fiscal")
                   file-seq
                   (filter #(and (.isFile %) (str/ends-with? (.getName %) ".km"))))]
    (is (= 11 (count files)))
    (doseq [file files
            :let [text (slurp file)]]
      (is (not (str/includes? text "anonymous-instancep")) (.getName file))
      (is (not (str/includes? (str/lower-case text) "lambda")) (.getName file))
      (is (not (re-find #"(?i)(?<![A-Za-z])(buy|give)(?![A-Za-z])" text))
          (.getName file)))))
