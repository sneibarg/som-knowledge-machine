# Springs of MUD component architecture

These notes describe the components in `src/resources/som-component-library`. How to load the directory and how to ask one question are in the [library README](../../../src/resources/som-component-library/README.md).

- [Vocabulary](vocabulary.md) lists the classes, the relations, and the slots the caller asserts.
- [Objects](objects.md) names every class, relation, inverse, conclusion, helper, and `*-rule` slot.
- [Reasoning](reasoning.md) lists pace, the notch, the hunt rules that license a directive, the explored-area choice, the commands that serve a goal, the exits to a destination, the known food and drink sources, the listed goods a shop sells, whether to leave, attack, or stand when an untrustworthy player enters an unsafe room, the mobiles and areas excluded to keep an alignment, the personality answers for connection, joining, and role play, the gemstones that lighten carried wealth, the order in which stats and skills are raised, and which considered beings cannot be attacked.

The caller owns the clock. Each query is one score, one death, or one view. The returned knowledge base holds that answer. The next event asserts a fresh projection with the notch, cooldown, and counters the caller stored.

## Conclusion driven development

The general architecture is described in [Conclusion Driven Development](../ConclusionDrivenDevelopment.md). This section describes its application to this component library.

Conclusion driven development builds an inference chain that automation can follow. The caller asserts the facts. A rule reads those facts and writes a conclusion. Automation reads the conclusion and acts. The component that writes the conclusion sits with the components that supply its facts.

`(load-lib)` walks this library recursively. The load path remains `src/resources/som-component-library`. Each folder below is one chain. A folder name differs from every component pathname-name, because a file `Name.km` is probed as the directory `Name/`.

| Folder | What the chain decides | Components |
| --- | --- | --- |
| `situation` | The partition for one player. `som-bootstrap` is asserted here when bootstrap has completed. | `Som-Agentic-Player.km` |
| `level` | Pace, the notch, and the directive for one score, death, or view. | `Som-Level-Goal.km`, `som-goal.km`, `Som-Progress-Projection.km`, `som-progress.km`, `Som-Mobile-Reading.km`, `som-reading.km`, `Som-Goal-View.km`, `Som-Level-Directive.km`, `som-licensed-directive.km`. See the [level guide](../../../src/resources/som-component-library/level/README.md). |
| `area` | The explored area whose range contains the character's level. | `Som-Area.km`, `som-known-area.km`, `Som-Area-Choice.km`. See the [area guide](../../../src/resources/som-component-library/area/README.md). |
| `command` | The known commands that serve a goal, and the exploration attempts hunt rules 10 and 12 send. | `Som-Known-Command.km`, `som-player-command.km`, `Som-Command-Choice.km`. See the [command guide](../../../src/resources/som-component-library/command/README.md). |
| `route` | The exits to take from one explored room to another, and the indexed safe rooms in an area. | `Som-Explored-Room.km`, `Som-Room-Exit.km`, `som-explored-exit.km`, `som-player-room.km`, `som-room-area.km`, `Som-Route.km`, `Som-Safe-Room-View.km` |
| `mobile` | Evidence-backed experience sources, and whether aggressive mobiles wander areas on a named route. | `Som-Mobile.km`, `som-player-mobile.km`, `som-wander-area.km`, `Som-Mobile-Choice.km`, `Som-Aggression-View.km` |
| `alignment` | The side the character keeps, and the mobiles and areas excluded to keep it. | `som-alignment-choice.km`, `som-player-alignment.km`, `som-mobile-align.km`, `Som-Alignment-View.km` |
| `provision` | Known food and drink sources. | `Som-Provision-Shop.km`, `Som-Food-Source.km`, `Som-Drink-Source.km`, `som-supply-shop.km`, `som-player-shop.km`, `som-player-food.km`, `som-player-drink.km`, `Som-Provision-View.km` |
| `gear` | Gear observations and sources, observed equipment, and bounded re-gearing through shops, corpses, rooms, and intermediate mobs. | See the [gear guide](../../../src/resources/som-component-library/gear/README.md). |
| `practice` | The practice listing, the score's train count, the gain rows, and the room marks. The train view reads learned abilities and answers what to practice. This folder still has no rule. | `Som-Learned-Ability.km`, `Som-Practice-State.km`, `Som-Gain-Offer.km`, `Som-Practice-Room.km`. See the [practice guide](../../../src/resources/som-component-library/practice/README.md). |
| `personality` | How a connection is formed, how often a clan or guild role would be taken, and how a role is played. | `Som-Personality.km`, `som-player-personality.km`, `Som-Personality-View.km`, `Som-Social-Connection.km` |
| `fiscal` | Which offered gemstones lower the weight of carried wealth. | `som-player-money.km`, `Som-Jewel-Shop.km`, `som-player-jeweler.km`, `Som-Gemstone.km`, `som-gem-shop.km`, `som-player-gem.km`, `Som-Fiscal-Goal.km`, `som-player-fiscal.km`, `Som-Floor.km`, `Som-Purse.km`, `Som-Fiscal-View.km` |
| `class-hall` | Evidenced class halls and conditional routes avoiding foreign guild rooms. | `Som-Class-Hall.km`, `som-hall-room.km`, `som-player-hall.km`, `Som-Class-Hall-View.km`. See the [hall guide](../../../src/resources/som-component-library/class-hall/README.md). |
| `class-race` | The class and the race. Both primary lists are asserted on the race. The service view names the class for pick-lock, heal, and buff. | `Som-Class.km`, `Som-Race.km`, `som-player-race.km`, `Som-Service-View.km`. See the [class and race guide](../../../src/resources/som-component-library/class-race/README.md). |
| `train` | The order in which stats and skills are raised. Wisdom and constitution come first, to 18. | `Som-Stat.km`, `som-player-train.km`, `Som-Train-View.km`. See the [train guide](../../../src/resources/som-component-library/train/README.md). |
| `npc` | Which considered beings cannot be attacked, and which consider says are mobiles. | `Som-Npc.km`, `som-player-npc.km`, `Som-Npc-View.km`. See the [npc guide](../../../src/resources/som-component-library/npc/README.md). |
| `trade` | Which open shop sells a named good, and which open shops sell one trade. | `Som-Trade-Shop.km`, `som-player-trade.km`, `Som-Shop-Offer.km`, `som-player-offer.km`, `Som-Shop-View.km`. See the [trade guide](../../../src/resources/som-component-library/trade/README.md). |
| `social` | Whether to leave, attack, or stand when an untrustworthy player enters a room known to be unsafe. | `Som-Other-Player.km`, `som-known-player.km`, `Som-Murder-Attempt.km`, `som-player-attempt.km`, `Som-Social-View.km`. See the [social guide](../../../src/resources/som-component-library/social/README.md). |

A later chain reads a conclusion an earlier chain wrote.

- Rules 10 and 12 are written in `level/Som-Level-Directive.km`. Their attempts are `(the som-exploration-attempt of Self)`. That slot is written in `command/Som-Command-Choice.km` from the commands stored on the current situation.
- `som-optimal-area` is written in `area/Som-Area-Choice.km`. The exploration attempts do not read it. When one explored area fits the level, that conclusion remains the area those steps serve.
- `som-known-command` is held by the player's situation and declared in `command/som-player-command.km`. `som-area` is held by the projection and declared in `area/som-known-area.km`.
- `som-route-exits` is the conclusion of the route chain, written in `route/Som-Route.km`. It is the `:seq` of exits to take from one explored room to another. `som-requires-open` and `som-requires-unlock` stay on the exits in that seq.
- `som-danger-wanderer` is written in `mobile/Som-Aggression-View.km`. It reads `som-route-exits` and `som-room-in-area`. The regear planner does not read it.
- `som-food-supply` and `som-drink-supply` are written in `provision/Som-Provision-View.km`. The level, route, mobile, and gear chains do not read them.
- `som-excluded-mobile` is written in `alignment/Som-Alignment-View.km`. `som-optimal-area` ranks `som-aligned-area`. `som-reachable-mobile` and a mobile gear source omit a mobile in that sequence. When no side is asserted, those answers stay as they were.
- `som-connection-form`, `som-connection-manner`, `som-join-likelihood`, and `som-role-play` are written in `personality/Som-Personality-View.km`. The level directive does not read them.
- `som-light-gem`, `som-wealth-silver`, and `som-wealth-weight` are written in `fiscal/Som-Fiscal-View.km`. The level, route, mobile, gear, provision, alignment, and personality chains do not read them.
- `som-stat-order`, `som-skill-order`, `som-train-order`, `som-train-choice`, and `som-practice-choice` are written in `train/Som-Train-View.km`. They read the primaries asserted on the race and the learned abilities on `som-known-ability`. The level directive does not read them.
- `som-unattackable` and `som-attackable` are written in `npc/Som-Npc-View.km`. They read `som-consider-mark`. `som-open-shop` in `provision/Som-Provision-View.km` reads `som-shop-keeper` when that slot is set. The level directive does not read them.
- `som-item-offer`, `som-item-shop`, and `som-shops-of-trade` are written in `trade/Som-Shop-View.km`. A list page asserts the goods. The caller asserts magic, weapon, armor, boat, and general. The level directive does not read them.
- `som-room-stance` is written in `social/Som-Social-View.km`. It reads `som-known-player`, `som-hostile-count`, `som-trust-mark`, and `som-safe-room`. The count is the number of dated murder attempts on `som-player-attempt`. The social guide describes how those attempts are posted to Bayesian inference. The level directive does not read the stance. Path rules do not read the mark.
- `som-safe-room-in-area` and `som-safe-area` are written in `route/Som-Safe-Room-View.km`. They read `som-safe-room` and `som-room-in-area` on rooms in `som-explored-room`. The level directive does not read them.

Nine legacy classes retain declarations without behavior of their own. Gear piece and goal metadata now supports re-gearing rules in the same gear folder. The practice folder still has no rule. The train view orders the stats and skills still to raise, and names what to train and what to practice now. Personality conclusions live on `Som-Personality-View`. `Som-Social-Connection` remains a declaration. `Som-Alignment` remains a declaration. Wear restrictions stay on the gear package. The alignment folder holds the exclusion rules.

The level chain is the chain automation follows today. The caller reads `som-licensed-directive` and sends the first attempt. The clock stays with the caller.

## Remembered mobile chain

The [mobile contract](../../../src/resources/som-component-library/mobile/README.md)
defines player-owned encounter evidence and conclusions on `Som-Goal-View`.
`som-known-mobile` belongs to the player situation. Mobile records reuse
`som-mobile-name` and `som-player`; positive experience is qualified by the
character level where it was observed. Sources -> reachable sources -> target
-> last-known room -> route is an investigation chain. It reuses `Som-Route`,
preserves door prerequisites, and supplies no attack directive. The consumer
must observe the room again before using existing consider/engage rules.
New evidence, map, or goal requires a new view. No truth maintenance is claimed.

`Som-Aggression-View` answers which remembered nonplayers are aggressive, which of those wander, and which wander an area on the route from `som-danger-from` to `som-danger-to`. `som-room-in-area` is declared in `route/som-room-area.km`. `som-wander-area` is one sequence on the mobile. `(:seq)` means none of the fully described wanderers cover that route. Nil means the route, a room area, or the wander evidence is incomplete. A mobile with `som-wanders` `f` is not in that sequence. The regear planner does not read this conclusion.

## Gear recovery chain

The [gear contracts](../../../src/resources/som-component-library/gear/README.md)
separate studied pieces and source sightings from actual possessions. One
confirmed player snapshot and an existing `Som-Gear-Goal` feed a fresh
`Som-Regear-Request`. Tasks satisfy equipment prerequisites, reserve purchase
funds, reuse routes, and project acquisition/equip transitions. Only supported
complete strategies are returned. Examined player gear remains observation-only;
mobile loot additionally needs an evidence-backed conditional combat model.
After death or any attempted transition, the caller supplies a new observation
and request. Projected equipment is never installed as actual equipment.

## Food and drink sources

The [provision contract](../../../src/resources/som-component-library/provision/README.md) stores known shops, foods, and drinks on the player's situation. `Som-Provision-View` answers which indexed foods an open shop sells, and which indexed drinks can be bought at an open shop or filled from a fountain into a container an open shop sells. An open shop has a room. A named keeper must be an indexed shopkeeper. Hunger and thirst stay with the caller. `(:seq)` means none of the indexed sources of that kind are complete. Incomplete records stay listed in `som-provision-needs-evidence`, and a complete source remains in its supply beside them. The level hunt, the route search, the aggression view, and the regear planner do not read these conclusions.

The [npc guide](../../../src/resources/som-component-library/npc/README.md) stores considered beings on the player's situation. `som-unattackable` lists beings whose consider mark is `shopkeeper`, `mota`, `pet`, or `charmed`. `som-attackable` lists beings whose mark is a kill verdict. `mota` still needs a type of `healer`, `trainer`, `practitioner`, or `changer`. A safe room and the consider trailer do not classify the being. The caller records the room with `som-safe-room`. The level directive does not read these conclusions.

## Personality

The [personality contract](../../../src/resources/som-component-library/personality/README.md) stores emotional tendency and social proclivity on the personality linked from the player's situation. `Som-Personality-View` answers how a bond is formed, the emotional manner of that act, how often the character would take a role in a clan or guild, and how the character plays a role. The frequency words are `often`, `rarely`, and `never`. Joy lifts `rarely` to `often` and leaves `never` in place. Anger and fear lower one step. A missing personality link or an unrecognized required feature stays empty, and `som-personality-needs-evidence` names the gap. Speech axes and the bond record stay unread by these rules. Ask a new view after a feature or the company axis changes.

## Fiscal

The [fiscal contract](../../../src/resources/som-component-library/fiscal/README.md) stores gold, silver, jewelry shops, and gemstones on the player's situation. Silver is the unit of wealth, and one gold is 100 silver. Current coin weight uses the asserted split. A gemstone purchase normalizes the coins that remain, then adds the gemstone. `Som-Fiscal-View` answers the silver value, the carried weight, and the offered gemstones that leave that weight strictly lower while an optional wealth target and weight ceiling still hold. A price of 0 is complete and is left out. `(:seq)` means no offer qualifies. Nil means the coins or a carried gemstone are incomplete. The money changer and healer payment were examined and left out. Ask a new view after a coin count, an index, or a gemstone fact changes.

## Class and race

The [class and race guide](../../../src/resources/som-component-library/class-race/README.md) stores a class frame and a race on the player's situation. `som-class-primary` is the one class prime the caller copies onto the race. `som-race-primary` is the race primes in caller order, or `(:seq)` when the race has none. Human is `(:seq)`. The train rules read `som-character-race`. They do not read `som-character-class`. No rule derives either list. `Som-Service-View` names the class for `pick-lock`, `heal`, and `buff`. `som-buff-name` narrows a buff to one spell.

## Train

The [train guide](../../../src/resources/som-component-library/train/README.md) stores known stats and learned abilities on the player's situation. `Som-Train-View` answers `som-stat-order`, `som-skill-order`, and `som-train-order`. Wisdom is first while its current value is below the maximum the caller asserts, because a higher wisdom grants more practices. The class primary follows, then the race primaries in the order asserted, then the other short stats. Abilities whose done mark is `f` and whose group-only mark is `f` follow the stats. `som-train-choice` raises wisdom and constitution to 18 before any other stat. `som-practice-choice` stays empty until that line is reached, and then it is the skill order. `(:seq)` means that side is complete and nothing remains. Nil means that side is incomplete. The combined order waits until both sides have an order. Hit points, mana, and buying a skill with trains were examined and left out. Ask a new view after a stat, a primary, an index, or an ability changes.

## Alignment

The [alignment contract](../../../src/resources/som-component-library/alignment/README.md) stores the creation choice and the latest score alignment on the player's situation. `Som-Alignment-View` answers which indexed mobiles would move the side being kept. A good character stays away from a kill that does not increase alignment across the server's 500-point gap, an evil character stays away from a kill that does not decrease it across that gap, and a neutral character stays away from a change that moves away from 0. When an integer is missing, good excludes good, evil excludes evil, and neutral excludes good and evil. `som-no-align` `t` is never excluded. `som-excluded-area` removes a projected area only when every placed nonplayer there is excluded. `som-optimal-area` ranks what remains. `som-reachable-mobile` omits an excluded mobile before the route search. A mobile gear source whose holder is excluded does not plan. The confirmed gear state's side is the wear fact and is not this side. `(:seq)` means nothing is excluded. Ask a new view after the choice, the score, or a mobile's alignment changes.

## Class hall chain

The [class hall guide](../../../src/resources/som-component-library/class-hall/README.md)
describes `Som-Class-Hall`, `som-hall-room`, `som-player-hall`, and
`Som-Class-Hall-View` in the `class-hall` folder. `som-known-hall` is the player's
membership evidence. The view reads `som-character-class` and its class name,
then concludes matching halls, evidence gaps, a destination, and a conditional
route and next exit. Hall searches pass foreign and unresolved room memberships
to `Som-Route` through `som-route-excluded-room`. No NPC role or room title
proves a hall. These conclusions do not alter the level or train policy.
