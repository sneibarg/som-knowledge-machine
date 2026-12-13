# Personality

This package answers three questions about the character's personality.

| Question | Slot | Answer |
| --- | --- | --- |
| How does this character form a social connection? | `som-connection-form` | One symbol: `accompany`, `greet`, `receive`, `offer`, `enlist`, `bargain`, `extract`, or `trade`. |
| In what emotional manner is that act played? | `som-connection-manner` | `happily`, `heated`, `wary`, or `politely`. |
| How often would this character take a role in a clan or guild? | `som-join-likelihood` | `often`, `rarely`, or `never`. |
| How does this character play a role they hold? | `som-role-play` | `generous`, `charming`, `staunch`, `commanding`, `sheltering`, `indirect`, `even-handed`, or `calculated`. |

`som-personality-needs-evidence` names the required facts that are still missing. The consumer is a later decision about a bond, a clan, or a guild. This package does not send a line, does not write `Som-Social-Connection`, and does not choose an area, a practice room, or a piece of gear.

## What the upper ontologies supplied

The upper ontology in this repository is the component library under `src/resources/km-component-library/rkf-clib/components/core`. These frames were read before the slots were chosen.

`trait` in `trait.km` is an entity property, one value, ranging over `Trait-Value`. `Trait-Value.km` describes that value as a distinguishing feature of personal nature. `Trait-Constant.km` stores `*submissive`, `*aggressive`, `*dishonest`, `*honest`, `*lazy`, `*tireless`, and `*vulnerable`. Each of those is one region of a personal quality.

`manner` in `manner.km` is an event property, one value, ranging over `Manner-Value`. `Manner-Constant.km` stores `*dejectedly`, `*happily`, and `*politely`. A manner qualifies an act. A trait qualifies the person. The two properties stay separate here: `som-emotional-tendency` is the trait, and `som-connection-manner` is the manner of the social act.

`plays` in `plays.km` relates an entity to the roles it plays. `Organization.km` is an aggregate whose elements are roles. Its own example is a person who plays the brewer role inside a company. `in-organization.km` sits on the role and points at the organization. `Group.km` is a relatively small organization of roles. `Community.km` is an aggregate of people, a different collection. A clan or a guild is treated as a group in that first sense: a small organization of roles. `som-join-likelihood` is how often this character would come to play a role in such a group. The package does not assert the group, the role, or the membership.

`often-never-scale.km` lists three frequency constants, and `Frequency-Constant.km` declares the same three: `*often`, `*rarely`, and `*never`. The order of that sequence is the order the scale file wrote. The frequency order used by the shift is `never`, then `rarely`, then `often`.

`Person.km` is a sentient animal. The core directory has no emotion class, no personality class, and no friend class.

BFO separates a disposition from a role. A disposition is realized from the person. A role is realized because the person stands in some context. Emotional tendency and social proclivity are dispositions. Membership in a clan or guild is a role. The likelihood is the disposition toward taking that role.

DOLCE treats each quality as its own inhering feature, valued in its own region. Descriptions and Situations treats a social role as a concept used inside a description. Each feature here is its own slot. The conclusions classify behavior inside the bond and inside the organization. They do not copy the class role stored on `som-class-name`.

SUMO separates a psychological trait from an emotional state. Joy, anger, fear, and calm are tendencies toward states of mind. Friendly and using are the two regions of one social quality. That quality is distinct from the component library's honest and dishonest constants, which this package leaves unused.

The Springs of MUD files subclass `Thing`. They do not subclass the shipped frames. This library loads on its own, and those shipped frames are present only when the component library is loaded with it.

## Evidence

Assert the personality in the player's situation, beside bootstrap. These rules do not read `som-bootstrap`.

```
(in-situation *PlayerA
  (*Disposition has (instance-of (Som-Personality))
                   (som-emotional-tendency (joy))
                   (som-social-proclivity (friendly))
                   (som-personality-company (companion))))
(in-situation *PlayerA
  (*PlayerA has (som-bootstrap (t))
                (som-character-personality (*Disposition))))
```

`som-emotional-tendency` is `joy`, `anger`, `fear`, or `calm`. `som-social-proclivity` is `friendly` or `using`. `using` means the character forms a tie in order to use the other person.

`som-personality-company` may also be `solo`, `civil`, or `companion`. An empty company is a defined case. `som-personality-name`, `som-bearing`, and `som-manner` remain the speech disposition from Personality.md. These rules leave them unread. `Som-Social-Connection` remains the bond record. A standing of `unknown` stays `unknown` after the view is read.

Replace a feature or the link with `now-has`.

## Connection

`som-connection-form` reads proclivity and company.

| Proclivity | Company | Form |
| --- | --- | --- |
| `friendly` | `companion` | `accompany` |
| `friendly` | `civil` | `greet` |
| `friendly` | `solo` | `receive` |
| `friendly` | empty | `offer` |
| `using` | `companion` | `enlist` |
| `using` | `civil` | `bargain` |
| `using` | `solo` | `extract` |
| `using` | empty | `trade` |

`som-connection-manner` reads the emotional tendency alone.

| Tendency | Manner |
| --- | --- |
| `joy` | `happily` |
| `anger` | `heated` |
| `fear` | `wary` |
| `calm` | `politely` |

`happily` and `politely` are the component library's manner constants, written here without the star. `heated` and `wary` name the anger and fear manners. The manner constants do not include those two.

A company value other than `solo`, `civil`, or `companion` leaves `som-connection-form` empty. The manner still answers from the tendency. Emotion does not change the form.

## Joining

The base frequency depends on proclivity and company. Companion of either proclivity starts at `often`. Civil and friendly starts at `rarely`. Civil and using starts at `often`. Solo and friendly starts at `never`. Solo and using starts at `rarely`. An empty company with friendly starts at `rarely`. An empty company with using starts at `often`.

Joy moves `rarely` up to `often` and leaves `often` in place. Joy leaves `never` in place: a friendly solo character has no disposition toward a membership role, and joy does not create one. A using solo character can still take the role as an instrument, so joy moves that `rarely` up to `often`.

Anger and fear move `often` down to `rarely`, and move `rarely` down to `never`. `never` stays `never`. Calm leaves the base in place.

An empty tendency leaves the likelihood empty. A company value outside the three words leaves it empty. `never` is the supported refusal. Empty is an unanswered question.

The answer does not mark a practice guild and does not walk to a room. Practice still owns that probe.

## Role

`som-role-play` reads the tendency and the proclivity. Company is not an input. The class name on the practice state is not an input. The answer is the way this personality realizes a role, whether that role is the class or a membership.

| Tendency | Friendly | Using |
| --- | --- | --- |
| `joy` | `generous` | `charming` |
| `anger` | `staunch` | `commanding` |
| `fear` | `sheltering` | `indirect` |
| `calm` | `even-handed` | `calculated` |

## Absence

| Situation | Conclusions | Evidence list |
| --- | --- | --- |
| No `som-character-personality` | all four empty | `(:seq personality)` |
| Proclivity missing or outside `friendly` and `using` | form, likelihood, and role-play empty | `social-proclivity`, plus the tendency when that is also unrecognized |
| Tendency missing or outside the four words | manner, likelihood, and role-play empty | `emotional-tendency` |
| Both features recognized | the tables above | `(:seq)` |
| Company outside `solo`, `civil`, and `companion` | form and likelihood empty | `(:seq)`, when the two features are recognized |

The evidence list is ordered `social-proclivity`, then `emotional-tendency`. A missing personality link lists `personality` alone.

## Validity

The view caches each answer on its own slots. After a feature, the company axis, or the personality link changes, ask a new `Som-Personality-View`. The view already read keeps the answer from that read.

Assertions and answers stay in the player situation that holds them. Another player's situation does not see the link or the features.

## Verification

```
clojure -M:test -n som.km.personality-goal-test
```

The Python agent does not yet assert these facts.
