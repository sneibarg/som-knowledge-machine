# Other player characters in the component library

Date: 2026-12-13

## Question

What can a caller assert, inside `src/resources/som-component-library`, so that another player character exists in the game the agent is playing? Which of those assertions a later conclusion actually reads, and which facts that existence still lacks, are the rest of this note.

"Exists in the game" means a being the agent can name as another player of the shared MUD: listed by `who`, present in a room, or remembered as that person. A second `Som-Agentic-Player` is a second knower. It partitions that knower's own facts. It does not place a character into the first player's world.

This is a reading of the eighty-one `.km` files in the fifteen folders. The library was not changed.

## What can be asserted today

Four shapes can carry the idea of another person. One of them is the flag the rules actually test.

### A reading on the current projection

`Som-Mobile-Reading` (`level/Som-Mobile-Reading.km`) is one occupant of the room the projection is about. The caller asserts:

| Slot | What it stores for another player |
| --- | --- |
| `som-mobile-name` | The symbol the attempt will name. |
| `som-outlook` | `safe`, `even`, `risky`, `fatal`, `unknown`, or empty. |
| `som-fresh` | `t` when consider was taken in this room during this visit. |
| `som-player` | `t` when the engine says this occupant is a player. |

The projection holds those readings in one `som-reading` sequence, in caller order (`level/som-reading.km`).

`som-engage-reading` keeps the first fresh fight for the current notch whose `som-player` is other than `t` (`level/Som-Level-Directive.km`). A reading with `som-player` `t` stays out of that fight. `som-survey-reading` is the first reading whose outlook is empty, and that rule does not read `som-player`. A player with no outlook is still the survey target. `som_agent_goal_test` covers that case: a reading named `player` with `som-player` `t`, listed ahead of a goblin, licenses rule 8 and the attempt `consider player`.

A reading lives on one projection. The next room view replaces the sequence. Nothing copies a `som-player` `t` reading onto a lasting index.

### A remembered encounter with the player flag

`Som-Mobile` (`mobile/Som-Mobile.km`) is one encounter in the current situation. `som-known-mobile` (`mobile/som-player-mobile.km`) is one sequence of those encounters, range `Som-Mobile`. The same `som-player` slot, declared once on the reading class, is asserted on the encounter. The mobile guide states the three values: `f` is an identified nonplayer, `t` is a known player, and an empty flag is unknown.

A caller can write:

```lisp
(in-situation *PlayerA
  (*Marcus has (instance-of (Som-Mobile))
               (som-mobile-name (Marcus))
               (som-player (t))
               (som-mobile-last-room (*Temple))))
(in-situation *PlayerA
  (*PlayerA has (som-known-mobile ((:seq *Marcus)))))
```

`som-mobile-last-room` may point at a `Som-Explored-Room`. `som-mobile-experience`, `som-mobile-experience-level`, `som-aggressive`, `som-wanders`, and `som-wander-area` can be asserted on the same frame. The conclusions that read the index drop a record whose `som-player` is `t`:

| Conclusion | What it does with `som-player` `t` |
| --- | --- |
| `som-experience-mobile` | Requires `som-player` `f` plus a name, a positive gain, and a gain recorded at the current level. |
| `som-mobile-needs-evidence` | Skips `som-player` `t`. A known player is not an evidence gap. |
| `som-reachable-mobile`, `som-mobile-target`, `som-mobile-destination`, `som-mobile-route` | Follow the experience sequence, so the player never enters them. |
| `som-aggressive-mobile` | Requires `som-player` `f` and `som-aggressive` `t`. |
| `som-aggression-needs-evidence` | Skips `som-player` `t`. |
| `som-excluded-mobile` | Skips `som-player` `t`, beside `som-no-align` `t`. |
| `som-excluded-area` | Counts only placed records whose `som-player` is other than `t`. A known player is not a safe hunt and is not a reason to drop an area. |

`mobile-goal-test` puts `*Player` on `som-known-mobile` with experience `999` and `som-player` `t`. `som-experience-mobile` answers `(:seq *Rat)`. `som-mobile-needs-evidence` leaves `*Player` out of the gap list. `alignment-goal-test` puts `*Hero` on the same index with `som-player` `t` and side `good`. For a good character, `som-excluded-mobile` is `(:seq *Saint *Shade)`. `*Hero` is in neither the exclusion nor the evidence list.

The record can sit on the index. No conclusion returns the players on that index.

### A gear sighting whose source kind is `player`

`Som-Gear-Source.som-gear-source-kind` is `room`, `shop`, `corpse`, `mobile`, or `player` (`gear/Som-Gear-Source.km`). `som-holder` on the piece, reused by the source, is glossed "the character, the room, or the other person" and has no range (`gear/Som-Gear-Piece.km`). `Som-Gear-Report.som-speaker` is glossed "who answered."

The gear guide says examining gear on another player establishes an observation. Kind `player` stays on `som-regear-observations`. The acquisition test in `Som-Regear-Choice.km` accepts `room`, `corpse`, `shop`, and `mobile`. Kind `player` is not one of those branches, so the sighting never becomes a step. A `mobile` source is accepted only when the holder's `som-player` is `f`. `gear-recovery-test` `corpse-loot-is-distinct-from-examined-player-and-mobile-equipment` indexes a `player` source and a `mobile` source and gets status `blocked` until a corpse source is added.

The holder of a `player` source is not required to be a `Som-Mobile` with `som-player` `t`. The sighting does not create the character.

### A social bond

`Som-Social-Connection` (`personality/Som-Social-Connection.km`) is glossed "one bond with another character." The caller may assert:

| Slot | Meaning |
| --- | --- |
| `som-bond-name` | The other character's name, a string. |
| `som-standing` | `unknown`, `noticed`, `greeted`, `talking`, `grouped`, or `avoid`. |
| `som-pending` | `empty`, `tell`, or `say`. |
| `som-pending-text` | The line a reply is owed. |
| `som-last-utterance` | The last line sent to this character. |
| `som-turns` | How many times this character was spoken to. |
| `som-last-room` | The room name when this character was last seen. A string, not a `Som-Explored-Room`. |
| `som-bond-company` | `empty`, `following`, or `refused`. |

No slot on the situation indexes these frames. The personality view does not read the class. Its guide says the package does not write `Som-Social-Connection`. Nothing on the bond records that the other character is a player rather than an NPC or a mobile.

## The agent's own sheet is a different assertion

These facts describe the knower, because every rule that reads them reads `(curr-situation)`:

| Fact | Where it is queried |
| --- | --- |
| `som-bootstrap` | The situation. `t` means this agent's bootstrap finished. |
| `som-character-class`, `som-character-race` | The situation. Train reads the race there. |
| `som-alignment-choice`, `som-score-alignment` | The situation. The alignment view reads them as the side this character keeps. |
| `som-character-personality` | The situation. The personality view reads that one frame. |
| `som-gold`, `som-silver` | The situation. The fiscal view reads them as this purse. |
| `som-known-stat`, `som-known-ability` | The situation. Train orders this character's stats and skills. |

`som-character-class` and `som-character-race` are `N-to-1` in both directions (`class-race/som-player-race.km`). So are `som-character-personality` and `som-score-alignment`. One class frame is the class of one holder. Asserting the agent's `Som-Class` onto a second being moves the link off the situation. A second `Som-Class` with the same `som-class-name` can be built, and no rule reads a class attached to a `Som-Mobile` or a `Som-Social-Connection`.

A second `Som-Agentic-Player` repeats this sheet for another knower. Tests such as `players-keep-their-mobile-evidence-and-conclusions-separate` and `a-completed-bootstrap-stays-in-that-players-situation` check that partition. They do not check that one character is visible to the other.

## What each package contributes

| Folder | Bearing on another player character |
| --- | --- |
| `situation` | One situation per knower. `som-bootstrap` is that knower's own completed bootstrap. |
| `level` | `som-player` on a reading withholds engage and leaves survey in place. `som-fighting` says this character is fighting. `som-opponent-outlook` is stored and rules 5 and 6 stay unlicensed. `som-allow-social` on a licensed directive is the symbol `no`. |
| `area` | Areas this character has explored. No residents. |
| `command` | The SUMMARY row maps `who` to `"information / communication"`, and maps `follow` and `group` to `group`, and `tell` to the same information heading (`command/Som-Known-Command.km`). Storing the command records that the word was learned. No rule reads a who listing, a follow target, or a tell target. |
| `route` | Explored rooms and exits. A room has no occupant sequence. |
| `mobile` | The lasting index that can hold a `som-player` `t` encounter, and the conclusions that then leave it out. |
| `alignment` | Known players stay out of exclusion and out of area placement. |
| `provision` | Shops, foods, and drinks. The keeper is a `Som-Npc`, and the open-shop rule requires mark `shopkeeper`. |
| `gear` | Kind `player` is an observation. It is not an acquisition. |
| `personality` | How this character would form a bond. The bond frame itself is unused by the rules. |
| `practice` | This character's class name, trains, abilities, and practice rooms. |
| `fiscal` | This character's coins, jewelers, and gemstones. |
| `class-race` | This character's class and race, both attached to the situation. |
| `train` | The order in which this character's stats and skills are raised. |
| `npc` | Considered beings. Marks are `shopkeeper`, `mota`, `pet`, `charmed`, `mobile`, `room`, and `refused`. Types are `shopkeeper`, `healer`, `trainer`, `practitioner`, `changer`, `pet`, and `charmed`. The view does not read `som-player`. |

## What is missing

The flag and the four side records do not add up to a player character in the game. These facts are absent.

1. **No player-character class and no index of them.** There is no class whose job is another player, and no `som-known-player` sequence on the situation. `som-known-mobile` can hold the flag, and its gloss is "includes the mobile encountered by this player." Every public conclusion of that index is defined for nonplayers. A caller cannot ask "which other player characters do I know?" and receive a sequence.

2. **No who-list evidence.** The command catalog can store the word `who`. Nothing stores the rows of a who listing: the visible name, title, level, class, race, clan, idle, or the room `who` printed, and nothing stores whether that row means logged in. The library's look/who distinction lives outside this tree. Here, `som-player` `t` is a caller-supplied boolean with the gloss "the engine says this is a player."

3. **No single identity.** The same person can be named in four unjoined places: `som-mobile-name` (a symbol, shared by readings and encounters), `som-npc-name` (a string), `som-bond-name` (a string), and `som-holder` or `som-speaker` (no range). The mobile guide says KM does not infer identity from names, and two encounters with the same display name stay different records. Nothing links a who row, a room reading, a remembered encounter, a bond, and a gear holder.

4. **No presence.** `som-mobile-last-room` is the last explored room where an encounter was observed. The mobile guide says that slot is not a claim the being is still there. `som-last-room` on a bond is a room-name string, so the route chain cannot start from it. A reading is one visit of one projection. There is no logged-in fact and no conclusion that names who is in the current room.

5. **Consider does not name a player.** The npc package separates unattackable beings from mobiles by `som-consider-mark`. A player is not one of those marks or types. Filing a player on `som-known-npc` with mark `mobile` puts that frame on `som-attackable`. Filing the safe-room or trailer lines puts it on `som-npc-needs-evidence` as `room` or `refused`. The view never concludes "this is a player." The flag that withholds an engage lives on the reading and on `Som-Mobile`, which the npc view does not read.

6. **Survey still considers a player.** Engage withholds a reading whose `som-player` is `t`. Survey selects the first reading with an empty outlook, player or otherwise. There is no conclusion that lists the players in the current room and withholds consider.

7. **The other character's sheet cannot reuse this character's relations.** Class, race, alignment, personality, wealth, and stats are queried on the situation. The class, race, personality, and score-alignment relations are `N-to-1` in both directions, so one shared class frame cannot be the class of the agent and of Marcus at the same time. Level, title, and clan of the other character have no slots.

8. **Group, follow, and tell have no target being.** Those words exist as SUMMARY rows. A licensed directive's `som-allow-social` is `no`. `som-fighting` describes this character. No slot names the player this character is grouped with, following, or talking to, other than the unread bond frame.

9. **One situation cannot publish a character into another.** Fluent values stay in the situation that holds them. Asserting Marcus in `*PlayerA` leaves `*PlayerB` without Marcus. Asserting a second `Som-Agentic-Player` creates the second knower's private sheet.

## What a caller can establish with the pieces that exist

Inside one `Som-Agentic-Player`, the caller can assert a `Som-Mobile` with a name, `som-player` `t`, and a last room, and can put that frame on `som-known-mobile`. On the current projection the caller can assert a `Som-Mobile-Reading` with the same flag. Beside those, the caller can assert a `Som-Social-Connection` and a `Som-Gear-Source` of kind `player`.

Taken together, that keeps the named person out of experience search, aggression, alignment exclusion, area exclusion, and gear acquisition, and it keeps a fresh fight reading of that person out of engage. The same projection will still survey the person when the outlook is empty. No view answers that the person is logged in, present, or the same individual as a bond or a gear holder.

The tests cited above already lock those exclusions. This report adds none.
