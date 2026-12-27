# Class guild halls

This package answers where the player's evidenced class halls are and how the explored map connects to one. It follows [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md): membership evidence supports a destination, and route evidence supports a conditional path. It does not send movement, open doors, train, or practice.

## Evidence and ROM24 behavior

ROM24 identifies guild rooms in each class's guild list. `move_char` rejects entry by a player when any other class lists the destination. NPCs bypass that class check; immortality does not bypass it for a player. A room listed for both the player's class and another class is still refused. This package reasons about player characters.

The reviewed C tables and the Python runtime GameData snapshot contain these room vnums:

| Class | Guild rooms |
| --- | --- |
| mage | 3018, 9618 |
| cleric | 3003, 9619 |
| thief | 3028, 9639 |
| warrior | 3022, 9633 |

These are reference facts, not preloaded player knowledge. The caller must obtain class membership evidence and resolve a hall's room identity to the same `Som-Explored-Room` frame used by its map. A matching room title, practitioner, trainer, `mota` consider mark, or clan membership does not establish a class hall. The room IDs and number of halls remain data supplied by the caller; the rules also support configured class names beyond the four examples.

The server's `MovementApi.wrong_guild` reads `GameData.classes`, whose snapshot has the memberships above. The separate `RomClasses` snapshot has empty guild arrays. Do not assume an empty `RomClasses.guild` proves the game has no class halls. The [parity review](../../../../docs/reports/rom24-class-guild-halls.md) records the source trace and validation.

## Components and inputs

| File | Responsibility |
| --- | --- |
| `Som-Class-Hall.km` | One evidenced class membership of a guild room; `som-hall-class` is a canonical class name. |
| `som-hall-room.km` | `som-hall-room` / `som-hall-room-of` identifies the corresponding room. |
| `som-player-hall.km` | `som-known-hall` / `som-known-hall-of` is the player's ordered sequence of membership records. |
| `Som-Class-Hall-View.km` | Conclusions for identifying and approaching a class hall. |

Each record describes one class membership. If two class lists name the same room, assert both records against the same room frame. All slots are fluent and belong to the player's situation. The view reads the existing `som-character-class` link and the `som-class-name` on that linked `Som-Class`. The caller normalizes names to consistent canonical symbols. The view's `som-hall-search-from` is an observed current room, not a hypothetical position.

The caller supplies `som-explored-room` and directed exits through the existing route package. Missing evidence is not replaced by ROM's world database. Index observations with `has`, replace them with `now-has`, and ask a new view after the class, memberships, or map changes. A view already read can retain its conclusions; no truth maintenance is claimed.

## Conclusion contracts

| Conclusion | Meaning and selection |
| --- | --- |
| `som-hall-player-class` | The name on the class frame linked from the current player situation. Nil means the link or nonempty name is missing. |
| `som-class-hall` | Indexed memberships for that class with a room identity, in caller order. It does not require that the room is mapped or reachable. |
| `som-hall-needs-evidence` | Indexed records missing a nonempty class name or room identity. `(:seq)` means none among the supplied records. |
| `som-hall-excluded-room` | Rooms with an evidenced other-class membership or an unresolved membership. The unresolved case is a conservative search policy, not a claim that ROM forbids entry. Duplicates can remain in this sequence. |
| `som-hall-reachable` | Own-class memberships whose rooms are indexed in the explored map and have a path avoiding excluded rooms. A shared own/foreign destination is excluded. Nil means the class or mapped origin is unavailable; `(:seq)` means none of the candidates has a supported path. |
| `som-hall-target` | A reachable hall in the current room first, otherwise the first reachable membership in caller order. This is not a shortest-path or nearest-hall claim. |
| `som-hall-destination` | The selected hall's room frame, or nil when none is selected. |
| `som-hall-route` | The selected route's ordered exit frames. `(:seq)` means the observed origin is already the selected hall. Nil means no supported selection or path. |
| `som-hall-next-exit` | The first exit of a nonempty route. It retains direction and door prerequisites; it is not a command or an execution acknowledgment. |
| `som-hall-search-status` | The result or missing prerequisite, as listed below. |

Status precedence is `needs-class`, `needs-hall-index`, then a membership result of `needs-hall-evidence` or `no-known-hall` if no complete own-class record exists. With a complete candidate, missing origin gives `needs-origin`; an origin absent from the explored index gives `unknown-origin`. A selected hall gives `at-hall` or `route-known`; otherwise the status is `no-known-route`. An incomplete unrelated record is still reported without suppressing a complete usable candidate.

No-known results apply only to the supplied evidence. A known route avoids the indexed restrictions; it does not establish that every possible guild restriction is known. Door state, keys, visibility, privacy, terrain, movement points, posture, and unexpected occupants still require current checks. Re-observe after each attempted transition and create a new view. `at-hall` relies on the caller's observed origin; the planner never records arrival from a sent direction.

## Example

Load the whole component library. The following fixture illustrates caller assertions; it does not establish live world facts:

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*Kind has (instance-of (Som-Class)) (som-class-name (mage))))
(in-situation *PlayerA
  (*Square has (instance-of (Som-Explored-Room))
               (som-room-exit ((:seq *East)))))
(in-situation *PlayerA
  (*Guild has (instance-of (Som-Explored-Room))))
(in-situation *PlayerA
  (*East has (instance-of (Som-Room-Exit))
             (som-exit-direction (east)) (som-exit-to (*Guild))))
(in-situation *PlayerA
  (*MageHall has (instance-of (Som-Class-Hall))
                 (som-hall-class (mage)) (som-hall-room (*Guild))))
(in-situation *PlayerA
  (*PlayerA has (som-character-class (*Kind))
                (som-known-hall ((:seq *MageHall)))
                (som-explored-room ((:seq *Square *Guild)))))
(in-situation *PlayerA
  (*FindHall has (instance-of (Som-Class-Hall-View))
                 (som-hall-search-from (*Square))))
(in-situation *PlayerA (the som-hall-search-status of *FindHall))
(in-situation *PlayerA (the som-hall-destination of *FindHall))
(in-situation *PlayerA (the som-hall-route of *FindHall))
```

The answers are `(route-known)`, `(*Guild)`, and `((:seq *East))`. The same expressions work through the prompt and HTTP because both call `engine/evaluate`.

## Route composition and acceptance

Hall requests pass `som-route-excluded-room`, an optional sequence on `Som-Route`. Exclusion is checked at each entered room and inherited by recursive requests. The request can depart from an excluded starting room, matching an entry restriction. Without exclusions, route behavior remains the same. A new root scopes child requests and caches after map or restriction changes.

Run `clojure -M:test -n som.km.class-hall-goal-test`. Tests cover the four ROM class examples, multiple halls, missing and incomplete evidence, same-room preference, unknown and disconnected map endpoints, foreign and shared memberships, alternate paths avoiding a foreign intermediate hall, unresolved memberships, door prerequisites, new views after intermediate map/class changes, player isolation, and prompt/HTTP translation. No live game connection is opened. Existing level, gear, service, practice, and train policies do not consume these conclusions yet.
