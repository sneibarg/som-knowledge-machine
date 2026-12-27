# Reasoning

The view computes fraction and pace, then the notch, then the first hunt rule. Pace does not read the notch. The notch reads pace. The directive reads both. No conclusion reads itself.

A stale clock stops the chain. `som-clock-stale` is `t` when `som-clock-kind` differs from `som-kind` or `som-clock-target` differs from `som-target-level`. Pace, notch, met, deadline, score due, checkpoint due, the licensed rule, and the directive are then empty. Fraction may still be computed. The license does not read it.

## Fraction

Experience used is `som-score-page-exp` when that slot has a value, and `som-exp-estimate` otherwise. With neither, the view uses `som-exp-to-level`. A score page sets `som-estimate-overwritten` to `t`.

When `som-exp-span` is greater than `0`, the fraction is `1` minus experience used divided by the span. A span of `0` leaves the fraction empty and records no error. The span reading is `first-reading-counted-as-width` when the span is a positive first reading on this level. A later span is kept as asserted. The view does not rewrite it.

Levels earned are the current level plus the fraction, minus the start level and the start fraction.

## Pace

The sample is ready when elapsed minutes are at least `2` and the score count is at least `2`.

| Situation | Pace |
| --- | --- |
| Clock is stale | empty |
| Budget is missing or `0` | `open` |
| Remaining minutes are `0` or less, and the goal is unmet | `behind` |
| Remaining minutes are `0` or less, and the goal is met | empty |
| Sample is not ready | `sampling` |
| Actual is below needed times `4/5` | `behind` |
| Actual is above needed times `6/5` | `ahead` |
| Otherwise, once the sample is ready | `on` |

Needed is remaining levels divided by remaining minutes, and only when remaining minutes are greater than `0`. Actual is levels earned divided by elapsed minutes, and only when elapsed minutes are greater than `0`. The band edges use those ratios. A value sitting on `4/5` or on `6/5` is `on`.

The used-up unmet case is decided before any quotient. In this port `(4 / 0)` is `999999` and `(0 / 0)` is `1`, so the rule tests remaining minutes first and does not divide. `som-pace-withheld` stays empty.

When the budget is greater than `0`, assert elapsed minutes. The deadline test compares remaining minutes with `0`, and that comparison records an error when elapsed minutes are empty.

## Notch

The ladder is `cautious`, then `steady`, then `bold`. The ceiling is `som-risk-ceiling`.

A score moves the notch as follows.

| Situation | Notch | `som-notch-moved` |
| --- | --- | --- |
| Deadline missed and the goal is unmet | the ceiling | `ceiling` |
| Budget is `0` and this is the first score | the ceiling | `ceiling` |
| Pace is `behind` and the cooldown is `0` | one step up, stopping at the ceiling | `raised`, or `unchanged` when it was already there |
| Pace is `ahead` | one step down, stopping at `cautious` | `dropped`, or `unchanged` at `cautious` |
| Pace is `on`, `open`, or `sampling` | the prior notch | `unchanged` |

A later open-ended score does not raise the notch again. Only the first score on a zero budget jumps to the ceiling.

A death answers `cautious` from `bold`, from `steady`, and from `cautious`. `bold` to `cautious` is two steps. `som-notch-moved` is `dropped`, and `som-cooldown-next` is `30`. A later score keeps that cooldown until the caller has counted it down. While `som-cooldown-steps` is still `30`, a `behind` pace does not raise the notch.

A view keeps the prior notch. It does not apply the one-step pace move a second time. The one exception is a missed deadline whose prior notch is still below the ceiling: the view jumps to the ceiling and `som-notch-moved` is `ceiling`.

## Health, survey, and engage

`som-health-line` is computed only when both `som-max-hit` and `som-hit` have values. Otherwise it is empty. Empty is not `missed`.

| Notch | Missed when |
| --- | --- |
| `cautious` | hit divided by max hit is at most `1/2` |
| `steady` | hit divided by max hit is at most `1/3` |
| `bold` | `som-flee-floor` has a value and hit is at most that floor |

A bold line with a max hit and an empty floor is `clear`. The division sits in the branch that already knows both numbers.

`som-survey-reading` is the first reading whose outlook has no value. A player is included. The seq order is the caller's order.

`som-engage-reading` is the first reading that is a fight for this notch, whose `som-fresh` is `t`, and whose `som-player` is not `t`.

| Outlook | Fight when the notch is |
| --- | --- |
| `safe` | `cautious`, `steady`, or `bold` |
| `even` | `steady` or `bold` |
| `risky` | `bold` |

`fatal`, `unknown`, a missing outlook, and an empty notch are not fights.

`som-exit-allowed` is `t` for `cautious` when pace is `behind` and `som-repop-room` is not `t`. It is `t` for `steady` and `bold` when there is no engage reading and no survey reading. `sampling`, `on`, `ahead`, and `open` do not open a new exit at `cautious`. A used-up unmet budget is `behind`, so a cautious character may take an untried exit when the room is not a repop room.

## Hunt rules

`som-licensed-rule` is the first match. There is no rule 0, and the rule does not return `5` or `6`. The directive is built for every other number except `1` and `14`.

| Rule | When it matches | Role | Attempts |
| --- | --- | --- | --- |
| 1 | Met, and `som-gear-gate` is empty | | No directive. A set gear gate falls through. |
| 2 | Score is due | `survey` | `(:args survey "information / communication" score "")` |
| 3 | Areas are unknown and the score count is greater than `0` | `survey` | `areas`, then `where`, same category, argument `""` |
| 4 | Fighting, and the health line is `missed` | `escape` | `(:args escape combat flee "")` |
| 7 | Not fighting, and the health line is `missed` | `recover` | `(:args recover movement rest "")` |
| 7 | Not fighting, health line `clear`, position `resting` | `recover` | `(:args recover movement stand "")` |
| 8 | A survey reading exists | `survey` | `consider` that reading's name |
| 9 | An engage reading exists | `engage` | `kill` that reading's name |
| 10 | No survey, no engage, exit allowed, and the exit seq is non-empty | `travel` | `som-exploration-attempt`: one `(:args travel movement <direction> "")` per untried exit that is a known allowed movement command, in exit order. `(:seq)` when none are. |
| 11 | No survey, no engage, repop room, and pace is `ahead`, `on`, `open`, or `sampling` | `survey` or `hold` | `look` when the room is stale, otherwise `(:seq)` |
| 12 | Checkpoint is not due, exit is not allowed, the exit seq is non-empty, and rules 8 through 11 missed | `travel` | `som-exploration-attempt`: `recall` when it is a known movement command, then `where` when it is a known information command. |
| 13 | Checkpoint is due | `checkpoint` | `(:args checkpoint other save "")` |
| 14 | Nothing above | | No directive. |

Score due is `t` when the score count is `0`, when `som-score-forced` is `t`, or when `som-score-steps` has reached `som-score-every`. Checkpoint due is `t` when `som-saves` is `0`. A due score is rule 2 and comes before the checkpoint.

Rule 12 sends `som-exploration-attempt`. Both commands known gives `(:args travel movement recall "")` and then `(:args survey "information / communication" where "")`. Only one of them gives that single `:args`. Neither gives `(:seq)`. Those attempts are not added to `save`, and they are not built for the idle view that has no exits. A checkpoint-due view with no earlier hunt is rule 13. The same view after `som-saves` is `1` is rule 14.

Rule 10's argument is `""`. The preference is the direction. The direction is included when that exit's name is a known allowed command whose heading is `movement`. A stored category other than `movement` leaves the exit out. A blank category uses the SUMMARY heading, so `north` is `movement`. When no untried exit is that kind of command, the attempts are `(:seq)` and the directive still exists.

Attempts do not use these preferences: `practice`, `train`, `eat`, `drink`, `follow`, `group`, `kick`, `cast`, `backstab`, `disarm`, `rescue`, `wimpy`, `quit`, `delete`, `murder`, `steal`, `password`, or `!`. Engage is `kill` only.

The category that contains a slash is the string `"information / communication"`. An unquoted slash would divide.

The [level guide](../../../src/resources/som-component-library/level/README.md) has the assertion example and the acceptance cases.

## Absent on purpose

Rules 5 and 6 are the opponent branches in the strategy notes. They are not encoded. `som-opponent-outlook` stays empty, and a missing consider is still rule 8, including while fighting. An idle fighting view with a clear or empty health line, no mobiles, and no exits is rule 14.

The header of `Som-Level-Directive.km` names the four engine rules that have already run: danger at `play.flee_hp`, leave a threat the engine did not engage, stand after a position refusal, and an owed reply. A personality yield is absent here. Re-gearing is a separate gear request; it is not automatically selected by the level hunt. Rules 10 and 12 read the commands stored on the current situation.

## Explored areas

`som-areas-known` is the boolean rule 3 reads. It means the areas listing has been stored. `som-explored` is a different fact: the caller asserts `t` on an area the character has been in.

`som-explored-area` is that subset, in the caller's sequence order. `som-fitting-area` keeps an explored area when `som-level-low` and `som-level-high` both have values and `som-level` sits between them, including the ends. An empty level, an empty bound, or a range that does not contain the level leaves the area out, and the comparison is not attempted.

`som-optimal-area` is one fitting area. The greatest `som-level-low` wins, because that range starts closest to the character and is the content that still counts toward the next level. The same low end breaks by the least `som-level-high`. The same bounds keep the caller's order. The slot is empty when no explored area contains the level.

The choice does not read pace, the notch, or `som-areas-known`. It does not license a directive. Hunt rule 3 is unchanged. The [area guide](../../../src/resources/som-component-library/area/README.md) has the assertion example and the acceptance cases.

## Learned commands

`som-known-command` is one `:seq` on the current situation, in the order bootstrap stored the commands. The view copies that seq onto `som-player-command` when it has a value and is not `(:seq)`. Another situation does not see it.

`som-command-heading` is the stored `som-command-category` when that category has a value and is not `""`. Otherwise it is the SUMMARY heading whose name equals `som-command-name`. The SUMMARY row for `consider` is `"information / communication"`. A stored category wins, including when it differs from the SUMMARY heading. The command name `where` is the string `"where"`, and `delete` is the string `"delete"`.

`som-command-allowed` is `t` when the name has a value and is not `quit`, `"delete"`, `murder`, `steal`, `password`, or `"!"`.

`som-command-goal` is caller-asserted. `explore` and `recover` use `movement`. `survey` uses `"information / communication"`. `escape` and `engage` use `combat`. `look` uses `objects`. `checkpoint` uses `other`. An empty or unknown goal has no category.

`som-command-for-goal` is every allowed command on `som-player-command` whose heading equals that category, in bootstrap order. A stored category `movement` on `kill` includes `kill` in `explore` and leaves it out of `engage`.

`som-exploration-attempt` reads `som-licensed-rule`. It does not read `som-command-goal`, and it does not require `som-optimal-area`. The area those steps serve, when one explored area fits the level, remains `som-optimal-area`. The attempts do not name a path. Every licensed rule other than 10 and 12 leaves the slot empty.

The [command guide](../../../src/resources/som-component-library/command/README.md) has the assertion example and the acceptance cases.

## Exits to a destination

`som-route-exits` is the first path in the order each room lists its exits. The search starts at `som-route-from`. Each room contributes the first exit whose far room is `som-route-to`, or whose far room can continue to it. A direct arrival is that one exit. A longer arrival is that exit followed by the exits from the far room.

An exit back to the room already being searched is skipped. An exit whose far room is not on the situation's `som-explored-room` seq is skipped. An exit with no `som-exit-to` is not a step. The same room at both ends is `(:seq)`, and the walk does not run. When the search runs and rejects every exit, `som-route-found` is `(:seq)` and `som-route-exits` is empty. A missing endpoint, exit sequence, or explored-room sequence leaves both empty.

`som-requires-open` and `som-requires-unlock` stay on the exit. The seq does not insert `open` or `unlock`. After the exits change, the caller asks with a new `Som-Route`. Replacing the room's exit seq uses `now-has`.

## Safe rooms

`som-safe-room` is `t` when the caller knows an explored room is safe, and `f` when the caller knows it is not. The room is known when it sits on `som-explored-room`. `som-safe-room-in-area` keeps the indexed rooms in `som-safe-room-area` whose flag is `t`, in caller order. `som-safe-area` keeps the area of the first such room, then each later new area. An indexed safe room with no `som-room-in-area` is `som-safe-room-needs-evidence`. A room off the index stays out of every sequence. Consider's mark `room` stays on the being. The caller copies that observation onto the room. The path rules do not read the flag. Ask a new `Som-Safe-Room-View` after an index, a flag, or an area link changes.

## Remembered mobile experience sources

The level view first establishes `som-mobile-search-status`. Only an active,
complete, non-stale level goal supports the search. `som-experience-mobile`
filters `som-known-mobile` on the current player situation to named, explicitly
classified nonplayers with positive experience observed at the current character
level. `som-mobile-needs-evidence` identifies missing or level-mismatched
observations; zero gain is not an unknown result.

`som-reachable-mobile` uses the player's explored map and `Som-Route` from
`som-mobile-search-from` to each source's last-known room. `som-mobile-target`
keeps the greatest observed gain; a tie keeps encounter order. This ranks past
yield, not safety, gain per minute, or availability. `som-mobile-destination`
and `som-mobile-route` identify where to look and the exits to get there.
Same-room routes are an empty sequence. An absent path is a different outcome.
The [package guide](../../../src/resources/som-component-library/mobile/README.md)
documents contexts, absence, validity, and acceptance examples.

## Aggressive mobiles on a route

`Som-Aggression-View` reads the current player's `som-known-mobile` sequence.
`som-aggressive-mobile` keeps explicit nonplayers whose `som-aggressive` is `t`,
in encounter order. `som-wandering-aggressive` keeps those whose `som-wanders`
is `t`. A known player, a mobile that is not aggressive, and an unset aggression
flag stay out of both sequences.

`som-danger-route` reuses `som-route-exits` from `som-danger-from` to
`som-danger-to`. Both rooms must be on the player's explored-room sequence.
The same room is `(:seq)`. No connection leaves the slot empty. `som-danger-rooms`
is the start room followed by each exit's far room. `som-danger-area` is
the area of every one of those rooms, in that order, including a repeated area.
A room with no `som-room-in-area` leaves the area slot empty.

`som-danger-wanderer` is the wandering aggressives whose `som-wander-area`
includes an area on that route, in encounter order. `(:seq)` means none do.
The slot stays empty when the route is unknown, when a route room has no area,
or when `som-aggression-needs-evidence` names an aggressive mobile whose
classification or wander areas are incomplete. `som-wanders` `f` keeps a mobile
out of the wanderer sequence even when its last room is on the route. Open and
unlock flags stay on the exits. After wander areas, room areas, or exits change,
the caller asks with a new `Som-Aggression-View`. The regear planner does not
read this conclusion.

## Conditional re-gearing

One current confirmed equipment/purse snapshot and an explicit wanted loadout
support a bounded backward acquisition strategy. Carried usable gear can be
equipped directly. Other pieces require an available, permitted, assessed
source. Mobile sources require known loot and an equipment-prerequisite model
qualified by character level and acquisition risk; seeing worn gear is not
that evidence. Player sightings are never acquisition sources.

Each choice first satisfies its gear prerequisites, reserving its purchase cost
and the caller's coin reserve. It then routes from the resulting projected room,
acquires the piece, equips it with slot replacement, and finishes the wanted
loadout. Shared owned prerequisites are reused. All purchases debit the same
projected purse. Re-equipping preserves carried ownership. Circular unowned
requirements are rejected and a transition budget bounds recursion.

Among supported complete choices, coin cost ranks first, then transition count,
then source order. A chosen prerequisite history is not exhaustively recombined
with every alternative continuation. No supported strategy under this policy
therefore does not prove impossibility or global optimality. The
[gear guide](../../../src/resources/som-component-library/gear/README.md)
specifies outcome meanings, assumptions, fresh requests after death and refusal,
and the separation of projections from observations.

## Food and drink sources

`Som-Provision-View` reads the current player's `som-known-food`, `som-known-drink`, and `som-known-shop` sequences. Hunger and thirst stay with the caller. The view records sources only.

`som-open-shop` keeps each indexed shop that has `som-shop-room`. When `som-shop-keeper` is unset, that room is enough. When the keeper is set, the keeper has a name, `som-consider-mark` `shopkeeper`, a type of `shopkeeper` or unset, and a place on `som-known-npc`. `som-food-supply` keeps each indexed food whose `som-supply-shop` is a member of `som-open-shop`. `som-drink-supply` keeps a drink with `som-drink-means` `buy` under that same shop test. It keeps a drink with `som-drink-means` `fill` when `som-fountain-room` is set, `som-drink-vessel` is a name other than `""`, and some open shop lists that name in `som-shop-vessel`. Both results follow caller index order and include every match. A waterskin is the container string `"waterskin"` on the shop. The fountain is `som-fountain-room` on the drink.

`(:seq)` means none of the indexed sources of that kind are complete, or that index is missing or empty. A missing shop index makes both supplies `(:seq)`. A complete source stays in its supply when another indexed record is incomplete. `som-provision-needs-evidence` appends the foods absent from the food supply, the drinks absent from the drink supply, and the indexed shops absent from `som-open-shop`. Membership against an empty supply uses the empty-sequence test first, so the rule does not walk `(:seq)`.

The rules do not rank the sources and do not search a route. They do not emit `buy`, `fill`, or use. A healer, a trainer, a practitioner, a changer, a pet, a charmed creature, and a kill verdict do not keep a shop. After an index, a container sequence, a keeper, or an NPC fact changes, the caller asks a new `Som-Provision-View`. The [provision guide](../../../src/resources/som-component-library/provision/README.md) has the assertion example and the acceptance cases.

## Listed goods

`Som-Shop-View` reads `som-known-trade` and `som-known-offer`. `som-item-offer` keeps the priced lines whose name equals `som-sought-name`, and whose shop equals `som-sought-shop` when that slot is set. `som-item-shop` keeps the open shops that sell that name. `som-shops-of-trade` keeps the open shops whose `som-shop-trade` contains `som-sought-trade`. `(:seq)` means none. Empty means the question is incomplete, the sought name is `""`, or the named shop is not indexed. A list page asserts pet and leaves the other trades for the caller. The rules do not emit `list` or `buy`. After an index, an offer, a trade, a room, or a keeper changes, the caller asks a new `Som-Shop-View`. The [trade guide](../../../src/resources/som-component-library/trade/README.md) has the contracts.

## Other players

`Som-Social-View` reads `som-known-player`, `som-explored-room`, `som-hostile-count`, `som-trust-mark`, and `som-safe-room`. It does not read the attempt frames. `som-hostile-count` is the number of `Som-Murder-Attempt` frames on `som-player-attempt`. `som-attempt-at` is the date-time of that occurrence. The caller posts one inference case per attempt. The social guide describes that request. `som-room-stance` is `stand` when the count is 1, `attack` when it is 2, and `leave` when it is 3 or more. That answer requires a known unsafe room, an indexed player, a nonempty name, a nonnegative count, and the mark `untrustworthy`. A known safe room is `(:seq)`. `trusted` or `uncertain` in an unsafe room is `(:seq)`. `untrustworthy` with a count below 1 is empty. Unknown safety is empty. A missing fact is empty.

`som-social-gap` lists, in index order, an indexed player missing a name, a nonnegative count, or a mark, and an indexed player marked `untrustworthy` with a count below 1. It then lists the asked room when that room is explored and `som-safe-room` is unset. `(:seq)` means both indexes are present and nothing is missing. A missing index is empty. The rules do not emit `leave`, `attack`, or `stand`. Path rules do not read the mark. After an index, a count, a mark, or a room flag changes, the caller asks a new `Som-Social-View`. The [social guide](../../../src/resources/som-component-library/social/README.md) has the contracts.

## Alignment

`Som-Alignment-View` reads `som-alignment-choice` on the current player. When that slot is empty it reads `som-alignment-side` of `som-score-alignment`. The confirmed gear state's `som-alignment-side` is not read. Empty means `som-excluded-mobile` and `som-excluded-area` are `(:seq)`, `som-aligned-area` is `som-fitting-area`, and the mobile and gear selections are unchanged.

When the mobile integer and the score integer both have values, the cost follows the server's alignment change. Let the difference be the mobile integer minus the score integer. Good excludes a difference greater than or equal to -500. Evil excludes a difference less than or equal to 500. A positive neutral score excludes a difference less than -500. A negative neutral score excludes a difference greater than 500. A score of 0 excludes a difference past 500 in either direction. The rules do not compute the size of the change and do not encode an experience award.

When either integer is missing and `som-mobile-side` has a value, good excludes good, evil excludes evil, and neutral excludes good and evil. When neither the integer nor the side is known, the mobile is excluded and `som-alignment-needs-evidence` lists it. `som-player` `t` and `som-no-align` `t` stay out of both sequences. Membership against `(:seq)` uses the empty-sequence test first.

`som-excluded-area` walks the projection's areas. An area is included when at least one indexed nonplayer has a last room in that area and every such nonplayer is excluded. A mixed area stays out of the sequence. `som-optimal-area` then applies the existing greatest-low, least-high, caller-order ranking to `som-aligned-area`. An empty aligned sequence leaves the optimal area empty.

`som-reachable-mobile` tests membership in `som-excluded-mobile` before it builds a route. `som-experience-mobile` is not filtered. The mobile branch of gear eligibility uses the same membership test. Room, shop, and corpse branches do not. A fresh `Som-Alignment-View` is created for each of those questions, so the answer is not cached on the mobile. The view that was already read keeps its previous sequence. The [alignment guide](../../../src/resources/som-component-library/alignment/README.md) has the assertion example and the acceptance cases.

## Practice facts

The practice package stores the class, the train count, the listing, the gain rows, and the room marks. The caller asserts every slot. A read returns that value. No rule chooses a session. The level directive does not read these frames. `som-class-name` stays unread by the personality view. The train view reads `Som-Learned-Ability` through `som-known-ability`. It does not read the practice state, the gain rows, or the room marks. The [practice guide](../../../src/resources/som-component-library/practice/README.md) has the assertion example.

## Personality

`Som-Personality-View` reads `som-character-personality` on the current player. The features sit on that `Som-Personality`. `som-emotional-tendency` is `joy`, `anger`, `fear`, or `calm`. `som-social-proclivity` is `friendly` or `using`. `som-personality-company`, when set to `solo`, `civil`, or `companion`, narrows connection and joining. An empty company is its own case. A company value outside those three words leaves the two conclusions that read it empty. `som-personality-name`, `som-bearing`, and `som-manner` are not read. `som-class-name` is not read. The bond's standing is not written.

`som-connection-form` is `accompany`, `greet`, `receive`, or `offer` for a friendly proclivity, and `enlist`, `bargain`, `extract`, or `trade` for a using proclivity, in the company order companion, civil, solo, and empty. `som-connection-manner` is `happily`, `heated`, `wary`, or `politely` from the tendency. The first and the last of those manner words are the component library's `*happily` and `*politely`.

`som-join-likelihood` starts from proclivity and company, then shifts along `never`, `rarely`, `often`. Those three words are the component library's frequency constants. Companion starts at `often`. Civil and friendly, an empty company and friendly, and solo and using start at `rarely`. Civil and using, and an empty company and using, start at `often`. Solo and friendly starts at `never`. Joy moves `rarely` to `often` and leaves `never` in place. Anger and fear move `often` to `rarely` and `rarely` to `never`. Calm leaves the base in place. An empty tendency leaves the likelihood empty. `never` is the supported refusal.

`som-role-play` crosses the four tendencies with the two proclivities: `generous`, `charming`, `staunch`, `commanding`, `sheltering`, `indirect`, `even-handed`, and `calculated`. Company does not change it.

`som-personality-needs-evidence` is `(:seq personality)` when the link is missing. Otherwise it appends `social-proclivity` when that feature is missing or unrecognized, then `emotional-tendency` on the same test. `(:seq)` means both required features are recognized. After a feature, the company axis, or the link changes, the caller asks a new `Som-Personality-View`. The view already read keeps its previous answer. The [personality guide](../../../src/resources/som-component-library/personality/README.md) has the assertion example and the acceptance cases.

## Fiscal

Silver is the unit of wealth. One gold is 100 silver. That rate is a rule constant. `som-coin-silver` is the gold count times 100, plus the silver count. Both counts must be present and nonnegative. `som-wealth-silver` adds `som-held-worth`. A carried gemstone counts its `som-gem-worth`. An offer does not.

`som-coin-weight` uses the asserted split, not a normalized purse. The carried weight is the quotient of the silver count divided by 10, plus the quotient of twice the gold count divided by 5. Knowledge Machine `/` is an exact ratio, so those quotients are `Som-Floor`. The bit starts at 1048576 and the largest quotient is 2097151. The twenty-one steps from that bit are written in one frame. A recursive frame for that start bit crosses the goal-stack ceiling of 400 once a purse is built inside another rule. A smaller bit still takes one step and recurses, and the bit stops at 1 so it is not divided. Callers use the divisors 10, 5, and 100. A quotient above 2097151 saturates. That bound is not tested.

A purchase pays the shop price in coins. Held gemstones are not spent. `Som-Purse` divides the silver that remains by 100. The quotient is the gold left, and the remainder is the silver left. The weight of that split uses the same two quotients. Ten silver weigh 1. Five gold weigh 2.

`som-light-gem` keeps an indexed offer when its price is greater than 0, its price is at most the coin silver, the shop is an indexed jewelry shop with a room, and the weight after the purchase is strictly less than `som-wealth-weight`. The weight after the purchase is the purse weight of the coins that remain, plus the weight of gemstones already carried, plus the offer's weight. When the view's fiscal goal has `som-wealth-target`, the silver value after the purchase must meet it. When that goal has `som-weight-ceiling`, the weight after the purchase must fit under it. An empty target or an empty ceiling leaves that test unused. A missing goal leaves both unused. A price of 0 is complete and is left out. An incomplete offer stays out of `som-light-gem` and is named by `som-fiscal-needs-evidence`. It does not hide a lighter offer. An incomplete carried gemstone makes `som-held-worth`, `som-held-weight`, `som-wealth-silver`, `som-wealth-weight`, and `som-light-gem` empty, and the evidence list names that gemstone.

`(:seq)` means the picture is complete and no offer qualifies. Nil means the coins or a carried gemstone are incomplete. The evidence list appends a missing or negative gold count, a missing or negative silver count, incomplete carried gemstones, incomplete offers, and indexed jewelry shops with no room.

The money changer was examined and left out. Its fee is a coin exchange, not a gemstone purchase. Healer payment was examined and left out. The jeweller's profit rate was examined and is not encoded. The caller asserts each gemstone's price, worth, and weight. The rules do not emit `buy` or `give`. `som-gear-coins` stays the gear integer. After a coin count, an index, or a gemstone fact changes, the caller asks a new `Som-Fiscal-View`. The view already read keeps its previous answer. The [fiscal guide](../../../src/resources/som-component-library/fiscal/README.md) has the assertion example and the acceptance cases.

## Class and race

`som-class-primary` and `som-race-primary` are caller facts on `Som-Race`. The class prime is not stored on `Som-Class` and is not read from `som-class-name`. `som-race-primary` `(:seq)` means the race has no primary of its own. An unset race-primary slot is incomplete. The game's class primes are mage intelligence, cleric wisdom, thief dexterity, and warrior strength. The game's race primes are human none, elf intelligence then dexterity, dwarf strength then wisdom then constitution, and giant strength then constitution. Those lists are what the caller asserts. No rule contains the table. `Som-Service-View` names the class for a service: `pick-lock` is `thief`, `heal` is `cleric`, and `buff` is `cleric` then `mage`. `som-buff-name` names one lasting buff, and the class that learns it at the lower level is first. An unknown name is `(:seq)`. A missing name leaves the slot empty. Ask a new view after the name changes. The [class and race guide](../../../src/resources/som-component-library/class-race/README.md) has the assertion example.

## Train

Wisdom is the first stat while `som-stat-current` is less than `som-stat-maximum`. A higher wisdom grants more practice sessions at the next level. That is a rule constant. The practice-per-wisdom table is not encoded. After wisdom, the order is the class primary asserted on the race, when that name is not wisdom and that stat is short, then the race primaries in caller order, skipping wisdom and the class primary, then any other short stat named strength, intelligence, dexterity, or constitution that is not already placed and that matches exactly one known stat. A stat at its maximum is omitted. Wisdom is not repeated from the remainder.

`som-skill-order` keeps indexed abilities whose `som-ability-done` is `f` and whose `som-group-only` is `f`, in caller order. The percent is not a sort key. `som-train-order` appends the stat order and then the skill order. A skill is not placed ahead of a stat that is still short.

`som-train-first` keeps wisdom, then constitution, while the current value is below 18 and below the maximum. Eighteen is the line named by the train help. A maximum below 18 ends that stat once the current value reaches it. `som-train-choice` is that sequence while it names a stat, and `som-stat-order` once the sequence is empty. `som-practice-choice` is empty while the sequence names a stat, and `som-skill-order` once the sequence is empty. The practice help names intelligence as the amount learned per session and does not give it a number, so intelligence stays in the later stat order. `som-train-first-gap` is `(:seq constitution)` when the other stat evidence is complete and constitution is not exactly one known stat.

`som-stat-order` is empty when `som-stat-gap` is not `(:seq)`. `som-skill-order` is empty when `som-skill-gap` is not `(:seq)`. `som-train-order` is empty unless both orders have a value, including `(:seq)`. An incomplete skill does not hide a complete stat order. A missing race link makes the stat gap `(:seq race)` and leaves a complete skill order in place. The combined order waits.

Hit points and mana were examined and left out. They have no maximum. `gain convert`, `gain points`, and buying a skill with trains were examined and left out. The racial maximum table and the class-primary bonus are not encoded. The caller asserts `som-stat-maximum`. After a stat, a primary, an index, or an ability changes, the caller asks a new `Som-Train-View`. The view already read keeps its previous answer. The [train guide](../../../src/resources/som-component-library/train/README.md) has the assertion example and the acceptance cases.

## Considered beings

`som-consider-mark` is the reason consider gave. `shopkeeper` is `The shopkeeper wouldn't like that.` `mota` is `I don't think Mota would approve.` `pet` is the cuddly refusal. `charmed` is `You don't own that monster.` `mobile` is one of the seven kill verdicts. `room` is `Not in this room.` `refused` is `Don't even think about it.` when no reason line was stored. Springs appends that trailer after every safety reason. The trailer is not a second mark.

`som-unattackable` keeps a named being whose mark is `shopkeeper`, `mota`, `pet`, or `charmed`. A missing or clashing type stays in that sequence. `som-attackable` keeps a named being whose mark is `mobile`. `som-npc-needs-evidence` lists a missing name, a mark outside those seven, `room`, `refused`, a `mota` mark without `healer`, `trainer`, `practitioner`, or `changer`, and a mark paired with a different type.

The four services behind `mota` share one sentence because `is_safe` tests `ACT_TRAIN`, `ACT_PRACTICE`, `ACT_IS_HEALER`, and `ACT_IS_CHANGER` with one reply. A shop is tested first, so a keeper who also heals considers as a shopkeeper. The special functions in ROM's `spec_table` were examined and left on the mobile. A kill verdict is their consider result unless a shop or one of those four bits is also set.

`(:seq)` means none, or the index is missing or empty. The level directive, the aggression view, and the mobile choice do not read these sequences. The caller keeps an unattackable being off `som-known-mobile` and off `som-reading`. After an index, a mark, or a type changes, the caller asks a new `Som-Npc-View`. The view already read keeps its previous answer. The [npc guide](../../../src/resources/som-component-library/npc/README.md) has the assertion example and the acceptance cases.

## Finding a class hall

`Som-Class-Hall-View` reads the current player's linked class name and hall
membership index. `som-class-hall` keeps matching memberships with a room.
`som-hall-needs-evidence` keeps incomplete records. `som-hall-excluded-room`
collects rooms with foreign or unresolved indexed memberships. A shared
own/foreign room remains excluded, matching ROM's any-other-class rejection.

`som-hall-reachable` requires indexed explored endpoints and a `Som-Route`
that avoids those rooms at every entry. `som-hall-target` prefers a hall at the
observed origin, then caller order. Destination, route, and next exit follow
that selection. Status distinguishes missing prerequisites from at-hall,
route-known, no-known-hall, and no-known-route. These are conclusions over the
supplied evidence, not a guarantee of current movement success. A fresh view
and root route follow changed evidence; the [hall guide](../../../src/resources/som-component-library/class-hall/README.md)
contains the full contract and example.
