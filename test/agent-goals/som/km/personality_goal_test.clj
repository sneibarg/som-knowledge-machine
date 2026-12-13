(ns som.km.personality-goal-test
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

(defn- mind
  [id emotion proclivity company]
  (str "(" id " has (instance-of (Som-Personality))"
       (when emotion (str " (som-emotional-tendency (" emotion "))"))
       (when proclivity (str " (som-social-proclivity (" proclivity "))"))
       (when company (str " (som-personality-company (" company "))"))
       ")"))

(defn- linked
  [player id]
  (str "(" player " has (som-character-personality (" id ")))"))

(defn- cast-state
  [emotion proclivity company]
  (scenario [(mind "*Disposition" emotion proclivity company)
             (linked "*PlayerA" "*Disposition")
             "(*Cast has (instance-of (Som-Personality-View)))"]))

(defn- sees [emotion proclivity company slot expected]
  (answer (cast-state emotion proclivity company)
          "*PlayerA"
          (str "(the " slot " of *Cast)")
          expected))

(deftest personality-vocabulary-loads-with-fluent-player-owned-facts
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (scenario [(mind "*Disposition" "joy" "friendly" "companion")
                         "(*Disposition has (som-personality-name (companion)) (som-bearing (sociable)) (som-manner (warm)))"
                         (linked "*PlayerA" "*Disposition")
                         "(*Bond has (instance-of (Som-Social-Connection)) (som-standing (unknown)))"
                         "(*Cast has (instance-of (Som-Personality-View)))"])]
    (answer state "*PlayerA" "(the superclasses of Som-Personality-View)" "(Thing)")
    (answer state "*PlayerA" "(the fluent-status of som-emotional-tendency)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-social-proclivity)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-character-personality)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-connection-form)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-join-likelihood)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-role-play)" "(*Fluent)")
    (answer state "*PlayerA" "(the inverse of som-character-personality)" "(som-character-personality-of)")
    (answer state "*PlayerA" "(the som-emotional-tendency of *Disposition)" "(joy)")
    (answer state "*PlayerA" "(the som-connection-form of *Cast)" "(accompany)")
    (answer state "*PlayerA" "(the som-connection-manner of *Cast)" "(happily)")
    (answer state "*PlayerA" "(the som-join-likelihood of *Cast)" "(often)")
    (answer state "*PlayerA" "(the som-role-play of *Cast)" "(generous)")
    (answer state "*PlayerA" "(the som-personality-needs-evidence of *Cast)" "((:seq))")
    (answer state "*PlayerA" "(the som-standing of *Bond)" "(unknown)")
    (answer state "*PlayerA" "(the som-manner of *Disposition)" "(warm)")))

(deftest connection-form-follows-proclivity-and-company
  (sees "calm" "friendly" "companion" "som-connection-form" "(accompany)")
  (sees "calm" "friendly" "civil" "som-connection-form" "(greet)")
  (sees "calm" "friendly" "solo" "som-connection-form" "(receive)")
  (sees "calm" "friendly" nil "som-connection-form" "(offer)")
  (sees "calm" "using" "companion" "som-connection-form" "(enlist)")
  (sees "calm" "using" "civil" "som-connection-form" "(bargain)")
  (sees "calm" "using" "solo" "som-connection-form" "(extract)")
  (sees "calm" "using" nil "som-connection-form" "(trade)")
  (sees "anger" "friendly" "companion" "som-connection-form" "(accompany)"))

(deftest connection-manner-follows-the-emotional-tendency
  (sees "joy" "using" "solo" "som-connection-manner" "(happily)")
  (sees "anger" "friendly" nil "som-connection-manner" "(heated)")
  (sees "fear" "using" "civil" "som-connection-manner" "(wary)")
  (sees "calm" "friendly" "companion" "som-connection-manner" "(politely)")
  (sees nil "friendly" "companion" "som-connection-manner" "nil"))

(deftest join-likelihood-uses-the-three-frequency-points
  (sees "calm" "using" "companion" "som-join-likelihood" "(often)")
  (sees "joy" "using" "companion" "som-join-likelihood" "(often)")
  (sees "fear" "using" "companion" "som-join-likelihood" "(rarely)")
  (sees "anger" "friendly" "companion" "som-join-likelihood" "(rarely)")
  (sees "calm" "using" "civil" "som-join-likelihood" "(often)")
  (sees "calm" "friendly" "civil" "som-join-likelihood" "(rarely)")
  (sees "joy" "friendly" "civil" "som-join-likelihood" "(often)")
  (sees "anger" "friendly" "civil" "som-join-likelihood" "(never)")
  (sees "fear" "using" "civil" "som-join-likelihood" "(rarely)")
  (sees "calm" "using" nil "som-join-likelihood" "(often)")
  (sees "calm" "friendly" nil "som-join-likelihood" "(rarely)")
  (sees "joy" "friendly" nil "som-join-likelihood" "(often)")
  (sees "fear" "using" nil "som-join-likelihood" "(rarely)")
  (sees "calm" "using" "solo" "som-join-likelihood" "(rarely)")
  (sees "joy" "using" "solo" "som-join-likelihood" "(often)")
  (sees "fear" "using" "solo" "som-join-likelihood" "(never)")
  (sees "anger" "using" "solo" "som-join-likelihood" "(never)")
  (sees "calm" "friendly" "solo" "som-join-likelihood" "(never)")
  (sees "joy" "friendly" "solo" "som-join-likelihood" "(never)")
  (sees "anger" "friendly" "solo" "som-join-likelihood" "(never)")
  (sees nil "friendly" "companion" "som-join-likelihood" "nil"))

(deftest role-play-crosses-tendency-with-proclivity
  (sees "joy" "friendly" nil "som-role-play" "(generous)")
  (sees "joy" "using" "solo" "som-role-play" "(charming)")
  (sees "anger" "friendly" "civil" "som-role-play" "(staunch)")
  (sees "anger" "using" nil "som-role-play" "(commanding)")
  (sees "fear" "friendly" "companion" "som-role-play" "(sheltering)")
  (sees "fear" "using" nil "som-role-play" "(indirect)")
  (sees "calm" "friendly" "solo" "som-role-play" "(even-handed)")
  (sees "calm" "using" "civil" "som-role-play" "(calculated)")
  (sees "calm" nil "companion" "som-role-play" "nil")
  (sees "joy" nil nil "som-role-play" "nil"))

(deftest missing-and-unrecognized-features-stay-empty
  (let [unlinked (scenario ["(*Cast has (instance-of (Som-Personality-View)))"])
        foreign (cast-state "joy" "kind" "companion")
        company (cast-state "calm" "friendly" "group")
        both (scenario [(mind "*Disposition" nil nil nil)
                        (linked "*PlayerA" "*Disposition")
                        "(*Cast has (instance-of (Som-Personality-View)))"])]
    (answer unlinked "*PlayerA" "(the som-connection-form of *Cast)" "nil")
    (answer unlinked "*PlayerA" "(the som-connection-manner of *Cast)" "nil")
    (answer unlinked "*PlayerA" "(the som-join-likelihood of *Cast)" "nil")
    (answer unlinked "*PlayerA" "(the som-role-play of *Cast)" "nil")
    (answer unlinked "*PlayerA" "(the som-personality-needs-evidence of *Cast)" "((:seq personality))")
    (answer foreign "*PlayerA" "(the som-connection-form of *Cast)" "nil")
    (answer foreign "*PlayerA" "(the som-connection-manner of *Cast)" "(happily)")
    (answer foreign "*PlayerA" "(the som-join-likelihood of *Cast)" "nil")
    (answer foreign "*PlayerA" "(the som-role-play of *Cast)" "nil")
    (answer foreign "*PlayerA" "(the som-personality-needs-evidence of *Cast)" "((:seq social-proclivity))")
    (answer company "*PlayerA" "(the som-connection-form of *Cast)" "nil")
    (answer company "*PlayerA" "(the som-join-likelihood of *Cast)" "nil")
    (answer company "*PlayerA" "(the som-connection-manner of *Cast)" "(politely)")
    (answer company "*PlayerA" "(the som-role-play of *Cast)" "(even-handed)")
    (answer company "*PlayerA" "(the som-personality-needs-evidence of *Cast)" "((:seq))")
    (answer both "*PlayerA" "(the som-connection-form of *Cast)" "nil")
    (answer both "*PlayerA" "(the som-personality-needs-evidence of *Cast)" "((:seq social-proclivity emotional-tendency))")))

(deftest players-keep-personality-answers-separate
  (let [named (reduce on loaded
                      ["(*PlayerA has (instance-of (Som-Agentic-Player)))"
                       "(*PlayerB has (instance-of (Som-Agentic-Player)))"])
        state (assert-in named "*PlayerA"
                         [(mind "*Disposition" "joy" "friendly" "companion")
                          (linked "*PlayerA" "*Disposition")
                          "(*Cast has (instance-of (Som-Personality-View)))"])
        split (assert-in state "*PlayerB"
                         [(mind "*Other" "anger" "using" "solo")
                          (linked "*PlayerB" "*Other")
                          "(*Other-cast has (instance-of (Som-Personality-View)))"])]
    (answer split "*PlayerA" "(the som-connection-form of *Cast)" "(accompany)")
    (answer split "*PlayerA" "(the som-role-play of *Cast)" "(generous)")
    (answer split "*PlayerB" "(the som-connection-form of *Other-cast)" "(extract)")
    (answer split "*PlayerB" "(the som-role-play of *Other-cast)" "(commanding)")
    (answer split "*PlayerB" "(the som-character-personality of *PlayerA)" "nil")
    (answer split "*PlayerA" "(the som-emotional-tendency of *Other)" "nil")))

(deftest a-new-personality-view-sees-a-replaced-proclivity
  (let [state (cast-state "calm" "friendly" "companion")
        asked (answer state "*PlayerA" "(the som-connection-form of *Cast)" "(accompany)")
        revised (assert-in asked "*PlayerA"
                           ["(*Disposition now-has (som-social-proclivity (using)))"
                            "(*Later has (instance-of (Som-Personality-View)))"])]
    (answer revised "*PlayerA" "(the som-connection-form of *Cast)" "(accompany)")
    (answer revised "*PlayerA" "(the som-join-likelihood of *Cast)" "(often)")
    (answer revised "*PlayerA" "(the som-connection-form of *Later)" "(enlist)")
    (answer revised "*PlayerA" "(the som-role-play of *Later)" "(calculated)")))

(deftest personality-files-do-not-use-refused-forms
  (let [files (->> (io/file "src/resources/som-component-library/personality")
                   file-seq
                   (filter #(and (.isFile %) (str/ends-with? (.getName %) ".km"))))]
    (is (= 4 (count files)))
    (doseq [file files
            :let [text (slurp file)]]
      (is (not (str/includes? text "anonymous-instancep")) (.getName file))
      (is (not (str/includes? (str/lower-case text) "lambda")) (.getName file)))))
