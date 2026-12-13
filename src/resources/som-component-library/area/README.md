# Explored areas

This package names the explored area whose level range contains the character and starts closest to that level. The caller asserts the areas listing on one progress projection, inside one `Som-Agentic-Player` situation. `Som-Area-Choice.km` writes the conclusions on `Som-Goal-View`. It does not declare a class of its own.

`som-areas-known` stays the boolean hunt rule 3 reads. It means the listing has been stored. It lives on the projection, in the level package. This package does not set it. `som-explored` is the separate fact that this character has been in one area.

The choice does not license a directive and does not name a path. Hunt rules 10 and 12 do not read `som-optimal-area`. The area those steps serve, when one explored area fits the level, remains that conclusion.

Load the complete `src/resources/som-component-library` with `(load-lib)`. The optimal area reads `som-aligned-area`, which the alignment package writes on the same view.

| File | Responsibility |
| --- | --- |
| `Som-Area.km` | One listed area: name, author, level range, and whether this character has been there. |
| `som-known-area.km` | `som-area` / `som-area-of`. The projection's ordered sequence of areas. The filename avoids colliding with `Som-Area.km` on a case-insensitive volume. |
| `Som-Area-Choice.km` | `som-explored-area`, `som-fitting-area`, and `som-optimal-area` on `Som-Goal-View`. |

## Assert the listing on the projection

Replace the projection's area sequence with `now-has`. A second `has` keeps the first sequence. Assert `som-explored` as `t` only for an area this character has been in. Leave it empty when the area was only listed. `som-area-author` may be empty. The choice does not read the name or the author.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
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
  (*Crypt has (instance-of (Som-Area))
              (som-area-name ("Crypt"))
              (som-level-low (10))
              (som-level-high (20))
              (som-explored (t))))
(in-situation *PlayerA
  (*Pit has (instance-of (Som-Area))
            (som-area-name ("Pit"))
            (som-level-low (6))
            (som-level-high (7))))
(in-situation *PlayerA
  (*Goal has (instance-of (Som-Level-Goal))
             (som-target-level (5))))
(in-situation *PlayerA
  (*Clock has (instance-of (Som-Progress-Projection))
              (som-level (6))
              (som-area ((:seq *Grove *Warren *Crypt *Pit)))))
(in-situation *PlayerA
  (*View has (instance-of (Som-Goal-View))
             (som-goal (*Goal))
             (som-progress (*Clock))))
```

`som-area` holds one sequence. The areas are members of that sequence, in the order the caller asserted them.

## Ask from the goal view

```lisp
(in-situation *PlayerA (the som-explored-area of *View))
; => ((:seq *Grove *Warren *Crypt))
(in-situation *PlayerA (the som-fitting-area of *View))
; => ((:seq *Grove *Warren))
(in-situation *PlayerA (the som-optimal-area of *View))
; => (*Warren)
```

At level 6, Grove and Warren contain the level. Warren's low end is 5 and Grove's is 1, so Warren is the content closest to the character. Crypt is explored and starts at 10, so the level sits below it. Pit's range contains 6, and Pit has not been explored, so it is absent from both sequences.

All package slots are fluent. Assertions and computed values stay in the player's situation. Another player's situation can use the same area names with its own `som-explored` values.

## Conclusion contracts

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The consumer is an agent that already has a level goal and wants the explored area that still counts toward the next level. The caller owns the listing, the explored flags, and their order.

| Conclusion | Question and evidence | Selection, absence, and limits |
| --- | --- | --- |
| `som-explored-area` | Which areas on the projection have `som-explored` `t`? | Caller order. Empty when the projection has no area sequence, or when none of those areas are explored. |
| `som-fitting-area` | Which explored areas contain `som-level`? Both `som-level-low` and `som-level-high` must have values. The level sits between them, including the ends. | Caller order. Empty when the level is empty, when no area is explored, when a bound is empty, or when no range contains the level. An empty bound is not compared. |
| `som-optimal-area` | Which area in `som-aligned-area` shortens the time to the next level? | One area. The greatest `som-level-low` wins. The same low end breaks by the least `som-level-high`. The same bounds keep the caller's order. Empty when `som-aligned-area` is empty. |

`som-aligned-area` is the fitting sequence with alignment exclusions removed. When no side is asserted, that sequence is `som-fitting-area`, and the ranking above is the ranking of the fitting areas. A side that excludes an area leaves that area out of the ranking. The alignment guide states when an area is excluded.

The same low end and the same high end keep the earlier area. Two explored areas at 5–8, listed as `*First` then `*Second`, choose `*First`. The same low end and a tighter high end wins: 5–8 comes ahead of 5–15. An explored area with a low end and no high end stays in `som-explored-area` and stays out of `som-fitting-area`.

The paired `som-explored-area-rule`, `som-fitting-area-rule`, and `som-optimal-area-rule` slots hold the expressions. A read of a rule slot returns the same answer as its conclusion.

## What the choice leaves unread

The choice reads the projection's area sequence, each area's explored flag and level bounds, the character's level, and `som-aligned-area`. Pace, the notch, `som-areas-known`, the area name, and the author stay unread. The result is one area. It is not a route and not a hunt directive.

The first read of a view keeps that answer. After the area sequence, an explored flag, a level bound, the character's level, or an alignment exclusion changes, ask a new `Som-Goal-View`. The view already read keeps its previous area.

## Verification

Run `clojure -M:test -n som.km.som-agent-goal-test` from the repository root. `an-explored-area-inside-the-level-range-is-optimal` covers the Grove, Warren, Crypt, and Pit listing, a tie broken by caller order, a tighter high end, a missing high end, a level no explored area contains, and a projection with no areas. `an-explored-area-stays-in-that-players-situation` gives each player a different explored flag on the same area names. `exploration-follows-the-known-commands` keeps `som-optimal-area` while hunt rule 10 sends a travel attempt that does not read it. `fitting-areas-drop-only-when-every-placed-nonplayer-is-excluded` in `clojure -M:test -n som.km.alignment-goal-test` covers a side that removes an area from the ranking.
