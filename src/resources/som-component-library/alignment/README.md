# Alignment

This package names the side a character keeps, and the remembered mobiles and projected areas that would move that side. The caller asserts the creation choice at bootstrap and may later link the alignment read from `score`. `Som-Alignment-View` excludes the mobiles whose defeat would move the side. The level area choice and the mobile search read that exclusion. A mobile gear source reads it too.

The character selects `good`, `neutral`, or `evil` at creation. Assert that symbol as `som-alignment-choice` in the player situation. A later `score` supplies the word, the integer when the line has one, and the side. Those three stay on one `Som-Alignment` frame. The caller asserts the side. This package does not recompute it from the integer, and it does not parse the score line.

Wear restrictions stay on the gear package. `som-rejects` and `som-alignment-block` still decide whether a piece can be worn. The confirmed gear state's `som-alignment-side` is that wear fact. These rules do not read it.

On the server, a defeat changes alignment unless the victim is marked no-align. A good character loses ground unless the victim is more than 500 points below. An evil character loses ground unless the victim is more than 500 points above. A neutral character loses ground only when the change moves away from 0. A neutral character at 0 is unchanged unless the gap is past 500 in either direction. A gap of exactly 500 stays on the costly side of that test. Experience multipliers after the change are not part of this answer.

Load the complete `src/resources/som-component-library` with `(load-lib)`. The files are `som-alignment-choice.km`, `som-player-alignment.km`, `som-mobile-align.km`, and `Som-Alignment-View.km`.

## Assert the side and the mobiles in the player's situation

Replace the choice, the score link, or a mobile index with `now-has`. A second `has` of a different value keeps the first.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*PlayerA has (som-bootstrap (t))
               (som-alignment-choice (good))))
(in-situation *PlayerA
  (*Score has (instance-of (Som-Alignment))
             (som-alignment-word (good))
             (som-alignment-integer (750))
             (som-alignment-side (good))))
(in-situation *PlayerA
  (*PlayerA has (som-score-alignment (*Score))))
(in-situation *PlayerA
  (*Saint has (instance-of (Som-Mobile))
             (som-player (f))
             (som-mobile-side (good))))
(in-situation *PlayerA
  (*Bandit has (instance-of (Som-Mobile))
              (som-player (f))
              (som-mobile-side (evil))
              (som-mobile-alignment (-200))))
(in-situation *PlayerA
  (*PlayerA has (som-known-mobile ((:seq *Saint *Bandit)))))
```

`som-mobile-side` is `good`, `neutral`, or `evil`. `som-mobile-alignment` is the integer. `som-no-align` is `t` when a defeat does not change alignment. Empty is not that exemption. A mobile is considered only when it is on `som-known-mobile`.

## Ask from an alignment view

```lisp
(in-situation *PlayerA
  (*Align has (instance-of (Som-Alignment-View))))
(in-situation *PlayerA (the som-maintained-side of *Align))
(in-situation *PlayerA (the som-excluded-mobile of *Align))
(in-situation *PlayerA (the som-alignment-needs-evidence of *Align))
```

For the assertions above, the maintained side is `good`. `*Saint` is excluded by its side. `*Bandit` stays, because the score integer is 750 and the mobile integer is -200, and that gap increases a good character. The evidence sequence is `(:seq)`.

When the mobile integer or the score integer is missing, the side symbol is used. Good stays away from good. Evil stays away from evil. Neutral stays away from good and from evil. A neutral mobile stays. A mobile with neither integer nor side is excluded and listed in `som-alignment-needs-evidence`. A known player, and a mobile with `som-no-align` `t`, stay out of both sequences.

The creation choice wins over the side stored on the score frame. The score integer still drives the direction test when both integers are known.

## Areas, experience, and gear

`som-excluded-area` and `som-aligned-area` are on `Som-Goal-View`. An area on the projection is excluded when at least one remembered nonplayer was last seen in a room of that area, and every such nonplayer is in `som-excluded-mobile`. A room with no area, and a mobile with no last room, do not place the area. A known player does not count as a safe hunt. An area with no placed nonplayer stays. A mixed area that still has one safe nonplayer stays.

`som-optimal-area` ranks `som-aligned-area` by the same bounds as before: greatest `som-level-low`, then least `som-level-high`, then caller order. When no side is asserted, `som-excluded-area` is `(:seq)` and the ranking is the fitting areas. When every fitting area is excluded, the optimal area is empty. Hunt rule 3 still reads `som-areas-known` only.

`som-reachable-mobile` omits an excluded mobile before it searches a route. `som-experience-mobile` keeps the evidence of gain. The target, the destination, and the route follow the reachable sequence.

A gear source of kind `mobile` is eligible only when its holder is outside `som-excluded-mobile`. The holder has to be on `som-known-mobile`. Room, shop, and corpse sources do not read the exclusion. When the only source is an excluded mobile, the regear status is `blocked`.

## Conclusion contracts

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The consumer is an agent choosing a place to level or a mobile to take gear from. Class rules stay in `*Global`. Evidence and computed values stay in the player's situation.

| Conclusion | Question and evidence | Selection, absence, and limits |
| --- | --- | --- |
| `som-maintained-side` | Which side is this character keeping? | `som-alignment-choice` when it has a value. Otherwise `som-alignment-side` of `som-score-alignment`. Empty when neither is set. |
| `som-excluded-mobile` | Which indexed mobiles would move that side? | Encounter order. Players and `som-no-align` `t` stay out. Integer pairs use the direction above. Otherwise the side symbol is used. A mobile with neither an integer nor a side is excluded. `(:seq)` means none are excluded, or the side or the mobile index is missing or empty. |
| `som-alignment-needs-evidence` | Which excluded mobiles have neither an integer nor a side? | Encounter order. A mobile excluded by a known side or integer is absent here. `(:seq)` means every exclusion is explained, or nothing is excluded. |
| `som-excluded-area` | Which projected areas contain only excluded nonplayers? | Projection order. `(:seq)` means none, or the side, the area sequence, or the mobile index is missing or empty. |
| `som-aligned-area` | Which fitting areas remain? | Fitting order, with excluded areas removed. When nothing is excluded, this is `som-fitting-area`. When fitting is empty, this is that same empty result. |

The rules do not emit a command. They do not encode an experience award. They do not rank areas by distance. After the choice, the score link, a mobile's alignment, or the mobile index changes, ask a new `Som-Alignment-View`. The view already read keeps its previous sequences. `som-optimal-area` is cached on the goal view the same way: ask a new `Som-Goal-View` after that evidence changes.

Verification is `clojure -M:test -n som.km.alignment-goal-test`.
