# Class and race

This package stores the class and the race the caller has chosen, and the class names that supply a service. The primary stats of the class and of the race are both asserted on the race. No rule copies a primary from the class, and no rule derives either list from a table.

| File | Responsibility |
| --- | --- |
| `Som-Class.km` | The class frame. It declares no slot. `som-class-name` stays on `Som-Practice-State`. |
| `Som-Race.km` | The race name, the class primary, and the race primaries in caller order. |
| `som-player-race.km` | `som-character-class` and `som-character-race`. The train rules read the race link. They do not read the class link. |
| `Som-Service-View.km` | The class names that supply `pick-lock`, `heal`, or `buff`. |

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The train view reads the race. This package does not order a stat.

## What the caller asserts

`som-race-name` is `human`, `elf`, `dwarf`, or `giant`. `som-class-primary` is one stat name. `som-race-primary` is one `:seq` of stat names in the order the caller stores them. `(:seq)` means the race has no primary of its own. An unset `som-race-primary` is incomplete.

The game's class primes and race primes are facts for the caller to copy. The attribute order is strength, intelligence, wisdom, dexterity, constitution.

| Class | Primary the caller copies onto the race |
| --- | --- |
| mage | intelligence |
| cleric | wisdom |
| thief | dexterity |
| warrior | strength |

Constitution is not a class prime in the game. The train rule still accepts any of the five names, so this package does not encode the class table.

| Race | `som-race-primary` | Racial maximum, in attribute order |
| --- | --- | --- |
| human | `(:seq)` | 18, 18, 18, 18, 18 |
| elf | `(:seq intelligence dexterity)` | 16, 20, 18, 21, 15 |
| dwarf | `(:seq strength wisdom constitution)` | 20, 16, 19, 14, 21 |
| giant | `(:seq strength constitution)` | 22, 15, 18, 15, 20 |

Starting values in that same order are human 13, 13, 13, 13, 13, elf 12, 14, 13, 15, 11, dwarf 14, 12, 14, 10, 15, and giant 16, 11, 13, 11, 14. The train ceiling in the game is the racial maximum plus 3 for a human class prime, or plus 2 for a class prime on elf, dwarf, or giant. Any other attribute stops at the racial maximum. The result is no higher than 25. The caller asserts `som-stat-maximum`. This package does not store that ceiling.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*Kind has (instance-of (Som-Class))))
(in-situation *PlayerA
  (*Elf has (instance-of (Som-Race))
            (som-race-name (elf))
            (som-class-primary (intelligence))
            (som-race-primary ((:seq intelligence dexterity)))))
(in-situation *PlayerA
  (*PlayerA has (som-character-class (*Kind))
                (som-character-race (*Elf))))
```

A class frame whose name is warrior does not change the order when the race asserts intelligence. The train rules do not read `som-character-class` or `som-class-name`.

Replace either link with `now-has`. All three race slots are fluent. Another player's situation does not see this race.

## Services

`Som-Service-View` answers `som-service-class` for the name on `som-service-name`. `pick-lock` is `thief`. `heal` is `cleric`. `buff` with no `som-buff-name` is `cleric`, then `mage`. A `som-buff-name` narrows that answer, and `som-buff-class` answers the same classes. The class that learns the buff at the lower level is first. Warrior supplies none of these. An unknown name is `(:seq)`. A missing name leaves the slot empty. Ask a new view after the name changes. The train rules still do not read the class link.

| `som-buff-name` | Classes |
| --- | --- |
| `armor`, `detect-evil`, `detect-good`, `detect-hidden`, `protection-evil`, `protection-good`, `sanctuary` | `cleric`, then `mage` |
| `detect-invis`, `detect-magic`, `fly`, `pass-door`, `shield`, `stone-skin` | `mage`, then `cleric` |
| `bless`, `frenzy` | `cleric` |
| `giant-strength`, `haste`, `infravision`, `invisibility`, `mass-invis` | `mage` |

```lisp
(in-situation *PlayerA
  (*Lock has (instance-of (Som-Service-View))
             (som-service-name (pick-lock))))
```

`(the som-service-class of *Lock)` is `(:seq thief)`.

## Class guild hall consumers

The [class hall view](../class-hall/README.md) reads `som-character-class` and
`som-class-name` on that linked class frame. A class used for hall search must
therefore carry its canonical name. Train stat ordering remains based on the
race's asserted primary lists, and the service view remains a class capability
lookup. A class hall does not establish that a trainer or practitioner is present.
