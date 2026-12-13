# Level rules

`Som-Goal-View.km` holds the fraction, pace, and notch rules. `Som-Level-Directive.km` holds the health, reading, exit, and hunt rules. The other level files declare the goal, the projection, the readings, and the relations those rules read.

The class stores each rule in the global situation. A query inside a player's situation evaluates the rule there. On a `Som-Goal-View`, each conclusion slot reads its paired `*-rule` slot.

An expression inside a rule is evaluated where it appears. `and` and `or` stop at the first conjunct that has no value or that decides the combination. A condition that fails has no value. An `if` with a failed condition and no `else` also has no value. `(not <expr>)` is `t` when `<expr>` has no value, and has no value when `<expr>` is `t`. A true condition is `t`, which a query prints as `(t)`. The guide's query prints a one-element list around a slot value, so `(sampling)` in the guide is the value `sampling` here. A query that prints `nil` is a rule value with no value.

Two projections are used below. The sampling score is the guide's projection: target `5`, ceiling `bold`, budget `10`, level `1`, span `1000`, experience to level `1000`, elapsed minutes `0`, score count `1`, event `score`, prior notch `cautious`, cooldown `0`, saves `1`, areas known. The idle view is the tested rule 14 projection: target `21`, budget `30`, level `17`, elapsed minutes `25`, score count `2`, event `view`, the same prior notch, saves `1`, and no readings or exits.

## Figures the pace rule reads

These rules do not read the notch or the licensed rule.

On the sampling score the clock kind and the clock target match the goal, so both `/=` expressions have no value and `som-clock-stale` has no value. Experience used is `som-exp-to-level` because neither replacement is set.

| Expression | Value |
| --- | --- |
| `(the som-exp-span of (the som-progress of Self))` | `1000` |
| `((the som-exp-span of (the som-progress of Self)) > 0)` | `t` |
| `(the som-exp-used of Self)` | `1000` |
| `((the som-exp-used of Self) / (the som-exp-span of (the som-progress of Self)))` | `1` |
| `(1 - 1)` | `0` |
| `som-fraction-rule` | `0` |
| `som-span-reading-rule` | `first-reading-counted-as-width` |
| `(the som-level of (the som-progress of Self))` | `1` |
| `(the som-start-level of (the som-progress of Self))` | `1` |
| `(the som-start-fraction of (the som-progress of Self))` | `0` |
| `som-levels-earned-rule` | `0` |
| `som-current-level-as-fraction-rule` | `1` |
| `som-remaining-levels-rule` | `4` |
| `(the som-budget-minutes of (the som-goal of Self))` | `10` |
| `(the som-elapsed-minutes of (the som-progress of Self))` | `0` |
| `som-remaining-minutes-rule` | `10` |
| `((the som-elapsed-minutes of (the som-progress of Self)) >= 2)` | no value |
| `som-sample-ready-rule` | no value |

The span marker does not read `som-first-score` and does not write `som-exp-span`. A stored span of `400` with experience to level `400` has fraction `0`. The same span with experience to level `0` has fraction `1` and levels earned `1`. A span of `0` makes `(span > 0)` fail, so the fraction rule does not divide and both the fraction and the marker have no value.

A score page of `400` with an estimate of `900` makes `som-exp-used` `400` and `som-estimate-overwritten` `t`. The estimate alone is `900`, and the overwrite marker has no value. `400` remaining of span `1000` is fraction `3/5`. `(3/5 = 0.6)` is `t`.

`som-needed-rule` divides only when remaining minutes are greater than `0`. On the sampling score that value is `4/10`, which is `2/5`. `som-actual-rule` divides only when elapsed minutes are greater than `0`. Elapsed minutes are `0`, so actual has no value. The pace rule does not read either slot on this score.

## som-pace-rule

The rule tests the clock, then the budget, then a used-up budget, then the sample. The band is read only in the last else, after the sample is ready.

On the sampling score:

| Expression | Value |
| --- | --- |
| `(the som-clock-stale of Self)` | no value |
| `((the som-clock-stale of Self) = t)` | no value |
| `(has-value (the som-budget-minutes of (the som-goal of Self)))` | `t` |
| `((the som-budget-minutes of (the som-goal of Self)) = 0)` | no value |
| `(has-value (the som-remaining-minutes of Self))` | `t` |
| `((the som-remaining-minutes of Self) <= 0)` | no value |
| `((the som-sample-ready of Self) = t)` | no value |
| Rule value | `sampling` |

### Open budget

A missing budget makes `has-value` fail. `(not (has-value ...))` is then `t`, and the rule returns `open` without reading remaining minutes. Budget `0` makes `(budget = 0)` `t` and returns `open` on the same branch. Both are tested. The first score of an open budget still has pace `open` when the event is `score`.

### Used-up unmet budget

Elapsed minutes `10` on the sampling goal leave remaining minutes `0`. Level `1` is below target `5`, so met has no value.

| Expression | Value |
| --- | --- |
| `((the som-remaining-minutes of Self) <= 0)` | `t` |
| `((the som-met of Self) = t)` | no value |
| `(not ((the som-met of Self) = t))` | `t` |
| Rule value | `behind` |

`som-needed` and `som-actual` are not read. `som-deadline-missed` is `t` on this score: the budget is greater than `0`, remaining minutes are `0` or less, and the goal is unmet. A stored `som-deadline-in` of `t` answers the same marker without that comparison.

### Used-up met goal

Level `5`, elapsed minutes `10`, same budget. `(level >= target)` is `t`, so met is `t`.

| Expression | Value |
| --- | --- |
| `((the som-met of Self) = t)` | `t` |
| `(not ((the som-met of Self) = t))` | no value |
| Rule value | no value |

`som-deadline-missed` has no value on this projection. `som-pace-withheld` has no value here either.

### som-pace-withheld-rule

The condition is `(not (t = t))`. `(t = t)` is `t`, so `not` has no value and the rule has no value. The used-up unmet score above is `behind` with this slot empty.

### Sample ready, behind

Elapsed minutes `5`, score count `2`, level `1`, target `5`, budget `10`. The sample is ready. Remaining levels are `4` and remaining minutes are `5`, so needed is `4/5`. Levels earned are `0`, so actual is `0`.

| Expression | Value |
| --- | --- |
| `((the som-sample-ready of Self) = t)` | `t` |
| `(the som-needed of Self)` | `4/5` |
| `(the som-actual of Self)` | `0` |
| `((the som-needed of Self) * (4 / 5))` | `16/25` |
| `((the som-actual of Self) < (16/25))` | `t` |
| `som-pace-band-rule` | `behind` |
| `som-pace-rule` | `behind` |

The `>` branch of the band is not evaluated.

### Sample ready, on the band edge

Target `21`, budget `30`, level `17`, elapsed minutes `25`, score count `2`. Levels earned are `16`. Remaining levels are `4` and remaining minutes are `5`, so needed is `4/5` and actual is `16/25`.

| Expression | Value |
| --- | --- |
| `((the som-needed of Self) * (4 / 5))` | `16/25` |
| `((the som-actual of Self) < (16/25))` | no value |
| `((the som-needed of Self) * (6 / 5))` | `24/25` |
| `((the som-actual of Self) > (24/25))` | no value |
| `som-pace-band-rule` | `on` |
| `som-pace-rule` | `on` |

Target `29` and level `25` on that same clock earn `24` levels. Actual is `24/25`, which is needed times `6/5`. The `>` comparison has no value, and the band is `on`.

### Sample ready, ahead

Level `4`, elapsed minutes `5`, score count `2`, target `5`, budget `10`. Levels earned are `3`. Remaining levels are `1` and remaining minutes are `5`, so needed is `1/5` and actual is `3/5`.

| Expression | Value |
| --- | --- |
| `((the som-needed of Self) * (6 / 5))` | `6/25` |
| `((the som-actual of Self) > (6/25))` | `t` |
| `som-pace-band-rule` | `ahead` |
| `som-pace-rule` | `ahead` |

### Stale clock

`som-clock-target` `4` against target `5` makes the second `/=` `t`, so `som-clock-stale` is `t`. The pace rule's first test matches and its value is the written `nil`, which has no value. Notch, met, deadline, score due, checkpoint due, and the licensed rule do the same. The fraction rule does not test the clock.

## som-notch-rule

A stale clock returns no value. Otherwise a death reads `som-dropped-on-death`, a score reads `som-notch-on-score`, and any other event, including `view`, reads `som-notch-on-view`.

`som-dropped-one` is `steady` from `bold`, and `cautious` from `steady` or from any other prior notch. `som-dropped-on-death` is `cautious` from `bold`. From `steady` or `cautious` it reads `som-dropped-one`, which is also `cautious`. `som-raised-one` stays on the ceiling when the prior notch is already there. From `cautious` it is `steady`. From `steady` it is `bold` when the ceiling is `bold`. A steady ceiling leaves a steady prior notch where it is.

`som-cooldown-next` is `30` on a death. Any other event answers `som-cooldown-steps`. A stale clock leaves it empty.

### The sampling score

Event `score`, pace `sampling`, deadline missed has no value, budget is `10`, and this is the first score. The deadline test fails. The open-budget test fails because the budget is not `0`. Pace is not `behind` and not `ahead`.

| Expression | Value |
| --- | --- |
| `(the som-notch-on-score of Self)` | `cautious` |
| `som-notch-rule` | `cautious` |
| `som-notch-moved-rule` | `unchanged` |
| `som-cooldown-next-rule` | `0` |

### A behind score

The behind projection above, event `score`, prior `cautious`, cooldown `0`.

| Expression | Value |
| --- | --- |
| `((the som-pace of Self) = behind)` | `t` |
| `((the som-cooldown-steps of (the som-progress of Self)) = 0)` | `t` |
| `(the som-raised-one of Self)` | `steady` |
| `som-notch-rule` | `steady` |
| `((the som-notch of Self) = (the som-prior-notch of (the som-progress of Self)))` | no value |
| `som-notch-moved-rule` | `raised` |

The same score with prior `steady` raises to `bold`. Prior `bold` makes `som-raised-one` return `bold`. The notch equals the prior notch, so the move is `unchanged`.

### An ahead score

The ahead projection above, event `score`, cooldown `0`.

| Prior notch | `som-dropped-one` | Notch | Move |
| --- | --- | --- | --- |
| `bold` | `steady` | `steady` | `dropped` |
| `steady` | `cautious` | `cautious` | `dropped` |
| `cautious` | `cautious` | `cautious` | `unchanged` |

### A death

Event `death`. The pace branch is not read. From `bold`, `steady`, or `cautious` the notch is `cautious`, `som-cooldown-next` is `30`, and `som-notch-moved` is `dropped`.

### An open budget

Budget `0`, ceiling `steady`, event `score`, `som-first-score` `t`, prior `cautious`. Pace is `open`. The deadline test fails. The next test matches.

| Expression | Value |
| --- | --- |
| `((the som-budget-minutes of (the som-goal of Self)) = 0)` | `t` |
| `((the som-first-score of (the som-progress of Self)) = t)` | `t` |
| `som-notch-on-score-rule` | `steady` |
| `som-notch-moved-rule` | `ceiling` |

A later open score, including one whose pace would be `behind` on a positive budget, has `som-first-score` empty. Pace is `open`, which is not `behind` and not `ahead`, so the notch stays at the prior notch and the move is `unchanged`. A death on that open goal still answers `cautious` and cooldown `30`. The score after that death, with prior `cautious` and `som-first-score` empty, stays `cautious`.

### A cooldown

The behind score with `som-cooldown-steps` `30` still has pace `behind`. `((cooldown = 0))` has no value, so the raise is not taken. The notch stays `cautious` and the move is `unchanged`.

### A missed deadline

The used-up unmet score has `som-deadline-missed` `t`. `som-notch-on-score` returns the ceiling `bold` before it reads pace. The move is `ceiling`. That score's prior notch was `cautious`.

A view whose `som-deadline-in` is `t` and whose prior notch is already `bold` takes `som-notch-on-view`. The jump test requires the prior notch to differ from the ceiling. It is already there, so the notch stays `bold` and the move is `unchanged`.

| Expression on that view | Value |
| --- | --- |
| `((the som-deadline-missed of Self) = t)` | `t` |
| `((the som-prior-notch of (the som-progress of Self)) = (the som-risk-ceiling of (the som-goal of Self)))` | `t` |
| `(not (that comparison))` | no value |
| `som-notch-on-view-rule` | `bold` |
| `som-notch-moved-rule` | `unchanged` |

A view jumps to the ceiling only when the deadline is missed and the prior notch is still below it. The one-step pace move is not applied on a view.

## som-health-line-rule

Both `som-max-hit` and `som-hit` must have values. Otherwise the rule has no value and the division is not evaluated. The branch is the notch.

Open budget, event `view`, prior `cautious`, so the notch is `cautious`. Hit `50` and max hit `100`:

| Expression | Value |
| --- | --- |
| `((50 / 100) <= (1 / 2))` | `t` |
| Rule value | `missed` |

Hit `100` and max hit `100` make `(1 <= (1 / 2))` fail, so the value is `clear`. A `steady` notch uses `1/3` in that same shape.

A `bold` notch is `missed` when `som-flee-floor` has a value and hit is at most that floor. Otherwise it is `clear`, including when the floor is empty. Hit `20` and floor `20` with no max hit leave the outer test failed. The floor comparison is not evaluated, and the line has no value.

## som-survey-reading-rule

The rule requires a reading sequence. It keeps each reading whose outlook has no value, in caller order, and returns the first. A player is not excluded.

A fighting view with one reading `*Wolf`, name `wolf`, and no outlook:

| Expression | Value |
| --- | --- |
| `(the som-outlook of *Wolf)` | no value |
| `(not (has-value (the som-outlook of *Wolf)))` | `t` |
| `forall-seq` | `(:seq *Wolf)` |
| `(the1 of (:seq *Wolf))` | `*Wolf` |

`*Player` with no outlook, listed before `*Goblin` with outlook `safe`, keeps `*Player` and does not keep the goblin. `the1` returns `*Player`. The attempt names `(the som-mobile-name of that reading)`, which is the symbol `player`.

A reading that has an outlook makes `(not (has-value outlook))` fail, so it is not kept. When every reading has an outlook, the `forall-seq` is `(:seq)` and `the1` has no value.

## som-engage-reading-rule

The rule requires a reading sequence. A reading is kept when its outlook is a fight for this notch, `som-fresh` is `t`, and `som-player` is not `t`. `safe` fights at `cautious`, `steady`, and `bold`. `even` fights at `steady` and `bold`. `risky` fights at `bold`. `fatal`, `unknown`, a missing outlook, and an empty notch make the outlook test fail.

`*Alpha` then `*Beta`, both `safe` and fresh, notch `cautious`:

| Expression for `*Alpha` | Value |
| --- | --- |
| `((the som-outlook of *Alpha) = safe)` | `t` |
| `((the som-notch of Self) = cautious)` | `t` |
| `((the som-fresh of *Alpha) = t)` | `t` |
| `((the som-player of *Alpha) = t)` | no value |
| `(not ((the som-player of *Alpha) = t))` | `t` |
| `(the1 of the kept sequence)` | `*Alpha` |

`*Beta` is later in the caller's order. The attempt names `alpha`. A player with no outlook is a survey reading and is not an engage reading. A stale consider, `som-fresh` other than `t`, is not kept.

## som-exit-allowed-rule

At `cautious` the value is `t` when pace is `behind` and `som-repop-room` is not `t`. An empty repop slot makes `(repop = t)` fail, and `not` of that failure is `t`. Pace `sampling`, `on`, `ahead`, or `open` leaves the cautious test failed.

At `steady` or `bold` the value is `t` when the engage reading and the survey reading both have no value. A survey reading or an engage reading leaves the test failed.

The behind score at `cautious` with no repop flag has exit allowed `t`. The idle view is `cautious` at pace `on`, so exit allowed has no value.

## som-licensed-rule-rule

A stale clock returns no value. Otherwise the first matching test wins. There is no test that returns `5` or `6`.

### The idle view, rule 14

Target `21`, level `17`, pace `on`, event `view`, prior `cautious`, saves `1`, areas known, no readings, no untried exits, no gear gate. The deadline is not missed, so the notch stays `cautious`. Exit allowed has no value. Checkpoint due has no value because saves are `1`.

| Test | Value | Rule |
| --- | --- | --- |
| `((the som-clock-stale of Self) = t)` | no value | |
| Met, and the gear gate has no value | met has no value | not 1 |
| `((the som-score-due of Self) = t)` | no value | not 2 |
| Areas unknown, and score count `> 0` | areas known has a value | not 3 |
| Fighting and health `missed` | fighting has no value | not 4 |
| Not fighting, and health `missed` | health has no value | not 7 |
| Not fighting, health `clear`, position `resting` | health has no value | not 7 |
| `(has-value (the som-survey-reading of Self))` | no value | not 8 |
| `(has-value (the som-engage-reading of Self))` | no value | not 9 |
| Exit allowed, and the exit sequence is present and not `(:seq)` | exit allowed has no value | not 10 |
| Repop room, and pace is `ahead`, `on`, `open`, or `sampling` | repop has no value | not 11 |
| Checkpoint not due, exit not allowed, exits present, no survey, no engage | the exit sequence has no value | not 12 |
| `((the som-checkpoint-due of Self) = t)` | no value | not 13 |
| Rule value | `14` | |

`som-licensed-directive` is empty for rule `14`. The same yield is rule `1` when met is `t` and `som-gear-gate` has no value. Level `5` on the sampling goal is that case. A gear gate of `9` on that met view fails the rule 1 test. The later tests then reach the fresh `safe` goblin and the rule is `9`.

### Rule 2

Score count `1` and `som-score-steps` `15`, cadence `15`. `((15 >= 15))` is `t`, so score due is `t` and the rule is `2`. This test is before the area test and the checkpoint test. Role `survey`. The attempt is one value:

`(:args survey "information / communication" score "")`

Score count `0` is also score due, before rule 3. Steps `14` leave score due empty unless `som-score-forced` is `t`.

### Rule 3

Score count `2` and `som-areas-known` omitted. Score due has no value. `(not (has-value areas-known))` is `t` and `(2 > 0)` is `t`, so the rule is `3`. Role `survey`. The attempt is:

`(:seq (:args survey "information / communication" areas "") (:args survey "information / communication" where ""))`

The category is the string `"information / communication"`. The preferences are the symbols `areas` and `where`.

### Rule 4

Fighting `t`, hit `50`, max hit `100`, notch `cautious`. The health line is `missed`. The rule is `4`. Role `escape`. The attempt is `(:args escape combat flee "")`.

Fighting with hit `100` and max hit `100` has health `clear`, so rule 4 fails. With no readings and a cautious notch at pace `open`, the later tests fail and the rule is `14`. Fighting with hit `20`, floor `20`, and no max hit has no health line, and that view is also rule `14`.

### Rule 7

Not fighting, hit `50`, max hit `100`. Health is `missed`. `(not (fighting = t))` is `t`, so the rule is `7`. The attempt rule sees health other than `clear` and returns `(:args recover movement rest "")`.

Not fighting, hit `100`, max hit `100`, position `resting`. Health is `clear` and the position test is `t`, so the rule is `7` again. The attempt is `(:args recover movement stand "")`. Role `recover` for both.

### Rule 8

The wolf reading above. Survey reading has a value, so the rule is `8`, including while fighting once rule 4 has failed. Role `survey`. The attempt is `(:args survey "information / communication" consider wolf)`. The player listed before the goblin produces `consider player`.

### Rule 9

`*Alpha` and `*Beta` as above. Survey reading has no value and engage reading is `*Alpha`, so the rule is `9`. Role `engage`. The attempt is `(:args engage combat kill alpha)`.

### Rule 10

Exit allowed is `t`, the untried-exit sequence has a value other than `(:seq)`, and rules 8 and 9 have no reading. The rule is `10`. Role `travel`. The attempts are `(the som-exploration-attempt of Self)`. On the tested steady view whose untried exit is `north`, and whose `north` command is an allowed movement command, that value is `(:seq (:args travel movement north ""))`. A cautious notch at pace `behind` takes the same rule. The command guide states when an exit is kept.

### Rule 11

No survey, no engage, `som-repop-room` `t`, and pace `on`. Exit allowed is not required. The rule is `11`. `som-room-stale` other than `t` makes the role `hold` and the attempts `(:seq)`. `som-room-stale` `t` makes the role `survey` and the attempt `(:args survey objects look "")`. The same rule also matches pace `ahead`, `open`, and `sampling`. Pace `behind` does not.

### Rule 12

Checkpoint due has no value, so `(not (checkpoint-due = t))` is `t`. Exit allowed has no value, so `(not (exit-allowed = t))` is `t`. The untried-exit sequence has a value other than `(:seq)`. Survey and engage have no value. Rules 10 and 11 have already failed. The rule is `12`. Role `travel`. The attempts are again `(the som-exploration-attempt of Self)`.

The tested view at pace `on`, notch `cautious`, with `recall` known as movement and `"where"` known as information, returns:

`(:seq (:args travel movement recall "") (:args survey "information / communication" where ""))`

The command name in that survey attempt is the symbol `where`. An idle view with no exit sequence does not reach this test.

### Rule 13

`som-saves` `0` makes checkpoint due `t`. On the idle clock that is the first test that matches, so the rule is `13`. Role `checkpoint`. The attempt is `(:args checkpoint other save "")`. After `som-saves` is `1`, that same idle view is rule `14`.

## som-licensed-directive-rule

The rule returns no value when the clock is stale, when `som-licensed-rule` has no value, or when that rule is `1` or `14`. Otherwise it creates one `Som-Level-Directive`. The created directive's `som-directive-role` is `som-role-for-rule`, its `som-allow-social` is the symbol `no`, and its `som-attempts` are `som-attempts-for-rule`.

Rules `1` and `14` leave the role and the attempts empty because `som-role-for-rule` and `som-attempts-for-rule` have no branch for those numbers. The directive rule does not create a frame for them.

A query of the directive reads the attempts from that created frame. Rule 2's attempts print as:

`((:args survey "information / communication" score ""))`

Rule 11's hold prints as `((:seq))`.
