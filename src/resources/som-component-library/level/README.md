# Level goals

This package answers one score, one death, or one view. The caller asserts a `Som-Level-Goal` and one `Som-Progress-Projection`. A `Som-Goal-View` joins them. The view computes the fraction and the pace, then the notch, then the first hunt rule. Pace does not read the notch. The notch reads pace. The directive reads both. No conclusion reads itself.

The projection is discarded after the query. The caller stores the notch, `som-cooldown-next`, the score counters, and the saves, and asks the next event on a new projection and a new view.

Four engine rules have already run before this view is asked: danger at `play.flee_hp`, leave a threat the engine did not engage, stand after a position refusal, and an owed reply. Rules 5 and 6 are not encoded. `som-opponent-outlook` stays empty. A personality yield and a gear strategy are separate queries. `som-gear-gate` is read only by hunt rule 1.

Load the complete `src/resources/som-component-library` with `(load-lib)`. Rules 10 and 12 read `som-exploration-attempt` from the command package. The area those steps serve, when one explored area fits the level, remains `som-optimal-area`. This package does not read that conclusion. `som-areas-known` on the projection is the boolean hunt rule 3 reads. It means an area record has been stored.

| File | Responsibility |
| --- | --- |
| `Som-Level-Goal.km` | The goal. `som-kind` is `level` unless `som-kind-in` is set. `som-score-every` is `15` unless `som-score-every-in` is set. |
| `som-goal.km` | `som-goal` / `som-goal-of`. The view is judged against the goal. |
| `Som-Progress-Projection.km` | One projection. Input slots only. |
| `som-progress.km` | `som-progress` / `som-progress-of`. The view is drawn from the projection. |
| `Som-Mobile-Reading.km` | One mobile: name, consider outlook, fresh flag, and whether it is a player. |
| `som-reading.km` | `som-reading` / `som-reading-of`. The projection's ordered sequence of readings. |
| `Som-Goal-View.km` | Fraction, pace, notch, score due, and checkpoint due. |
| `Som-Level-Directive.km` | Health, survey, engage, the exit flag, the licensed rule, and the directive that rule creates. |
| `som-licensed-directive.km` | `som-licensed-directive` / `som-licensed-directive-of`. |

## Assert the goal and one projection

Assert `som-target-level`, `som-risk-ceiling`, and `som-budget-minutes`. Use `0` for an open-ended budget, including when the budget was omitted. Assert `som-clock-kind` and `som-clock-target` as the kind and target this clock was started for. A difference from the goal makes the clock stale. When the budget is greater than `0`, assert `som-elapsed-minutes`. A counter that has not started is `0`.

`som-reading` holds one sequence, in the order the caller already chose. Replace a sequence with `now-has`. A second `has` keeps the first sequence. The full input list is in the architecture vocabulary. These slots may be empty: `som-gear-gate`, `som-max-hit`, `som-hit`, `som-score-page-exp`, `som-exp-estimate`, `som-position`, `som-flee-floor`, and `som-opponent-outlook`.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*Goal has (instance-of (Som-Level-Goal))
             (som-target-level (5))
             (som-risk-ceiling (bold))
             (som-budget-minutes (10))
             (som-score-every-in (15))))
(in-situation *PlayerA
  (*Clock has (instance-of (Som-Progress-Projection))
              (som-event (score))
              (som-clock-kind (level))
              (som-clock-target (5))
              (som-start-level (1))
              (som-start-fraction (0))
              (som-level (1))
              (som-exp-to-level (1000))
              (som-exp-span (1000))
              (som-elapsed-minutes (0))
              (som-score-count (1))
              (som-first-score (t))
              (som-score-steps (0))
              (som-prior-notch (cautious))
              (som-cooldown-steps (0))
              (som-saves (1))
              (som-areas-known (t))))
(in-situation *PlayerA
  (*View has (instance-of (Som-Goal-View))
             (som-goal (*Goal))
             (som-progress (*Clock))))
```

`(the text-gen of *Goal)` is the sentence "The level goal is level 5 at bold."

## Ask from the goal view

```lisp
(in-situation *PlayerA (the som-kind of *Goal))
; => (level)
(in-situation *PlayerA (the som-score-every of *Goal))
; => (15)
(in-situation *PlayerA (the som-fraction of *View))
; => (0)
(in-situation *PlayerA (the som-span-reading of *View))
; => (first-reading-counted-as-width)
(in-situation *PlayerA (the som-levels-earned of *View))
; => (0)
(in-situation *PlayerA (the som-pace of *View))
; => (sampling)
```

Experience still to level is the whole span, so the fraction is `0`. Elapsed minutes are `0` and one score has been seen, so the sample is not ready and the pace is `sampling`. `som-score-due` is empty: the score count is `1` and `som-score-steps` is `0`.

The same goal with elapsed minutes `5`, score count `2`, and event `score` is behind. Prior `cautious` and cooldown `0` raise the notch to `steady`, and `som-notch-moved` is `raised`. Prior `bold` stays `bold`, and the move is `unchanged`. Elapsed minutes `5` at level `4` is `ahead`: `steady` drops to `cautious`, and `cautious` stays with move `unchanged`.

A clock whose `som-clock-target` is `4` against target `5` answers `som-clock-stale` `(t)`. Pace, notch, met, score due, the licensed rule, and the directive are empty. A positive span can still produce a fraction. The license does not read it.

All package slots are fluent. Another player's situation can reuse `*Goal`, `*Clock`, and `*View`. On the behind projection, target `5` and budget `10` answer `behind`. Target `9` and budget `0` answer `open`.

## Conclusion contracts

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The consumer is an agent that has a level goal and wants the pace, the notch to store, and the directive to send. The caller owns the goal, the projection, and the next event's counters.

Empty means the slot has no value. A true condition is `t`, which a query prints as `(t)`.

| Conclusion | Question and evidence | Selection, absence, and limits |
| --- | --- | --- |
| `som-clock-stale` | Does this clock belong to this goal? | `t` when `som-clock-kind` differs from `som-kind`, or `som-clock-target` differs from `som-target-level`. A match leaves the slot empty. |
| `som-exp-used` | Which experience figure does the fraction use? | `som-score-page-exp` when it has a value, otherwise `som-exp-estimate` when it has a value, otherwise `som-exp-to-level`. |
| `som-estimate-overwritten` | Did a score page replace an estimate? | `t` when both `som-score-page-exp` and `som-exp-estimate` have values. |
| `som-fraction` | How far through the level is this reading? | `1` minus `som-exp-used` divided by `som-exp-span`, when the span is greater than `0`. A span of `0` leaves the slot empty and records no error. |
| `som-levels-earned` | How many levels have been earned since the clock started? | Current level minus start level, plus the fraction, minus the start fraction. Empty when the fraction is empty. |
| `som-pace` | Is progress sampling, behind, on, ahead, or open? | The pace table below. Empty when the clock is stale, or when the budget is used up and the goal is met. |
| `som-met` | Has a score shown the target or higher? | Empty on a stale clock. Otherwise `t` when `som-met-in` is `t`, or when `som-level` is at least `som-target-level`. |
| `som-deadline-missed` | Has a positive budget run out unmet? | Empty on a stale clock. Otherwise `t` when `som-deadline-in` is `t`, or when the budget is greater than `0`, remaining minutes are `0` or less, and the goal is unmet. |
| `som-notch` | Which notch does this event store? | Empty on a stale clock. A death answers `som-dropped-on-death`. A score answers `som-notch-on-score`. A view answers `som-notch-on-view`. |
| `som-cooldown-next` | What cooldown does the caller store? | Empty on a stale clock. A death answers `30`. Any other event answers `som-cooldown-steps`. |
| `som-score-due` | Should a score be taken? | Empty on a stale clock. Otherwise `t` when the score count is `0`, or `som-score-forced` is `t`, or `som-score-steps` has reached `som-score-every`. |
| `som-checkpoint-due` | Is a checkpoint still due on this level? | Empty on a stale clock. Otherwise `t` when `som-saves` is `0`. |
| `som-licensed-rule` | Which hunt rule matches first? | Empty on a stale clock. Otherwise the first match in the hunt table. No branch returns `5` or `6`. |
| `som-licensed-directive` | What does that rule send? | One `Som-Level-Directive` with `som-allow-social` `no`, the role, and the attempts. Empty when the clock is stale, when the rule is empty, or when the rule is `1` or `14`. |

`som-pace` answers in this order. The used-up budget is decided before any quotient.

| Situation | Pace |
| --- | --- |
| Clock is stale | empty |
| Budget is missing or `0` | `open` |
| Remaining minutes are `0` or less, and the goal is unmet | `behind` |
| Remaining minutes are `0` or less, and the goal is met | empty |
| Sample is not ready | `sampling` |
| Sample is ready | `behind`, `on`, or `ahead` |

The sample is ready when elapsed minutes are at least `2` and the score count is at least `2`. Needed is remaining levels divided by remaining minutes, when remaining minutes are greater than `0`. Actual is levels earned divided by elapsed minutes, when elapsed minutes are greater than `0`. Actual below needed times `4/5` is `behind`. Actual above needed times `6/5` is `ahead`. A value on either edge is `on`. `som-pace-withheld` stays empty.

The notch ladder is `cautious`, then `steady`, then `bold`. The ceiling is `som-risk-ceiling`.

| Situation | Notch | `som-notch-moved` |
| --- | --- | --- |
| Death | `cautious` | `dropped` |
| Deadline missed, on a score, or on a view whose prior notch is below the ceiling | the ceiling | `ceiling` |
| Budget is `0` and this is the first score | the ceiling | `ceiling` |
| Score, pace `behind`, cooldown `0` | one step up, stopping at the ceiling | `raised`, or `unchanged` when it was already there |
| Score, pace `ahead` | one step down, stopping at `cautious` | `dropped`, or `unchanged` at `cautious` |
| Score, pace `on`, `open`, or `sampling` | the prior notch | `unchanged` |
| View, deadline not missed or the prior notch is already the ceiling | the prior notch | `unchanged` |

A later open-ended score does not raise the notch again. While `som-cooldown-steps` is `30`, a `behind` score does not raise the notch. A view does not apply the one-step pace move.

`som-health-line` is computed only when both `som-max-hit` and `som-hit` have values. `cautious` is `missed` at hit/max of `1/2` or less. `steady` is `missed` at `1/3` or less. `bold` is `missed` when `som-flee-floor` has a value and hit is at most that floor. Otherwise the line is `clear`. An empty floor on a bold line is `clear`. Empty is not `missed`.

`som-survey-reading` is the first reading whose outlook has no value, in the caller's order. A player is included. `som-engage-reading` is the first fresh reading that is a fight for this notch and whose `som-player` is not `t`. `safe` fights at every notch. `even` fights at `steady` and `bold`. `risky` fights at `bold`. `fatal`, `unknown`, a missing outlook, and an empty notch are not fights.

`som-exit-allowed` is `t` at `cautious` when pace is `behind` and `som-repop-room` is not `t`. It is `t` at `steady` or `bold` when there is no engage reading and no survey reading.

| Rule | When it matches | Role | Attempts |
| --- | --- | --- | --- |
| 1 | Met, and `som-gear-gate` is empty | | No directive. A set gear gate falls through. |
| 2 | Score is due | `survey` | `(:args survey "information / communication" score "")` |
| 3 | Areas are unknown and the score count is greater than `0` | `survey` | `areas`, then `where`, same category, argument `""` |
| 4 | Fighting, and the health line is `missed` | `escape` | `(:args escape combat flee "")` |
| 7 | Not fighting, and the health line is `missed` | `recover` | `(:args recover movement rest "")` |
| 7 | Not fighting, health line `clear`, position `resting` | `recover` | `(:args recover movement stand "")` |
| 8 | A survey reading exists | `survey` | `consider` that reading's name |
| 9 | An engage reading exists | `engage` | `kill` that reading's name |
| 10 | No survey, no engage, exit allowed, and the exit sequence has a value other than `(:seq)` | `travel` | `som-exploration-attempt` |
| 11 | No survey, no engage, repop room, and pace is `ahead`, `on`, `open`, or `sampling` | `survey` or `hold` | `look` when the room is stale, otherwise `(:seq)` |
| 12 | Checkpoint is not due, exit is not allowed, the exit sequence has a value other than `(:seq)`, and rules 8 through 11 missed | `travel` | `som-exploration-attempt` |
| 13 | Checkpoint is due | `checkpoint` | `(:args checkpoint other save "")` |
| 14 | Nothing above | | No directive. |

A due score is rule 2 and comes before the checkpoint. Rule 9's attempt is `kill` and that reading's name. Rule 11's hold is `(:seq)` and the role is `hold`. The category that contains a slash is the string `"information / communication"`.

The paired `*-rule` slots hold the expressions. A read of a rule slot returns the same answer as its conclusion. [RULES.md](RULES.md) states the pace, notch, health, and hunt rules in plain English and gives the value of each expression on the worked examples.

## What the view leaves unread

The view reads the goal and the projection named above. It does not send the line. The caller checks the result and asserts the next projection. After the goal, the projection, a reading, or a counter changes, ask a new `Som-Goal-View`. The view already read keeps its previous pace, notch, and directive.

## Verification

Run `clojure -M:test -n som.km.som-agent-goal-test` from the repository root.

| Test | What it establishes |
| --- | --- |
| `a-level-goal-defaults-kind-and-cadence` | Kind `level`, cadence `15`, an asserted cadence of `20`, and the goal sentence. |
| `the-first-score-is-still-sampling` | Fraction `0`, the span marker, levels earned `0`, pace `sampling`, and a score that is not due. |
| `a-fraction-of-three-fifths-matches-six-tenths` | `400` remaining of span `1000` is `3/5`, and `3/5` equals `0.6`. |
| `a-mid-level-span-is-not-rewritten` | A stored span stays, including a later level. The marker is still `first-reading-counted-as-width`. |
| `a-zero-span-does-not-divide` | A span of `0` leaves the fraction and the marker empty. |
| `a-score-page-replaces-an-experience-estimate` | Page `400` replaces estimate `900` and sets `som-estimate-overwritten`. |
| `met-is-the-target-or-the-stored-flag` | Level `5` or `som-met-in` `t` answers `t`. Level `4` leaves met empty. |
| `pace-behind-raises-one-step-and-stops-at-the-ceiling` | Behind raises `cautious` to `steady` to `bold`, and stays at `bold`. |
| `pace-boundaries-are-on` | The `4/5` edge and the `6/5` edge are `on`. |
| `pace-ahead-drops-one-step` | Ahead drops one step and stays at `cautious`. |
| `a-death-lands-on-cautious-and-starts-the-cooldown` | Death answers `cautious` and cooldown `30`. Cooldown `30` blocks a behind raise. |
| `an-open-budget-sets-the-ceiling-once` | The first open score jumps to the ceiling. A later open score does not. |
| `omitted-minutes-and-asserted-zero-are-open` | A missing budget and budget `0` are `open`. |
| `a-used-up-unmet-budget-is-behind-without-a-quotient` | Remaining minutes `0` and an unmet goal are `behind`, `som-pace-withheld` stays empty, and a met goal leaves pace empty. |
| `a-restored-clock-with-a-different-target-is-stale` | A different target stops pace, notch, met, score due, the rule, and the directive. |
| `score-due-and-checkpoint-due-follow-the-counters` | Cadence `15` is due at `15` steps, not `14`. A forced score and a score count of `0` are due. Saves `0` make a checkpoint due. |
| `the-directive-licenses-the-first-matching-rule` | The hunt table, including rules 1 and 14 with no directive. |
| `one-situation-per-agentic-player-keeps-its-own-answers` | The same frame names keep a different target and a different pace in each situation. |
