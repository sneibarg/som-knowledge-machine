# Regex and KM integration — component library

Proposal. This is the som-knowledge-machine supporting note for the agentic player's [Regex and KM integration](file:///C:/Users/scott/PycharmProjects/springs-of-mud-agentic-player/docs/proposals/RegexKmIntegration.md) and its [Regex](file:///C:/Users/scott/PycharmProjects/springs-of-mud-agentic-player/docs/proposals/Regex.md) companion. Those documents own wording, verification, and one-step play. This document owns what the component library can already answer and what it can add so a verified interaction becomes part of an ordered plan.

After that addition is implemented and tested, the lasting contract moves to [docs/reference](../reference/som-component-architecture/README.md). Names in [What can be added](#what-can-be-added) are proposals. They are not declared in the library today.

## Boundary

The player situation stores verified facts. A rule reads those facts and writes a conclusion. The runtime reads the conclusion, formats one command, and observes the reply. [Conclusion Driven Development](../reference/ConclusionDrivenDevelopment.md) separates evidence, reasoning, and execution. This library follows that split.

| Stays outside this repository | Stays in this repository |
| --- | --- |
| Regex documents, capture schemas, model candidates, and grammar revisions. `Regex.md` keeps patterns out of KM. | Facts a validated reader has already accepted, asserted by the caller. |
| Whether a frame is complete, which contract matched, and whether a probe may be sent. | The queried conclusion and the evidence gap that conclusion can name. |
| Command availability, argument formatting, spending, risk, and the decision to send a line. | An ordered sequence of steps, each pointing at facts the runtime can resolve. |
| Journal source ids, receipts, and model text. | The bound player's situation. One `Som-Agentic-Player` partitions fluent facts for that player. |

A pattern, a help quotation, or a model suggestion does not become a planning fact until the runtime asserts it. An accepted assertion is still historical. Current price, stock, door state, and permission remain live checks.

## Available today

`(load-lib "src/resources/som-component-library")` loads the library into the knowledge base passed to `evaluate`. The prompt and HTTP use that same function. The [library README](../../src/resources/som-component-library/README.md) records the current file, class, slot, and relation counts. Eighteen folders are the chains in the [architecture note](../reference/som-component-architecture/README.md).

Every slot this library declares is `*Fluent`. A sequence is replaced with `now-has`. `(:seq)` means the question was answered and nothing qualified. Empty means a fact required by the question is missing. A view keeps the answer it already computed. After an index or a flag changes, the caller asks a new view. The engine stops a query whose goal stack is deeper than 400 (`stack-ceiling` in `src/som/km/interpreter.clj`). The shipped `Goal`, `Action`, and `Planning` classes are unused. `do-plan` can walk a SADL event chain in the engine. This library does not plan by that walk.

### Domain answers the runtime can already ask

| Chain | What a query establishes | What the runtime still does |
| --- | --- | --- |
| [Command](../../src/resources/som-component-library/command/README.md) | `som-known-command` is the ordered catalog. `som-command-for-goal` keeps the allowed commands whose heading serves `explore`, `recover`, `survey`, `escape`, `engage`, `look`, or `checkpoint`. `som-exploration-attempt` is the alternative attempts hunt rules 10 and 12 name. `som-command-help` may be stored. The choice does not read it. `quit`, `"delete"`, `murder`, `steal`, `password`, and `"!"` stay out of the catalog. | Pick one attempt. Format it. Help text is not an argument contract. |
| [Route](../../src/resources/som-component-library/route/README.md) | `som-route-exits` is the ordered exit frames from one explored room to another. `som-requires-open` and `som-requires-unlock` stay on those exits. `som-route-excluded-room` keeps a path out of rooms the caller names. `Som-Safe-Room-View` lists indexed safe rooms in one area. An unset door flag records no requirement. | Send the direction. Open or unlock when a current check agrees with the flag. |
| [Class hall](../../src/resources/som-component-library/class-hall/README.md) | `som-hall-route` reuses that route search and can exclude other guild rooms. `som-hall-next-exit` is the first exit. Status distinguishes missing class evidence, no hall, no route, and already being there. | Re-observe after each move. Arrival is the caller's observed origin. |
| [Gear](../../src/resources/som-component-library/gear/README.md) | `som-regear-strategy` is an ordered sequence of `Som-Gear-Step` frames: travel, then `take`, `buy`, `loot`, or `defeat-loot`, then `equip`. `som-regear-next-step` is the head. Later steps stay conditional. `som-regear-status` is `planned`, `complete`, `blocked`, `incomplete`, `needs-gear-evidence`, `unsupported-goal`, `stale`, or another named failure. `som-regear-final-state` is a prediction. The player's confirmed `Som-Gear-State` changes only when the caller asserts a new snapshot. | Validate the head against live availability, price, and permission. Ask again after the outcome. |
| [Provision](../../src/resources/som-component-library/provision/README.md) and [trade](../../src/resources/som-component-library/trade/README.md) | `som-food-supply` and `som-drink-supply` are the complete sources. `som-item-offer` and `som-item-shop` name a listed good and the open shops that sell it. `som-provision-needs-evidence` and `som-trade-gap` list incomplete records. | `list`, `buy`, and `fill` remain runtime commands. A listed price is the observed price. |
| [Level](../../src/resources/som-component-library/level/README.md) | One score, death, or view licenses one directive. `som-attempts` on that directive are alternatives. The caller sends the first attempt. | The clock, the notch, and the counters stay with the caller. The next event uses a new projection and a new view. |
| [Mobile](../../src/resources/som-component-library/mobile/README.md), [alignment](../../src/resources/som-component-library/alignment/README.md), [npc](../../src/resources/som-component-library/npc/README.md) | Experience sources, a route to a last-known room, aggressive wanderers on a named route, mobiles excluded for alignment, and beings consider marks as unattackable or attackable. | No attack command is licensed by these chains. The consumer observes the room again before it engages. |
| [Train](../../src/resources/som-component-library/train/README.md) and [class-race](../../src/resources/som-component-library/class-race/README.md) | `som-train-choice` and `som-practice-choice` order stats and skills. `Som-Service-View` names the class for pick-lock, heal, or a named buff. | The practice folder has no rule. These views do not emit `train`, `practice`, or `cast`. |
| [Social](../../src/resources/som-component-library/social/README.md) | In a room known to be unsafe, `som-room-stance` is `leave`, `attack`, or `stand` for an untrustworthy player. The count is the number of dated murder attempts. The trust mark is a symbol copied from outside. | The rules do not send those words. Path rules do not read the mark. |

Gear is the closest existing plan. Its status words, its head step, its ordered tail, and its refusal to install a predicted state are the pattern a common goal query can follow. A route is the closest existing ordered path, and it returns exits rather than commands. The level directive is a different shape: one licensed rule and a set of alternatives.

### Facts the integration examples can already use

| Example in the player proposal | Existing place for the verified fact |
| --- | --- |
| Help documents a command and its wording | `Som-Known-Command` already holds the name, an optional category, and optional help text. The choice rules do not read the help text, and they do not store an argument form. |
| A list reply binds an offer to a shop | `Som-Shop-Offer` holds the listed name, level, price, and count, and points at `Som-Trade-Shop`. A food or drink source points at `Som-Provision-Shop` and its room. |
| A purchase is confirmed and inventory changed | A new confirmed `Som-Gear-State` can record the owned loadout and purse after the purchase. There is no fact whose meaning is "this buy command produced this piece." |
| A movement reply says the door is closed | The caller can assert `som-requires-open` on that `Som-Room-Exit`. The route will then include the exit with that flag. The library does not insert `open`, and an unset flag does not mean the door was seen open. |

## What can be added

The player proposal asks this workstream for three capabilities: interaction knowledge, a common goal query, and step conditions with distinct plan outcomes. The first increment is one fixture-backed goal that places a route and one verified interaction in execution order. Domain queries stay in place. The new view reads their results. It does not re-implement route search, shop matching, or re-gearing.

### Interaction knowledge

Add a `Som-Interaction` in a new `plan` folder. The folder name differs from every component pathname. There is no `plan.km`.

One interaction is one verified reading of one command in one scope. The caller asserts it. Proposed slots:

| Proposed slot | Meaning |
| --- | --- |
| `som-interaction-command` | The `Som-Known-Command` the runtime can dispatch. A command absent from `som-known-command` leaves the interaction out of a plan. |
| `som-interaction-room`, `som-interaction-exit`, `som-interaction-offer` | Optional links to an explored room, a directed exit, or a listed offer. The argument is an existing frame. The runtime formats the line. |
| `som-interaction-support` | `documented` for help or another text that states a usage. `observed` for a bound reply. `uncertain` for a hypothesis the server has not demonstrated. |
| `som-interaction-result` | For `observed` support: `success` or `refusal`. `uncertain` support has no result. Empty support or an unknown symbol leaves the interaction incomplete. |
| `som-known-interaction` | The player's ordered index. Replace it with `now-has`. The filename `som-known-interaction.km` avoids colliding with `Som-Interaction.km` on Windows. |

A documented usage can be retained and still stay out of the executable sequence. An observed refusal on an exit supports asserting `som-requires-open` or `som-requires-unlock`. It does not by itself prove that `open` is known, permitted, or successful. A later success is a second interaction. Conflicting observations are a caller replacement of the index, followed by a new view.

The record does not store a regex, a capture, a source id, a confidence, or a probability. Provenance remains in the journal.

### Goal planning

Add `Som-Plan-View`. The caller asserts the goal symbol, the current explored room, and the interaction or domain result the goal is allowed to use. The first supported goal is travel to a room, then one observed interaction whose room or exit lies on that route. Proposed inputs are `som-plan-goal`, `som-plan-from`, `som-plan-to`, and `som-plan-interaction`.

The view reads `som-route-exits` from a `Som-Route` the caller binds, or it names that route as an input rather than searching again inside the plan rule. Nested search is what makes a gear query deep. A plan rule that re-runs route search, shop search, and re-gearing in one expression will hit the stack ceiling. Composition reads conclusions that have already been computed.

Proposed conclusions:

| Proposed conclusion | Meaning |
| --- | --- |
| `som-plan-status` | `planned`, `complete`, `incomplete`, `blocked`, or `unsupported`. |
| `som-plan-steps` | The ordered `Som-Plan-Step` sequence when the status is `planned`. `(:seq)` when the status is `complete`. Empty for the other three statuses. |
| `som-plan-next` | The head of `som-plan-steps`. Empty when the sequence is empty or missing. |
| `som-plan-gap` | The room, exit, command, or interaction that is missing or `uncertain`. `(:seq)` when the plan is `planned` or `complete` and nothing required is missing. |

`complete` means the caller asserted that the goal condition already holds. The sequence is empty. `incomplete` means a required room, route, command, or observed result is missing. `blocked` means the facts are present and no step is usable, for example a refusal with no observed way through it, or a command the catalog will not return. `unsupported` means the goal symbol is outside the goals this view implements. A failed evaluation is an engine error and is not a status value.

This sequence is execution order. A later step is meaningful only after the runtime confirms the earlier step. That differs from `som-attempts`, which lists alternatives for one licensed rule.

### Step conditions

`Som-Plan-Step` is one position in `som-plan-steps`. Proposed slots:

| Proposed slot | Meaning |
| --- | --- |
| `som-plan-step-command` | The `Som-Known-Command` for an interaction step. |
| `som-plan-step-exit` | The `Som-Room-Exit` for a travel step. Direction and door flags stay on that exit. |
| `som-plan-step-interaction` | The `Som-Interaction` this step carries out. Travel steps leave it empty. |
| `som-plan-step-expects` | `moved`, `opened`, or `performed`. The runtime confirms that expectation with a new observation. The step does not record that the confirmation happened. |

`som-step-kind` and the other gear step slots stay on `Som-Gear-Step`. The plan step uses the `som-plan-step-` names so the two sequences do not share a slot.

A travel step expects `moved` to the exit's destination. An interaction whose result was an observed refusal, and whose exit requires open, can be preceded by a later observed `open` interaction. Until that success exists, the plan is `incomplete` and the gap names the exit. The view does not invent `open`.

Gear's own strategy remains the answer for a regear goal. The plan view can name a gear request as a later input once a second goal is specified. It does not copy `som-regear-strategy` into `som-plan-steps` in the first increment. The same boundary applies to food, trade, train, service, and social conclusions: each keeps its contract, and a later goal may bind that conclusion as an input.

### Representation constraints

New slots are `*Fluent` and `N-to-1`. Rules write conclusions with `(every ... has ...)`. They do not emit commands. They do not read another player's situation. Inputs that are only query parameters declare no `original-slot`. A relation that is an index does. Class files and relation files use spellings that differ on a case-insensitive volume.

The caller asks a new `Som-Plan-View` after the route, the interaction index, the command catalog, or the goal changes. The view already read keeps its previous sequence.

## Work order

| Order | Addition | Depends on |
| ---: | --- | --- |
| 1 | `Som-Interaction`, its support and result, and `som-known-interaction`. | Agreed examples for documented help, an observed offer, and an observed closed door. |
| 2 | `Som-Plan-View` for one route plus one observed interaction, with the five statuses, the ordered steps, the head, and the gap. | A bound `Som-Route` and a command present in `som-known-command`. |
| 3 | Tests beside the existing agent-goal tests: a planned sequence, a complete goal, a missing route, an uncertain interaction, a refused catalog command, two players, and a second view after `now-has`. | The library load list and file count in `som-agent-goal-test`. |
| 4 | Further goal symbols, each binding an existing domain conclusion instead of a new search. | A separate agreed example for that domain. |

## Acceptance

| Case | Result |
| --- | --- |
| Help text is asserted as `documented` | The interaction is stored. A plan that requires an observed result leaves it on `som-plan-gap` and answers `incomplete`. |
| An explored path and an observed interaction at the destination are both present | `som-plan-status` is `planned`. `som-plan-steps` is the exit frames in route order, then the interaction. `som-plan-next` is the first exit. |
| The caller asserts the goal condition already holds | `complete` and `(:seq)`. |
| The destination room or the route is missing | `incomplete`, and the gap names the missing fact. |
| The only relevant interaction is a refusal and no observed remedy is indexed | `blocked` when the route itself is known and the missing remedy is the reason no step can be ordered. A route that was never found stays `incomplete`. |
| The goal symbol has no implemented case | `unsupported`. |
| The same frames are asserted for a second player | That player's plan uses only that player's index. |
| A `now-has` adds an exit or an interaction | The view already read is unchanged. A new view reads the replacement. |

The runtime acceptance in the player proposal, including fake channel replies and handoff receipts, stays in that repository. This repository accepts the query when the Clojure tests above pass and the architecture note names the new chain. Regex learning, snapshot publication, and command execution are not acceptance criteria here.
