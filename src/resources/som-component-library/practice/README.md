# Practice facts

This package stores the practice listing, the score's train count, the `gain list` rows, and whether a room accepted practice or gain. The caller asserts every slot. A read returns that value. No file in this package declares a rule, a relation, or a conclusion. The train view reads a learned ability and answers `som-practice-choice`.

The level directive does not read these frames. Its attempts do not name `practice` or `train`. The personality view does not read `som-class-name`. The train view reads `Som-Learned-Ability` through `som-known-ability`. It does not read the other three classes. Weapon percents from bare practice stay on `Som-Weapon-Skill`. Sessions left on that listing stay on `som-practices-left` in the gear package.

Load the complete `src/resources/som-component-library` with `(load-lib)`.

| File | Responsibility |
| --- | --- |
| `Som-Practice-State.km` | One character's class, train count, and the two stale flags. |
| `Som-Learned-Ability.km` | One skill or spell from the practice listing: name, percent, learned mark, and group-only mark. |
| `Som-Gain-Offer.km` | One `gain list` row: name, kind, and train cost. |
| `Som-Practice-Room.km` | One room, and the practice mark and gain mark the caller stored for it. |

## Assert the facts in the player's situation

Each ability, offer, and room is its own frame. This package has no index sequence. All package slots are fluent, so an assertion stays in the situation where it was made. The gloss names the words the caller stores. No rule checks the word.

`som-class-name` is `mage`, `cleric`, `thief`, or `warrior`, or empty. `som-offer-kind` is `group` or `skill`. `som-practice-mark` and `som-gain-mark` are `accepted` or `refused`, or empty. An empty mark means the caller has not stored one. `som-listing-stale` means the practice listing needs to be read again. `som-offers-stale` means the gain offers need to be read again.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*State has (instance-of (Som-Practice-State))
              (som-class-name (mage))
              (som-trains (3))
              (som-listing-stale (t))))
(in-situation *PlayerA
  (*Dodge has (instance-of (Som-Learned-Ability))
              (som-ability-name (dodge))
              (som-ability-percent (45))
              (som-ability-done (t))))
(in-situation *PlayerA
  (*Attack has (instance-of (Som-Gain-Offer))
               (som-offer-name (attack))
               (som-offer-kind (skill))
               (som-offer-cost (5))))
(in-situation *PlayerA
  (*Guild has (instance-of (Som-Practice-Room))
              (som-room-name ("Mage Guild"))
              (som-practice-mark (accepted))
              (som-gain-mark (refused))))
```

## Ask for a stored fact

```lisp
(in-situation *PlayerA (the som-class-name of *State))
; => (mage)
(in-situation *PlayerA (the som-ability-percent of *Dodge))
; => (45)
(in-situation *PlayerA (the som-offer-cost of *Attack))
; => (5)
(in-situation *PlayerA (the som-gain-mark of *Guild))
; => (refused)
(in-situation *PlayerA (the som-offers-stale of *State))
; => nil
```

`som-offers-stale` was left unset, so the read is empty. A second player does not see `*State` asserted in this situation.

## What the train view reads

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The train view reads a learned ability through `som-known-ability`. `som-practice-choice` is empty until wisdom and constitution have reached the help line, and then it is the skill order. The practice state, the gain rows, and the room marks stay in this package. The caller owns the listing, the score line, the gain rows, and the room marks.

| Slot | What the caller stores |
| --- | --- |
| `som-class-name` | `mage`, `cleric`, `thief`, `warrior`, or empty. |
| `som-trains` | Training sessions from the score line. |
| `som-listing-stale` | The practice listing needs to be read again. |
| `som-offers-stale` | The gain offers need to be read again. |
| `som-ability-name` | The skill or spell name. |
| `som-ability-percent` | The percent the listing printed. |
| `som-ability-done` | The listing says this name is learned. |
| `som-group-only` | This name is bought only as a group. |
| `som-offer-name` | The group or skill name `gain list` printed. |
| `som-offer-kind` | `group` or `skill`. |
| `som-offer-cost` | The train cost `gain list` printed. |
| `som-room-name` | The room name. |
| `som-practice-mark` | `accepted`, `refused`, or empty, for practice. |
| `som-gain-mark` | `accepted`, `refused`, or empty, for gain. |

## Verification

Run `clojure -M:test -n som.km.som-agent-goal-test` from the repository root. `som-agent-loads-the-component-library` names `Som-Learned-Ability`, `Som-Practice-State`, `Som-Gain-Offer`, and `Som-Practice-Room`. `clojure -M:test -n som.km.train-goal-test` reads `Som-Learned-Ability` through the train view. No deftest reads `Som-Practice-State`, `Som-Gain-Offer`, or `Som-Practice-Room`. No rule is declared in this package.
