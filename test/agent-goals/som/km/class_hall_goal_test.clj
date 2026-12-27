(ns som.km.class-hall-goal-test
  (:require [clojure.data.json :as json]
            [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [som.km.engine :as engine]
            [som.km.print :as print]
            [som.km.repl :as repl]
            [som.km.server :as server]))

(def ^:private loaded
  (engine/evaluate "(load-lib \"src/resources/som-component-library\" :silent t)" (engine/session)))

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

(defn- query [state slot expected]
  (answer state "*PlayerA" (str "(the " slot " of *View)") expected))

(defn- hall [id class-name room]
  (str "(" id " has (instance-of (Som-Class-Hall))"
       (when class-name (str " (som-hall-class (" class-name "))"))
       (when room (str " (som-hall-room (" room "))")) ")"))

(defn- room [id exits]
  (str "(" id " has (instance-of (Som-Explored-Room))"
       " (som-place-name (\"A room\"))"
       (when exits (str " (som-room-exit ((:seq " (str/join " " exits) ")))")) ")"))

(defn- exit [id direction to]
  (str "(" id " has (instance-of (Som-Room-Exit)) (som-exit-direction (" direction "))"
       " (som-exit-to (" to ")))"))

(defn- view [id origin]
  (str "(" id " has (instance-of (Som-Class-Hall-View))"
       (when origin (str " (som-hall-search-from (" origin "))")) ")"))

(defn- scenario
  ([forms] (scenario "mage" forms))
  ([class-name forms]
   (let [named (on loaded "(*PlayerA has (instance-of (Som-Agentic-Player)))")]
     (assert-in named "*PlayerA"
                (concat [(str "(*Kind has (instance-of (Som-Class))"
                              (when class-name (str " (som-class-name (" class-name "))")) ")")
                         "(*PlayerA has (som-character-class (*Kind)))"]
                        forms)))))

(def ^:private direct-map
  [(room "*Square" ["*East"])
   (room "*Guild" [])
   (exit "*East" "east" "*Guild")
   (hall "*Mage" "mage" "*Guild")
   "(*PlayerA has (som-explored-room ((:seq *Square *Guild))))"
   "(*PlayerA has (som-known-hall ((:seq *Mage))))"
   (view "*View" "*Square")])

(deftest hall-vocabulary-loads-and-stays-fluent
  (is (:ok loaded))
  (is (empty? (:errors loaded)) (pr-str (:errors loaded)))
  (let [state (scenario direct-map)]
    (doseq [name ["Som-Class-Hall" "Som-Class-Hall-View"]]
      (answer state "*PlayerA" (str "(the superclasses of " name ")") "(Thing)"))
    (doseq [slot ["som-hall-class" "som-hall-room" "som-known-hall"
                  "som-hall-search-from" "som-class-hall" "som-hall-route"
                  "som-hall-search-status" "som-route-excluded-room"]]
      (answer state "*PlayerA" (str "(the fluent-status of " slot ")") "(*Fluent)"))
    (answer state "*PlayerA" "(the inverse of som-known-hall)" "(som-known-hall-of)")
    (answer state "*PlayerA" "(the inverse of som-hall-room)" "(som-hall-room-of)")))

(deftest each-rom-class-can-have-two-guild-rooms
  (doseq [[class-name vnums] [["mage" [3018 9618]] ["cleric" [3003 9619]]
                             ["thief" [3028 9639]] ["warrior" [3022 9633]]]]
    (testing class-name
      (let [[first-vnum second-vnum] vnums
            first-room (str "*Room" first-vnum)
            second-room (str "*Room" second-vnum)
            state (scenario class-name
                            [(room "*Start" ["*North" "*South"])
                             (room first-room []) (room second-room [])
                             (exit "*North" "north" first-room)
                             (exit "*South" "south" second-room)
                             (hall "*First" class-name first-room)
                             (hall "*Second" class-name second-room)
                             (str "(*PlayerA has (som-explored-room ((:seq *Start " first-room " " second-room "))))")
                             "(*PlayerA has (som-known-hall ((:seq *First *Second))))"
                             (view "*View" "*Start")])]
        (query state "som-class-hall" "((:seq *First *Second))")
        (query state "som-hall-reachable" "((:seq *First *Second))")
        (query state "som-hall-target" "(*First)")
        (query state "som-hall-destination" (str "(" first-room ")"))
        (query state "som-hall-route" "((:seq *North))")
        (query state "som-hall-next-exit" "(*North)")
        (query state "som-hall-search-status" "(route-known)")))))

(deftest a-class-link-and-evidenced-membership-are-required
  (let [no-class (scenario nil direct-map)
        missing-link (on loaded "(*PlayerA has (instance-of (Som-Agentic-Player)))")
        missing-link (in missing-link "*PlayerA" (view "*View" "*Square"))
        blank-class (scenario "\"\"" direct-map)
        unindexed (scenario [(room "*Square" []) (view "*View" "*Square")
                             "(*Teacher has (instance-of (Som-Npc)) (som-npc-type (practitioner)))"])
        none (scenario ["(*PlayerA has (som-known-hall ((:seq))))" (view "*View" "*Square")])]
    (doseq [state [no-class missing-link blank-class]]
      (query state "som-hall-search-status" "(needs-class)")
      (query state "som-hall-route" "nil"))
    (query unindexed "som-hall-search-status" "(needs-hall-index)")
    (query unindexed "som-hall-target" "nil")
    (query none "som-hall-search-status" "(no-known-hall)")))

(deftest unknown-memberships-remain-evidence-gaps
  (let [state (scenario [(hall "*Unknown" nil "*Guild")
                         (hall "*NoRoom" "mage" nil)
                         (hall "*Blank" "\"\"" "*Guild")
                         "(*PlayerA has (som-known-hall ((:seq *Unknown *NoRoom *Blank))))"
                         (view "*View" "*Square")])]
    (query state "som-hall-needs-evidence" "((:seq *Unknown *NoRoom *Blank))")
    (query state "som-class-hall" "((:seq))")
    (query state "som-hall-search-status" "(needs-hall-evidence)")
    (query state "som-hall-route" "nil")))

(deftest a-current-hall-takes-precedence-over-an-earlier-distant-one
  (let [state (scenario (concat direct-map
                               [(hall "*Here" "mage" "*Square")
                                "(*PlayerA now-has (som-known-hall ((:seq *Mage *Here))))"]))]
    (query state "som-hall-target" "(*Here)")
    (query state "som-hall-destination" "(*Square)")
    (query state "som-hall-route" "((:seq))")
    (query state "som-hall-next-exit" "nil")
    (query state "som-hall-search-status" "(at-hall)")))

(deftest missing-origin-unexplored-room-and-disconnected-room-are-distinct
  (let [missing (scenario (concat (butlast direct-map) [(view "*View" nil)]))
        unknown (scenario (concat (butlast direct-map) [(view "*View" "*Unseen")]))
        unseen-hall (scenario (concat direct-map ["(*PlayerA now-has (som-explored-room ((:seq *Square))))"]))
        disconnected (scenario (concat direct-map ["(*Square now-has (som-room-exit ((:seq))))"]))]
    (query missing "som-hall-search-status" "(needs-origin)")
    (query unknown "som-hall-search-status" "(unknown-origin)")
    (doseq [state [unseen-hall disconnected]]
      (query state "som-class-hall" "((:seq *Mage))")
      (query state "som-hall-reachable" "((:seq))")
      (query state "som-hall-route" "nil")
      (query state "som-hall-search-status" "(no-known-route)"))))

(def ^:private alternate-map
  [(room "*Start" ["*ToJunction"])
   (room "*Junction" ["*ToForeign" "*ToLane"])
   (room "*Foreign" ["*ForeignToGuild"])
   (room "*Lane" ["*LaneToGuild"])
   (room "*Guild" [])
   (exit "*ToJunction" "north" "*Junction")
   (exit "*ToForeign" "east" "*Foreign")
   (exit "*ToLane" "west" "*Lane")
   (exit "*ForeignToGuild" "north" "*Guild")
   (exit "*LaneToGuild" "north" "*Guild")
   (hall "*Own" "mage" "*Guild")
   (hall "*ForeignHall" "warrior" "*Foreign")
   "(*PlayerA has (som-explored-room ((:seq *Start *Junction *Foreign *Lane *Guild))))"
   "(*PlayerA has (som-known-hall ((:seq *Own *ForeignHall))))"
   (view "*View" "*Start")])

(deftest routes-avoid-foreign-halls-at-every-depth-and-use-alternatives
  (let [state (scenario alternate-map)
        requests (assert-in state "*PlayerA"
                            ["(*Plain has (instance-of (Som-Route)) (som-route-from (*Start)) (som-route-to (*Guild)))"
                             "(*Avoid has (instance-of (Som-Route)) (som-route-from (*Start)) (som-route-to (*Guild)) (som-route-excluded-room ((:seq *Foreign))))"
                             "(*Depart has (instance-of (Som-Route)) (som-route-from (*Foreign)) (som-route-to (*Guild)) (som-route-excluded-room ((:seq *Foreign))))"])]
    (query state "som-hall-excluded-room" "((:seq *Foreign))")
    (query state "som-hall-route" "((:seq *ToJunction *ToLane *LaneToGuild))")
    (answer requests "*PlayerA" "(the som-route-exits of *Plain)" "((:seq *ToJunction *ToForeign *ForeignToGuild))")
    (answer requests "*PlayerA" "(the som-route-exits of *Avoid)" "((:seq *ToJunction *ToLane *LaneToGuild))")
    (answer requests "*PlayerA" "(the som-route-exits of *Depart)" "((:seq *ForeignToGuild))")))

(deftest foreign-and-unresolved-memberships-block-even-an-own-class-destination
  (doseq [other-class ["warrior" nil]]
    (let [state (scenario (concat direct-map [(hall "*Other" other-class "*Guild")
                                             "(*PlayerA now-has (som-known-hall ((:seq *Mage *Other))))"]))]
      (query state "som-class-hall" "((:seq *Mage))")
      (query state "som-hall-reachable" "((:seq))")
      (query state "som-hall-destination" "nil")
      (query state "som-hall-search-status" "(no-known-route)"))))

(deftest door-prerequisites-remain-on-the-route-exit
  (let [state (scenario (concat direct-map ["(*East has (som-requires-open (t)) (som-requires-unlock (t)))"]))]
    (query state "som-hall-route" "((:seq *East))")
    (answer state "*PlayerA" "(the som-requires-open of (the som-hall-next-exit of *View))" "(t)")
    (answer state "*PlayerA" "(the som-requires-unlock of (the som-hall-next-exit of *View))" "(t)")))

(deftest a-new-view-reconsiders-intermediate-map-and-class-changes
  (let [state (scenario alternate-map)
        read-first (query state "som-hall-route" "((:seq *ToJunction *ToLane *LaneToGuild))")
        changed (assert-in read-first "*PlayerA"
                           ["(*Lane now-has (som-room-exit ((:seq))))"
                            (view "*Later" "*Start")])
        changed-class (assert-in read-first "*PlayerA"
                                 ["(*Kind now-has (som-class-name (warrior)))"
                                  (view "*WarriorView" "*Start")])]
    (answer changed "*PlayerA" "(the som-hall-route of *Later)" "nil")
    (answer changed "*PlayerA" "(the som-hall-search-status of *Later)" "(no-known-route)")
    (answer changed-class "*PlayerA" "(the som-class-hall of *WarriorView)" "((:seq *ForeignHall))")
    (answer changed-class "*PlayerA" "(the som-hall-destination of *WarriorView)" "(*Foreign)")
    (answer changed-class "*PlayerA" "(the som-hall-route of *WarriorView)" "((:seq *ToJunction *ToForeign))")))

(deftest player-situations-keep-hall-evidence-and-class-names-separate
  (let [first-player (scenario direct-map)
        named (on first-player "(*PlayerB has (instance-of (Som-Agentic-Player)))")
        both (assert-in named "*PlayerB"
                        (concat (map #(str/replace % "*PlayerA" "*PlayerB") direct-map)
                                ["(*Kind has (instance-of (Som-Class)) (som-class-name (warrior)))"
                                 "(*PlayerB has (som-character-class (*Kind)))"
                                 "(*PlayerB has (som-known-hall ((:seq *Mage))))"
                                 "(*PlayerB has (som-explored-room ((:seq *Square *Guild))))"]))]
    (query both "som-hall-search-status" "(route-known)")
    (answer both "*PlayerB" "(the som-hall-search-status of *View)" "(no-known-hall)")
    (answer both "*PlayerB" "(the som-known-hall of *PlayerA)" "nil")))

(deftest prompt-and-http-read-the-same-class-hall-conclusion
  (let [state (scenario direct-map)
        expression "(in-situation *PlayerA (the som-hall-destination of *View))"
        reply (repl/respond expression (atom state))
        response (server/handler
                  {:request-method :post :uri "/query"
                   :headers {"content-type" "text/plain"}
                   :body (java.io.ByteArrayInputStream.
                           (.getBytes expression java.nio.charset.StandardCharsets/UTF_8))}
                  (atom state))
        body (json/read-str (:body response) :key-fn keyword)]
    (is (false? (:leave reply)))
    (is (str/starts-with? (:text reply) "(*Guild)"))
    (is (= 200 (:status response)))
    (is (empty? (:errors body)))
    (is (= [{:symbol "*Guild"}] (:value body)))))
