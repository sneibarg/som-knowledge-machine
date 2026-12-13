(ns som.km.alignment-goal-test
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

(defn- mob
  [id {:keys [player side integer no-align room experience level]}]
  (str "(" id " has (instance-of (Som-Mobile)) (som-mobile-name (" id "))"
       (when player (str " (som-player (" player "))"))
       (when side (str " (som-mobile-side (" side "))"))
       (when (some? integer) (str " (som-mobile-alignment (" integer "))"))
       (when no-align (str " (som-no-align (" no-align "))"))
       (when room (str " (som-mobile-last-room (" room "))"))
       (when (some? experience) (str " (som-mobile-experience (" experience "))"))
       (when (some? level) (str " (som-mobile-experience-level (" level "))"))
       ")"))

(defn- score
  [id integer side]
  (str "(" id " has (instance-of (Som-Alignment))"
       (when (some? integer) (str " (som-alignment-integer (" integer "))"))
       (when side (str " (som-alignment-side (" side ")) (som-alignment-word (" side "))"))
       ")"))

(defn- known
  [player ids]
  (str "(" player " has (som-known-mobile ((:seq " (str/join " " ids) "))))"))

(defn- choice
  [player side]
  (str "(" player " has (som-alignment-choice (" side ")))"))

(def ^:private catalog
  [(mob "*Saint" {:player "f" :side "good"})
   (mob "*Citizen" {:player "f" :side "neutral"})
   (mob "*Bandit" {:player "f" :side "evil"})
   (mob "*Shade" {:player "f"})
   (mob "*Monk" {:player "f" :side "good" :no-align "t"})
   (mob "*Hero" {:player "t" :side "good"})
   (known "*PlayerA" ["*Saint" "*Citizen" "*Bandit" "*Shade" "*Monk" "*Hero"])
   "(*Align has (instance-of (Som-Alignment-View)))"])

(def ^:private level-forms
  ["(*Goal has (instance-of (Som-Level-Goal)) (som-target-level (21))
               (som-risk-ceiling (cautious)) (som-budget-minutes (0)))"
   "(*Clock has (instance-of (Som-Progress-Projection)) (som-clock-kind (level))
                (som-clock-target (21)) (som-level (6))
                (som-area ((:seq *Grove *Warren))))"
   "(*View has (instance-of (Som-Goal-View)) (som-goal (*Goal))
               (som-progress (*Clock)) (som-mobile-search-from (*Start)))"
   "(*Grove has (instance-of (Som-Area)) (som-level-low (1)) (som-level-high (10)) (som-explored (t)))"
   "(*Warren has (instance-of (Som-Area)) (som-level-low (5)) (som-level-high (8)) (som-explored (t)))"
   "(*Start has (instance-of (Som-Explored-Room)) (som-room-in-area (*Warren)))"
   "(*PlayerA has (som-explored-room ((:seq *Start))))"])

(defn- placed
  [id extras]
  (mob id (merge {:player "f" :room "*Start" :experience 20 :level 6} extras)))

(defn- piece [name slot]
  (str "(" name " has (instance-of (Som-Gear-Piece))"
       " (som-short (\"" (subs name 1) "\")) (som-keyword (gear))"
       " (som-worn-slot (" slot ")) (som-gear-usable (t)))"))

(defn- source
  [name kind item holder extras]
  (str "(" name " has (instance-of (Som-Gear-Source))"
       " (som-gear-source-kind (" kind ")) (som-gear-source-item (" item "))"
       " (som-gear-source-room (*Start)) (som-holder (" holder "))"
       " (som-gear-source-available (t)) (som-gear-source-permitted (t))"
       " (som-gear-source-accessible (t)) " extras ")"))

(def ^:private loot
  "(som-gear-source-loot-known (t)) (som-gear-source-model-known (t)) (som-gear-source-assessed-level (1)) (som-gear-source-risk (cautious)) (som-gear-source-requires ((:seq)))")

(def ^:private gear-base
  ["(*Start has (instance-of (Som-Explored-Room)))"
   "(*PlayerA has (som-explored-room ((:seq *Start))))"
   "(*Observed has (instance-of (Som-Gear-State)) (som-gear-confirmed (t))
                   (som-gear-owned ((:seq))) (som-gear-equipped ((:seq)))
                   (som-gear-coins (20)) (som-gear-room (*Start)) (som-level (1))
                   (som-alignment-side (good)))"
   "(*PlayerA has (som-gear-state (*Observed)))"
   "(*Goal has (instance-of (Som-Gear-Goal)) (som-gear-action (regear))
               (som-gear-risk (cautious)) (som-gear-wanted ((:seq *Sword))))"
   "(*Request has (instance-of (Som-Regear-Request))
                  (som-regear-goal (*Goal)) (som-regear-start (*Observed)))"])

(defn- gear [forms]
  (scenario (concat gear-base forms)))

(deftest alignment-vocabulary-loads-with-fluent-player-owned-facts
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (scenario [(choice "*PlayerA" "good")
                         (score "*Score" 750 "good")
                         "(*PlayerA has (som-score-alignment (*Score)))"
                         "(*Align has (instance-of (Som-Alignment-View)))"])]
    (answer state "*PlayerA" "(the superclasses of Som-Alignment-View)" "(Thing)")
    (answer state "*PlayerA" "(the fluent-status of som-alignment-choice)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-score-alignment)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-mobile-side)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-mobile-alignment)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-no-align)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-excluded-mobile)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-aligned-area)" "(*Fluent)")
    (answer state "*PlayerA" "(the inverse of som-score-alignment)" "(som-score-alignment-of)")
    (answer state "*PlayerA" "(the som-alignment-choice of *PlayerA)" "(good)")
    (answer state "*PlayerA" "(the som-alignment-integer of (the som-score-alignment of *PlayerA))" "(750)")
    (answer state "*PlayerA" "(the som-maintained-side of *Align)" "(good)")))

(deftest side-rules-exclude-the-maintained-side-and-list-unknown-mobiles
  (let [good (scenario (concat catalog [(choice "*PlayerA" "good")]))
        neutral (scenario (concat catalog [(choice "*PlayerA" "neutral")]))
        evil (scenario (concat catalog [(choice "*PlayerA" "evil")]))
        unset (scenario catalog)]
    (answer good "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Saint *Shade))")
    (answer good "*PlayerA" "(the som-alignment-needs-evidence of *Align)" "((:seq *Shade))")
    (answer neutral "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Saint *Bandit *Shade))")
    (answer neutral "*PlayerA" "(the som-alignment-needs-evidence of *Align)" "((:seq *Shade))")
    (answer evil "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Bandit *Shade))")
    (answer unset "*PlayerA" "(the som-maintained-side of *Align)" "nil")
    (answer unset "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq))")
    (answer unset "*PlayerA" "(the som-alignment-needs-evidence of *Align)" "((:seq))")))

(deftest integer-direction-uses-the-score-and-the-creation-choice
  (let [good (scenario [(choice "*PlayerA" "good")
                        (score "*Score" 750 "evil")
                        "(*PlayerA has (som-score-alignment (*Score)))"
                        (mob "*Twin" {:player "f" :integer 750})
                        (mob "*Mild" {:player "f" :integer 0})
                        (known "*PlayerA" ["*Twin" "*Mild"])
                        "(*Align has (instance-of (Som-Alignment-View)))"])
        neutral (scenario [(choice "*PlayerA" "neutral")
                           (score "*Score" 0 "neutral")
                           "(*PlayerA has (som-score-alignment (*Score)))"
                           (mob "*Kind" {:player "f" :integer 350})
                           (mob "*Angel" {:player "f" :integer 750})
                           (known "*PlayerA" ["*Kind" "*Angel"])
                           "(*Align has (instance-of (Som-Alignment-View)))"])
        evil (scenario [(choice "*PlayerA" "evil")
                        (score "*Score" -750 "evil")
                        "(*PlayerA has (som-score-alignment (*Score)))"
                        (mob "*Demon" {:player "f" :integer -750})
                        (mob "*Guard" {:player "f" :integer 0})
                        (known "*PlayerA" ["*Demon" "*Guard"])
                        "(*Align has (instance-of (Som-Alignment-View)))"])
        drifted (scenario [(choice "*PlayerA" "good")
                           (score "*Score" nil "evil")
                           "(*PlayerA has (som-score-alignment (*Score)))"
                           (mob "*Saint" {:player "f" :side "good"})
                           (mob "*Bandit" {:player "f" :side "evil"})
                           (known "*PlayerA" ["*Saint" "*Bandit"])
                           "(*Align has (instance-of (Som-Alignment-View)))"])
        scored (scenario [(score "*Score" nil "evil")
                          "(*PlayerA has (som-score-alignment (*Score)))"
                          (mob "*Saint" {:player "f" :side "good"})
                          (mob "*Bandit" {:player "f" :side "evil"})
                          (known "*PlayerA" ["*Saint" "*Bandit"])
                          "(*Align has (instance-of (Som-Alignment-View)))"])]
    (answer good "*PlayerA" "(the som-maintained-side of *Align)" "(good)")
    (answer good "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Twin))")
    (answer neutral "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Angel))")
    (answer evil "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Demon))")
    (answer drifted "*PlayerA" "(the som-maintained-side of *Align)" "(good)")
    (answer drifted "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Saint))")
    (answer scored "*PlayerA" "(the som-maintained-side of *Align)" "(evil)")
    (answer scored "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Bandit))")))

(deftest players-keep-alignment-answers-separate
  (let [named (reduce on loaded
                      ["(*PlayerA has (instance-of (Som-Agentic-Player)))"
                       "(*PlayerB has (instance-of (Som-Agentic-Player)))"])
        both (-> named
                 (assert-in "*PlayerA"
                            [(mob "*Saint" {:player "f" :side "good"})
                             (mob "*Bandit" {:player "f" :side "evil"})
                             (choice "*PlayerA" "good")
                             (known "*PlayerA" ["*Saint" "*Bandit"])
                             "(*Align has (instance-of (Som-Alignment-View)))"])
                 (assert-in "*PlayerB"
                            [(mob "*Saint" {:player "f" :side "good"})
                             (mob "*Bandit" {:player "f" :side "evil"})
                             (choice "*PlayerB" "evil")
                             (known "*PlayerB" ["*Saint" "*Bandit"])]))]
    (answer both "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Saint))")
    (answer both "*PlayerB" "(the som-excluded-mobile of *Align)" "((:seq *Bandit))")
    (answer both "*PlayerB" "(the som-alignment-choice of *PlayerA)" "nil")))

(deftest a-new-alignment-view-sees-a-replaced-choice
  (let [state (scenario (concat catalog [(choice "*PlayerA" "good")]))
        asked (answer state "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Saint *Shade))")
        revised (assert-in asked "*PlayerA"
                           ["(*PlayerA now-has (som-alignment-choice (evil)))"
                            "(*Later has (instance-of (Som-Alignment-View)))"])]
    (answer revised "*PlayerA" "(the som-excluded-mobile of *Align)" "((:seq *Saint *Shade))")
    (answer revised "*PlayerA" "(the som-excluded-mobile of *Later)" "((:seq *Bandit *Shade))")))

(deftest fitting-areas-drop-only-when-every-placed-nonplayer-is-excluded
  (let [open (scenario level-forms)
        good-only (scenario (concat level-forms
                                    [(choice "*PlayerA" "good")
                                     (placed "*Saint" {:side "good" :experience 40})
                                     (known "*PlayerA" ["*Saint"])]))
        mixed (scenario (concat level-forms
                                [(choice "*PlayerA" "good")
                                 (placed "*Saint" {:side "good" :experience 40})
                                 (placed "*Bandit" {:side "evil" :experience 10})
                                 (known "*PlayerA" ["*Saint" "*Bandit"])]))
        exempt (scenario (concat level-forms
                                 [(choice "*PlayerA" "good")
                                  (placed "*Monk" {:side "good" :no-align "t"})
                                  (known "*PlayerA" ["*Monk"])]))
        unknown (scenario (concat level-forms
                                  [(choice "*PlayerA" "good")
                                   (placed "*Shade" {})
                                   (known "*PlayerA" ["*Shade"])
                                   "(*Align has (instance-of (Som-Alignment-View)))"]))
        crowded (scenario (concat level-forms
                                  [(choice "*PlayerA" "good")
                                   (placed "*Hero" {:player "t" :side "good"})
                                   (placed "*Saint" {:side "good"})
                                   (known "*PlayerA" ["*Hero" "*Saint"])]))]
    (answer open "*PlayerA" "(the som-fitting-area of *View)" "((:seq *Grove *Warren))")
    (answer open "*PlayerA" "(the som-excluded-area of *View)" "((:seq))")
    (answer open "*PlayerA" "(the som-aligned-area of *View)" "((:seq *Grove *Warren))")
    (answer open "*PlayerA" "(the som-optimal-area of *View)" "(*Warren)")
    (answer good-only "*PlayerA" "(the som-excluded-area of *View)" "((:seq *Warren))")
    (answer good-only "*PlayerA" "(the som-aligned-area of *View)" "((:seq *Grove))")
    (answer good-only "*PlayerA" "(the som-optimal-area of *View)" "(*Grove)")
    (answer mixed "*PlayerA" "(the som-excluded-area of *View)" "((:seq))")
    (answer mixed "*PlayerA" "(the som-optimal-area of *View)" "(*Warren)")
    (answer mixed "*PlayerA" "(the som-experience-mobile of *View)" "((:seq *Saint *Bandit))")
    (answer mixed "*PlayerA" "(the som-reachable-mobile of *View)" "((:seq *Bandit))")
    (answer mixed "*PlayerA" "(the som-mobile-target of *View)" "(*Bandit)")
    (answer exempt "*PlayerA" "(the som-excluded-mobile of (a Som-Alignment-View))" "((:seq))")
    (answer exempt "*PlayerA" "(the som-optimal-area of *View)" "(*Warren)")
    (answer unknown "*PlayerA" "(the som-excluded-area of *View)" "((:seq *Warren))")
    (answer unknown "*PlayerA" "(the som-optimal-area of *View)" "(*Grove)")
    (answer unknown "*PlayerA" "(the som-alignment-needs-evidence of *Align)" "((:seq *Shade))")
    (answer crowded "*PlayerA" "(the som-excluded-area of *View)" "((:seq *Warren))")
    (answer crowded "*PlayerA" "(the som-optimal-area of *View)" "(*Grove)")))

(deftest mobile-loot-from-an-excluded-holder-is-blocked-and-other-sources-stay
  (let [wear-side (gear [(piece "*Sword" "wield")
                         (mob "*Good-mob" {:player "f" :side "good"})
                         (known "*PlayerA" ["*Good-mob"])
                         (source "*Drop" "mobile" "*Sword" "*Good-mob" loot)
                         "(*PlayerA has (som-known-gear-source ((:seq *Drop))))"])
        blocked (gear [(choice "*PlayerA" "good")
                       (piece "*Sword" "wield")
                       (mob "*Good-mob" {:player "f" :side "good"})
                       (known "*PlayerA" ["*Good-mob"])
                       (source "*Drop" "mobile" "*Sword" "*Good-mob" loot)
                       "(*PlayerA has (som-known-gear-source ((:seq *Drop))))"])
        planned (gear [(choice "*PlayerA" "good")
                       (piece "*Sword" "wield")
                       (mob "*Evil-mob" {:player "f" :side "evil"})
                       (known "*PlayerA" ["*Evil-mob"])
                       (source "*Drop" "mobile" "*Sword" "*Evil-mob" loot)
                       "(*PlayerA has (som-known-gear-source ((:seq *Drop))))"])
        room (gear [(choice "*PlayerA" "good")
                    (piece "*Sword" "wield")
                    (source "*Floor" "room" "*Sword" "*Start" "")
                    "(*PlayerA has (som-known-gear-source ((:seq *Floor))))"])]
    (answer wear-side "*PlayerA" "(the som-regear-status of *Request)" "(planned)")
    (answer blocked "*PlayerA" "(the som-regear-status of *Request)" "(blocked)")
    (answer planned "*PlayerA" "(the som-regear-status of *Request)" "(planned)")
    (answer planned "*PlayerA" "(the som-step-kind of (the som-regear-strategy of *Request))"
            "((:seq defeat-loot equip))")
    (answer room "*PlayerA" "(the som-regear-status of *Request)" "(planned)")
    (answer room "*PlayerA" "(the som-step-kind of (the som-regear-strategy of *Request))"
            "((:seq take equip))")))

(deftest alignment-files-do-not-use-refused-forms
  (doseq [file (->> (io/file "src/resources/som-component-library/alignment")
                    file-seq
                    (filter #(and (.isFile %) (str/ends-with? (.getName %) ".km"))))
          :let [text (slurp file)]]
    (is (not (str/includes? text "anonymous-instancep")) (.getName file))
    (is (not (str/includes? (str/lower-case text) "lambda")) (.getName file))))
