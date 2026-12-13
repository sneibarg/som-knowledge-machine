# Routes through explored rooms

This package answers which known exits connect an origin room to a destination.
The player asserts explored rooms and their outgoing exits inside its
`Som-Agentic-Player` situation. A `Som-Route` request returns exit objects in
travel order. A `Som-Safe-Room-View` names the indexed rooms in one area that
are known to be safe, and the areas those rooms name. The caller decides
whether traveling serves its goal, checks current prerequisites, sends
commands, and observes the result.

Load the complete `src/resources/som-component-library` with `(load-lib)`.
The player-situation class comes from the situation package. Routing does not
require a level goal. The [mobile package](../mobile/README.md) consumes routes
when selecting a last-known location to investigate and when asking which
aggressive mobiles wander areas on a named route.

| File | Responsibility |
| --- | --- |
| `Som-Explored-Room.km` | Room identities, caller-supplied `som-place-name`, and `som-safe-room`. |
| `Som-Room-Exit.km` | Exit direction, destination, and open/unlock prerequisites. |
| `som-player-room.km` | The player's ordered `som-explored-room` sequence and inverse. |
| `som-explored-exit.km` | Each room's ordered `som-room-exit` sequence and inverse. |
| `som-room-area.km` | `som-room-in-area`, the one area of an explored room, and its inverse. |
| `Som-Route.km` | Route requests, search context, and path conclusions. |
| `Som-Safe-Room-View.km` | Indexed safe rooms in one area, and the areas those rooms name. |

## Assert the map in the player's situation

Start the prompt from the repository root and load the library:

```lisp
(load-lib "src/resources/som-component-library" :silent t)
```

Use stable room and exit identifiers supplied by the caller. A display name
does not establish that two rooms are the same. Each exit belongs to its source
room's sequence; `som-exit-to` supplies the directed connection. Reverse exits
must be observed and asserted separately.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*Temple has (instance-of (Som-Explored-Room))
               (som-place-name ("Temple"))
               (som-room-exit ((:seq *East-square)))))
(in-situation *PlayerA
  (*Square has (instance-of (Som-Explored-Room))
               (som-place-name ("Square"))
               (som-room-exit ((:seq *North-shop)))))
(in-situation *PlayerA
  (*Shop has (instance-of (Som-Explored-Room))
             (som-place-name ("Shop"))))
(in-situation *PlayerA
  (*Unconnected has (instance-of (Som-Explored-Room))))
(in-situation *PlayerA
  (*East-square has (instance-of (Som-Room-Exit))
                    (som-exit-direction (east))
                    (som-exit-to (*Square))))
(in-situation *PlayerA
  (*North-shop has (instance-of (Som-Room-Exit))
                   (som-exit-direction (north))
                   (som-exit-to (*Shop))
                   (som-requires-open (t))))
(in-situation *PlayerA
  (*PlayerA has
    (som-explored-room ((:seq *Temple *Square *Shop *Unconnected)))))
```

`som-explored-room` and `som-room-exit` each hold one N-to-1 sequence. The rooms
and exits are members of those sequences. Replace a sequence with `now-has`
when its membership or order changes; another `has` does not replace it.
All package slots are fluent, so assertions and computed results stay in the
player's situation. Shared class rules remain visible from the global library.

## Ask for a route

Create a request with an origin and destination in the same player situation:

```lisp
(in-situation *PlayerA
  (*To-shop has (instance-of (Som-Route))
                (som-route-from (*Temple))
                (som-route-to (*Shop))))
(in-situation *PlayerA (the som-route-exits of *To-shop))
; => ((:seq *East-square *North-shop))
(in-situation *PlayerA
  (the som-exit-direction of (the som-route-exits of *To-shop)))
; => ((:seq east north))
(in-situation *PlayerA (the som-requires-open of *North-shop))
; => (t)
```

The result contains exit objects rather than commands. A locked door is
represented by both `som-requires-unlock` and `som-requires-open` set to `t`.
A closed door has the open flag. An unset flag records no requirement for that
step; it does not establish the current physical state of the door. Routing
does not insert `open` or `unlock`, check keys, or issue movement commands.

```lisp
(in-situation *PlayerA
  (*Already-here has (instance-of (Som-Route))
                     (som-route-from (*Temple))
                     (som-route-to (*Temple))))
(in-situation *PlayerA (the som-route-exits of *Already-here))
; => ((:seq))
(in-situation *PlayerA
  (*No-connection has (instance-of (Som-Route))
                      (som-route-from (*Temple))
                      (som-route-to (*Unconnected))))
(in-situation *PlayerA (the som-route-exits of *No-connection))
; => nil
```

## Conclusion contracts

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md).
The consumer is an agent that has chosen a destination and needs a known path.
The context is one root request, its endpoints, and the map visible in the
current player's situation. The caller owns map observations and their ordering.

| Conclusion | Question and supporting evidence | Selection, absence, and limits |
| --- | --- | --- |
| `som-route-found` | Which departing exits support a continuation to the destination? Reads endpoints, room exit sequences, exit destinations, the player's explored-room sequence, and recursive route conclusions. | The supported exit sequences, in the order the current room lists its exits. Each successful exit prefixes the first supported continuation. A completed search that rejects every exit is `(:seq)`. Equal endpoints, a missing endpoint, or a missing exit or explored-room sequence leaves the slot empty. |
| `som-route-exits` | Which known exits should be followed, in order? Consumes `som-route-found`, except for equal endpoints. | The first sequence in `som-route-found`. Equal endpoints give `(:seq)` without reading the explored-room sequence. A rejected search and a search that did not run both leave this slot empty. Read `som-route-found` to tell those two results apart. An empty answer does not prove that no path exists in the world. |
| `som-route-context` | Which root request owns this recursive search? | The request itself for a root, or the supplied `som-route-context-in` for a child. Recursive lookup includes this context, separating cached child results from other requests and enabling repeated-query loop checks. Callers normally leave the internal context input unset. |

The paired `som-route-found-rule`, `som-route-exits-rule`, and
`som-route-context-rule` slots hold the reasoning expressions. [RULES.md](RULES.md)
states each rule in plain English and gives the value of each expression in the
shop example. Public path
conclusions carry `dont-cache-values`; their rule results can still be cached
within a request. This is why changed evidence requires a fresh root request.

## The reasoning that produces the sequence

The steps below are the route rule. They apply to any origin, destination, and
exit list in the current player's situation. Door flags, distance, danger, and
travel time are not inputs. A returned sequence does not establish that the
next transition is currently feasible.

1. Take the origin from `som-route-from` and the destination from `som-route-to`.
2. When those rooms are the same room, `som-route-exits` is `(:seq)`. This step
   does not read `som-explored-room`, and `som-route-found` stays empty.
3. Otherwise require the origin's `som-room-exit` sequence and the current
   situation's `som-explored-room` sequence. Each must have a value and must
   not be `(:seq)`. If either requirement fails, both conclusions stay empty.
4. Read the origin's exits from first to last. An exit supports a continuation
   when its `som-exit-to` names a room, that room is not the room being read,
   that room occurs in `som-explored-room`, and either that room is the
   destination or the same steps from that room produce a `som-route-found`
   value other than `(:seq)`.
5. A supporting exit into the destination contributes a one-element sequence
   containing that exit.
6. A supporting exit into any other room contributes that exit followed by the
   first sequence in the far room's `som-route-found`. The far-room question is
   a route with that far room as its origin, the same destination, and the same
   root request. A search that is already in progress contributes no sequence,
   so an exit back into that search is not supporting.
7. `som-route-found` is the contributed sequences, in the order their exits
   were listed. When the search runs and no exit is supporting, the value is
   `(:seq)`.
8. `som-route-exits` is the first of those sequences. When step 7 yields
   `(:seq)`, `som-route-exits` is empty. The later sequences remain available
   on `som-route-found`.

The shop request in the assertion example follows these steps. The temple and
the shop are different rooms. The temple's east exit enters the explored square,
and the square's north exit enters the shop, so the temple contributes
`(:seq *East-square *North-shop)`. That is the first contributed sequence, and
it is `som-route-exits`. The open flag on `*North-shop` stays on that exit.

## Validity, feedback, and verification

After a map edit, replace the affected facts and create a new root route. Do not
reuse the identity of an already-queried request or share its internal context
with the new search. KM does not perform general truth maintenance. Player
isolation, request isolation, and reconsideration after new evidence are separate
responsibilities.

```lisp
(in-situation *PlayerA
  (*Shortcut has (instance-of (Som-Room-Exit))
                  (som-exit-direction (up))
                  (som-exit-to (*Shop))))
(in-situation *PlayerA
  (*Temple now-has (som-room-exit ((:seq *Shortcut)))))
(in-situation *PlayerA
  (*To-shop-again has (instance-of (Som-Route))
                      (som-route-from (*Temple))
                      (som-route-to (*Shop))))
(in-situation *PlayerA (the som-route-exits of *To-shop-again))
; => ((:seq *Shortcut))
(in-situation *PlayerA (the som-route-context of *To-shop-again))
; => (*To-shop-again)
```

After moving, the caller checks the observed room against the expected endpoint.
A refusal, blocked door, or unexpected room updates the evidence and prompts a
new search. A returned path or sent command does not establish arrival or goal
completion. Conflicting observations require caller reconciliation; the package
does not rank competing sources or provide a general conflict outcome.

Existing acceptance examples are documented in the [agent test guide](../../../../test/agent-goals/README.md):

| Test | What it establishes |
| --- | --- |
| `exits-to-a-destination-follow-the-listed-order` | The first supported sequence, ahead of a later direct exit. A self-loop, an unexplored far room, a missing destination, and a return to an earlier room add no step. Same-room paths are `(:seq)`, including a room absent from the explored sequence. A completed search with no supporting exit leaves `som-route-found` as `(:seq)` and `som-route-exits` empty. Door flags stay on the exits. A new request reads a replaced exit sequence. |
| `a-players-rooms-stay-in-that-situation` | Independent maps and answers when players reuse frame names. |
| `a-new-view-reconsiders-replaced-evidence-and-a-changed-map` | A mobile consumer's fresh view recomputes a route with the same endpoints. |
| `a-new-view-reconsiders-an-intermediate-route-change` | Changed intermediate exits do not reuse an earlier root's cached path. |

Run `clojure -M:test -d test/agent-goals` for these tests and their consumers.
The examples establish inference results, not live navigation, optimal paths,
termination for arbitrary recursive inputs, or successful execution of door and
movement commands. See the [library guide](../README.md) for prompt and loading
instructions and the [object catalog](../../../../docs/reference/som-component-architecture/objects.md)
for the complete vocabulary.

## Safe rooms

`som-safe-room` is a fact on the explored room. `t` means the caller knows the room is safe. `f` means the caller knows it is not. An empty flag is unknown. Consider can report `Not in this room.` The npc package stores that line as the mark `room` on the being. The caller copies the room fact here. This view does not read `som-consider-mark`.

A room counts when it is on `som-explored-room` and `som-safe-room` is `t`. `som-room-in-area` is the one area of that room. Replace the index, the flag, or the area link with `now-has`.

```lisp
(in-situation *PlayerA
  (*Grove has (instance-of (Som-Area))))
(in-situation *PlayerA
  (*Temple has (instance-of (Som-Explored-Room))
               (som-place-name ("Temple"))
               (som-room-in-area (*Grove))
               (som-safe-room (t))))
(in-situation *PlayerA
  (*Altar has (instance-of (Som-Explored-Room))
              (som-place-name ("Altar"))
              (som-room-in-area (*Grove))
              (som-safe-room (t))))
(in-situation *PlayerA
  (*PlayerA has (som-explored-room ((:seq *Temple *Altar)))))
(in-situation *PlayerA
  (*Grove-ask has (instance-of (Som-Safe-Room-View))
                  (som-safe-room-area (*Grove))))
(in-situation *PlayerA
  (*Areas has (instance-of (Som-Safe-Room-View))))
(in-situation *PlayerA (the som-safe-room-in-area of *Grove-ask))
; => ((:seq *Temple *Altar))
(in-situation *PlayerA (the som-safe-area of *Areas))
; => ((:seq *Grove))
```

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The consumer is an agent choosing a room or an area that is known to be safe. Class rules stay in `*Global`. Evidence and computed values stay in the player's situation.

| Conclusion | Question and evidence | Selection, absence, and limits |
| --- | --- | --- |
| `som-safe-room-in-area` | Which indexed rooms in `som-safe-room-area` have `som-safe-room` `t`? | Caller order on `som-explored-room`. `(:seq)` means the area was asked and none qualify, or the index is missing or empty. Nil means no area was asked. A room off the index stays out. |
| `som-safe-area` | Which areas are named by an indexed safe room? | The area of the first such room, then each later new area, in room order. `(:seq)` means none, or the index is missing or empty. The same area is listed once. |
| `som-safe-room-needs-evidence` | Which indexed safe rooms name no area? | Caller order. `(:seq)` means every indexed safe room has an area, or the index is missing or empty. |

The first read of a view keeps that answer. After an index, a flag, or an area link changes, ask a new `Som-Safe-Room-View`. The level directive, the path search, and the aggression view do not read these conclusions.

Run `clojure -M:test -n som.km.safe-room-goal-test` from the repository root. The catalog covers two safe rooms in one area, a known-unsafe room, an unset flag, a second area, a safe room that is not on the index, an area with no safe room, a safe room with no area, a view with no asked area, a missing index, an empty index, and a second player. Replacing a flag with `now-has` leaves the first view's sequences in place.
