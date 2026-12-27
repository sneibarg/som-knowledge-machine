(ns som.km.train-goal-test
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

(defn- stat
  [id name current maximum]
  (str "(" id " has (instance-of (Som-Stat)) (som-stat-name (" name "))"
       (when (some? current) (str " (som-stat-current (" current "))"))
       (when (some? maximum) (str " (som-stat-maximum (" maximum "))"))
       ")"))

(defn- ability
  [id name done group]
  (str "(" id " has (instance-of (Som-Learned-Ability))"
       (when name (str " (som-ability-name (" name "))"))
       (when done (str " (som-ability-done (" done "))"))
       (when group (str " (som-group-only (" group "))"))
       ")"))

(defn- race
  [id name prime racial]
  (str "(" id " has (instance-of (Som-Race)) (som-race-name (" name "))"
       (when prime (str " (som-class-primary (" prime "))"))
       (when racial (str " (som-race-primary (" racial "))"))
       ")"))

(defn- links
  [klass race-id stats abilities]
  (str "(*PlayerA has"
       (when klass (str " (som-character-class (" klass "))"))
       (when race-id (str " (som-character-race (" race-id "))"))
       (when stats (str " (som-known-stat (" stats "))"))
       (when abilities (str " (som-known-ability (" abilities "))"))
       ")"))

(defn- plan
  [forms]
  (scenario (conj (vec forms) "(*Plan has (instance-of (Som-Train-View)))")))

(defn- sees
  [forms slot expected]
  (answer (plan forms) "*PlayerA" (str "(the " slot " of *Plan)") expected))

(defn- five
  [wis-now wis-max]
  [(stat "*Str" "strength" 10 16)
   (stat "*Int" "intelligence" 14 20)
   (stat "*Wis" "wisdom" wis-now wis-max)
   (stat "*Dex" "dexterity" 15 21)
   (stat "*Con" "constitution" 15 15)])

(defn- listing []
  [(ability "*Dodge" "dodge" "t" "f")
   (ability "*Peek" "peek" "f" "f")
   (ability "*Lore" "lore" "f" "t")])

(defn- elf []
  (concat ["(*Kind has (instance-of (Som-Class)) (som-class-name (mage)))"
           (race "*Elf" "elf" "intelligence" "(:seq intelligence dexterity)")]
          (five 17 18)
          (listing)
          [(links "*Kind" "*Elf" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq *Dodge *Peek *Lore)")]))

(deftest train-vocabulary-loads-with-fluent-player-owned-facts
  (is (:ok loaded))
  (is (empty? (:errors loaded)))
  (let [state (plan (elf))]
    (answer state "*PlayerA" "(the superclasses of Som-Class)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Race)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Stat)" "(Thing)")
    (answer state "*PlayerA" "(the superclasses of Som-Train-View)" "(Thing)")
    (answer state "*PlayerA" "(the fluent-status of som-class-primary)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-race-primary)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-character-race)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-stat-current)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-known-ability)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-train-order)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-train-first)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-train-first-gap)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-train-choice)" "(*Fluent)")
    (answer state "*PlayerA" "(the fluent-status of som-practice-choice)" "(*Fluent)")
    (answer state "*PlayerA" "(the inverse of som-character-class)" "(som-character-class-of)")
    (answer state "*PlayerA" "(the inverse of som-character-race)" "(som-character-race-of)")
    (answer state "*PlayerA" "(the inverse of som-known-stat)" "(som-known-stat-of)")
    (answer state "*PlayerA" "(the inverse of som-known-ability)" "(som-known-ability-of)")
    (answer state "*PlayerA" "(the som-class-name of *Kind)" "(mage)")
    (answer state "*PlayerA" "(the som-class-primary of *Elf)" "(intelligence)")
    (answer state "*PlayerA" "(the som-race-primary of *Elf)" "((:seq intelligence dexterity))")))

(deftest wisdom-is-the-first-stat-and-skills-follow-the-listing
  (sees (elf) "som-stat-order" "((:seq *Wis *Int *Dex *Str))")
  (sees (elf) "som-skill-order" "((:seq *Peek))")
  (sees (elf) "som-train-order" "((:seq *Wis *Int *Dex *Str *Peek))")
  (sees (elf) "som-train-needs-evidence" "((:seq))")
  (sees (elf) "som-stat-gap" "((:seq))")
  (sees (elf) "som-skill-gap" "((:seq))"))

(deftest a-maxed-wisdom-drops-out-and-the-class-primary-is-next
  (let [forms (concat ["(*Kind has (instance-of (Som-Class)) (som-class-name (mage)))"
                       (race "*Elf" "elf" "intelligence" "(:seq intelligence dexterity)")]
                      (five 18 18)
                      (listing)
                      [(links "*Kind" "*Elf" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq *Dodge *Peek *Lore)")])]
    (sees forms "som-stat-order" "((:seq *Int *Dex *Str))")
    (sees forms "som-train-order" "((:seq *Int *Dex *Str *Peek))")
    (sees forms "som-train-first" "((:seq))")
    (sees forms "som-train-choice" "((:seq *Int *Dex *Str))")
    (sees forms "som-practice-choice" "((:seq *Peek))")))

(deftest a-cleric-does-not-train-wisdom-twice
  (let [forms (concat [(race "*Dwarf" "dwarf" "wisdom" "(:seq strength wisdom constitution)")]
                      [(stat "*Str" "strength" 10 20)
                       (stat "*Int" "intelligence" 10 20)
                       (stat "*Wis" "wisdom" 10 20)
                       (stat "*Dex" "dexterity" 10 20)
                       (stat "*Con" "constitution" 10 20)
                       (ability "*Peek" "peek" "f" "f")]
                      [(links nil "*Dwarf" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq *Peek)")])]
    (sees forms "som-stat-order" "((:seq *Wis *Str *Con *Int *Dex))")
    (sees forms "som-skill-order" "((:seq *Peek))")))

(deftest a-human-warrior-trains-wisdom-then-strength-then-the-attribute-order
  (let [forms (concat [(race "*Human" "human" "strength" "(:seq)")]
                      [(stat "*Str" "strength" 13 18)
                       (stat "*Int" "intelligence" 13 18)
                       (stat "*Wis" "wisdom" 0 18)
                       (stat "*Dex" "dexterity" 13 18)
                       (stat "*Con" "constitution" 13 18)]
                      [(links nil "*Human" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq)")])]
    (sees forms "som-stat-order" "((:seq *Wis *Str *Int *Dex *Con))")
    (sees forms "som-skill-order" "((:seq))")
    (sees forms "som-train-needs-evidence" "((:seq))")))

(deftest the-class-primary-asserted-on-the-race-is-the-one-that-is-ordered
  (let [forms (concat ["(*Kind has (instance-of (Som-Class)) (som-class-name (warrior)))"
                       (race "*Human" "human" "intelligence" "(:seq)")]
                      [(stat "*Str" "strength" 10 20)
                       (stat "*Int" "intelligence" 10 20)
                       (stat "*Wis" "wisdom" 10 20)
                       (stat "*Dex" "dexterity" 10 20)
                       (stat "*Con" "constitution" 10 20)]
                      [(links "*Kind" "*Human" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq)")])]
    (let [state (plan forms)]
      (answer state "*PlayerA" "(the som-stat-order of *Plan)" "((:seq *Wis *Int *Str *Dex *Con))")
      (answer state "*PlayerA" "(the som-class-name of *Kind)" "(warrior)"))))

(deftest nothing-left-to-raise-is-an-empty-sequence
  (let [forms (concat [(race "*Human" "human" "strength" "(:seq)")]
                      [(stat "*Str" "strength" 18 18)
                       (stat "*Int" "intelligence" 18 18)
                       (stat "*Wis" "wisdom" 18 18)
                       (stat "*Dex" "dexterity" 18 18)
                       (stat "*Con" "constitution" 18 18)
                       (ability "*Dodge" "dodge" "t" "f")
                       (ability "*Lore" "lore" "f" "t")]
                      [(links nil "*Human" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq *Dodge *Lore)")])]
    (sees forms "som-stat-order" "((:seq))")
    (sees forms "som-skill-order" "((:seq))")
    (sees forms "som-train-order" "((:seq))")
    (sees forms "som-train-needs-evidence" "((:seq))")
    (sees forms "som-train-first" "((:seq))")
    (sees forms "som-train-choice" "((:seq))")
    (sees forms "som-practice-choice" "((:seq))")))

(deftest a-missing-race-leaves-the-stat-order-empty
  (let [forms (concat [(stat "*Wis" "wisdom" 13 18)
                       (ability "*Peek" "peek" "f" "f")]
                      [(links nil nil "(:seq *Wis)" "(:seq *Peek)")])]
    (sees forms "som-stat-order" "nil")
    (sees forms "som-skill-order" "((:seq *Peek))")
    (sees forms "som-train-order" "nil")
    (sees forms "som-train-needs-evidence" "((:seq race))")))

(deftest a-missing-primary-list-is-named
  (let [open (concat [(race "*Human" "human" nil "(:seq)")]
                     [(stat "*Wis" "wisdom" 13 18)]
                     [(links nil "*Human" "(:seq *Wis)" "(:seq)")])
        unnamed (concat [(str "(*Human has (instance-of (Som-Race)) (som-race-name (human)) (som-class-primary (strength)))")]
                        [(stat "*Wis" "wisdom" 13 18)
                         (stat "*Str" "strength" 13 18)]
                        [(links nil "*Human" "(:seq *Wis *Str)" "(:seq)")])]
    (sees open "som-stat-order" "nil")
    (sees open "som-train-needs-evidence" "((:seq class-primary))")
    (sees unnamed "som-train-needs-evidence" "((:seq race-primary))")
    (sees (concat [(race "*Human" "human" "hp" "(:seq)")]
                  [(stat "*Wis" "wisdom" 13 18)]
                  [(links nil "*Human" "(:seq *Wis)" "(:seq)")])
          "som-train-needs-evidence" "((:seq class-primary))")))

(deftest an-incomplete-stat-blocks-the-stat-order-and-leaves-the-skill-order
  (let [forms (concat [(race "*Human" "human" "strength" "(:seq)")]
                      [(stat "*Str" "strength" nil 18)
                       (stat "*Wis" "wisdom" 13 18)
                       (ability "*Peek" "peek" "f" "f")]
                      [(links nil "*Human" "(:seq *Str *Wis)" "(:seq *Peek)")])]
    (sees forms "som-stat-order" "nil")
    (sees forms "som-skill-order" "((:seq *Peek))")
    (sees forms "som-train-order" "nil")
    (sees forms "som-train-needs-evidence" "((:seq strength))")))

(deftest an-incomplete-ability-blocks-the-skill-order-and-leaves-the-stat-order
  (let [forms (concat [(race "*Human" "human" "wisdom" "(:seq)")]
                      [(stat "*Wis" "wisdom" 13 18)
                       (ability "*Peek" "peek" nil "f")]
                      [(links nil "*Human" "(:seq *Wis)" "(:seq *Peek)")])]
    (sees forms "som-stat-order" "((:seq *Wis))")
    (sees forms "som-skill-order" "nil")
    (sees forms "som-train-order" "nil")
    (sees forms "som-train-needs-evidence" "((:seq peek))")))

(defn- links-for [player]
  (str "(" player " has (som-character-race (*Human)) (som-known-stat ((:seq *Wis *Str))) (som-known-ability ((:seq))))"))

(deftest players-keep-training-orders-separate
  (let [named (reduce on loaded
                      ["(*PlayerA has (instance-of (Som-Agentic-Player)))"
                       "(*PlayerB has (instance-of (Som-Agentic-Player)))"])
        state (assert-in named "*PlayerA" (conj (vec (elf)) "(*Plan has (instance-of (Som-Train-View)))"))
        split (assert-in state "*PlayerB"
                         [(race "*Human" "human" "strength" "(:seq)")
                          (stat "*Wis" "wisdom" 18 18)
                          (stat "*Str" "strength" 13 18)
                          (links-for "*PlayerB")
                          "(*Other has (instance-of (Som-Train-View)))"])]
    (answer split "*PlayerA" "(the som-stat-order of *Plan)" "((:seq *Wis *Int *Dex *Str))")
    (answer split "*PlayerA" "(the som-train-first of *Plan)" "((:seq *Wis))")
    (answer split "*PlayerB" "(the som-stat-order of *Other)" "((:seq *Str))")
    (answer split "*PlayerB" "(the som-train-first-gap of *Other)" "((:seq constitution))")
    (answer split "*PlayerB" "(the som-train-first of *Other)" "nil")
    (answer split "*PlayerB" "(the som-character-race of *PlayerA)" "nil")
    (answer split "*PlayerA" "(the som-class-primary of *Human)" "nil")))

(deftest a-new-train-view-sees-a-raised-wisdom
  (let [state (plan (elf))
        asked (answer state "*PlayerA" "(the som-stat-order of *Plan)" "((:seq *Wis *Int *Dex *Str))")
        chosen (answer asked "*PlayerA" "(the som-train-choice of *Plan)" "((:seq *Wis))")
        revised (assert-in chosen "*PlayerA"
                           ["(*Wis now-has (som-stat-current (18)))"
                            "(*Later has (instance-of (Som-Train-View)))"])]
    (answer revised "*PlayerA" "(the som-stat-order of *Plan)" "((:seq *Wis *Int *Dex *Str))")
    (answer revised "*PlayerA" "(the som-train-choice of *Plan)" "((:seq *Wis))")
    (answer revised "*PlayerA" "(the som-stat-order of *Later)" "((:seq *Int *Dex *Str))")
    (answer revised "*PlayerA" "(the som-train-first of *Later)" "((:seq))")
    (answer revised "*PlayerA" "(the som-train-choice of *Later)" "((:seq *Int *Dex *Str))")
    (answer revised "*PlayerA" "(the som-practice-choice of *Later)" "((:seq *Peek))")))

(deftest help-raises-wisdom-and-constitution-to-18-before-anything-else
  (sees (elf) "som-train-first" "((:seq *Wis))")
  (sees (elf) "som-train-choice" "((:seq *Wis))")
  (sees (elf) "som-practice-choice" "((:seq))")
  (sees (elf) "som-train-first-gap" "((:seq))")
  (sees (elf) "som-skill-order" "((:seq *Peek))")
  (sees (elf) "som-train-order" "((:seq *Wis *Int *Dex *Str *Peek))")
  (let [past (concat [(race "*Human" "human" "strength" "(:seq)")]
                     [(stat "*Str" "strength" 13 18)
                      (stat "*Int" "intelligence" 13 18)
                      (stat "*Wis" "wisdom" 19 25)
                      (stat "*Dex" "dexterity" 13 18)
                      (stat "*Con" "constitution" 16 22)
                      (ability "*Peek" "peek" "f" "f")]
                     [(links nil "*Human" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq *Peek)")])
        open (concat [(race "*Human" "human" "strength" "(:seq)")]
                     [(stat "*Str" "strength" 13 18)
                      (stat "*Int" "intelligence" 13 18)
                      (stat "*Wis" "wisdom" 18 25)
                      (stat "*Dex" "dexterity" 13 18)
                      (stat "*Con" "constitution" 18 22)
                      (ability "*Peek" "peek" "f" "f")]
                     [(links nil "*Human" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq *Peek)")])
        capped (concat [(race "*Elf" "elf" "intelligence" "(:seq intelligence dexterity)")]
                       [(stat "*Str" "strength" 12 16)
                        (stat "*Int" "intelligence" 14 20)
                        (stat "*Wis" "wisdom" 18 18)
                        (stat "*Dex" "dexterity" 15 21)
                        (stat "*Con" "constitution" 14 15)
                        (ability "*Peek" "peek" "f" "f")]
                       [(links nil "*Elf" "(:seq *Str *Int *Wis *Dex *Con)" "(:seq *Peek)")])
        unread (concat [(race "*Human" "human" "wisdom" "(:seq)")]
                       [(stat "*Wis" "wisdom" 13 18)
                        (stat "*Con" "constitution" 18 18)
                        (ability "*Peek" "peek" nil "f")]
                       [(links nil "*Human" "(:seq *Wis *Con)" "(:seq *Peek)")])
        missing (concat [(race "*Human" "human" "strength" "(:seq)")]
                        [(stat "*Str" "strength" 13 18)
                         (stat "*Int" "intelligence" 13 18)
                         (stat "*Wis" "wisdom" 13 18)
                         (stat "*Dex" "dexterity" 13 18)]
                        [(links nil "*Human" "(:seq *Str *Int *Wis *Dex)" "(:seq)")])]
    (sees past "som-train-first" "((:seq *Con))")
    (sees past "som-train-choice" "((:seq *Con))")
    (sees past "som-practice-choice" "((:seq))")
    (sees past "som-stat-order" "((:seq *Wis *Str *Int *Dex *Con))")
    (sees open "som-train-first" "((:seq))")
    (sees open "som-train-choice" "((:seq *Wis *Str *Int *Dex *Con))")
    (sees open "som-practice-choice" "((:seq *Peek))")
    (sees capped "som-train-first" "((:seq *Con))")
    (sees capped "som-practice-choice" "((:seq))")
    (sees unread "som-train-choice" "((:seq *Wis))")
    (sees unread "som-practice-choice" "((:seq))")
    (sees unread "som-skill-order" "nil")
    (sees missing "som-train-first-gap" "((:seq constitution))")
    (sees missing "som-train-first" "nil")
    (sees missing "som-train-choice" "nil")
    (sees missing "som-practice-choice" "nil")))

(deftest train-files-do-not-use-refused-forms
  (let [files (->> (io/file "src/resources/som-component-library")
                   file-seq
                   (filter #(and (.isFile %)
                                 (str/ends-with? (.getName %) ".km")
                                 (contains? #{"class-race" "train"} (.getName (.getParentFile %))))))]
    (is (= 7 (count files)))
    (doseq [file files
            :let [text (slurp file)]]
      (is (not (str/includes? text "anonymous-instancep")) (.getName file))
      (is (not (str/includes? (str/lower-case text) "lambda")) (.getName file)))))
