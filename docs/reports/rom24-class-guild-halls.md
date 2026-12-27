# ROM24 class guild halls

## Scope and result

The review traced class guild-room identity and movement eligibility from the local ROM24 C reference to Springs of MUD's Python runtime, then used that behavior to define knowledge components for finding a player character's class hall. No mismatch was found in the inspected guild-entry predicate and runtime guild arrays. This is not a review of every movement mode, spell, live service response, or guild-related feature.

Reference root: `C:/Users/scott/PycharmProjects/PyRom/Rom24/src`.
Python root: `C:/Users/scott/PycharmProjects/springs-of-mud-server`.

## Source grounded behavior

| Concern | C reference | Python implementation and snapshot | Consequence for knowledge |
| --- | --- | --- | --- |
| Hall identity | `const.c:434` class table; `merc.h:349` defines two guild entries per class. | `GameData.classes` runtime map holds the same two vnums per class. `GameApi.classes_map`, `src/api/GameApi.py:194`, exposes it. | Class-to-room membership is evidence supplied by the caller. Neither titles nor NPC roles are identifiers. |
| Entry restriction | `act_move.c:110` checks every other class's guild list inside the non-NPC branch; a match refuses entry. | `src/api/MovementApi.py:291`, `wrong_guild`, compares the destination vnum against other classes and exempts NPCs. | Avoid foreign hall destinations and intermediate rooms. A shared own/foreign membership is still refused. |
| Order and effects | `act_move.c:85` onward checks exit visibility, closed doors, charm, and privacy before guild membership; terrain and movement charges follow it. | The `north` command guards follow the corresponding order. `Movement._move_char`, `src/interp/commands/Movement.py:81`, evaluates guards before `pay_movement` and changing rooms. Physical travel uses `MovementApi.travel_blocked`. | A class-compatible known path is conditional on all remaining movement checks; a refusal establishes no arrival. |
| Practice is separate | `act_info.c:2564` searches for an `ACT_PRACTICE` NPC in the current room. | The library already represents practitioner observations separately in its NPC package. | A practitioner or trainer does not prove a class hall, and hall membership does not prove a service is present. |

The reviewed class memberships are mage 3018/9618, cleric 3003/9619, thief 3028/9639, and warrior 3022/9633. The rules do not hard-code these locations or seed them as player knowledge. The player `guild` field used for clan membership is a separate concept from a character class's guild-room list.

## Snapshot discrepancy

The queried `GameData.classes` arrays match C. The separate `RomClasses` snapshot has empty guild arrays for all four classes. `wrong_guild` reads GameData, so the empty arrays are not evidence that runtime guild entry is unrestricted. The state of a live content service was not inspected. The knowledge producer must identify its actual evidence source and should not treat these two snapshot representations as interchangeable.

Collections were inspected with the server's collection-query CLI: `list`, `fields`, `path gamedata rom24.quickmud.ruleset.2026-02-02 classes`, `find '' romclasses --field name --field guild`, and `path commands north guards`. No server collection, source, test, or configuration was edited.

## Component implications

The [class hall contract](../../src/resources/som-component-library/class-hall/README.md) distinguishes membership, evidence gaps, conditional reachability, a selected destination, and a next exit. Existing player class and room identities are reused. Foreign memberships constrain the route at every entered room. Unknown memberships are excluded conservatively and reported as missing evidence; that policy is stronger than a proven ROM refusal.

NPC exceptions are documented rather than generalized into an agent-player bypass. Immortality does not bypass the C guild test. Route selection remains in existing exit order, with no claim of shortest path, door operability, full map knowledge, or confirmed execution.

## Validation

The existing Python regression `tests.behavior.commands.movement.test_movement_rules_parity.TravelRulesTests.test_room_visibility_and_other_class_guild_reject_before_charge` passed. It confirms that a visibility failure and a foreign guild refusal occur without charging movement. The new Clojure acceptance tests exercise the knowledge conclusions and route exclusions; their completion is recorded in the maintenance note.

The complete Clojure suite passed 514 tests and 11,111 assertions with no failures or errors, using a writable Java temporary directory. The focused hall suite passed 12 tests and 820 assertions, and the documented 11-expression example returned its stated route.
