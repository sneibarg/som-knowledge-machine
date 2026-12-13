# Route rules

`Som-Route.km` holds the three path rules in this package. `Som-Safe-Room-View.km`
holds the safe-room rules, and the route guide states those contracts. The
other route files declare the rooms, exits, and explored-room sequence the
path rules read. The path rules read neither `som-exit-direction`,
`som-place-name`, `som-requires-open`, `som-requires-unlock`, `som-room-in-area`,
nor `som-safe-room`.

The class stores each rule in the global situation. A query inside a player's
situation evaluates the rule there, so the fluent reads below use that
player's map. On a `Som-Route`, `som-route-context` is the context rule,
`som-route-found` is the found rule, and `som-route-exits` is the exits rule.

An expression inside a rule is evaluated where it appears. The tables give
that value for the map in this package's guide. The guide's query prints a
one-element list around a slot value, so `((:seq *East-square *North-shop))`
in the guide is the value `(:seq *East-square *North-shop)` in these tables.
A condition that fails has no value. An `if` with a failed condition and no
`else` also has no value. A true condition is `t`, which a query prints as
`(t)`.

The running request is `*To-shop` inside `*PlayerA`. Its origin is `*Temple`
and its destination is `*Shop`. `*Temple` lists `*East-square`, which enters
`*Square`. `*Square` lists `*North-shop`, which enters `*Shop`. The explored
sequence is `(:seq *Temple *Square *Shop *Unconnected)`.

## som-route-context-rule

This rule names the root request that owns the search.

When `som-route-context-in` has a value, the rule returns that value. The
found rule supplies it on a continuation route. When the slot is empty, the
route was opened by the caller, and the rule returns the route itself.

| Request | `(the som-route-context-in of Self)` | `(has-value (the som-route-context-in of Self))` | Rule value |
| --- | --- | --- | --- |
| `*To-shop` | empty | no value | `*To-shop` |
| Continuation from `*Square` to `*Shop` | `*To-shop` | `t` | `*To-shop` |

`(the som-route-context of Self)` on both requests is `*To-shop`. The found
rule uses that shared value to recognize continuations of this search.

## som-route-exits-rule

This rule returns the exit sequence to follow.

When both endpoints have values and are the same room, the value is `(:seq)`.
The rule does not read the explored-room sequence or `som-route-found`.

Otherwise it reads `som-route-found`. When that value exists and is not
`(:seq)`, the rule returns its first element. When `som-route-found` is
empty or is `(:seq)`, this rule has no value.

### Same room

`*Already-here` has `som-route-from` `*Temple` and `som-route-to` `*Temple`.

| Expression | Value |
| --- | --- |
| `Self` | `*Already-here` |
| `(the som-route-from of Self)` | `*Temple` |
| `(the som-route-to of Self)` | `*Temple` |
| `(has-value (the som-route-from of Self))` | `t` |
| `(has-value (the som-route-to of Self))` | `t` |
| `((the som-route-from of Self) = (the som-route-to of Self))` | `t` |
| Rule value | `(:seq)` |

### First supported sequence

`*To-shop` reaches the `else` branch because the endpoints differ.

| Expression | Value |
| --- | --- |
| `(the som-route-from of Self)` | `*Temple` |
| `(the som-route-to of Self)` | `*Shop` |
| `((the som-route-from of Self) = (the som-route-to of Self))` | no value |
| `(the som-route-found of Self)` | `(:seq (:seq *East-square *North-shop))` |
| `(has-value (the som-route-found of Self))` | `t` |
| `((the som-route-found of Self) = (:seq))` | no value |
| `(the1 of (the som-route-found of Self))` | `(:seq *East-square *North-shop)` |
| Rule value | `(:seq *East-square *North-shop)` |

`(the1 of ...)` takes the first element of a sequence. The found value above
has one element, and that element is itself the exit sequence.

### No supporting exit

`*No-connection` asks for `*Unconnected`. The found rule runs and keeps no
exit, so its value is `(:seq)`. The inner condition of this rule then fails.

| Expression | Value |
| --- | --- |
| `(the som-route-from of Self)` | `*Temple` |
| `(the som-route-to of Self)` | `*Unconnected` |
| `((the som-route-from of Self) = (the som-route-to of Self))` | no value |
| `(the som-route-found of Self)` | `(:seq)` |
| `((the som-route-found of Self) = (:seq))` | `t` |
| `(not ((the som-route-found of Self) = (:seq)))` | no value |
| Rule value | no value |

## som-route-found-rule

This rule builds the sequences that `som-route-exits` chooses from.

The search runs when every guard below holds. Otherwise the rule has no value
and the `forall-seq` does not run. On `*Already-here` the third guard fails:
both endpoint expressions are `*Temple`, their comparison is `t`, and the
`not` around that comparison has no value.

On `*To-shop` the guards hold:

| Expression | Value |
| --- | --- |
| `(the som-route-from of Self)` | `*Temple` |
| `(the som-route-to of Self)` | `*Shop` |
| `((the som-route-from of Self) = (the som-route-to of Self))` | no value |
| `(not ((the som-route-from of Self) = (the som-route-to of Self)))` | `t` |
| `(the som-room-exit of (the som-route-from of Self))` | `(:seq *East-square)` |
| `((the som-room-exit of (the som-route-from of Self)) = (:seq))` | no value |
| `(curr-situation)` | `*PlayerA` |
| `(the som-explored-room of (curr-situation))` | `(:seq *Temple *Square *Shop *Unconnected)` |
| `((the som-explored-room of (curr-situation)) = (:seq))` | no value |

The rule then walks `(the som-room-exit of (the som-route-from of Self))`.
For `*To-shop` that sequence is `(:seq *East-square)`, so `?e` is
`*East-square` on the only pass.

### A supporting exit into another room

`?e` is kept when its far room is present, is not the room being read, is a
member of the explored sequence, and either is the destination or has a
continuation whose found value is not `(:seq)`.

| Expression | Value for `?e` = `*East-square` |
| --- | --- |
| `(the som-exit-to of ?e)` | `*Square` |
| `(the som-route-from of Self)` | `*Temple` |
| `((the som-exit-to of ?e) = (the som-route-from of Self))` | no value |
| `(the som-route-to of Self)` | `*Shop` |
| `((the som-exit-to of ?e) = (the som-route-to of Self))` | no value |
| `(the som-route-context of Self)` | `*To-shop` |

Membership uses a nested sequence. `?r` is each explored room, and the inner
sequence keeps a room only when it is the far room:

| Expression | Value |
| --- | --- |
| `(the som-explored-room of (curr-situation))` | `(:seq *Temple *Square *Shop *Unconnected)` |
| `(?r = (the som-exit-to of ?e))` | `t` when `?r` is `*Square`; no value for the other explored rooms |
| Inner `forall-seq` | `(:seq *Square)` |
| `(the seq-length of (:seq *Square))` | `1` |
| `(1 > 0)` | `t` |

The far room is not the destination, so the rule asks for the continuation
described in the next section. That continuation's found value is
`(:seq (:seq *North-shop))`.

| Expression on the Square continuation | Value |
| --- | --- |
| `(the som-route-found of Self)` | `(:seq (:seq *North-shop))` |
| `(has-value (the som-route-found of Self))` | `t` |
| `((the som-route-found of Self) = (:seq))` | no value |
| `(not ((the som-route-found of Self) = (:seq)))` | `t` |

The exit is supporting. The body sees that the far room is not the
destination, so it takes the `else` branch:

| Expression | Value |
| --- | --- |
| `(:seq ?e)` | `(:seq *East-square)` |
| `(the1 of (the som-route-found of Self))` on the Square continuation | `(:seq *North-shop)` |
| `((:seq *East-square) append (:seq *North-shop))` | `(:seq *East-square *North-shop)` |

`forall-seq` gathers the body of every kept exit, in listed order. This room
has one kept exit, so the rule value is:

`(:seq (:seq *East-square *North-shop))`

### The continuation route

The found rule uses the same `if` wherever it needs the route from the far
room to the destination. The three slot constraints are filled from the exit
and the route being read.

For `?e` = `*East-square` while reading `*To-shop`:

| Constraint | Interpolated value |
| --- | --- |
| `som-route-from` | `(the som-exit-to of ?e)` = `*Square` |
| `som-route-to` | `(the som-route-to of Self)` = `*Shop` |
| `som-route-context` | `(the som-route-context of Self)` = `*To-shop` |

The first time this `if` runs, no `Som-Route` has those three values.
`(has-value (every Som-Route with ...))` has no value, and the `else` branch
creates one. The created route receives:

| Slot on the new route | Value |
| --- | --- |
| `som-route-from` | `*Square` |
| `som-route-to` | `*Shop` |
| `som-route-context-in` | `(the som-route-context of Self)` = `*To-shop` |

Its context rule then returns `*To-shop`, which is the third constraint. The
later copies of this `if`, in the same exit test and in the `append`, find
that route. `(has-value (every Som-Route with ...))` is `t`, and `(the1 of
(every Som-Route with ...))` is the route created above.

### A supporting exit into the destination

The continuation above is a `Som-Route` created by the rule. It has no name in
the caller's assertions. Its found rule runs with these values:

| Expression | Value |
| --- | --- |
| `Self` | the continuation from `*Square` to `*Shop` |
| `(the som-route-from of Self)` | `*Square` |
| `(the som-route-to of Self)` | `*Shop` |
| `(the som-room-exit of (the som-route-from of Self))` | `(:seq *North-shop)` |
| `?e` | `*North-shop` |
| `(the som-exit-to of ?e)` | `*Shop` |
| `((the som-exit-to of ?e) = (the som-route-to of Self))` | `t` |

The `or` stops on that comparison, so this exit does not create another
continuation. The body takes its `then` branch:

| Expression | Value |
| --- | --- |
| `(:seq ?e)` | `(:seq *North-shop)` |
| Rule value | `(:seq (:seq *North-shop))` |

`(the1 of (:seq (:seq *North-shop)))` is `(:seq *North-shop)`, which is the
sequence appended after `*East-square`.

### Exits the walk does not keep

These expressions come from the acceptance test. They are not exits of the
shop example above. In each case the exit adds no element to the `forall-seq`.

An exit with no far room, `?e` = `*Blank`:

| Expression | Value |
| --- | --- |
| `(the som-exit-to of ?e)` | empty |
| `(has-value (the som-exit-to of ?e))` | no value |

An exit back into the room being read. The room is `*Closet`, and `?e` is
`*Spin`, whose far room is `*Closet`:

| Expression | Value |
| --- | --- |
| `(the som-exit-to of ?e)` | `*Closet` |
| `(the som-route-from of Self)` | `*Closet` |
| `((the som-exit-to of ?e) = (the som-route-from of Self))` | `t` |
| `(not ((the som-exit-to of ?e) = (the som-route-from of Self)))` | no value |

A far room absent from the explored sequence. `?e` is `*North-secret` and
`(the som-exit-to of ?e)` is `*Secret`:

| Expression | Value |
| --- | --- |
| Inner `forall-seq` of explored rooms equal to `*Secret` | `(:seq)` |
| `(the seq-length of (:seq))` | `0` |
| `(0 > 0)` | no value |

A continuation whose found value is the empty sequence. The far room was
explored and the continuation ran, and every exit there was rejected:

| Expression | Value |
| --- | --- |
| `(the som-route-found of Self)` on that continuation | `(:seq)` |
| `(has-value (the som-route-found of Self))` | `t` |
| `((the som-route-found of Self) = (:seq))` | `t` |
| `(not ((the som-route-found of Self) = (:seq)))` | no value |

An exit whose continuation is a search already in progress. While `*To-shop`
is computing its own found value, an exit from `*Square` back to `*Temple`
looks up the route with `som-route-from` `*Temple`, `som-route-to` `*Shop`,
and `som-route-context` `*To-shop`. That route is `*To-shop`. Reading
`(the som-route-found of *To-shop)` again, during that same computation,
returns no value. `(has-value ...)` then has no value, and the exit is not
kept.

### Several supporting exits

When more than one exit is kept, `forall-seq` preserves listed order. If
`*Temple` lists `*East-square` and then a direct exit `*Up-shop` whose far
room is `*Shop`, the direct exit's body is `(:seq *Up-shop)`. The found rule
returns:

`(:seq (:seq *East-square *North-shop) (:seq *Up-shop))`

`(the1 of (:seq (:seq *East-square *North-shop) (:seq *Up-shop)))` is
`(:seq *East-square *North-shop)`, and that is the exits rule. The direct
exit remains the second element of `som-route-found`.
