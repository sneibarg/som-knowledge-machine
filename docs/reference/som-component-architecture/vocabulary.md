# Vocabulary

Fifty-eight classes subclass `Thing`. `Som-Agentic-Player` subclasses `Situation`. Thirty-nine relations are `N-to-1` slots whose inverse is declared beside them. The slots this library declares are `*Fluent`. A conclusion is written in one `(every ... has ...)` so two files do not store two values on the same slot. Nine legacy classes remain declarations without behavior of their own; shared gear and alignment fields can support caller assessments and re-gearing. `Som-Alignment` still has no rule of its own. The alignment package reads the creation choice and the score frame. Personality conclusions are on `Som-Personality-View`. Fiscal conclusions are on `Som-Fiscal-View`. Train conclusions are on `Som-Train-View`. The train view reads `Som-Learned-Ability`. Npc conclusions are on `Som-Npc-View`. Safe-room conclusions are on `Som-Safe-Room-View`. Service conclusions are on `Som-Service-View`. Trade conclusions are on `Som-Shop-View`. Social conclusions are on `Som-Social-View`.

This note is the caller-facing list. Every declared frame, including the helper conclusions and every `*-rule` slot, is in [Objects](objects.md).

## Classes

`Som-Agentic-Player` is one agentic player's situation. Assertions and query results for that player stay in it.

| Slot | Who writes it | Meaning |
| --- | --- | --- |
| `som-bootstrap` | Caller | `t` when this player's bootstrap has completed. Empty until then. |

`Som-Level-Goal` is the goal the view is judged against. The [level guide](../../../src/resources/som-component-library/level/README.md) defines the view.

| Slot | Who writes it | Meaning |
| --- | --- | --- |
| `som-kind-in` | Caller, optional | Kind as asserted. Empty means `som-kind` is `level`. |
| `som-kind` | Rule | The goal kind. |
| `som-target-level` | Caller | The level asked for. |
| `som-risk-ceiling` | Caller | The highest notch pace may reach: `cautious`, `steady`, or `bold`. |
| `som-budget-minutes` | Caller | The minute budget. `0` means open-ended. Assert an omitted budget as `0`. |
| `som-score-every-in` | Caller, optional | Cadence as asserted. Empty means `som-score-every` is `15`. |
| `som-score-every` | Rule | Steps between scores. |

`Som-Progress-Projection` is the clock and the room, copied in by the caller for this event. Numbers the rules compare are present. A counter that has not started is `0`. These slots may be empty: `som-gear-gate`, `som-max-hit`, `som-hit`, `som-score-page-exp`, `som-exp-estimate`, `som-position`, `som-flee-floor`, and `som-opponent-outlook`.

| Slot | Meaning |
| --- | --- |
| `som-event` | `score`, `death`, or `view`. |
| `som-clock-kind` | Kind stored on the clock. A mismatch with `som-kind` makes the clock stale. |
| `som-clock-target` | Target stored on the clock. A mismatch with `som-target-level` makes the clock stale. |
| `som-start-level` | Level on the first score. |
| `som-start-fraction` | Fraction on the first score. |
| `som-level` | Level on the latest score. |
| `som-exp-to-level` | Experience still to level on the latest score page. |
| `som-exp-span` | Experience span taken from the first score on this level. `0` means the span is unknown. |
| `som-exp-estimate` | Experience to level after a receive line, before the next score. |
| `som-score-page-exp` | Experience to level on a score page. When set, it replaces the estimate. |
| `som-elapsed-minutes` | Minutes since the first score. |
| `som-score-count` | Scores already folded into this projection. |
| `som-first-score` | `t` when this score is the first one on the clock. |
| `som-prior-notch` | Notch stored before this event. |
| `som-cooldown-steps` | Cooldown steps still stored. A death stores `30` on `som-cooldown-next`. |
| `som-saves` | Checkpoints stored on this level. `0` means a checkpoint is due. |
| `som-score-steps` | Steps since the last score. The caller stores `0` after a score is folded in. |
| `som-score-forced` | `t` when the engine marked a score due, as after a fight. |
| `som-met-in` | `t` when met was already stored. |
| `som-deadline-in` | `t` when a missed deadline was already stored. |
| `som-max-hit` | Max hit on the latest score, when that page printed it. |
| `som-hit` | Hit points the engine is using for this step. |
| `som-position` | Position word on the latest score, such as `resting`. |
| `som-areas-known` | Any value means at least one area record is stored. Omit the slot when none are. |
| `som-fighting` | `t` when the engine says the character is fighting. |
| `som-opponent-outlook` | Left empty. No rule reads it. |
| `som-repop-room` | `t` when the engine has seen a kill in this room. |
| `som-room-stale` | `t` when the session room record needs another look. |
| `som-gear-gate` | Gear gate the engine copied, or empty. Rule 1 is the only reader. |
| `som-flee-floor` | `play.flee_hp` as copied by the engine. Empty means the bold health line is not applied. |
| `som-untried-exits` | A `:seq` of direction symbols this process has not taken. `(:seq)` means none. |
| `som-reading` | A `:seq` of `Som-Mobile-Reading` instances, already ordered by the caller. |

`Som-Mobile-Reading` is one mobile on that seq.

| Slot | Meaning |
| --- | --- |
| `som-mobile-name` | Symbol the attempt will name. |
| `som-outlook` | `safe`, `even`, `risky`, `fatal`, `unknown`, or empty. Empty means the consider has not been taken. |
| `som-fresh` | `t` when the consider was taken in this room during this visit. |
| `som-player` | `t` when the engine says this is a player. |

`Som-Goal-View` joins one goal and one projection. Its other slots are conclusions, except `som-command-goal`, which the caller asserts when asking which commands serve a goal. Read the conclusions. Do not assert them.

`Som-Level-Directive` is created only for a real license. Its slots are `som-directive-role`, `som-allow-social`, and `som-attempts`. `som-allow-social` is the symbol `no`.

## Relations

| Forward | Inverse | Gloss |
| --- | --- | --- |
| `som-goal` | `som-goal-of` | is judged against / is the goal of |
| `som-progress` | `som-progress-of` | is drawn from / is the progress of |
| `som-reading` | `som-reading-of` | includes the reading / is a reading on |
| `som-licensed-directive` | `som-licensed-directive-of` | is licensed as / is the directive of |
| `som-area` | `som-area-of` | includes the area / is an area on |
| `som-known-command` | `som-known-command-of` | includes the command learned at bootstrap / is a command known to |
| `som-explored-room` | `som-explored-room-of` | includes the explored room / is a room known to |
| `som-room-exit` | `som-room-exit-of` | includes the exit / is an exit from |

`som-reading` holds one `:seq`. The readings are members of that seq, not several values of the slot. `som-area` holds one `:seq` the same way. The file is `som-known-area.km`. `som-known-command` holds one `:seq` on the player's situation, in bootstrap order. The file is `som-player-command.km`. `som-explored-room` holds one `:seq` on the player's situation, in the order the caller asserted the rooms. The file is `som-player-room.km`. `som-room-exit` holds one `:seq` on the explored room, in the order the room listed them. The file is `som-explored-exit.km`.

## Conclusions worth reading

| Slot | Answer |
| --- | --- |
| `som-fraction` | Fraction through the level, a ratio. Empty when the span is `0`. |
| `som-levels-earned` | Levels earned since the clock started. |
| `som-pace` | `sampling`, `behind`, `on`, `ahead`, or `open`. Empty when the clock is stale, or when the budget is used up and the goal is already met. |
| `som-notch` | `cautious`, `steady`, or `bold` after this event. Empty when the clock is stale. |
| `som-notch-moved` | `raised`, `dropped`, `ceiling`, or `unchanged`. A death reports `dropped`. |
| `som-cooldown-next` | Cooldown to store. A death answers `30`. Any other event answers the cooldown that was asserted. |
| `som-met` | `t` when a score has shown the target level or higher, or when `som-met-in` is `t`. |
| `som-deadline-missed` | `t` when a positive budget has run out and the goal is unmet. |
| `som-score-due` | `t` when a score should be taken. |
| `som-checkpoint-due` | `t` when this level has no checkpoint yet. |
| `som-clock-stale` | `t` when the stored kind or target differs from the goal. |
| `som-licensed-rule` | The first matching hunt rule, `1` through `14`, skipping `5` and `6`. Empty when the clock is stale. |
| `som-licensed-directive` | One `Som-Level-Directive`, or empty for rule `1`, rule `14`, and a stale clock. |
| `som-explored-area` | The `:seq` of areas on the projection whose `som-explored` is `t`, in the caller's order. Empty when none are. |
| `som-fitting-area` | Explored areas whose level range contains `som-level`. Empty when the level is empty or none fit. |
| `som-optimal-area` | The fitting area with the greatest `som-level-low`, then the least `som-level-high`, then the caller's order. Empty when none fit. |
| `som-command-heading` | The stored category, or the SUMMARY heading when the category is blank. |
| `som-command-for-goal` | The allowed known commands whose heading is the category for `som-command-goal`, in bootstrap order. Empty when the goal is empty or unknown. |
| `som-exploration-attempt` | The attempts hunt rule 10 or 12 sends from the known commands. Empty for every other rule. |
| `som-route-exits` | The `:seq` of exits to take from `som-route-from` to `som-route-to`, in the order to take them. `(:seq)` when the two rooms are the same. Empty when no connection is known. |

`som-pace-withheld` is declared and its rule does not fire. A used-up unmet budget is `behind`.

## Som-Area

The caller asserts one area. `som-explored` is `t` when this character has been there. Empty means the area was listed and not explored. `som-level-low` and `som-level-high` are the two ends of a range such as `1-5`. The [area guide](../../../src/resources/som-component-library/area/README.md) defines the choice.

| Slot | Who writes it | Meaning |
| --- | --- | --- |
| `som-area-name` | Caller | The area name. |
| `som-area-author` | Caller, optional | The author the areas listing printed. |
| `som-level-low` | Caller | The low end of the range. |
| `som-level-high` | Caller | The high end of the range. |
| `som-explored` | Caller | `t` when the character has been in this area. |

## Som-Known-Command

The caller asserts one command inside the player's situation. `som-command-category` and `som-command-help` may be empty. A blank category leaves the heading to the SUMMARY row for that name. `where` and `delete` are the strings `"where"` and `"delete"`. The [command guide](../../../src/resources/som-component-library/command/README.md) defines the choice.

| Slot | Who writes it | Meaning |
| --- | --- | --- |
| `som-command-name` | Caller | The command name. |
| `som-command-category` | Caller, optional | The category bootstrap stored. Empty uses the SUMMARY heading. |
| `som-command-help` | Caller, optional | The stored help text. |
| `som-command-heading` | Rule | The category this command serves. |
| `som-command-allowed` | Rule | `t` when the catalog may return this command. |

`som-command-goal` on the view is one of `explore`, `recover`, `survey`, `escape`, `engage`, `look`, or `checkpoint`. `explore` and `recover` use `movement`. `survey` uses `"information / communication"`. `escape` and `engage` use `combat`. `look` uses `objects`. `checkpoint` uses `other`.

## Explored rooms

The caller asserts each room the character has been in, and the directions that room allows. `som-explored-room` on the current situation is one `:seq` of those rooms. `som-room-exit` on a room is one `:seq` of its exits, in the order the room listed them.

| Slot | Who writes it | Meaning |
| --- | --- | --- |
| `som-place-name` | Caller | The name of the explored room. |
| `som-safe-room` | Caller | `t` when this room is known to be safe. `f` when it is known not to be. Empty when unknown. |
| `som-exit-direction` | Caller | The direction this exit allows. |
| `som-exit-to` | Caller | The explored room this direction enters. Empty when the far room is unknown. |
| `som-requires-open` | Caller | `t` when the door must be opened. Empty means that step is not required. |
| `som-requires-unlock` | Caller | `t` when the door must be unlocked. Empty means that step is not required. |

A locked door has both flags. A closed door has the open flag.

`som-route-from` and `som-route-to` are the two rooms the caller asks about. `som-route-exits` is the `:seq` of exits to take, in that order. The same room at both ends is `(:seq)`. No known connection leaves the slot empty. An exit that must be opened or unlocked stays in the seq. The conclusion does not add a command for either flag.

`Som-Safe-Room-View` reads `som-safe-room` and `som-room-in-area` on `som-explored-room`. `som-safe-room-area` is the area whose rooms are asked. `som-safe-room-in-area` is those indexed rooms whose flag is `t`, in caller order. `som-safe-area` is each area named by such a room, once, in the order of the first such room. `som-safe-room-needs-evidence` is an indexed safe room that names no area. `(:seq)` means none. Nil on the room list means no area was asked. A room off the index stays out. Ask a new view after an index, a flag, or an area link changes.

## Skeletons

These classes subclass `Thing`. The caller may assert them. The train view reads `Som-Learned-Ability` through `som-known-ability`. No conclusion reads the other classes in this list, and none of them has a rule. The [practice guide](../../../src/resources/som-component-library/practice/README.md) stores the practice listing, the gain rows, and the room marks.

| Class | Slots |
| --- | --- |
| `Som-Social-Connection` | `som-bond-name`, `som-standing`, `som-pending`, `som-pending-text`, `som-last-utterance`, `som-turns`, `som-last-room`, `som-bond-company` |
| `Som-Gear-Piece` | `som-short`, `som-keyword`, `som-location`, `som-worn-slot`, `som-slot-index`, `som-holder`, `som-look-result`, `som-description`, `som-comparison`, `som-compared-to`, `som-enchant`, `som-gear-kind`, `som-weapon-type`, `som-wield-band`, `som-object-level`, `som-level-block`, `som-alignment-known`, `som-alignment-block`, `som-rejects` |
| `Som-Gear-Report` | `som-speaker`, `som-report-text`, `som-claim`, `som-reported-type` |
| `Som-Weapon-Skill` | `som-weapon-skill-name`, `som-weapon-percent` |
| `Som-Gear-Goal` | `som-gear-action`, `som-gear-risk`, `som-gear-met`, `som-practices-left`. The slot it replaces is `som-worn-slot`. |
| `Som-Learned-Ability` | `som-ability-name`, `som-ability-percent`, `som-ability-done`, `som-group-only` |
| `Som-Practice-State` | `som-class-name`, `som-trains`, `som-listing-stale`, `som-offers-stale` |
| `Som-Gain-Offer` | `som-offer-name`, `som-offer-kind`, `som-offer-cost` |
| `Som-Practice-Room` | `som-room-name`, `som-practice-mark`, `som-gain-mark` |
| `Som-Alignment` | `som-alignment-word`, `som-alignment-integer`, `som-alignment-side` |

## Remembered mobiles

`Som-Mobile` is one encounter record in the player's situation. Its caller inputs
are `som-mobile-name` (shared with readings), `som-player` (`f` for an identified
nonplayer), `som-mobile-experience`, `som-mobile-experience-level` (character
level), and `som-mobile-last-room`. `som-known-mobile` is one ordered sequence
on the player situation; replace it with `now-has` when the index changes.

The view accepts `som-mobile-search-from`, an explored room. Its public
conclusions are `som-mobile-search-status`, `som-experience-mobile`,
`som-mobile-needs-evidence`, `som-reachable-mobile`, `som-mobile-target`,
`som-mobile-destination`, and `som-mobile-route`. All added slots are fluent.

`som-aggressive` is `t` when the mobile is known to be aggressive and `f` when
it is known not to be. `som-wanders` is `t` when it wanders and `f` when it is
known to stay. An unset flag is unknown. `som-wander-area` is the ordered
sequence of areas that mobile wanders. `som-room-in-area` is the one area of an
explored room, declared in `route/som-room-area.km`.

`Som-Aggression-View` accepts `som-danger-from` and `som-danger-to`. Its public
conclusions are `som-aggressive-mobile`, `som-wandering-aggressive`,
`som-aggression-needs-evidence`, `som-danger-route`, `som-danger-area`, and
`som-danger-wanderer`. The [package guide](../../../src/resources/som-component-library/mobile/README.md)
defines their contracts and examples.

## Gear observations and re-gearing

`Som-Gear-Piece` adds `som-gear-usable`; the existing slot/index, level, and
alignment fields constrain proposed equipping. `Som-Gear-Goal` adds
`som-gear-wanted`, a sequence of desired worn pieces, and accepts `regear`
alongside replace and legacy enchant intentions. Its stored met flag remains
caller-owned. `Som-Gear-Source` holds one room, shop, corpse, mobile, or player
sighting; `som-known-gear-source` indexes those observations on the player.
`som-gear-state` selects the player's current confirmed `Som-Gear-State`.

`Som-Regear-Request` accepts `som-regear-goal`, `som-regear-start`, and optional
limit/reserve overrides. It returns status, strategy, next step, projected final
state, cost, and observation context. `Som-Gear-Projection`, `Som-Gear-Step`,
`Som-Regear-Task`, and `Som-Regear-Choice` hold predictions, proposals, and
planning dependencies. All new slots are fluent. The [gear guide](../../../src/resources/som-component-library/gear/README.md)
defines typed inputs, all public conclusion contracts, and execution limits.

## Food and drink sources

Hunger and thirst stay with the caller. The caller asserts known shops, foods, and drinks. There is no hunger slot and no thirst slot.

`Som-Provision-Shop` holds `som-shop-name`, `som-shop-room`, `som-shop-vessel`, and `som-shop-keeper`. The keeper, when set, is an indexed `Som-Npc` whose consider mark is `shopkeeper`. The vessel slot is one sequence of container-name strings. Unset and `(:seq)` sell no known container. `Som-Food-Source` holds `som-food-name` and `som-supply-shop`. `Som-Drink-Source` holds `som-drink-name`, `som-drink-means` (`buy` or `fill`), `som-drink-vessel` (one string), and `som-fountain-room`.

`som-known-shop`, `som-known-food`, and `som-known-drink` are ordered sequences on the player situation. Replace each one with `now-has`.

`Som-Provision-View` answers `som-open-shop`, `som-food-supply`, `som-drink-supply`, and `som-provision-needs-evidence`. A food is complete when its shop is open. A bought drink uses the same shop test. A filled drink needs a fountain room, a container name other than `""`, and an open shop whose vessel sequence contains that name. An open shop has a room, and a named keeper is a shopkeeper. The [provision guide](../../../src/resources/som-component-library/provision/README.md) defines the contracts and the waterskin example.

## Listed goods

The caller asserts `som-shop-trade` on a `Som-Trade-Shop` for magic, weapon, armor, boat, and general. A pet list asserts `pet`. An item list leaves the trade unset. `Som-Shop-Offer` holds the listed name, level, price, and count. The count is a number, or `unlimited` when the line shows none. `som-known-trade` and `som-known-offer` are ordered sequences on the player situation. Replace each one with `now-has`.

`Som-Shop-View` answers `som-item-offer`, `som-item-shop`, `som-shops-of-trade`, and `som-trade-gap`. Set `som-sought-name` to the listed short description. Set `som-sought-shop` when the search is one shop. Set `som-sought-trade` when the search is one trade. The [trade guide](../../../src/resources/som-component-library/trade/README.md) defines the contracts.

## Other players

The caller asserts `som-other-name`, `som-hostile-count`, and `som-trust-mark` on each `Som-Other-Player`. The count is how many `Som-Murder-Attempt` frames are on `som-player-attempt`. Each attempt's `som-attempt-at` is the date-time of that occurrence. The mark is `trusted`, `uncertain`, or `untrustworthy`. Unset means inference has not answered. `som-known-player` is the ordered sequence of player frames. Replace it with `now-has`.

`Som-Social-View` answers `som-room-stance` and `som-social-gap`. Set `som-social-room` to the explored room and `som-entered-player` to the other player. The [social guide](../../../src/resources/som-component-library/social/README.md) defines the contracts.

## Considered beings

The caller asserts `som-npc-name`, `som-consider-mark`, and, for the Mota line, `som-npc-type` on each `Som-Npc`. `som-known-npc` is the ordered sequence of those frames. Replace it with `now-has`.

`som-consider-mark` is `shopkeeper`, `mota`, `pet`, `charmed`, `mobile`, `room`, or `refused`. `som-npc-type` is `shopkeeper`, `healer`, `trainer`, `practitioner`, `changer`, `pet`, or `charmed`. `mota` is the consider sentence shared by a healer, a trainer, a practitioner, and a changer.

`Som-Npc-View` answers `som-unattackable`, `som-attackable`, and `som-npc-needs-evidence`. The [npc guide](../../../src/resources/som-component-library/npc/README.md) defines the contracts.

## Alignment

The caller asserts `som-alignment-choice` (`good`, `neutral`, or `evil`) at bootstrap. `som-score-alignment` links the player to one `Som-Alignment`. The word, the integer, and the side stay on that frame. The caller asserts the side. Replace the link with `now-has`.

`som-mobile-side`, `som-mobile-alignment`, and `som-no-align` are evidence on `Som-Mobile`. `som-no-align` `t` means a defeat does not change alignment.

`Som-Alignment-View` answers `som-maintained-side`, `som-excluded-mobile`, and `som-alignment-needs-evidence`. `som-excluded-area` and `som-aligned-area` are on `Som-Goal-View`. The creation choice wins over the score side. When both integers are known, the direction is the server's alignment change across a gap of 500. Otherwise the side symbol is used. A mobile with neither fact is excluded and listed for evidence. The [alignment guide](../../../src/resources/som-component-library/alignment/README.md) defines the contracts.

## Personality

The caller asserts `som-emotional-tendency` (`joy`, `anger`, `fear`, or `calm`) and `som-social-proclivity` (`friendly` or `using`) on one `Som-Personality`. `som-character-personality` links the player to that frame. `som-personality-company` may be `solo`, `civil`, or `companion`. An empty company is its own case. `som-personality-name`, `som-bearing`, and `som-manner` stay on the frame for the speech disposition.

`Som-Personality-View` answers `som-connection-form`, `som-connection-manner`, `som-join-likelihood`, `som-role-play`, and `som-personality-needs-evidence`. The [personality guide](../../../src/resources/som-component-library/personality/README.md) defines the contracts.

## Fiscal

The caller asserts `som-gold` and `som-silver` on the player situation. One gold is 100 silver. `som-known-jeweler` is the ordered sequence of `Som-Jewel-Shop`. A jewelry shop reuses `som-shop-name` and `som-shop-room` and is not a member of `som-known-shop`. `som-known-gem` is the ordered sequence of `Som-Gemstone`. `som-gem-shop` points an offer at the shop that sells it. `som-gem-held` `t` means the gemstone is carried. `som-gem-worth`, `som-gem-weight`, and `som-gem-price` are the caller's numbers. `som-fiscal-goal` may link a `Som-Fiscal-Goal` whose `som-wealth-target` and `som-weight-ceiling` are optional.

`Som-Fiscal-View` answers `som-coin-silver`, `som-coin-weight`, `som-held-worth`, `som-held-weight`, `som-wealth-silver`, `som-wealth-weight`, `som-wealth-met`, `som-weight-met`, `som-light-gem`, and `som-fiscal-needs-evidence`. The [fiscal guide](../../../src/resources/som-component-library/fiscal/README.md) defines the contracts.

## Class and race

The caller asserts `som-race-name` (`human`, `elf`, `dwarf`, or `giant`), `som-class-primary`, and `som-race-primary` on one `Som-Race`. `som-race-primary` is one `:seq` in caller order. `(:seq)` means the race has no primary of its own. An unset slot is incomplete. `som-character-class` links the player to a `Som-Class`, which declares no slot. `som-character-race` links the player to the race. The train rules read the race link. They do not read the class link, and they do not read `som-class-name`. `Som-Service-View` answers `som-service-class`: `pick-lock` is `thief`, `heal` is `cleric`, and `buff` is `cleric`, then `mage`. `som-buff-name` narrows a buff to the class that learns that spell first. The [class and race guide](../../../src/resources/som-component-library/class-race/README.md) lists the primes the caller copies.

## Train

The caller asserts `som-stat-name`, `som-stat-current`, and `som-stat-maximum` on each `Som-Stat`. `som-known-stat` is the ordered sequence of those frames. `som-known-ability` is the ordered sequence of `Som-Learned-Ability`. Replace either sequence with `now-has`.

`Som-Train-View` answers `som-stat-gap`, `som-skill-gap`, `som-stat-order`, `som-skill-order`, `som-train-order`, `som-train-needs-evidence`, `som-train-first`, `som-train-choice`, and `som-practice-choice`. Wisdom is first while it is short of its maximum. Wisdom and constitution are raised to 18 before any other stat and before a practice session. The [train guide](../../../src/resources/som-component-library/train/README.md) defines the contracts.

## Class guild halls

`Som-Class-Hall` and `Som-Class-Hall-View` subclass `Thing` in the `class-hall`
package. `som-known-hall` / `som-known-hall-of` is a player-owned sequence of
membership records; `som-hall-room` / `som-hall-room-of` links each record to
its `Som-Explored-Room`. `som-hall-class` names that membership's class.
`som-hall-search-from` is the observed origin on the view. The player class is
the existing `som-character-class` link with `som-class-name` on its target.
All added slots are fluent. The [hall contract](../../../src/resources/som-component-library/class-hall/README.md)
defines absence, status, ordering, evidence, and restrictions. `Som-Route` also
accepts optional `som-route-excluded-room`, a sequence of rooms to avoid entering.
