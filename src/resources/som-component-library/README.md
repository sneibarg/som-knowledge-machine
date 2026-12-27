# Springs of MUD component library

This directory is a Knowledge Machine component library for Springs of MUD. It answers one level-goal question: a score, a death, or a view of the current room. It names the explored area that shortens the time to the next level, the learned commands that serve a goal, and the exploration attempts those commands produce. It names the exits to take from one explored room to another. It names the indexed safe rooms in an area, and the areas those rooms name. It names the known food and drink sources that are complete enough to use. It names the mobiles and areas that would move the character's alignment. It names the offered gemstones whose price lowers the weight of carried wealth. It names the order in which stats and skills are raised. Wisdom and constitution come first, to 18, before any other stat and before a practice session. It names the listed good a shop sells, and the open shops of one trade. It names whether to leave, attack, or stand when an untrustworthy player enters a room known to be unsafe. The caller keeps the clock and sends the line.

`(load-lib)` with no directory still reads the shipped library in `src/resources/km-component-library`. Load this directory by path. The slot list, pace bands, notch steps, and hunt rules are in [docs/reference/som-component-architecture](../../../docs/reference/som-component-architecture/README.md). Every class, relation, inverse, conclusion, helper, and rule slot is named in [objects.md](../../../docs/reference/som-component-architecture/objects.md).

## What was added

Ninety-seven `.km` files, in eighteen folders. Each folder is one inference chain. The chains are described in the architecture note under Conclusion driven development. Fifty-eight classes subclass `Thing`. `Som-Agentic-Player` subclasses `Situation`, one situation for each agentic player. Thirty-nine relations connect a view to its goal, its progress, its mobile readings, its areas, and the directive it licenses, connect a situation to the commands learned at bootstrap and to the rooms that have been explored, and connect an explored room to the exits it allows and to the area it is in, and connect a player to remembered mobiles, a mobile to its last-known room, and a mobile to the areas it wanders, and a player to gear-source observations and its current confirmed gear state, and connect a player to known shops, foods, and drinks, a food or a bought drink to the shop that sells it, a shop to its room, and a filled drink to its fountain room, and connect a player to the latest score alignment, and connect a player to the personality whose features the view reads, and connect a player to known jewelry shops and gemstones, a gemstone to the jewelry shop that sells it, and a fiscal view to its fiscal goal, and connect a player to a class and to a race, and connect a player to known stats and to learned abilities, and connect a player to the beings it has considered, and a provision shop to the shopkeeper who keeps it, and connect a player to known trade shops and listed goods, and a listed good to the trade shop that sells it, and connect a player to other player characters, and an other player to each dated murder attempt. Nine legacy classes retain declarations without behavior of their own. The gear package now reads the existing piece and goal vocabulary, including shared alignment metadata. `Som-Alignment` remains that declaration. The alignment package excludes mobiles and areas. The personality view answers how a connection is formed, how often a clan or guild role would be taken, and how a role is played. The fiscal view answers which offered gemstones lower the weight of carried wealth. The train view orders the stats and skills still to raise. Wisdom and constitution come first, to 18, before any other stat and before a practice session. The npc view names the beings consider says cannot be attacked, and the beings consider says are mobiles. The safe-room view names the indexed safe rooms in one area, and the areas those rooms name. The service view names the class for pick-lock, heal, and buff. A buff name narrows that class to one spell. The trade view names the listed line of a sought good, the open shops that sell it, and the open shops of one trade. The social view names whether to leave, attack, or stand when an untrustworthy player enters a room known to be unsafe. The count is how many dated murder attempts are recorded for that player. The shipped `Goal` class stays an `Event`. These classes do not subclass it, and they do not reuse `has-goal`, `objective`, `agent`, `Action`, or `Planning`.

| File | What it declares |
| --- | --- |
| `situation/Som-Agentic-Player.km` | One agentic player's situation. Assertions and query results for that player stay in it. |
| `level/Som-Level-Goal.km` | The goal. Kind defaults to `level`. The score cadence defaults to `15`. |
| `level/Som-Progress-Projection.km` | Facts the caller copies in for one event: level, experience, minutes, notch, combat, exits. |
| `level/Som-Goal-View.km` | The view that computes fraction, pace, notch, score due, and checkpoint due. |
| `level/Som-Mobile-Reading.km` | One mobile: name, consider outlook, fresh, and whether it is a player. |
| `level/Som-Level-Directive.km` | The first matching hunt rule, and the directive that rule licenses. |
| `level/som-goal.km` | `som-goal` / `som-goal-of`. The view is judged against the goal. |
| `level/som-progress.km` | `som-progress` / `som-progress-of`. The view is drawn from the projection. |
| `level/som-reading.km` | `som-reading` / `som-reading-of`. The projection includes the readings. |
| `level/som-licensed-directive.km` | `som-licensed-directive` / `som-licensed-directive-of`. The view is licensed as the directive. |
| `area/Som-Area.km` | One area: name, author, level range, and whether it has been explored. |
| `area/som-known-area.km` | `som-area` / `som-area-of`. The projection includes the areas. |
| `area/Som-Area-Choice.km` | The explored areas, the ones whose range contains the character's level, and the one optimal area. |
| `command/Som-Known-Command.km` | One command. The heading is the stored category, or the SUMMARY heading when that category is blank. |
| `command/som-player-command.km` | `som-known-command` / `som-known-command-of`. The situation includes the commands learned at bootstrap. |
| `command/Som-Command-Choice.km` | The known commands that serve the asked goal, and the exploration attempts hunt rules 10 and 12 send. |
| `route/Som-Explored-Room.km` | One room the character has been in. |
| `route/Som-Room-Exit.km` | One direction that room allows, and whether it must be opened or unlocked. |
| `route/som-explored-exit.km` | `som-room-exit` / `som-room-exit-of`. The room includes its exits. |
| `route/som-player-room.km` | `som-explored-room` / `som-explored-room-of`. The situation includes the explored rooms. |
| `route/som-room-area.km` | `som-room-in-area` / `som-room-in-area-of`. The explored room is in one area. |
| `route/Som-Route.km` | The exits to take from one explored room to another. |
| `route/Som-Safe-Room-View.km` | The indexed safe rooms in one area, and the areas those rooms name. |
| `mobile/Som-Mobile.km` | A remembered encounter, observed experience, aggression, and whether it wanders. |
| `mobile/som-player-mobile.km` | The player situation's ordered `som-known-mobile` sequence. |
| `mobile/som-wander-area.km` | `som-wander-area` / `som-wander-area-of`. The areas one mobile wanders. |
| `mobile/Som-Mobile-Choice.km` | Experience sources, evidence gaps, reachable sources, target, destination, and route on the goal view. |
| `mobile/Som-Aggression-View.km` | Aggressive mobiles, and which wanderers cover areas on a named route. |
| `provision/Som-Provision-Shop.km` | One shop, its room, and the fillable containers it sells. |
| `provision/Som-Food-Source.km` | One food a shop sells. |
| `provision/Som-Drink-Source.km` | One drink bought at a shop or filled from a fountain. |
| `provision/som-supply-shop.km` | `som-supply-shop` / `som-supply-shop-of`. The shop that sells this food or bought drink. |
| `provision/som-player-shop.km` | The player situation's ordered `som-known-shop` sequence. |
| `provision/som-player-food.km` | The player situation's ordered `som-known-food` sequence. |
| `provision/som-player-drink.km` | The player situation's ordered `som-known-drink` sequence. |
| `provision/Som-Provision-View.km` | Complete food sources, complete drink sources, and the records still missing an open shop. |
| `npc/Som-Npc.km` | One considered being: name, consider mark, and service type. |
| `npc/som-player-npc.km` | The player situation's ordered `som-known-npc` sequence. |
| `npc/Som-Npc-View.km` | Beings consider says cannot be attacked, beings consider says are mobiles, and the records whose type is still open. |
| `trade/Som-Trade-Shop.km` | One shop and the trades it sells: magic, weapon, armor, boat, pet, or general. |
| `trade/som-player-trade.km` | The player situation's ordered `som-known-trade` sequence. |
| `trade/Som-Shop-Offer.km` | One listed good: name, level, price, count, and shop. |
| `trade/som-player-offer.km` | The player situation's ordered `som-known-offer` sequence. |
| `trade/Som-Shop-View.km` | The listed goods of one name, the shops that sell that good, and the open shops of one trade. See the [trade guide](trade/README.md). |
| `social/Som-Other-Player.km` | One other player: name, hostile count, and trust mark. The count is the number of dated murder attempts. |
| `social/som-known-player.km` | The player situation's ordered `som-known-player` sequence. |
| `social/Som-Murder-Attempt.km` | One lethal attack and the date-time it was observed. |
| `social/som-player-attempt.km` | `som-player-attempt` / `som-player-attempt-of`. Those attempts, in occurrence order. |
| `social/Som-Social-View.km` | Whether to leave, attack, or stand. See the [social guide](social/README.md). |
| `alignment/som-alignment-choice.km` | The side selected at character creation. |
| `alignment/som-player-alignment.km` | `som-score-alignment` / `som-score-alignment-of`. The latest score alignment. |
| `alignment/som-mobile-align.km` | A remembered mobile's side, integer, and no-align flag. |
| `alignment/Som-Alignment-View.km` | Excluded mobiles, the evidence they still need, and the projected areas and fitting areas that remain. |
| `personality/som-player-personality.km` | `som-character-personality` / `som-character-personality-of`. The personality asserted for this player. |
| `personality/Som-Personality-View.km` | How a connection is formed, how often a clan or guild role would be taken, and how a role is played. |
| `fiscal/som-player-money.km` | `som-gold` and `som-silver` on the player situation. |
| `fiscal/Som-Jewel-Shop.km` | One jewelry shop. The name and the room reuse the shop slots. |
| `fiscal/som-player-jeweler.km` | The player situation's ordered `som-known-jeweler` sequence. |
| `fiscal/Som-Gemstone.km` | One gemstone: name, worth, weight, price, and whether it is carried. |
| `fiscal/som-gem-shop.km` | `som-gem-shop` / `som-gem-shop-of`. The jewelry shop that sells this gemstone. |
| `fiscal/som-player-gem.km` | The player situation's ordered `som-known-gem` sequence. |
| `fiscal/Som-Fiscal-Goal.km` | The wealth target and the weight ceiling a purchase is judged against. |
| `fiscal/som-player-fiscal.km` | `som-fiscal-goal` / `som-fiscal-goal-of`. The view is judged against the fiscal goal. |
| `fiscal/Som-Floor.km` | The nonnegative integer quotient used for coin counts. |
| `fiscal/Som-Purse.km` | A silver total split into gold and silver, and the weight of that split. |
| `fiscal/Som-Fiscal-View.km` | Wealth in silver, the weight of that wealth, and the gemstones that lighten it. |
| `class-hall/Som-Class-Hall.km` | One evidenced class membership of a guild room. |
| `class-hall/som-hall-room.km` | The corresponding explored room and its inverse relation. |
| `class-hall/som-player-hall.km` | The player situation's ordered hall membership evidence. |
| `class-hall/Som-Class-Hall-View.km` | Matching halls, evidence gaps, conditional routes, and a destination. |
| `class-race/Som-Class.km` | The class frame. It declares no slot. The class primary is asserted on the race. |
| `class-race/Som-Race.km` | The race name, the class primary, and the race primaries in caller order. |
| `class-race/som-player-race.km` | `som-character-class` and `som-character-race`. The train rules read the race. |
| `class-race/Som-Service-View.km` | The class names that supply pick-lock, heal, or buff. |
| `train/Som-Stat.km` | One attribute: name, current value, and the maximum the caller asserts. |
| `train/som-player-train.km` | `som-known-stat` and `som-known-ability`, each one sequence in caller order. |
| `train/Som-Train-View.km` | The stat order, the skill order, and the evidence those orders still need. |

The [gear package](gear/README.md) now includes source observations, confirmed snapshots, and conditional re-gearing strategies. Nine legacy classes across gear, practice, and personality retain declarations without behavior of their own. The train view reads `Som-Learned-Ability`. The practice folder still has no rule.

| File | What it declares |
| --- | --- |
| `personality/Som-Social-Connection.km` | One bond: standing, a pending reply, and company. |
| `personality/Som-Personality.km` | Bearing, company, manner, emotional tendency, and social proclivity. |
| `gear/Som-Gear-Piece.km` | One studied piece, its slot, and player-specific usability evidence. |
| `gear/Som-Gear-Report.km` | What one player said about a piece. |
| `gear/Som-Weapon-Skill.km` | One weapon skill and its percent. |
| `gear/Som-Gear-Goal.km` | Replace/regear loadout intentions and legacy enchant/acknowledgment fields. |
| `practice/Som-Learned-Ability.km` | One practiced skill or spell. |
| `practice/Som-Practice-State.km` | Class, trains, and the stale flags. |
| `practice/Som-Gain-Offer.km` | One `gain list` row. |
| `practice/Som-Practice-Room.km` | Whether one room accepted practice or gain. |
| `gear/Som-Alignment.km` | The side read from score. |

Load the library directory. The walk includes each chain folder. The view rules are split across `level/Som-Goal-View.km`, `level/Som-Level-Directive.km`, `area/Som-Area-Choice.km`, `command/Som-Command-Choice.km`, `alignment/Som-Alignment-View.km`, `personality/Som-Personality-View.km`, `fiscal/Som-Fiscal-View.km`, and `train/Som-Train-View.km`. The route conclusion is in `route/Som-Route.km`. The relations live in their own files. One file on its own does not answer a question.

`som-kind` is `level` unless `som-kind-in` is set. `som-score-every` is `15` unless `som-score-every-in` is set. `(the text-gen of *Goal)` is one sentence, for example "The level goal is level 5 at bold."

## How to load it

At the `KM>` prompt, start from the repository root. A backslash in a Knowledge Machine string is an escape, so use forward slashes.

```
clojure -M:repl
```

```
KM> (load-lib "src/resources/som-component-library" :silent t)
```

`:silentp t` is the same flag. The answer is the list of eighty-three pathname-names. `:errors` is empty when the directory loads.

`startup.sh` and `startup.cmd`, from the repository root, start the prompt and load the shipped library and then this directory. The shipped library takes several minutes.

From Clojure, pass the knowledge base in and keep the returned `:kb` and `:query`:

```clojure
(require '[som.kb :as kb]
         '[som.km.engine :as engine])

(def session (engine/session))
(def loaded
  (kb/load-lib (:kb session)
               (:query session)
               "src/resources/som-component-library"
               :silent true))
```

`:value` is the pathname-names. `:lisp` is empty. This directory has no `.lisp` files and no `.kml` files. `README.md` is skipped.

The acceptance tests load this path and leave the shipped tree alone:

```
clojure -M:test -n som.km.som-agent-goal-test
```

## How to ask

The [level guide](level/README.md) asserts one goal and one projection, and reads the pace, the notch, and the directive the first hunt rule licenses. [RULES.md](level/RULES.md) traces the pace, notch, and hunt expressions.

One query answers one event. Build three frames on the loaded knowledge base.

1. A `Som-Level-Goal`. Assert `som-target-level`, `som-risk-ceiling`, and `som-budget-minutes`. Use `0` for an open-ended budget. Assert a missing budget as `0` as well. An empty budget slot is treated as open-ended pace, and a later numeric comparison can record an error if some other rule still reads it.
2. A `Som-Progress-Projection`. Assert `som-event` as `score`, `death`, or `view`, and the counters and world facts for this step. `som-opponent-outlook` stays empty. The caller does not copy it from a mobile.
3. A `Som-Goal-View` whose `som-goal` is the goal and whose `som-progress` is the projection. Mobile readings are instances of `Som-Mobile-Reading`, and `som-reading` on the projection is a `:seq` of them in the order the caller already chose.

```
(*Goal has (instance-of (Som-Level-Goal))
           (som-target-level (5))
           (som-risk-ceiling (bold))
           (som-budget-minutes (10)))

(*Clock has (instance-of (Som-Progress-Projection))
            (som-event (view))
            (som-level (1))
            (som-elapsed-minutes (0))
            (som-score-count (1))
            (som-prior-notch (cautious))
            (som-cooldown-steps (0))
            (som-saves (1))
            (som-score-steps (0))
            (som-areas-known (t)))

(*View has (instance-of (Som-Goal-View))
           (som-goal (*Goal))
           (som-progress (*Clock)))
```

Read the answer off `*View`:

```
KM> (the som-pace of *View)
KM> (the som-notch of *View)
KM> (the som-licensed-rule of *View)
KM> (the som-attempts of (the som-licensed-directive of *View))
```

Pace is one of `sampling`, `behind`, `on`, `ahead`, or `open`. The notch is `cautious`, `steady`, or `bold`. A licensed directive has `som-allow-social` `no`, a role, and attempts. Each attempt is `(:args role category preference argument)`. Several attempts are one `:seq`. A hold is `(:seq)`. Rules 1 and 14, and a stale clock, license no directive.

The caller stores whatever the next event must see: the notch, `som-cooldown-next`, the score counters, and the saves. The next event is a new projection and a new view. Start that question from the knowledge base that loaded the library, so one clock is not still present when the next question runs.

## One situation per agentic player

Each agentic player is a `Som-Agentic-Player`. The slots this library declares are `*Fluent`. A value asserted in a player's situation is stored there, and a query run there keeps its answer there. A second player's situation has its own values. The class rules stay in `*Global` and are visible from the player's situation.

```
(*PlayerA has (instance-of (Som-Agentic-Player)))

(in-situation *PlayerA
  (*Goal has (instance-of (Som-Level-Goal))
             (som-target-level (5))
             (som-risk-ceiling (bold))
             (som-budget-minutes (10))))
```

Assert the projection and the view the same way, inside that situation. Read the answer there:

```
(in-situation *PlayerA (the som-pace of *View))
```

When that player's bootstrap has completed, assert it in the same situation:

```
(in-situation *PlayerA
  (*PlayerA has (som-bootstrap (t))))
```

`(the som-bootstrap of *PlayerA)`, read inside `*PlayerA`, answers `(t)`. The slot stays empty until that assertion. A second player is a second `Som-Agentic-Player`. The names `*Goal`, `*Clock`, and `*View` can be used again. Their values, and `som-bootstrap`, stay in the situation where they were asserted.

## Explored areas

The [area guide](area/README.md) stores the areas listing on the projection and names the explored area whose range contains the character's level.

`som-areas-known` still means the areas listing has been stored. It does not say the character has been there. Assert each area on the projection, inside the player's situation. `som-explored` is `t` when the caller asserts that this character has been in that area. Leave it empty when the area was only listed.

```
(in-situation *PlayerA
  (*Grove has (instance-of (Som-Area))
              (som-area-name ("Grove"))
              (som-level-low (1))
              (som-level-high (10))
              (som-explored (t))))

(in-situation *PlayerA
  (*Warren has (instance-of (Som-Area))
               (som-area-name ("Warren"))
               (som-level-low (5))
               (som-level-high (8))
               (som-explored (t))))

(in-situation *PlayerA
  (*Clock has (som-area ((:seq *Grove *Warren)))))
```

Read the choice on the view:

```
(in-situation *PlayerA (the som-optimal-area of *View))
```

At level 6 the answer is `(*Warren)`. Both ranges contain 6, and Warren's low end is higher, so its content is closer to the character. The same low end breaks by the lower high end. The same bounds keep the caller's sequence order. An area above or below the character's level is not chosen. A listed area that has not been explored is not chosen. The slot is empty when no explored area contains the level. The choice does not license a directive and does not name a path.

Until a situation is entered, a query in `*Global` reads the values stored there. Once a situation has been entered, read a fluent from inside that situation.

## Learned commands

The [command guide](command/README.md) stores the commands learned at bootstrap and names the ones that serve the asked goal, and the exploration attempts hunt rules 10 and 12 send.

Bootstrap asserts each learned command inside the player's situation, then one `:seq` on that situation. The file is `som-player-command.km`. On a case-insensitive volume `som-known-command.km` is the class file `Som-Known-Command.km`.

A stored category is the heading. A blank category uses the SUMMARY heading for that name. The SUMMARY row for `consider` is `information / communication`. A stored category wins when it differs from the SUMMARY heading. The names `where` and `delete` are the strings `"where"` and `"delete"`. Those spellings are reserved as symbols. `quit`, `delete`, `murder`, `steal`, `password`, and `!` are not commands the catalog may return.

```
(in-situation *PlayerA
  (*Cmd-north has (instance-of (Som-Known-Command))
               (som-command-name (north))
               (som-command-category (movement))))

(in-situation *PlayerA
  (*Cmd-where has (instance-of (Som-Known-Command))
               (som-command-name ("where"))))

(in-situation *PlayerA
  (*PlayerA has (som-known-command ((:seq *Cmd-north *Cmd-where)))))
```

`som-known-command` is `N-to-1`. A later bootstrap replaces that seq with `now-has`. A second `has` keeps the first seq.

Assert `som-command-goal` on the view when asking which commands serve a goal. The symbols are `explore`, `recover`, `survey`, `escape`, `engage`, `look`, and `checkpoint`. `explore` and `recover` use `movement`. `survey` uses `"information / communication"`. `escape` and `engage` use `combat`. `look` uses `objects`. `checkpoint` uses `other`.

```
(in-situation *PlayerA
  (*View has (som-command-goal (explore))))

(in-situation *PlayerA (the som-command-for-goal of *View))
```

The answer is the allowed known commands whose heading is that category, in the order bootstrap stored them. An unknown goal, or an empty `som-command-goal`, is empty. Another player's situation does not see the seq.

Hunt rules 10 and 12 send `som-exploration-attempt`. Rule 10 is one `(:args travel movement <direction> "")` for each untried exit that is a known allowed movement command, in exit order. When none of the exits are, the attempts are `(:seq)`. Rule 12 is `recall` when that command is known as `movement`, then `where` when that command is known as `"information / communication"`. One of those is a single `:args`. Neither is `(:seq)`. The other hunt attempts still name their verb. The attempts do not read `som-optimal-area` and do not name a path. `som-optimal-area` remains the explored area that contains the level.

Closed words such as `behind`, `on`, `open`, `cautious`, `steady`, and `bold` are ordinary symbols. Comparisons against an empty slot use `=` or `has-value`. A `<` or `>` on an empty slot records an error.

## What the components leave out

The engine has already applied four safety rules before this view is asked: danger at `play.flee_hp`, leave a threat the engine did not engage, stand after a position refusal, and an owed reply. A personality yield is absent from the level directive. Personality conclusions are a separate query. The separate gear query derives re-gearing strategies; the level hunt does not automatically select them. `som-gear-gate` is read only by hunt rule 1. Hunt rules 10 and 12 send `som-exploration-attempt`. The legacy declaration-only classes are not interpreted as new level, area, or command policies. The area choice does not change hunt rule 3.

Rules 5 and 6 wait until a player proposal names the fight marker. `som-opponent-outlook` stays empty, and no rule reads it. A fighting view that misses rule 4 does not hold and does not flee for an opponent. A survey reading is rule 8. An idle fighting view with no mobiles and no exits is rule 14.

## Routes

The [route package guide](route/README.md) documents player-scoped map assertions,
path queries, conclusion contracts, fresh search contexts after map changes,
and verification examples. The same guide records `som-safe-room` on an explored room. A fresh `Som-Safe-Room-View` names the indexed safe rooms in `som-safe-room-area`, and the areas those rooms name. `(:seq)` means none. Nil on the room list means no area was asked. An indexed safe room with no area stays in `som-safe-room-needs-evidence`. Ask a new view after an index, a flag, or an area link changes.

## Remembered mobiles

The [mobile package](mobile/README.md) stores encounters in the player's situation
and supports finding previously observed experience sources for an active level
goal. It separates positive current-level experience evidence from unknown or
outdated observations, reuses the explored-room route chain, and selects a
reachable last-known location by observed yield and encounter order. Remembered
mobiles do not replace fresh `som-reading` observations or the hunt policy.
The same package also answers whether aggressive mobiles wander the areas on a route the caller names. The caller asserts `som-aggressive`, `som-wanders`, and `som-wander-area` on each encounter, and `som-room-in-area` on each explored room. A fresh `Som-Aggression-View` names the start room and the destination. `som-danger-wanderer` is the encounter-order sequence of aggressive nonplayers that wander one of those areas. `(:seq)` means none do. Nil means the route, a room area, or the wander evidence is incomplete. The package guide documents assertions, conclusion contracts, validity, and tests.

## Gear sources and recovery

The [gear guide](gear/README.md) documents room pickups, purchases, corpse loot,
and observations on players and mobiles. A fresh request can derive a bounded
strategy through purchases and intermediate mobs while accounting for equipped
prerequisites and one purse. Planning uses hypothetical states, leaves observed
ownership unchanged, and reconsiders loss after death from a new confirmed
snapshot. Examine-only sightings do not grant acquisition or combat permission.

## Food and drink sources

The [provision guide](provision/README.md) stores known shops, foods, and drinks in the player's situation. `som-food-supply` and `som-drink-supply` keep every complete source, in caller index order. A bought drink and a food each require an open shop. An open shop has a room. When `som-shop-keeper` is set, that keeper is an indexed NPC whose consider mark is `shopkeeper`. A filled drink requires a fountain room and a container name sold by an open shop. A waterskin is one of those container names. `(:seq)` means none of the indexed sources of that kind are complete. `som-provision-needs-evidence` lists the incomplete foods, then drinks, then shops that are not open. Hunger and thirst stay with the caller. The sequences name sources. The level hunt, the route search, the aggression view, and the regear planner do not read them.

## Considered beings

The [npc guide](npc/README.md) stores beings the caller has considered. `som-consider-mark` is the reason line from consider. `shopkeeper`, `mota`, `pet`, and `charmed` are `som-unattackable`. A kill verdict is `som-attackable`. `mota` is the shared sentence for a healer, a trainer, a practitioner, and a changer, and the caller asserts which one. A safe room and the consider trailer do not classify the being. The caller records that room with `som-safe-room`. `(:seq)` means none. A being can stay unattackable while its type is still listed in `som-npc-needs-evidence`. The level directive does not read these conclusions. A shop names its keeper with `som-shop-keeper` when the caller has identified one.

## Alignment

The [alignment guide](alignment/README.md) stores the creation choice and the latest score alignment in the player's situation. `som-excluded-mobile` lists remembered mobiles whose defeat would move the side being kept. `som-optimal-area` ranks the fitting areas that remain after `som-excluded-area` removes an area whose placed nonplayers are all excluded. `som-reachable-mobile` omits an excluded mobile before it searches a route. A mobile gear source whose holder is excluded does not plan. Room, shop, and corpse sources stay eligible. When no side is asserted, those answers stay as they were. Wear restrictions stay on the gear package. The sequences name mobiles and areas. They do not name a command.

## Practice

The [practice guide](practice/README.md) stores the class, the train count, the practice listing, the `gain list` rows, and the room marks. The caller asserts every slot. A read returns that value. No rule in that folder chooses a session, buys an offer, or walks to a room. The train view answers what to practice.

## Personality

The [personality guide](personality/README.md) stores emotional tendency and social proclivity on the `Som-Personality` linked from the player's situation. `som-connection-form` names how a bond is formed. `som-connection-manner` names the emotional manner of that act. `som-join-likelihood` is `often`, `rarely`, or `never` for taking a role in a clan or guild. `som-role-play` names how the character plays a role. `som-personality-needs-evidence` lists a missing personality link, or a required feature the view does not recognize. Speech bearing, speech manner, and the bond record stay where they are. The answers name no command.

## Fiscal

The [fiscal guide](fiscal/README.md) stores gold, silver, jewelry shops, and gemstones in the player's situation. Silver is the wealth unit, and one gold is 100 silver. `som-wealth-silver` adds the coin total to the worth of carried gemstones. `som-wealth-weight` adds the carried weight of the asserted coin split to the weight of those gemstones. `som-light-gem` names offered gemstones whose shop price is paid in coins and whose purchase leaves a strictly lighter purse. `(:seq)` means the picture is complete and no offer qualifies. Nil means the coins or a carried gemstone are incomplete. `som-fiscal-needs-evidence` lists the gaps. The sequences name gaps and gemstones. They name no command. `som-gear-coins` stays the gear integer. Jewelry shops stay out of `som-known-shop`.

## Class and race

The [class and race guide](class-race/README.md) stores the class frame and the race in the player's situation. `som-class-primary` and `som-race-primary` are both asserted on the race. `(:seq)` means the race has no primary of its own. The train rules read `som-character-race`. They do not read `som-character-class` or `som-class-name`. No rule copies a primary from a table. The service view names the class for pick-lock, heal, and buff. A buff name narrows that class to one spell.

## Train

The [train guide](train/README.md) stores known stats and learned abilities in the player's situation. `som-stat-order` lists stats still short of the maximum the caller asserts, wisdom first, then the class primary, then the race primaries, then the other short stats. `som-skill-order` lists abilities whose done mark is `f` and whose group-only mark is `f`, in caller order. `som-train-order` appends those two sequences. `som-train-choice` raises wisdom and constitution to 18 before any other stat. `som-practice-choice` stays empty until that line is reached, and then it is the skill order. `(:seq)` means that side is complete and nothing remains. Nil means that side is incomplete, and the combined order waits until both sides have an order. The level directive does not read these conclusions.

## Finding a class guild hall

The [class hall package](class-hall/README.md) stores caller-evidenced class/room
memberships on `som-known-hall`. `Som-Class-Hall-View` reads the player's class
and answers matching halls, evidence gaps, a destination, and a conditional route
and next exit. It reuses explored rooms and routes, avoids known foreign or
unresolved guild memberships, and does not infer halls from NPC services.
Membership discovery and observing arrival stay with the caller.
