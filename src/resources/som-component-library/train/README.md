# Train

This package orders the stats and skills still to raise. Wisdom is the first stat while it is short of its maximum, because a higher wisdom grants more practice sessions at the next level. That reason is a rule constant. The practice-per-wisdom table is not encoded.

| Question | Slot | Answer |
| --- | --- | --- |
| Which stats are still short, wisdom first? | `som-stat-order` | Wisdom when it is short, then the class primary, then the race primaries, then the other short stats. |
| Which skills are still to practice? | `som-skill-order` | Learned abilities whose done mark is `f` and whose group-only mark is `f`, in caller order. |
| What is raised next, stats then skills? | `som-train-order` | The stat order followed by the skill order. |
| Which stats does the help raise first? | `som-train-first` | Wisdom, then constitution, while each is below 18 and below its maximum. |
| What is trained now? | `som-train-choice` | The help line while it names a stat, otherwise the stat order. |
| What is practiced now? | `som-practice-choice` | Empty while the help line names a stat, otherwise the skill order. |
| What is still missing? | `som-train-needs-evidence` | The stat gap followed by the skill gap. |

`som-stat-gap` and `som-skill-gap` are the two halves of that evidence list. A side whose gap is `(:seq)` has an order, including an empty order. A side whose gap is anything else has an empty order. The combined order waits until both sides have an order. An incomplete skill does not hide a complete stat order, and an incomplete stat does not hide a complete skill order.

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The level directive does not read this view. Its attempts do not name `practice` or `train`.

| File | Responsibility |
| --- | --- |
| `Som-Stat.km` | One attribute: name, current value, and the maximum the caller asserts. |
| `som-player-train.km` | `som-known-stat` and `som-known-ability`, each one sequence in caller order. |
| `Som-Train-View.km` | The orders and the evidence list. |

`som-known-ability` ranges over `Som-Learned-Ability`. Those ability slots stay in the practice package. This file does not redeclare them. `som-known-stat` is declared here because `Som-Stat.km` and a file named for the slot would be the same path on Windows.

## Evidence

Assert the race from the [class and race guide](../class-race/README.md), then the stats and the abilities, inside the player's situation. The rules do not read `som-bootstrap`, `som-character-class`, `som-class-name`, `Som-Gain-Offer`, `Som-Weapon-Skill`, or `som-practices-left`.

```lisp
(in-situation *PlayerA
  (*Str has (instance-of (Som-Stat))
            (som-stat-name (strength))
            (som-stat-current (10))
            (som-stat-maximum (16))))
(in-situation *PlayerA
  (*Int has (instance-of (Som-Stat))
            (som-stat-name (intelligence))
            (som-stat-current (14))
            (som-stat-maximum (20))))
(in-situation *PlayerA
  (*Wis has (instance-of (Som-Stat))
            (som-stat-name (wisdom))
            (som-stat-current (17))
            (som-stat-maximum (18))))
(in-situation *PlayerA
  (*Dex has (instance-of (Som-Stat))
            (som-stat-name (dexterity))
            (som-stat-current (15))
            (som-stat-maximum (21))))
(in-situation *PlayerA
  (*Con has (instance-of (Som-Stat))
            (som-stat-name (constitution))
            (som-stat-current (15))
            (som-stat-maximum (15))))
(in-situation *PlayerA
  (*Dodge has (instance-of (Som-Learned-Ability))
              (som-ability-name (dodge))
              (som-ability-done (t))
              (som-group-only (f))))
(in-situation *PlayerA
  (*Peek has (instance-of (Som-Learned-Ability))
             (som-ability-name (peek))
             (som-ability-done (f))
             (som-group-only (f))))
(in-situation *PlayerA
  (*Lore has (instance-of (Som-Learned-Ability))
             (som-ability-name (lore))
             (som-ability-done (f))
             (som-group-only (t))))
(in-situation *PlayerA
  (*PlayerA has (som-known-stat ((:seq *Str *Int *Wis *Dex *Con)))
                (som-known-ability ((:seq *Dodge *Peek *Lore)))))
(in-situation *PlayerA
  (*Plan has (instance-of (Som-Train-View))))
```

With the elf race whose class primary is intelligence and whose race primaries are intelligence then dexterity, the stat order is `(:seq *Wis *Int *Dex *Str)`. Constitution is at its maximum and is left out. The skill order is `(:seq *Peek)`. Dodge is done. Lore is group-only. The train order is `(:seq *Wis *Int *Dex *Str *Peek)`. Both gaps are `(:seq)`.

`0` is a current value. A wisdom of 0 against a maximum of 18 is short and stands first.

## Stat order

A stat is short when its current value is less than its maximum. A stat at its maximum is omitted. The phases are:

1. Wisdom, when it is short. It is not listed again later.
2. The class primary asserted on the race, when that name is not wisdom and that stat is short.
3. The race primaries, in the order asserted on the race, skipping wisdom and the class primary, when that stat is short.
4. Any other short stat whose name is in strength, intelligence, dexterity, constitution, when exactly one known stat has that name. Wisdom is not in this remainder. A name already used as the class primary or as a race primary is not repeated.

Once wisdom is not short it drops out, and the next phase is first. A dwarf cleric whose class primary is wisdom and whose race primaries are strength, wisdom, and constitution lists wisdom once, then strength, then constitution, then intelligence, then dexterity. A human warrior whose race primary is `(:seq)` and whose class primary is strength lists wisdom, then strength, then intelligence, dexterity, and constitution. A human with no unfinished skill has skill order `(:seq)`.

The class frame is not read. A frame named warrior whose race asserts intelligence is ordered as intelligence.

## Skill order

`som-skill-order` keeps each indexed ability whose `som-ability-done` is `f` and whose `som-group-only` is `f`. The sequence is the caller's index order. The percent is not a sort key. A done mark of `t` is left out. A group-only mark of `t` is left out.

Skills follow every stat that is still short. The two spends stay on their own slots: trains raise stats, and practices raise skills. The combined order does not place a skill ahead of a short stat.

When every stat is at its maximum and every indexed ability is done or group-only, all three orders and the evidence list are `(:seq)`.

## The help line

The train help says to raise wisdom and constitution both to 18 before any other stat and before a practice session. Wisdom comes first in that pair because it grants more practice sessions at the next level. Constitution is second because it grants more hit points. The practice help says the same thing about wisdom, and it says a higher intelligence learns more at each session. It does not name a number for intelligence, so intelligence stays in the later stat order.

`som-train-first` keeps wisdom, then constitution, while that stat's current value is below 18 and below its maximum. A current value of 18 or more drops out even when the maximum is higher. A maximum below 18 drops out once the current value reaches that maximum, because the stat cannot be raised to 18. `(:seq)` means both have reached that line. Nil means the stat evidence is incomplete, or constitution is not exactly one known stat.

`som-train-first-gap` is `(:seq)` when the stat gap is `(:seq)` and exactly one known stat is named constitution. It is `(:seq constitution)` when the stat gap is `(:seq)` and that frame is missing. It is empty when the stat gap is not `(:seq)`.

`som-train-choice` is `som-train-first` while that sequence names a stat. Once the line is `(:seq)`, the choice is `som-stat-order`, which may still name wisdom or constitution when the maximum is above 18. `som-practice-choice` is `(:seq)` while the line names a stat, including when the skill list is still incomplete. Once the line is `(:seq)`, the practice choice is `som-skill-order`. An empty practice choice then means nothing remains to practice. Nil means the skill list is incomplete.

The catalog slots stay as they are. `som-train-order` still places every short stat ahead of every unfinished skill. A caller that wants the next session reads `som-train-choice` and `som-practice-choice`.

## Gaps

`som-stat-gap` requires a race link. Without that link the gap is `(:seq race)` and the stat order is empty. The skill order can still be a sequence.

When a race is linked, the gap is built in this order:

1. Each incomplete known stat, in caller order. A stat is incomplete when its name is not one of the five, or when its current value or its maximum is missing or is not a number. The token is the name, or `stat` when the name is missing.
2. The symbol `wisdom`, when the known stats do not contain exactly one frame named wisdom.
3. `class-primary`, when that slot is missing, when the name is not one of the five, or, once stats exist, when the known stats do not contain exactly one frame of that name.
4. `race-primary`, when that slot is unset, or, once stats exist, when any element is not one of the five or is not exactly one known stat.

When `som-known-stat` is unset, the first token is `stat` and the name-resolution checks are skipped. `class-primary` still appears when the primary itself is missing or unrecognized. `race-primary` appears when the slot is unset. A complete index and a race primary of `(:seq)` yield `(:seq)`.

`som-skill-gap` is `(:seq ability)` when `som-known-ability` is unset. Otherwise each ability with a missing name, a done mark other than `t` or `f`, or a group-only mark other than `t` or `f` contributes its name, or the symbol `ability` when the name is missing.

`som-train-needs-evidence` appends the two gaps when both have a value. `(:seq)` means nothing is missing.

## What was left out

Hit points and mana can be trained and have no maximum. They were examined and left out. `gain convert` spends 10 practices for 1 train. `gain points` and buying a skill or a group with trains were examined and left out. The wisdom practice table and the intelligence learn table are the reason wisdom comes first. They are not a formula. The racial maximum table and the class-primary bonus of 2, or 3 for a human, are not encoded. The caller asserts each maximum.

## Validity

Every slot on the view is fluent. None uses `dont-cache-values`. After a stat, a primary, an index, or an ability changes, ask a new `Som-Train-View`. The view already read keeps the order from that read.

Assertions and answers stay in the player situation that holds them. Another player's race, stats, and order stay in that player's situation.

## Verification

```
clojure -M:test -n som.km.train-goal-test
```

`som-agent-loads-the-component-library` names `Som-Class`, `Som-Race`, `som-player-race`, `Som-Stat`, `som-player-train`, and `Som-Train-View`.
