# Objects

Every frame the Springs of MUD component library declares. The directory is `src/resources/som-component-library`. The files are grouped by inference chain. Those folders are listed in [the architecture note](README.md). How to load it and how to ask one question are in the [library README](../../../src/resources/som-component-library/README.md). Pace, the notch, and the hunt are also summarized in [Reasoning](reasoning.md). This note names each frame, who writes it, and what a read returns.

The library declares 59 classes and 640 slots. Nine legacy classes remain declarations without behavior of their own. Gear pieces and goals now support the re-gearing query. Food and drink sources are a separate provision query. Alignment exclusion is a separate query. Personality conclusions are a separate query. Fiscal conclusions are a separate query. Train conclusions are a separate query. Npc conclusions are a separate query. Safe-room conclusions are a separate query. Service conclusions are a separate query. Trade conclusions are a separate query. Social conclusions are a separate query. `Som-Alignment` remains a declaration. `Som-Social-Connection` remains a declaration. The train view reads `Som-Learned-Ability`.

`Thing`, `Slot`, `N-to-1`, `*Fluent`, `Situation`, and `text-gen` are built in. They are named here only where a class rule stores a value on `text-gen`.

Each slot this library declares is an instance of `Slot`, cardinality `N-to-1`, fluent status `*Fluent`, with one `text-gloss`. A forward relation also has domain `Thing`, a range, an inverse, and `original-slot` `t`. An inverse declares `instance-of`, `fluent-status`, and `text-gloss`. A later `(every Som-Goal-View has ...)` appends slots. `Som-Goal-View.km` writes the fraction, pace, and notch conclusions. `Som-Level-Directive.km` writes the hunt conclusions onto the same class. `Som-Area-Choice.km` writes the explored-area conclusions onto the same class. `Som-Command-Choice.km` writes the command conclusions onto the same class. `som-command-goal` is declared in that file and is not in the `every` form. The caller asserts it. `alignment/Som-Alignment-View.km` writes `som-excluded-area` and `som-aligned-area` onto the same class. `Som-Route.km` writes `som-route-found` and `som-route-exits` on `Som-Route`.

A conclusion slot's class value is `(the <slot>-rule of Self)`. The paired `*-rule` slot holds the expression. Reading either slot runs that expression and returns the same answer. The caller asserts neither. The gloss on every `*-rule` slot is `the rule for <slot>`.

One query is one score, one death, or one view. The caller asserts the goal, the projection, and the view's two relations. The next event is a new projection and a new view.

## Classes

`Som-Agentic-Player` stores `(superclasses (Situation))`. Every other class in this library stores `(superclasses (Thing))`.

| Class | File | What it is |
| --- | --- | --- |
| `Som-Agentic-Player` | `Som-Agentic-Player.km` | One agentic player's situation. Fluent values asserted or computed there stay there. |
| `Som-Level-Goal` | `Som-Level-Goal.km` | The level asked for, the risk ceiling, the minute budget, and the score cadence. |
| `Som-Progress-Projection` | `Som-Progress-Projection.km` | The clock and the room, copied in for this event. No rule writes these slots. |
| `Som-Mobile-Reading` | `Som-Mobile-Reading.km` | One mobile on the projection's reading sequence. The sequence stays in caller order. |
| `Som-Goal-View` | `Som-Goal-View.km` | One goal judged against one projection. Its other slots are conclusions. |
| `Som-Level-Directive` | `Som-Level-Directive.km` | One license. The view creates it for a hunt rule that sends attempts. |
| `Som-Area` | `Som-Area.km` | One area from the areas listing, and whether this character has explored it. |
| `Som-Known-Command` | `Som-Known-Command.km` | One command learned at bootstrap. The heading and the allowed flag are conclusions. |
| `Som-Explored-Room` | `Som-Explored-Room.km` | One room the character has been in. |
| `Som-Room-Exit` | `Som-Room-Exit.km` | One direction that room allows, and whether it must be opened or unlocked. |
| `Som-Route` | `Som-Route.km` | The exits to take from one explored room to another. |
| `Som-Safe-Room-View` | `Som-Safe-Room-View.km` | The indexed safe rooms in one area, and the areas those rooms name. |
| `Som-Social-Connection` | `Som-Social-Connection.km` | Skeleton. One bond. |
| `Som-Personality` | `Som-Personality.km` | Bearing, company, manner, emotional tendency, and social proclivity. |
| `Som-Personality-View` | `Som-Personality-View.km` | How a connection is formed, how often a clan or guild role would be taken, and how a role is played. |
| `Som-Jewel-Shop` | `Som-Jewel-Shop.km` | One jewelry shop. The name and the room reuse the shop slots. |
| `Som-Gemstone` | `Som-Gemstone.km` | One gemstone: worth, weight, price, and whether it is carried. |
| `Som-Fiscal-Goal` | `Som-Fiscal-Goal.km` | The wealth target and the weight ceiling a purchase is judged against. |
| `Som-Floor` | `Som-Floor.km` | The nonnegative integer quotient of a numerator and a divisor. |
| `Som-Purse` | `Som-Purse.km` | A silver total split into gold and silver, and the weight of that split. |
| `Som-Fiscal-View` | `Som-Fiscal-View.km` | Wealth in silver, the weight of that wealth, and the gemstones that lighten it. |
| `Som-Gear-Piece` | `Som-Gear-Piece.km` | Skeleton. One studied piece. |
| `Som-Gear-Report` | `Som-Gear-Report.km` | Skeleton. What one player said about a piece. |
| `Som-Weapon-Skill` | `Som-Weapon-Skill.km` | Skeleton. One weapon skill and its percent. |
| `Som-Gear-Goal` | `Som-Gear-Goal.km` | Skeleton. One replace or enchant goal. |
| `Som-Learned-Ability` | `Som-Learned-Ability.km` | One skill or spell from the practice listing. The practice package declares no rule. The train view reads it. |
| `Som-Class` | `Som-Class.km` | The class frame. It declares no slot. The class primary is asserted on the race. |
| `Som-Service-View` | `Som-Service-View.km` | The class names that supply pick-lock, heal, or buff. |
| `Som-Race` | `Som-Race.km` | The race name, the class primary, and the race primaries in caller order. |
| `Som-Stat` | `Som-Stat.km` | One attribute: name, current value, and the maximum the caller asserts. |
| `Som-Train-View` | `Som-Train-View.km` | The stat order, the skill order, the help line, and what to train and practice now. |
| `Som-Practice-State` | `Som-Practice-State.km` | Skeleton. Class, trains, and the stale flags. |
| `Som-Gain-Offer` | `Som-Gain-Offer.km` | Skeleton. One `gain list` row. |
| `Som-Practice-Room` | `Som-Practice-Room.km` | Skeleton. Whether one room accepted practice or gain. |
| `Som-Alignment` | `Som-Alignment.km` | Skeleton. The side read from score. |

## Relations

| Forward | Inverse | Range | Forward gloss | Inverse gloss | Holder |
| --- | --- | --- | --- | --- | --- |
| `som-goal` | `som-goal-of` | `Som-Level-Goal` | is judged against | is the goal of | The view, asserted by the caller. |
| `som-progress` | `som-progress-of` | `Som-Progress-Projection` | is drawn from | is the progress of | The view, asserted by the caller. |
| `som-reading` | `som-reading-of` | `Som-Mobile-Reading` | includes the reading | is a reading on | The projection. One `:seq`, in caller order. |
| `som-licensed-directive` | `som-licensed-directive-of` | `Som-Level-Directive` | is licensed as | is the directive of | The view. The hunt rule writes it. |
| `som-area` | `som-area-of` | `Som-Area` | includes the area | is an area on | The projection. One `:seq`, in caller order. Declared in `som-known-area.km`. |
| `som-known-command` | `som-known-command-of` | `Som-Known-Command` | includes the command learned at bootstrap | is a command known to | The player's situation. One `:seq`, in bootstrap order. Declared in `som-player-command.km`. |
| `som-explored-room` | `som-explored-room-of` | `Som-Explored-Room` | includes the explored room | is a room known to | The player's situation. One `:seq`, in caller order. Declared in `som-player-room.km`. |
| `som-room-exit` | `som-room-exit-of` | `Som-Room-Exit` | includes the exit | is an exit from | The explored room. One `:seq`, in the room's listed order. Declared in `som-explored-exit.km`. |
| `som-room-in-area` | `som-room-in-area-of` | `Som-Area` | the area this explored room is in | includes this explored room | The explored room. One area. Declared in `som-room-area.km`. |
| `som-wander-area` | `som-wander-area-of` | `Som-Area` | includes an area this mobile wanders | is wandered by | The mobile. One `:seq`, in caller order. Declared in `som-wander-area.km`. |

`som-reading` is one sequence value. The readings are members of that `:seq`. `som-area` is one sequence value in the same way.

`som-licensed-directive` is declared in `som-licensed-directive.km`. The expression that fills it is `som-licensed-directive-rule` in `Som-Level-Directive.km`. A read is one `Som-Level-Directive`, or empty when the clock is stale, when `som-licensed-rule` is empty, or when that rule is `1` or `14`. A created directive has `som-directive-role` from `som-role-for-rule`, `som-allow-social` `no`, and `som-attempts` from `som-attempts-for-rule`.

## Som-Agentic-Player

The caller asserts `som-bootstrap` inside the player's situation.

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-bootstrap` | Caller | bootstrap has completed | `t` when bootstrap has completed. Empty until the caller asserts it. |

## Som-Level-Goal

The caller asserts `som-target-level`, `som-risk-ceiling`, and `som-budget-minutes`. Assert a missing budget as `0`.

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-kind-in` | Caller, optional | the kind as asserted | The kind the caller stored. Empty leaves `som-kind` as `level`. |
| `som-kind` | Class rule | the goal kind | `som-kind-in` when that slot has a value, otherwise `level`. |
| `som-target-level` | Caller | the level asked for | The level the goal asks for. |
| `som-risk-ceiling` | Caller | the highest notch pace may reach | `cautious`, `steady`, or `bold`. |
| `som-budget-minutes` | Caller | the minute budget, or zero when play is open-ended | A positive budget, or `0` for open-ended play. |
| `som-score-every-in` | Caller, optional | the cadence as asserted | The cadence the caller stored. Empty leaves `som-score-every` as `15`. |
| `som-score-every` | Class rule | the steps between scores | `som-score-every-in` when that slot has a value, otherwise `15`. |

The same class rule writes the built-in `text-gen` slot. The sentence is "The level goal is level", the target, "at", and the ceiling. For target `5` and ceiling `bold` the sentence is "The level goal is level 5 at bold."

## Som-Progress-Projection

The caller writes every slot in this table. A counter that has not started is `0`. These slots may be empty: `som-gear-gate`, `som-max-hit`, `som-hit`, `som-score-page-exp`, `som-exp-estimate`, `som-position`, `som-flee-floor`, and `som-opponent-outlook`. `som-reading` is the relation above.

| Slot | Gloss | What the caller stores |
| --- | --- | --- |
| `som-event` | the event this projection answers | `score`, `death`, or `view`. |
| `som-clock-kind` | the kind stored on the clock | Compared with `som-kind`. A difference makes the clock stale. |
| `som-clock-target` | the target stored on the clock | Compared with `som-target-level`. A difference makes the clock stale. |
| `som-start-level` | the level on the first score | Level when the clock started. |
| `som-start-fraction` | the fraction on the first score | Fraction when the clock started. |
| `som-level` | the level on the latest score | Level on the latest score page. |
| `som-exp-to-level` | experience to level on the latest score page | Experience still to level. `som-exp-used` uses it when neither replacement is set. |
| `som-exp-span` | experience span taken from the first score on this level | `0` leaves the fraction empty. A positive span is the width of the level. |
| `som-exp-estimate` | experience to level after a receive line, before the next score | Used when `som-score-page-exp` is empty. |
| `som-score-page-exp` | experience to level on a score page that replaces the estimate | When set, `som-exp-used` prefers it. |
| `som-elapsed-minutes` | minutes since the first score | Assert this when the budget is greater than `0`. An empty value makes the remaining-minutes comparison record an error. |
| `som-score-count` | scores already folded into this projection | `0` makes a score due. |
| `som-first-score` | this score is the first one on the clock | `t` on the first score. With budget `0`, that score sets the notch to the ceiling. |
| `som-prior-notch` | the notch stored before this event | `cautious`, `steady`, or `bold`. |
| `som-cooldown-steps` | cooldown steps still stored | A death answers `30` on `som-cooldown-next`. While this slot is still `30`, a `behind` pace does not raise the notch. |
| `som-saves` | checkpoints stored on this level | `0` makes a checkpoint due. |
| `som-score-steps` | steps since the last score. Python stores 0 after a score is folded in | Reaching `som-score-every` makes a score due. |
| `som-score-forced` | the engine marked a score due, as after a fight | `t` makes a score due. |
| `som-met-in` | met was already stored | `t` makes `som-met` true without another level test. |
| `som-deadline-in` | deadline missed was already stored | `t` makes `som-deadline-missed` true. |
| `som-max-hit` | max hit on the latest score, if that page printed it | With `som-hit`, the health line can be computed. |
| `som-hit` | hit points the engine is using for this step | With `som-max-hit`, the health line can be computed. |
| `som-position` | the position word on the latest score | `resting` is the word rule 7 uses for `stand`. |
| `som-areas-known` | at least one area record is stored | Any value means an area is known. Omit the slot when none are. |
| `som-fighting` | the engine says the character is fighting | `t` while fighting. |
| `som-opponent-outlook` | not projected. Rules 5 and 6 are not licensed until a player proposal names the fight marker | Left empty. No rule reads it. |
| `som-repop-room` | the engine has seen a kill in this room | `t` blocks a cautious exit and can match rule 11. |
| `som-room-stale` | the session room record needs another look | `t` makes rule 11 attempt `look`. |
| `som-gear-gate` | the gear gate the engine copied, or empty | Rule 1 matches only while this slot is empty. A set gate falls through. |
| `som-flee-floor` | play.flee_hp as copied by the engine. Empty means the bold line is not applied | A bold health line is `missed` when hit is at most this floor. |
| `som-untried-exits` | exits this process has not taken | A `:seq` of direction symbols. `(:seq)` means none. |

## Som-Mobile-Reading

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-mobile-name` | Caller | the mobile name | The symbol an attempt names. |
| `som-outlook` | Caller | the consider outlook | `safe`, `even`, `risky`, `fatal`, `unknown`, or empty. Empty means the consider has not been taken. |
| `som-fresh` | Caller | the consider was taken in this room during this visit | `t` when this visit's consider is still fresh. Engage requires `t`. |
| `som-player` | Caller | the engine says this is a player | `t` when the engine says this is a player. Engage requires this to be other than `t`. A survey reading still includes a player. |

## Som-Level-Directive

The view creates an instance. The caller does not.

| Slot | Gloss | What a read returns |
| --- | --- | --- |
| `som-directive-role` | the role of this license | The role `som-role-for-rule` computed: `survey`, `escape`, `recover`, `engage`, `travel`, `hold`, or `checkpoint`. |
| `som-allow-social` | no blocks a greeting while this directive exists | The symbol `no` on every directive this library creates. |
| `som-attempts` | the attempts this license sends | The value `som-attempts-for-rule` computed. One attempt is `(:args role category preference argument)`. Several attempts are one `:seq`. A hold is `(:seq)`. |

## Conclusions on Som-Goal-View

Declared in `Som-Goal-View.km`. Each row is one conclusion. The paired rule slot is `<slot>-rule`, declared on the next line of that file, gloss `the rule for <slot>`.

A stale clock leaves pace, notch, met, deadline, score due, checkpoint due, the licensed rule, and the directive empty. Fraction can still be computed. The license does not read it.

A `<`, `>`, `<=`, or `>=` against an empty slot records an error. `som-needed`, `som-actual`, `som-sample-ready`, `som-pace-band`, and the deadline test use those comparisons. The caller asserts the numbers those rules read. `som-remaining-minutes` is present when both the budget and the elapsed minutes have values. When the budget is greater than `0`, assert elapsed minutes.

| Slot | Gloss | What a read returns |
| --- | --- | --- |
| `som-clock-stale` | the clock was started for a different kind or target | `t` when `som-clock-kind` differs from `som-kind`, or `som-clock-target` differs from `som-target-level`. A match leaves the slot empty. |
| `som-exp-used` | the experience figure fraction uses | `som-score-page-exp` when set, otherwise `som-exp-estimate` when set, otherwise `som-exp-to-level`. |
| `som-estimate-overwritten` | a score page replaced an experience estimate | `t` when both `som-score-page-exp` and `som-exp-estimate` have values. |
| `som-fraction` | fraction through the level | `1` minus `som-exp-used` divided by `som-exp-span`, when the span is greater than `0`. A span of `0` leaves the slot empty and records no error. |
| `som-span-reading` | the span is a positive first reading on this level | `first-reading-counted-as-width` when `som-exp-span` is greater than `0`. The rule does not test `som-first-score` and does not write `som-exp-span`. |
| `som-levels-earned` | levels earned since the clock started | Current level minus start level, plus the fraction, minus the start fraction. Empty when the fraction is empty. |
| `som-current-level-as-fraction` | level plus fraction | `som-level` plus `som-fraction`. Empty when the fraction is empty. |
| `som-remaining-levels` | target minus the fractional level | `som-target-level` minus `som-current-level-as-fraction`. Empty when that sum is empty. |
| `som-remaining-minutes` | budget minus elapsed minutes | `som-budget-minutes` minus `som-elapsed-minutes`, when both have values. |
| `som-needed` | levels per minute still required | `som-remaining-levels` divided by `som-remaining-minutes`, when remaining minutes are greater than `0`. |
| `som-actual` | levels per minute so far | `som-levels-earned` divided by `som-elapsed-minutes`, when elapsed minutes are greater than `0`. |
| `som-sample-ready` | two minutes and two scores have been seen | `t` when elapsed minutes are at least `2` and the score count is at least `2`. |
| `som-pace-band` | behind, on, or ahead once the sample is ready | `behind` when actual is below needed times `4/5`. `ahead` when actual is above needed times `6/5`. `on` on either edge and between them. Pace reads this only after the sample is ready. |
| `som-pace-withheld` | not set. A used-up unmet budget is behind, not a withheld band | Empty. The rule condition is `(not (t = t))`. |
| `som-pace` | the pace band | See the pace table below. |
| `som-met` | a score has shown the target level or higher | Empty on a stale clock. Otherwise `t` when `som-met-in` is `t`, or when `som-level` is at least `som-target-level`. |
| `som-deadline-missed` | the budget ran out unmet | Empty on a stale clock. Otherwise `t` when `som-deadline-in` is `t`, or when the budget is greater than `0`, remaining minutes are `0` or less, and the goal is unmet. |
| `som-raised-one` | the notch one step up, stopping at the ceiling | The prior notch when it already equals the ceiling. `steady` when the prior notch is `cautious`. `bold` when the prior notch is `steady` and the ceiling is `bold`. Otherwise the prior notch. |
| `som-dropped-one` | the notch one step down, stopping at cautious | `steady` from `bold`. `cautious` from `steady`. `cautious` from any other prior notch. |
| `som-dropped-on-death` | the notch after a death | `cautious` from `bold`. Otherwise `som-dropped-one`, so `steady` and `cautious` also answer `cautious`. |
| `som-cooldown-next` | the cooldown to store after this event | Empty on a stale clock. `30` on a death. Any other event answers `som-cooldown-steps`. |
| `som-notch-on-score` | the notch a score query stores | See the score notch table below. |
| `som-notch-on-view` | the notch a view query stores | The ceiling when the deadline is missed and the prior notch is still below the ceiling. Otherwise the prior notch. |
| `som-notch` | the notch after this event | Empty on a stale clock. A death reads `som-dropped-on-death`. A score reads `som-notch-on-score`. A view, and any other event, reads `som-notch-on-view`. |
| `som-notch-moved` | how the notch moved | Empty on a stale clock. A death answers `dropped`. A score answers `ceiling`, `raised`, `dropped`, or `unchanged` as in the score table. A view answers `ceiling` when it jumped, otherwise `unchanged`. |
| `som-score-due` | a score should be taken | Empty on a stale clock. Otherwise `t` when the score count is `0`, or `som-score-forced` is `t`, or `som-score-steps` has reached `som-score-every`. |
| `som-checkpoint-due` | this level has no checkpoint yet | Empty on a stale clock. Otherwise `t` when `som-saves` is `0`. |

`som-pace` answers in this order. The used-up budget is decided before any quotient. In this port `(4 / 0)` is `999999` and `(0 / 0)` is `1`, so the rule tests remaining minutes first.

| Situation | `som-pace` |
| --- | --- |
| Clock is stale | empty |
| Budget is missing or `0` | `open` |
| Remaining minutes are `0` or less, and the goal is unmet | `behind` |
| Remaining minutes are `0` or less, and the goal is met | empty |
| Sample is not ready | `sampling` |
| Sample is ready | `som-pace-band` |

A score sets `som-notch-on-score` and `som-notch-moved` as follows. The ladder is `cautious`, then `steady`, then `bold`.

| Situation | Notch | `som-notch-moved` |
| --- | --- | --- |
| Deadline missed and the goal is unmet | the ceiling | `ceiling` |
| Budget is `0` and this is the first score | the ceiling | `ceiling` |
| Pace is `behind` and the cooldown is `0` | `som-raised-one` | `raised`, or `unchanged` when the notch stayed |
| Pace is `ahead` | `som-dropped-one` | `dropped`, or `unchanged` at `cautious` |
| Pace is `on`, `open`, or `sampling` | the prior notch | `unchanged` |

A later open-ended score does not raise the notch again. Only the first score on a zero budget jumps to the ceiling. While `som-cooldown-steps` is still `30`, a `behind` pace does not raise the notch.

### Rule slots in Som-Goal-View.km

Each of these is a `Slot`. Its gloss is `the rule for` the paired conclusion. A read returns the same answer as that conclusion.

`som-clock-stale-rule`, `som-exp-used-rule`, `som-estimate-overwritten-rule`, `som-fraction-rule`, `som-levels-earned-rule`, `som-current-level-as-fraction-rule`, `som-remaining-levels-rule`, `som-remaining-minutes-rule`, `som-needed-rule`, `som-actual-rule`, `som-sample-ready-rule`, `som-pace-rule`, `som-pace-band-rule`, `som-pace-withheld-rule`, `som-span-reading-rule`, `som-met-rule`, `som-deadline-missed-rule`, `som-notch-rule`, `som-notch-moved-rule`, `som-cooldown-next-rule`, `som-raised-one-rule`, `som-dropped-one-rule`, `som-dropped-on-death-rule`, `som-notch-on-score-rule`, `som-notch-on-view-rule`, `som-score-due-rule`, `som-checkpoint-due-rule`.

## Hunt slots on Som-Goal-View

Declared in `Som-Level-Directive.km` and stored on `Som-Goal-View` by the second `(every Som-Goal-View has ...)`. The relation `som-licensed-directive` itself is declared in `som-licensed-directive.km`.

| Slot | Gloss | What a read returns |
| --- | --- | --- |
| `som-health-line` | missed, clear, or empty | Empty unless both `som-max-hit` and `som-hit` have values. `cautious` is `missed` at hit/max of `1/2` or less, otherwise `clear`. `steady` is `missed` at `1/3` or less, otherwise `clear`. `bold` is `missed` when `som-flee-floor` has a value and hit is at most that floor, otherwise `clear`. An empty floor on a bold line is `clear`. A notch other than `cautious`, `steady`, or `bold` leaves the line empty. |
| `som-survey-reading` | the first reading with no consider | The first `Som-Mobile-Reading` on `som-reading` whose `som-outlook` is empty. A player is included. The sequence order is the caller's order. |
| `som-engage-reading` | the first reading this notch will fight | The first reading that is fresh, whose `som-player` is other than `t`, and whose outlook is a fight for this notch. `safe` fights at `cautious`, `steady`, and `bold`. `even` fights at `steady` and `bold`. `risky` fights at `bold`. `fatal`, `unknown`, a missing outlook, and an empty notch are not fights. |
| `som-exit-allowed` | the notch may open an untried exit | `t` at `cautious` when pace is `behind` and `som-repop-room` is other than `t`. `t` at `steady` or `bold` when there is no engage reading and no survey reading. `sampling`, `on`, `ahead`, and `open` leave a cautious exit closed. |
| `som-licensed-rule` | the first hunt rule that matches | Empty on a stale clock. Otherwise the first matching number in the hunt table. The numbers are `1` through `14` with no branch that returns `5` or `6`. |
| `som-role-for-rule` | the role for the licensed rule | The role column below. Rules `1` and `14` leave it empty. |
| `som-attempts-for-rule` | the attempts for the licensed rule | The attempts column below. One `(:args ...)` is one attempt. Rules 10 and 12 read `som-exploration-attempt`. Rule 11's hold is `(:seq)`. |
| `som-licensed-directive-rule` | the rule for som-licensed-directive | The same answer as `som-licensed-directive`: one directive, or empty for a stale clock, an empty rule, rule `1`, and rule `14`. |

`som-health-line-rule`, `som-survey-reading-rule`, `som-engage-reading-rule`, `som-exit-allowed-rule`, `som-licensed-rule-rule`, `som-role-for-rule-rule`, and `som-attempts-for-rule-rule` are the paired rule slots. Each gloss is `the rule for` its conclusion. A read returns the same answer as that conclusion.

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
| 10 | No survey, no engage, exit allowed, and the exit seq is non-empty | `travel` | `(the som-exploration-attempt of Self)` |
| 11 | No survey, no engage, repop room, and pace is `ahead`, `on`, `open`, or `sampling` | `survey` or `hold` | `look` when the room is stale, otherwise `(:seq)` |
| 12 | Checkpoint is not due, exit is not allowed, the exit seq is non-empty, and rules 8 through 11 missed | `travel` | `(the som-exploration-attempt of Self)` |
| 13 | Checkpoint is due | `checkpoint` | `(:args checkpoint other save "")` |
| 14 | Nothing above | | No directive. |

Rule 12's attempts are `(:args travel movement recall "")` and then `(:args survey "information / communication" where "")` when both commands are known. The category that contains a slash is the string `"information / communication"`. The stored command name `where` is the string `"where"`. The attempt verb stays the symbol `where`. Rule 11's look attempt is `(:args survey objects look "")`. Rule 9's attempt is `(:args engage combat kill <name>)`. Rule 8's attempt is `(:args survey "information / communication" consider <name>)`. Rule 10's argument is `""`. The preference is the direction, and the direction is included only when it is a known allowed movement command.

The header of `Som-Level-Directive.km` names four engine rules that have already run: danger at `play.flee_hp`, leave a threat the engine did not engage, stand after a position refusal, and an owed reply. A personality yield has no slot here; re-gearing is a separate query in the gear package. `som-gear-gate` is read only by rule 1. Rules 10 and 12 read `som-exploration-attempt`.

A fighting view that misses rule 4 continues through the later rules. A missing consider is rule 8, including while fighting. An idle fighting view with a clear or empty health line, no mobiles, and no exits is rule 14. `som-opponent-outlook` has no reader.

## Som-Area

The caller asserts every slot. `som-explored` stays empty until the caller asserts that this character has been in the area.

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-area-name` | Caller | the area name | The name the caller stored. |
| `som-area-author` | Caller, optional | the author the areas listing printed | The author, or empty. |
| `som-level-low` | Caller | the low end of the listed level range | The integer low end. Empty when the caller did not parse a range. |
| `som-level-high` | Caller | the high end of the listed level range | The integer high end. Empty when the caller did not parse a range. |
| `som-explored` | Caller | the character has been in this area | `t` when this character has been there. Empty means listed and not explored. |

## Area conclusions on Som-Goal-View

Declared in `Som-Area-Choice.km`. That file does not declare a class. A third `(every Som-Goal-View has ...)` appends these slots. The paired rule slot is `<slot>-rule`.

A stale clock does not clear these three. They do not read pace, the notch, or `som-areas-known`. Hunt rule 3 is unchanged. No directive is licensed.

| Slot | Gloss | What a read returns |
| --- | --- | --- |
| `som-explored-area` | explored areas, in the caller's order | The `:seq` of projection areas whose `som-explored` is `t`. Empty when the projection has no area seq, or when none of those areas are explored. |
| `som-fitting-area` | explored areas whose range contains the character's level | The `:seq` of explored areas whose low and high both have values and whose range contains `som-level`, including the ends. Empty when the level is empty or none fit. An empty bound is not compared. |
| `som-optimal-area` | the explored area that shortens the time to the next level | One fitting area. The greatest `som-level-low` wins. The same low end breaks by the least `som-level-high`. The same bounds keep the caller's order. Empty when `som-fitting-area` is empty. |

`som-explored-area-rule`, `som-fitting-area-rule`, and `som-optimal-area-rule` are the paired rule slots. Each gloss is `the rule for` its conclusion. A read returns the same answer as that conclusion.

## Som-Known-Command

The caller asserts the name, and the category and help text when bootstrap stored them. `som-command-heading` and `som-command-allowed` are conclusions. Their paired slots are `som-command-heading-rule` and `som-command-allowed-rule`.

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-command-name` | Caller | the command name | The name the caller stored. `where` and `delete` are the strings `"where"` and `"delete"`. |
| `som-command-category` | Caller, optional | the help-index category | The stored category, or empty. A stored `""` is treated as blank. |
| `som-command-help` | Caller, optional | the stored help text | The help text, or empty. |
| `som-command-heading` | Rule | the category this command serves | The stored category when it has a value and is not `""`. Otherwise the SUMMARY heading for the name. Empty when the name is empty or is not on that list. `consider` with a blank category is `"information / communication"`. |
| `som-command-allowed` | Rule | the catalog may return this command | `t` when the name has a value and is not `quit`, `"delete"`, `murder`, `steal`, `password`, or `"!"`. Empty for those names and for an empty name. |

## Command conclusions on Som-Goal-View

Declared in `Som-Command-Choice.km`. That file does not declare a class. A fourth `(every Som-Goal-View has ...)` appends these slots. `som-command-goal` is declared beside them and is not in that form.

| Slot | Gloss | What a read returns |
| --- | --- | --- |
| `som-command-goal` | the goal whose commands are asked | The symbol the caller asserted: `explore`, `recover`, `survey`, `escape`, `engage`, `look`, or `checkpoint`. Empty until then. |
| `som-player-command` | commands stored on the current situation | `(the som-known-command of (curr-situation))` when that seq has a value and is not `(:seq)`. Empty otherwise. |
| `som-command-category-for-goal` | the category that goal uses | `movement` for `explore` and `recover`. `"information / communication"` for `survey`. `combat` for `escape` and `engage`. `objects` for `look`. `other` for `checkpoint`. Empty when the goal is empty or unknown. |
| `som-command-for-goal` | known commands that serve the asked goal | The `:seq` of allowed commands whose heading equals that category, in bootstrap order. Empty when the category is empty or the player command seq is empty. |
| `som-movement-exit` | untried exits that are known movement commands | The `:seq` of untried exits for which some allowed command has heading `movement` and the same name. Empty when either seq is empty or none match. |
| `som-recall-known` | recall is a known movement command | `t` when an allowed command is named `recall` and its heading is `movement`. Empty otherwise. |
| `som-where-known` | where is a known information command | `t` when an allowed command is named `"where"` and its heading is `"information / communication"`. Empty otherwise. |
| `som-exploration-attempt` | the attempts that explore from the known commands | For rule 10, one `(:args travel movement <direction> "")` per `som-movement-exit`, or `(:seq)` when that slot is empty. For rule 12, `recall` then `where` as each one is known. One of them is a single `:args`. Neither is `(:seq)`. Empty for every other licensed rule. |

`som-player-command-rule`, `som-command-category-for-goal-rule`, `som-command-for-goal-rule`, `som-movement-exit-rule`, `som-recall-known-rule`, `som-where-known-rule`, and `som-exploration-attempt-rule` are the paired rule slots. Each gloss is `the rule for` its conclusion. A read returns the same answer as that conclusion. `som-command-goal` has no rule.

The attempts do not read `som-optimal-area`. They do not name a path.

## Som-Explored-Room

The caller asserts the name. The exits from this room are `som-room-exit`. `som-room-in-area` is the one area of this room.

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-place-name` | Caller | the name of the explored room | The name the caller stored. |
| `som-safe-room` | Caller | t when this room is known to be safe | `t` when the caller knows the room is safe. `f` when the caller knows it is not. Empty when unknown. |

## Som-Room-Exit

The caller asserts the direction, the far room when it is known, and either flag that applies. An empty flag means that step is not required. A locked door has both flags. A closed door has the open flag.

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-exit-direction` | Caller | the direction this room allows | The direction the caller stored. |
| `som-exit-to` | Caller | the explored room this direction enters | The far room, or empty when that room is unknown. |
| `som-requires-open` | Caller | this direction must be opened | `t` when the door must be opened. Empty otherwise. |
| `som-requires-unlock` | Caller | this direction must be unlocked | `t` when the door must be unlocked. Empty otherwise. |

## Route conclusions on Som-Route

The caller asserts `som-route-from` and `som-route-to`. `som-route-found` and `som-route-exits` are conclusions. Their paired slots are `som-route-found-rule` and `som-route-exits-rule`. Both conclusion slots carry `dont-cache-values` `t`. Internal fluent N-to-1 slots `som-route-context-in`, `som-route-context`, and `som-route-context-rule` scope recursive requests. The context rule returns the supplied root context, or Self for a root request. Child lookup includes the derived context, recognizing the root for cycle detection and keeping cached results within one search. After the exits change, the caller asks with a new `Som-Route`. Replacing the room's exit seq uses `now-has`.

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-route-from` | Caller | the explored room the route starts from | The room the caller named. |
| `som-route-to` | Caller | the explored room the route reaches | The room the caller named. |
| `som-route-found` | Rule | exit sequences that reach the destination, in exit order | The `:seq` of arriving exit sequences, in the order the rooms list their exits. `(:seq)` when the search runs and every exit is rejected. Empty when the two rooms are the same, or when an endpoint, the exit sequence, or the explored-room sequence is missing. |
| `som-route-exits` | Rule | the exits to take, in order | The first sequence in `som-route-found`. `(:seq)` when the two rooms are the same. Empty when no connection is known. |

Each room contributes the first exit, in that room's listed order, whose far room is the destination or can continue to it. An exit back to the room already being searched is skipped. An exit whose far room is not on the situation's `som-explored-room` seq is skipped. An exit with no `som-exit-to` is not a step. `som-requires-open` and `som-requires-unlock` stay on the exit. The seq does not add a command for either flag.

## Safe-room conclusions on Som-Safe-Room-View

The caller asserts `som-safe-room` on the explored room and may assert `som-safe-room-area` on the view. `som-safe-room-in-area`, `som-safe-area`, and `som-safe-room-needs-evidence` are conclusions. Their paired slots are `som-safe-room-in-area-rule`, `som-safe-area-rule`, and `som-safe-room-needs-evidence-rule`. After an index, a flag, or an area link changes, the caller asks with a new `Som-Safe-Room-View`.

| Slot | Writer | Gloss | What a read returns |
| --- | --- | --- | --- |
| `som-safe-room-area` | Caller | the area whose known safe rooms are asked | The area the caller named. Empty when the room list was not asked. |
| `som-safe-room-in-area` | Rule | indexed safe rooms in the asked area, in caller order | The `:seq` of indexed rooms in that area whose `som-safe-room` is `t`. `(:seq)` when the area was asked and none qualify, or when the index is missing or empty. Nil when no area was asked. |
| `som-safe-area` | Rule | areas named by an indexed safe room, in first-room order | The `:seq` of those areas, once each, in the order of the first indexed safe room that names them. `(:seq)` when none qualify, or when the index is missing or empty. |
| `som-safe-room-needs-evidence` | Rule | indexed safe rooms that name no area | The `:seq` of indexed rooms whose `som-safe-room` is `t` and whose `som-room-in-area` is empty. `(:seq)` when every indexed safe room has an area, or when the index is missing or empty. |

## Skeletons

Each class stores `(superclasses (Thing))`. The caller asserts every slot. A read returns that value. No rule writes it, and the level question does not read it. `Som-Personality-View` reads `som-personality-company`, `som-emotional-tendency`, and `som-social-proclivity`. `som-worn-slot` is declared once, on `Som-Gear-Piece`. `Som-Gear-Goal` asserts that same slot for the equipment slot the goal replaces. `som-rejects` is one `:seq` of `good`, `evil`, and `neutral`.

| Class | Slot | Gloss |
| --- | --- | --- |
| `Som-Social-Connection` | `som-bond-name` | the other character's name |
| `Som-Social-Connection` | `som-standing` | unknown, noticed, greeted, talking, grouped, or avoid |
| `Som-Social-Connection` | `som-pending` | empty, tell, or say |
| `Som-Social-Connection` | `som-pending-text` | the line a reply is owed |
| `Som-Social-Connection` | `som-last-utterance` | the last line sent to this character |
| `Som-Social-Connection` | `som-turns` | how many times this character was spoken to |
| `Som-Social-Connection` | `som-last-room` | the room name when this character was last seen |
| `Som-Social-Connection` | `som-bond-company` | empty, following, or refused |
| `Som-Personality` | `som-personality-name` | hunter, traveler, or companion, when a name was configured |
| `Som-Personality` | `som-bearing` | intent, civil, or sociable |
| `Som-Personality` | `som-personality-company` | solo, civil, or companion |
| `Som-Personality` | `som-manner` | spare, plain, or warm |
| `Som-Personality` | `som-emotional-tendency` | joy, anger, fear, or calm |
| `Som-Personality` | `som-social-proclivity` | friendly, or using |
| `Som-Gear-Piece` | `som-short` | the short description |
| `Som-Gear-Piece` | `som-keyword` | the word look or compare accepted |
| `Som-Gear-Piece` | `som-location` | worn, carried, room, or other |
| `Som-Gear-Piece` | `som-worn-slot` | the equipment slot name |
| `Som-Gear-Piece` | `som-slot-index` | which one of a paired slot, in print order |
| `Som-Gear-Piece` | `som-holder` | the character, the room, or the other person |
| `Som-Gear-Piece` | `som-look-result` | empty, shown, nothing_special, ambiguous, missing, or blocked |
| `Som-Gear-Piece` | `som-description` | the look text |
| `Som-Gear-Piece` | `som-comparison` | empty, better, worse, same, or incomparable |
| `Som-Gear-Piece` | `som-compared-to` | the other short text in the compare sentence |
| `Som-Gear-Piece` | `som-enchant` | empty, success, exceptional, failed, disenchanted, or destroyed |
| `Som-Gear-Piece` | `som-gear-kind` | empty, weapon, or armor |
| `Som-Gear-Piece` | `som-weapon-type` | empty, or one of the eight weapon skills |
| `Som-Gear-Piece` | `som-wield-band` | empty, part, confident, skilled, adequate, clumsy, fumble, or lost |
| `Som-Gear-Piece` | `som-object-level` | the object level, when a sentence printed it |
| `Som-Gear-Piece` | `som-level-block` | empty, or refused |
| `Som-Gear-Piece` | `som-alignment-known` | the identify extra-flags clause has been read |
| `Som-Gear-Piece` | `som-alignment-block` | empty, or zapped |
| `Som-Gear-Piece` | `som-rejects` | sides that cannot wear this piece |
| `Som-Gear-Report` | `som-speaker` | who answered |
| `Som-Gear-Report` | `som-report-text` | the raw answer |
| `Som-Gear-Report` | `som-claim` | empty, better, worse, or same |
| `Som-Gear-Report` | `som-reported-type` | empty until the words name one of the eight weapon types |
| `Som-Weapon-Skill` | `som-weapon-skill-name` | sword, dagger, spear, mace, axe, flail, whip, polearm, or hand to hand |
| `Som-Weapon-Skill` | `som-weapon-percent` | the percent bare practice printed |
| `Som-Gear-Goal` | `som-gear-action` | replace or enchant |
| `Som-Gear-Goal` | `som-gear-risk` | cautious, steady, or bold, and not the level notch |
| `Som-Gear-Goal` | `som-gear-met` | the gear goal is met |
| `Som-Gear-Goal` | `som-practices-left` | practice sessions left on the last bare practice |
| `Som-Learned-Ability` | `som-ability-name` | the skill or spell name |
| `Som-Learned-Ability` | `som-ability-percent` | the percent the listing printed |
| `Som-Learned-Ability` | `som-ability-done` | the listing says this name is learned |
| `Som-Learned-Ability` | `som-group-only` | this name is bought only as a group |
| `Som-Practice-State` | `som-class-name` | empty, mage, cleric, thief, or warrior |
| `Som-Practice-State` | `som-trains` | training sessions from the score line |
| `Som-Practice-State` | `som-listing-stale` | the practice listing needs to be read again |
| `Som-Practice-State` | `som-offers-stale` | the gain offers need to be read again |
| `Som-Gain-Offer` | `som-offer-name` | the group or skill name gain list printed |
| `Som-Gain-Offer` | `som-offer-kind` | group or skill |
| `Som-Gain-Offer` | `som-offer-cost` | the train cost gain list printed |
| `Som-Practice-Room` | `som-room-name` | the room name |
| `Som-Practice-Room` | `som-practice-mark` | empty, accepted, or refused for practice |
| `Som-Practice-Room` | `som-gain-mark` | empty, accepted, or refused for gain |
| `Som-Alignment` | `som-alignment-word` | the word score printed |
| `Som-Alignment` | `som-alignment-integer` | the integer score printed, when the line had one |
| `Som-Alignment` | `som-alignment-side` | good, evil, or neutral |

## Mobile package additions

`Som-Mobile` subclasses `Thing`. The new relations are `som-known-mobile` /
`som-known-mobile-of` (range `Som-Mobile`, held by the player's situation) and
`som-mobile-last-room` / `som-mobile-last-room-of` (range `Som-Explored-Room`,
held by the encounter). Forward relations are N-to-1, original slots, with
domain Thing; inverses are declared beside them. Every added slot is fluent.
The seven conclusion/rule pairs extend `Som-Goal-View` in one `every` form. Aggression conclusions are on `Som-Aggression-View`.

| Slot | Owner and meaning |
| --- | --- |
| `som-mobile-search-from` | Caller-owned search origin on the view. |
| `som-mobile-search-status` | Public conclusion on Som-Goal-View; see the mobile contract. |
| `som-mobile-search-status-rule` | Rule expression for its public conclusion. |
| `som-experience-mobile` | Public conclusion on Som-Goal-View; see the mobile contract. |
| `som-experience-mobile-rule` | Rule expression for its public conclusion. |
| `som-mobile-needs-evidence` | Public conclusion on Som-Goal-View; see the mobile contract. |
| `som-mobile-needs-evidence-rule` | Rule expression for its public conclusion. |
| `som-reachable-mobile` | Public conclusion on Som-Goal-View; see the mobile contract. |
| `som-reachable-mobile-rule` | Rule expression for its public conclusion. |
| `som-mobile-target` | Public conclusion on Som-Goal-View; see the mobile contract. |
| `som-mobile-target-rule` | Rule expression for its public conclusion. |
| `som-mobile-destination` | Public conclusion on Som-Goal-View; see the mobile contract. |
| `som-mobile-destination-rule` | Rule expression for its public conclusion. |
| `som-mobile-route` | Public conclusion on Som-Goal-View; see the mobile contract. |
| `som-mobile-route-rule` | Rule expression for its public conclusion. |
| `som-mobile-experience` | Observed experience gain. |
| `som-mobile-experience-level` | Character level qualifying that gain. |
| `som-mobile-last-room` | Last observed room. |
| `som-mobile-last-room-of` | Inverse of the room relation. |
| `som-known-mobile` | Caller-owned encounter sequence on the player situation. |
| `som-known-mobile-of` | Inverse of the encounter relation. |
| `som-aggressive` | `t` when known aggressive, `f` when known not to be, empty when unknown. |
| `som-wanders` | `t` when the mobile wanders, `f` when it is known to stay, empty when unknown. |
| `som-wander-area` | Ordered areas this mobile wanders. Declared in `som-wander-area.km`. |
| `som-wander-area-of` | Inverse of the wander-area relation. |
| `som-room-in-area` | The one area of an explored room. Declared in `route/som-room-area.km`. |
| `som-room-in-area-of` | Inverse of the room-area relation. |

`Som-Aggression-View` subclasses `Thing`. The caller asserts `som-danger-from` and `som-danger-to`. The conclusions below are fluent. Each public conclusion has a paired `*-rule` slot. `som-danger-rooms` is the helper that lists rooms before their areas are read.

| Slot | Owner and meaning |
| --- | --- |
| `som-danger-from` | Caller-owned start room. |
| `som-danger-to` | Caller-owned destination room. |
| `som-aggressive-mobile` | Public conclusion. Aggressive nonplayers in encounter order. |
| `som-aggressive-mobile-rule` | Rule expression for its public conclusion. |
| `som-wandering-aggressive` | Public conclusion. Those aggressive nonplayers that wander. |
| `som-wandering-aggressive-rule` | Rule expression for its public conclusion. |
| `som-aggression-needs-evidence` | Public conclusion. Aggressive mobiles that cannot yet be placed on areas. |
| `som-aggression-needs-evidence-rule` | Rule expression for its public conclusion. |
| `som-danger-route` | Public conclusion. Exits from the start room to the destination. |
| `som-danger-route-rule` | Rule expression for its public conclusion. |
| `som-danger-rooms` | Helper. Start room, then each exit's far room. |
| `som-danger-rooms-rule` | Rule expression for the helper. |
| `som-danger-area` | Public conclusion. Area of each route room, in route order. |
| `som-danger-area-rule` | Rule expression for its public conclusion. |
| `som-danger-wanderer` | Public conclusion. Wandering aggressives whose areas meet that route. |
| `som-danger-wanderer-rule` | Rule expression for its public conclusion. |

Contracts and verification are in the [mobile guide](../../../src/resources/som-component-library/mobile/README.md).
Shared inputs `som-mobile-name` and `som-player` remain declared once in the
level reading component.

## Gear recovery additions

The gear package extends the existing piece and goal representations. New Thing
subclasses are `Som-Gear-Source`, `Som-Gear-State`, `Som-Gear-Projection`,
`Som-Gear-Step`, `Som-Regear-Request`, `Som-Regear-Task`, and
`Som-Regear-Choice`. New player relations are `som-known-gear-source` /
`som-known-gear-source-of` (one sequence, range Som-Gear-Source) and
`som-gear-state` / `som-gear-state-of` (current snapshot, range Som-Gear-State).
All additions are fluent N-to-1 slots. Existing description, worn slot/index,
level, alignment, holder, risk, and report vocabulary is reused. See the
[gear guide](../../../src/resources/som-component-library/gear/README.md)
for public contracts, policy and uncertainty limits, and examples.

| Slot | Declaring file | Meaning |
| --- | --- | --- |
| `som-gear-source-kind` | `Som-Gear-Source.km` | room, shop, corpse, mobile, or player. |
| `som-gear-source-item` | `Som-Gear-Source.km` | the Som-Gear-Piece this observation describes. |
| `som-gear-source-room` | `Som-Gear-Source.km` | the last assessed room of this source. |
| `som-gear-source-price` | `Som-Gear-Source.km` | the observed purchase price in the purse currency. |
| `som-gear-source-available` | `Som-Gear-Source.km` | t for an assessed available source; f for a known unavailable source. |
| `som-gear-source-permitted` | `Som-Gear-Source.km` | the caller permits acquisition from this source. |
| `som-gear-source-accessible` | `Som-Gear-Source.km` | non-equipment access and route prerequisites have been assessed. |
| `som-gear-source-requires` | `Som-Gear-Source.km` | the equipment sequence required before this acquisition. |
| `som-gear-source-loot-known` | `Som-Gear-Source.km` | the mobile is known to yield this item; examination alone is insufficient. |
| `som-gear-source-model-known` | `Som-Gear-Source.km` | the stated equipment prerequisites are a supported conditional combat model. |
| `som-gear-source-assessed-level` | `Som-Gear-Source.km` | the character level qualifying the combat assessment. |
| `som-gear-source-risk` | `Som-Gear-Source.km` | the assessed acquisition risk: cautious, steady, or bold. |
| `som-gear-source-report` | `Som-Gear-Source.km` | optional Som-Gear-Report provenance, not proof of availability. |
| `som-gear-source-yields` | `Som-Gear-Source.km` | optional explicitly evidenced mobile loot bundle; must include the offered piece. |
| `som-gear-owned` | `Som-Gear-State.km` | the complete sequence of gear currently possessed. |
| `som-gear-equipped` | `Som-Gear-State.km` | the complete sequence of gear currently worn. |
| `som-gear-coins` | `Som-Gear-State.km` | coins remaining in the observed or projected purse. |
| `som-gear-room` | `Som-Gear-State.km` | the observed or projected current room. |
| `som-gear-confirmed` | `Som-Gear-State.km` | t only for a caller-confirmed observation snapshot. |
| `som-gear-defeated` | `Som-Gear-State.km` | mob encounter identities already defeated in this observed or projected history. |
| `som-step-kind` | `Som-Gear-Step.km` | travel, take, buy, loot, defeat-loot, or equip. |
| `som-step-item` | `Som-Gear-Step.km` | the gear piece this proposed step serves. |
| `som-step-source` | `Som-Gear-Step.km` | the source observation supporting this proposal. |
| `som-step-route` | `Som-Gear-Step.km` | the exit sequence attached to a travel proposal. |
| `som-step-cost` | `Som-Gear-Step.km` | coins spent by this step. |
| `som-step-before` | `Som-Gear-Step.km` | the observed or hypothetical state before the step. |
| `som-step-after` | `Som-Gear-Step.km` | the hypothetical state if the step succeeds. |
| `som-step-request` | `Som-Gear-Step.km` | the re-gearing request owning this proposal. |
| `som-step-observation` | `Som-Gear-Step.km` | the confirmed snapshot from which this strategy was derived. |
| `som-regear-goal` | `Som-Regear-Request.km` | the Som-Gear-Goal this request serves. |
| `som-regear-start` | `Som-Regear-Request.km` | the current confirmed Som-Gear-State. |
| `som-regear-limit-in` | `Som-Regear-Request.km` | optional transition budget; default 16. |
| `som-regear-reserve-in` | `Som-Regear-Request.km` | optional coins to leave unspent; default zero. |
| `som-regear-context` | `Som-Regear-Request.km` | regear context. |
| `som-regear-context-rule` | `Som-Regear-Request.km` | the rule for som-regear-context. |
| `som-regear-risk` | `Som-Regear-Request.km` | regear risk. |
| `som-regear-risk-rule` | `Som-Regear-Request.km` | the rule for som-regear-risk. |
| `som-regear-limit` | `Som-Regear-Request.km` | regear limit. |
| `som-regear-limit-rule` | `Som-Regear-Request.km` | the rule for som-regear-limit. |
| `som-regear-reserve` | `Som-Regear-Request.km` | regear reserve. |
| `som-regear-reserve-rule` | `Som-Regear-Request.km` | the rule for som-regear-reserve. |
| `som-regear-observations` | `Som-Regear-Request.km` | regear observations. |
| `som-regear-observations-rule` | `Som-Regear-Request.km` | the rule for som-regear-observations. |
| `som-regear-input-status` | `Som-Regear-Request.km` | regear input status. |
| `som-regear-input-status-rule` | `Som-Regear-Request.km` | the rule for som-regear-input-status. |
| `som-regear-task` | `Som-Regear-Request.km` | regear task. |
| `som-regear-task-rule` | `Som-Regear-Request.km` | the rule for som-regear-task. |
| `som-regear-status` | `Som-Regear-Request.km` | regear status. |
| `som-regear-status-rule` | `Som-Regear-Request.km` | the rule for som-regear-status. |
| `som-regear-strategy` | `Som-Regear-Request.km` | regear strategy. |
| `som-regear-strategy-rule` | `Som-Regear-Request.km` | the rule for som-regear-strategy. |
| `som-regear-next-step` | `Som-Regear-Request.km` | regear next step. |
| `som-regear-next-step-rule` | `Som-Regear-Request.km` | the rule for som-regear-next-step. |
| `som-regear-final-state` | `Som-Regear-Request.km` | regear final state. |
| `som-regear-final-state-rule` | `Som-Regear-Request.km` | the rule for som-regear-final-state. |
| `som-regear-cost` | `Som-Regear-Request.km` | regear cost. |
| `som-regear-cost-rule` | `Som-Regear-Request.km` | the rule for som-regear-cost. |
| `som-task-root` | `Som-Regear-Task.km` | the root request owning this bounded task. |
| `som-task-goals` | `Som-Regear-Task.km` | pieces to have equipped together. |
| `som-task-state` | `Som-Regear-Task.km` | the task input state. |
| `som-task-seen` | `Som-Regear-Task.km` | items on the active dependency chain. |
| `som-task-limit` | `Som-Regear-Task.km` | remaining transition budget. |
| `som-task-reserve` | `Som-Regear-Task.km` | coins reserved for ancestors and the caller. |
| `som-task-context` | `Som-Regear-Task.km` | task context. |
| `som-task-context-rule` | `Som-Regear-Task.km` | the rule for som-task-context. |
| `som-task-goals-known` | `Som-Regear-Task.km` | task goals known. |
| `som-task-goals-known-rule` | `Som-Regear-Task.km` | the rule for som-task-goals-known. |
| `som-task-compatible` | `Som-Regear-Task.km` | task compatible. |
| `som-task-compatible-rule` | `Som-Regear-Task.km` | the rule for som-task-compatible. |
| `som-task-missing` | `Som-Regear-Task.km` | task missing. |
| `som-task-missing-rule` | `Som-Regear-Task.km` | the rule for som-task-missing. |
| `som-task-target` | `Som-Regear-Task.km` | task target. |
| `som-task-target-rule` | `Som-Regear-Task.km` | the rule for som-task-target. |
| `som-task-usable` | `Som-Regear-Task.km` | task usable. |
| `som-task-usable-rule` | `Som-Regear-Task.km` | the rule for som-task-usable. |
| `som-task-options` | `Som-Regear-Task.km` | task options. |
| `som-task-options-rule` | `Som-Regear-Task.km` | the rule for som-task-options. |
| `som-task-successes` | `Som-Regear-Task.km` | task successes. |
| `som-task-successes-rule` | `Som-Regear-Task.km` | the rule for som-task-successes. |
| `som-task-choice` | `Som-Regear-Task.km` | task choice. |
| `som-task-choice-rule` | `Som-Regear-Task.km` | the rule for som-task-choice. |
| `som-task-steps` | `Som-Regear-Task.km` | task steps. |
| `som-task-steps-rule` | `Som-Regear-Task.km` | the rule for som-task-steps. |
| `som-task-final` | `Som-Regear-Task.km` | task final. |
| `som-task-final-rule` | `Som-Regear-Task.km` | the rule for som-task-final. |
| `som-choice-task` | `Som-Regear-Choice.km` | the task this acquisition serves. |
| `som-choice-source` | `Som-Regear-Choice.km` | the candidate source; absent for equipping owned gear. |
| `som-choice-eligible` | `Som-Regear-Choice.km` | choice eligible. |
| `som-choice-eligible-rule` | `Som-Regear-Choice.km` | the rule for som-choice-eligible. |
| `som-choice-price` | `Som-Regear-Choice.km` | choice price. |
| `som-choice-price-rule` | `Som-Regear-Choice.km` | the rule for som-choice-price. |
| `som-choice-pre-task` | `Som-Regear-Choice.km` | choice pre task. |
| `som-choice-pre-task-rule` | `Som-Regear-Choice.km` | the rule for som-choice-pre-task. |
| `som-choice-pre-steps` | `Som-Regear-Choice.km` | choice pre steps. |
| `som-choice-pre-steps-rule` | `Som-Regear-Choice.km` | the rule for som-choice-pre-steps. |
| `som-choice-pre-state` | `Som-Regear-Choice.km` | choice pre state. |
| `som-choice-pre-state-rule` | `Som-Regear-Choice.km` | the rule for som-choice-pre-state. |
| `som-choice-route` | `Som-Regear-Choice.km` | choice route. |
| `som-choice-route-rule` | `Som-Regear-Choice.km` | the rule for som-choice-route. |
| `som-choice-travel` | `Som-Regear-Choice.km` | choice travel. |
| `som-choice-travel-rule` | `Som-Regear-Choice.km` | the rule for som-choice-travel. |
| `som-choice-prefix-count` | `Som-Regear-Choice.km` | choice prefix count. |
| `som-choice-prefix-count-rule` | `Som-Regear-Choice.km` | the rule for som-choice-prefix-count. |
| `som-choice-ready` | `Som-Regear-Choice.km` | choice ready. |
| `som-choice-ready-rule` | `Som-Regear-Choice.km` | the rule for som-choice-ready. |
| `som-choice-arrived` | `Som-Regear-Choice.km` | choice arrived. |
| `som-choice-arrived-rule` | `Som-Regear-Choice.km` | the rule for som-choice-arrived. |
| `som-choice-acquired` | `Som-Regear-Choice.km` | choice acquired. |
| `som-choice-acquired-rule` | `Som-Regear-Choice.km` | the rule for som-choice-acquired. |
| `som-choice-equipped` | `Som-Regear-Choice.km` | choice equipped. |
| `som-choice-equipped-rule` | `Som-Regear-Choice.km` | the rule for som-choice-equipped. |
| `som-choice-prefix` | `Som-Regear-Choice.km` | choice prefix. |
| `som-choice-prefix-rule` | `Som-Regear-Choice.km` | the rule for som-choice-prefix. |
| `som-choice-tail` | `Som-Regear-Choice.km` | choice tail. |
| `som-choice-tail-rule` | `Som-Regear-Choice.km` | the rule for som-choice-tail. |
| `som-choice-steps` | `Som-Regear-Choice.km` | choice steps. |
| `som-choice-steps-rule` | `Som-Regear-Choice.km` | the rule for som-choice-steps. |
| `som-choice-final` | `Som-Regear-Choice.km` | choice final. |
| `som-choice-final-rule` | `Som-Regear-Choice.km` | the rule for som-choice-final. |
| `som-choice-cost` | `Som-Regear-Choice.km` | choice cost. |
| `som-choice-cost-rule` | `Som-Regear-Choice.km` | the rule for som-choice-cost. |
| `som-known-gear-source` | `som-player-gear-source.km` | the gear source observations indexed by this player. |
| `som-known-gear-source-of` | `som-player-gear-source.km` | the inverse of som-known-gear-source. |
| `som-gear-state` | `som-player-gear-state.km` | the current confirmed equipment and purse snapshot. |
| `som-gear-state-of` | `som-player-gear-state.km` | the inverse of som-gear-state. |
| `som-gear-usable` | `Som-Gear-Piece.km` | Affirmative player-specific usability assessment. |
| `som-gear-wanted` | `Som-Gear-Goal.km` | Explicit desired worn loadout. |

## Provision additions

`Som-Provision-Shop`, `Som-Food-Source`, `Som-Drink-Source`, and `Som-Provision-View` subclass `Thing`. The new relations are `som-shop-room` / `som-shop-room-of` (range `Som-Explored-Room`), `som-fountain-room` / `som-fountain-room-of` (range `Som-Explored-Room`), `som-supply-shop` / `som-supply-shop-of` (range `Som-Provision-Shop`), `som-known-shop` / `som-known-shop-of` (range `Som-Provision-Shop`, held by the player's situation), `som-known-food` / `som-known-food-of` (range `Som-Food-Source`), `som-known-drink` / `som-known-drink-of` (range `Som-Drink-Source`), and `som-shop-keeper` / `som-shop-keeper-of` (range `Som-Npc`). Forward relations are N-to-1, original slots, with domain Thing. Inverses declare instance-of, cardinality, fluent-status, and text-gloss. Every added slot is fluent. `som-open-shop` and the supply conclusions are on `Som-Provision-View`. The caller asserts no hunger slot and no thirst slot.

| Slot | Declaring file | Meaning |
| --- | --- | --- |
| `som-shop-name` | `Som-Provision-Shop.km` | the name of this shop. |
| `som-shop-room` | `Som-Provision-Shop.km` | the explored room where this shop is. |
| `som-shop-room-of` | `Som-Provision-Shop.km` | inverse of the shop-room relation. |
| `som-shop-vessel` | `Som-Provision-Shop.km` | one sequence of fillable container names. Unset or `(:seq)` sells none that are known. |
| `som-shop-keeper` | `Som-Provision-Shop.km` | the shopkeeper NPC who keeps this shop, when the caller has named one. |
| `som-shop-keeper-of` | `Som-Provision-Shop.km` | inverse of the shop-keeper relation. |
| `som-food-name` | `Som-Food-Source.km` | the name of this food. |
| `som-drink-name` | `Som-Drink-Source.km` | the name of this drink. |
| `som-drink-means` | `Som-Drink-Source.km` | `buy` or `fill`. Any other value is incomplete. |
| `som-drink-vessel` | `Som-Drink-Source.km` | the one container name used when the means is `fill`. |
| `som-fountain-room` | `Som-Drink-Source.km` | the explored room whose fountain fills a container. |
| `som-fountain-room-of` | `Som-Drink-Source.km` | inverse of the fountain-room relation. |
| `som-supply-shop` | `som-supply-shop.km` | the shop that sells this food or bought drink. |
| `som-supply-shop-of` | `som-supply-shop.km` | inverse of the supply-shop relation. |
| `som-known-shop` | `som-player-shop.km` | the player's ordered shop index. |
| `som-known-shop-of` | `som-player-shop.km` | inverse of the known-shop relation. |
| `som-known-food` | `som-player-food.km` | the player's ordered food index. |
| `som-known-food-of` | `som-player-food.km` | inverse of the known-food relation. |
| `som-known-drink` | `som-player-drink.km` | the player's ordered drink index. |
| `som-known-drink-of` | `som-player-drink.km` | inverse of the known-drink relation. |
| `som-open-shop` | `Som-Provision-View.km` | indexed shops with a room whose keeper, when named, is a shopkeeper. |
| `som-open-shop-rule` | `Som-Provision-View.km` | the rule for som-open-shop. |
| `som-food-supply` | `Som-Provision-View.km` | indexed foods whose shop is open. |
| `som-food-supply-rule` | `Som-Provision-View.km` | the rule for som-food-supply. |
| `som-drink-supply` | `Som-Provision-View.km` | indexed drinks that can be bought or filled. |
| `som-drink-supply-rule` | `Som-Provision-View.km` | the rule for som-drink-supply. |
| `som-provision-needs-evidence` | `Som-Provision-View.km` | incomplete foods, then drinks, then shops that are not open. |
| `som-provision-needs-evidence-rule` | `Som-Provision-View.km` | the rule for som-provision-needs-evidence. |

Contracts and verification are in the [provision guide](../../../src/resources/som-component-library/provision/README.md).

## Alignment additions

`Som-Alignment-View` subclasses `Thing`. The new relation is `som-score-alignment` / `som-score-alignment-of` (range `Som-Alignment`, held by the player's situation). It is N-to-1, an original slot, with domain Thing. The inverse declares instance-of, cardinality, fluent-status, and text-gloss. `som-alignment-choice` is a fluent on the player situation and is not a relation. `som-mobile-side`, `som-mobile-alignment`, and `som-no-align` are fluents on `Som-Mobile`. `som-maintained-side`, `som-excluded-mobile`, and `som-alignment-needs-evidence` are conclusion/rule pairs on `Som-Alignment-View`. `som-excluded-area` and `som-aligned-area` are conclusion/rule pairs on `Som-Goal-View`. `Som-Alignment` is unchanged and still has no rule. Wear slots `som-alignment-known`, `som-alignment-block`, and `som-rejects` stay on `Som-Gear-Piece`.

| Slot | Declaring file | Meaning |
| --- | --- | --- |
| `som-alignment-choice` | `som-alignment-choice.km` | the side selected at character creation: good, neutral, or evil. |
| `som-score-alignment` | `som-player-alignment.km` | the latest score alignment for this player. |
| `som-score-alignment-of` | `som-player-alignment.km` | inverse of the score-alignment relation. |
| `som-mobile-side` | `som-mobile-align.km` | good, neutral, or evil, when the integer is unknown. |
| `som-mobile-alignment` | `som-mobile-align.km` | the alignment integer of this mobile. |
| `som-no-align` | `som-mobile-align.km` | t when a defeat of this mobile does not change alignment. |
| `som-maintained-side` | `Som-Alignment-View.km` | the creation choice, or else the score side. |
| `som-maintained-side-rule` | `Som-Alignment-View.km` | the rule for som-maintained-side. |
| `som-excluded-mobile` | `Som-Alignment-View.km` | remembered mobiles whose defeat would move the maintained side. |
| `som-excluded-mobile-rule` | `Som-Alignment-View.km` | the rule for som-excluded-mobile. |
| `som-alignment-needs-evidence` | `Som-Alignment-View.km` | excluded mobiles that have neither an integer nor a side. |
| `som-alignment-needs-evidence-rule` | `Som-Alignment-View.km` | the rule for som-alignment-needs-evidence. |
| `som-excluded-area` | `Som-Alignment-View.km` | projected areas whose placed nonplayers would all move the maintained side. |
| `som-excluded-area-rule` | `Som-Alignment-View.km` | the rule for som-excluded-area. |
| `som-aligned-area` | `Som-Alignment-View.km` | fitting areas that are not excluded for the maintained side. |
| `som-aligned-area-rule` | `Som-Alignment-View.km` | the rule for som-aligned-area. |

Contracts and verification are in the [alignment guide](../../../src/resources/som-component-library/alignment/README.md).

## Personality additions

`Som-Personality-View` subclasses `Thing`. The new relation is `som-character-personality` / `som-character-personality-of` (range `Som-Personality`, held by the player's situation). It is N-to-1, an original slot, with domain Thing. The inverse declares instance-of, cardinality, fluent-status, and text-gloss. `som-emotional-tendency` and `som-social-proclivity` are fluents on `Som-Personality`. `som-connection-form`, `som-connection-manner`, `som-join-likelihood`, `som-role-play`, and `som-personality-needs-evidence` are conclusion/rule pairs on `Som-Personality-View`. `Som-Social-Connection` is unchanged and still has no rule. Speech slots `som-personality-name`, `som-bearing`, and `som-manner` stay on `Som-Personality` and these rules leave them unread. The view does read `som-personality-company`.

| Slot | Declaring file | Meaning |
| --- | --- | --- |
| `som-emotional-tendency` | `Som-Personality.km` | joy, anger, fear, or calm. |
| `som-social-proclivity` | `Som-Personality.km` | friendly, or using. |
| `som-character-personality` | `som-player-personality.km` | the personality asserted for this player. |
| `som-character-personality-of` | `som-player-personality.km` | inverse of the personality relation. |
| `som-connection-form` | `Som-Personality-View.km` | how this character forms a bond. |
| `som-connection-form-rule` | `Som-Personality-View.km` | the rule for som-connection-form. |
| `som-connection-manner` | `Som-Personality-View.km` | happily, heated, wary, or politely. |
| `som-connection-manner-rule` | `Som-Personality-View.km` | the rule for som-connection-manner. |
| `som-join-likelihood` | `Som-Personality-View.km` | often, rarely, or never, for taking a role in a clan or guild. |
| `som-join-likelihood-rule` | `Som-Personality-View.km` | the rule for som-join-likelihood. |
| `som-role-play` | `Som-Personality-View.km` | how this character plays a role. |
| `som-role-play-rule` | `Som-Personality-View.km` | the rule for som-role-play. |
| `som-personality-needs-evidence` | `Som-Personality-View.km` | personality when the link is missing, otherwise each unrecognized required feature. |
| `som-personality-needs-evidence-rule` | `Som-Personality-View.km` | the rule for som-personality-needs-evidence. |

Contracts and verification are in the [personality guide](../../../src/resources/som-component-library/personality/README.md).

## Fiscal additions

`Som-Jewel-Shop`, `Som-Gemstone`, `Som-Fiscal-Goal`, `Som-Floor`, `Som-Purse`, and `Som-Fiscal-View` subclass `Thing`. The new relations are `som-known-jeweler` / `som-known-jeweler-of` (range `Som-Jewel-Shop`, held by the player's situation), `som-gem-shop` / `som-gem-shop-of` (range `Som-Jewel-Shop`), `som-known-gem` / `som-known-gem-of` (range `Som-Gemstone`, held by the player's situation), and `som-fiscal-goal` / `som-fiscal-goal-of` (range `Som-Fiscal-Goal`, held by the view). Forward relations are N-to-1, original slots, with domain Thing. Inverses declare instance-of, cardinality, fluent-status, and text-gloss. Every added slot is fluent. `Som-Jewel-Shop` reuses `som-shop-name` and `som-shop-room` and does not redeclare them. It is not in the range of `som-known-shop`. `som-gold` and `som-silver` are fluents on the player situation and are not relations. The conclusion/rule pairs are on `Som-Fiscal-View`. `Som-Floor` and `Som-Purse` are the helpers that count coins. `som-gear-coins` is unchanged.

| Slot | File | Gloss |
| --- | --- | --- |
| `som-gold` | `som-player-money.km` | gold coins carried. |
| `som-silver` | `som-player-money.km` | silver coins carried. |
| `som-known-jeweler` | `som-player-jeweler.km` | includes the jewelry shop known to this player. |
| `som-known-jeweler-of` | `som-player-jeweler.km` | is a jewelry shop known to. |
| `som-gem-name` | `Som-Gemstone.km` | the name of this gemstone. |
| `som-gem-worth` | `Som-Gemstone.km` | the silver value counted in wealth. |
| `som-gem-weight` | `Som-Gemstone.km` | the carried weight of this gemstone. |
| `som-gem-price` | `Som-Gemstone.km` | the shop price in silver. |
| `som-gem-held` | `Som-Gemstone.km` | t when this gemstone is carried. |
| `som-gem-shop` | `som-gem-shop.km` | the jewelry shop that sells this gemstone. |
| `som-gem-shop-of` | `som-gem-shop.km` | sells this gemstone. |
| `som-known-gem` | `som-player-gem.km` | includes the gemstone known to this player. |
| `som-known-gem-of` | `som-player-gem.km` | is a gemstone known to. |
| `som-wealth-target` | `Som-Fiscal-Goal.km` | the least silver value wealth may have after a purchase. |
| `som-weight-ceiling` | `Som-Fiscal-Goal.km` | the greatest wealth weight a purchase may leave. |
| `som-fiscal-goal` | `som-player-fiscal.km` | is judged against this fiscal goal. |
| `som-fiscal-goal-of` | `som-player-fiscal.km` | is the fiscal goal of. |
| `som-floor-numerator` | `Som-Floor.km` | the nonnegative integer to divide. |
| `som-floor-divisor` | `Som-Floor.km` | the positive divisor. |
| `som-floor-low` | `Som-Floor.km` | the quotient accumulated so far. |
| `som-floor-bit` | `Som-Floor.km` | the power of two still to try. |
| `som-floor-quotient` | `Som-Floor.km` | the nonnegative integer quotient. |
| `som-floor-quotient-rule` | `Som-Floor.km` | the rule for som-floor-quotient. |
| `som-purse-value` | `Som-Purse.km` | a silver total to normalize. |
| `som-purse-gold` | `Som-Purse.km` | gold coins in the normalized remainder. |
| `som-purse-gold-rule` | `Som-Purse.km` | the rule for som-purse-gold. |
| `som-purse-silver` | `Som-Purse.km` | silver coins in the normalized remainder. |
| `som-purse-silver-rule` | `Som-Purse.km` | the rule for som-purse-silver. |
| `som-purse-weight` | `Som-Purse.km` | carried weight of the normalized coins. |
| `som-purse-weight-rule` | `Som-Purse.km` | the rule for som-purse-weight. |
| `som-coin-silver` | `Som-Fiscal-View.km` | gold and silver converted at 100 silver per gold. |
| `som-coin-silver-rule` | `Som-Fiscal-View.km` | the rule for som-coin-silver. |
| `som-coin-weight` | `Som-Fiscal-View.km` | carried weight of the asserted gold and silver. |
| `som-coin-weight-rule` | `Som-Fiscal-View.km` | the rule for som-coin-weight. |
| `som-held-worth` | `Som-Fiscal-View.km` | silver value of carried gemstones. |
| `som-held-worth-rule` | `Som-Fiscal-View.km` | the rule for som-held-worth. |
| `som-held-weight` | `Som-Fiscal-View.km` | carried weight of carried gemstones. |
| `som-held-weight-rule` | `Som-Fiscal-View.km` | the rule for som-held-weight. |
| `som-wealth-silver` | `Som-Fiscal-View.km` | coin value plus the value of carried gemstones. |
| `som-wealth-silver-rule` | `Som-Fiscal-View.km` | the rule for som-wealth-silver. |
| `som-wealth-weight` | `Som-Fiscal-View.km` | coin weight plus the weight of carried gemstones. |
| `som-wealth-weight-rule` | `Som-Fiscal-View.km` | the rule for som-wealth-weight. |
| `som-wealth-met` | `Som-Fiscal-View.km` | t when wealth meets the target, or when no target is set. |
| `som-wealth-met-rule` | `Som-Fiscal-View.km` | the rule for som-wealth-met. |
| `som-weight-met` | `Som-Fiscal-View.km` | t when wealth weight meets the ceiling, or when no ceiling is set. |
| `som-weight-met-rule` | `Som-Fiscal-View.km` | the rule for som-weight-met. |
| `som-light-gem` | `Som-Fiscal-View.km` | offered gemstones whose purchase lowers wealth weight and keeps the fiscal goal. |
| `som-light-gem-rule` | `Som-Fiscal-View.km` | the rule for som-light-gem. |
| `som-fiscal-needs-evidence` | `Som-Fiscal-View.km` | missing coins, incomplete gemstones, and jewelry shops with no room. |
| `som-fiscal-needs-evidence-rule` | `Som-Fiscal-View.km` | the rule for som-fiscal-needs-evidence. |

Contracts and verification are in the [fiscal guide](../../../src/resources/som-component-library/fiscal/README.md).

## Class and race additions

`Som-Class` and `Som-Race` subclass `Thing`. `Som-Class` declares no slot. `som-class-name` stays on `Som-Practice-State` and is not redeclared. The new relations are `som-character-class` / `som-character-class-of` (range `Som-Class`, held by the player's situation) and `som-character-race` / `som-character-race-of` (range `Som-Race`, held by the player's situation). Forward relations are N-to-1, original slots, with domain Thing. Inverses declare instance-of, cardinality, fluent-status, and text-gloss. Every added slot is fluent. The train rules read `som-character-race`. They do not read `som-character-class`. `Som-Service-View` answers the class names for `pick-lock`, `heal`, and `buff`.

| Slot | File | Gloss |
| --- | --- | --- |
| `som-race-name` | `Som-Race.km` | human, elf, dwarf, or giant. |
| `som-class-primary` | `Som-Race.km` | the class primary stat asserted on this race. |
| `som-race-primary` | `Som-Race.km` | the race primary stats asserted on this race, in caller order. |
| `som-character-class` | `som-player-race.km` | the class asserted for this player. |
| `som-character-class-of` | `som-player-race.km` | is the class of. |
| `som-character-race` | `som-player-race.km` | the race asserted for this player. |
| `som-character-race-of` | `som-player-race.km` | is the race of. |
| `som-service-name` | `Som-Service-View.km` | pick-lock, heal, or buff. |
| `som-service-class` | `Som-Service-View.km` | class names that supply the asked service. |
| `som-service-class-rule` | `Som-Service-View.km` | the rule for som-service-class. |
| `som-buff-name` | `Som-Service-View.km` | the lasting buff asked for. |
| `som-buff-class` | `Som-Service-View.km` | class names that supply the asked buff. |
| `som-buff-class-rule` | `Som-Service-View.km` | the rule for som-buff-class. |

Contracts are in the [class and race guide](../../../src/resources/som-component-library/class-race/README.md).

## Train additions

`Som-Stat` and `Som-Train-View` subclass `Thing`. The new relations are `som-known-stat` / `som-known-stat-of` (range `Som-Stat`, held by the player's situation) and `som-known-ability` / `som-known-ability-of` (range `Som-Learned-Ability`, held by the player's situation). Forward relations are N-to-1, original slots, with domain Thing. Inverses declare instance-of, cardinality, fluent-status, and text-gloss. Every added slot is fluent. `som-known-ability` does not redeclare the ability slots. The conclusion/rule pairs are on `Som-Train-View`. None uses `dont-cache-values`.

| Slot | File | Gloss |
| --- | --- | --- |
| `som-stat-name` | `Som-Stat.km` | strength, intelligence, wisdom, dexterity, or constitution. |
| `som-stat-current` | `Som-Stat.km` | the permanent value the caller read. |
| `som-stat-maximum` | `Som-Stat.km` | the maximum the caller asserts for this stat. |
| `som-known-stat` | `som-player-train.km` | includes the stat known to this player. |
| `som-known-stat-of` | `som-player-train.km` | is a stat known to. |
| `som-known-ability` | `som-player-train.km` | includes the learned ability known to this player. |
| `som-known-ability-of` | `som-player-train.km` | is a learned ability known to. |
| `som-stat-gap` | `Som-Train-View.km` | incomplete stats, then a missing wisdom frame, class primary, or race primary. |
| `som-stat-gap-rule` | `Som-Train-View.km` | the rule for som-stat-gap. |
| `som-skill-gap` | `Som-Train-View.km` | learned abilities still missing a name, a done mark, or a group-only mark. |
| `som-skill-gap-rule` | `Som-Train-View.km` | the rule for som-skill-gap. |
| `som-stat-order` | `Som-Train-View.km` | stats still short of their maximum, wisdom first. |
| `som-stat-order-rule` | `Som-Train-View.km` | the rule for som-stat-order. |
| `som-skill-order` | `Som-Train-View.km` | skills still to practice, in the caller's order. |
| `som-skill-order-rule` | `Som-Train-View.km` | the rule for som-skill-order. |
| `som-train-order` | `Som-Train-View.km` | the stat order followed by the skill order. |
| `som-train-order-rule` | `Som-Train-View.km` | the rule for som-train-order. |
| `som-train-needs-evidence` | `Som-Train-View.km` | the stat gap followed by the skill gap. |
| `som-train-needs-evidence-rule` | `Som-Train-View.km` | the rule for som-train-needs-evidence. |
| `som-train-first-gap` | `Som-Train-View.km` | a missing constitution frame once the other stats are complete. |
| `som-train-first-gap-rule` | `Som-Train-View.km` | the rule for som-train-first-gap. |
| `som-train-first` | `Som-Train-View.km` | wisdom then constitution while each is short of 18 and of its maximum. |
| `som-train-first-rule` | `Som-Train-View.km` | the rule for som-train-first. |
| `som-train-choice` | `Som-Train-View.km` | the stats to raise now, the help line before any other stat. |
| `som-train-choice-rule` | `Som-Train-View.km` | the rule for som-train-choice. |
| `som-practice-choice` | `Som-Train-View.km` | abilities to raise once wisdom and constitution have reached the help line. |
| `som-practice-choice-rule` | `Som-Train-View.km` | the rule for som-practice-choice. |

Contracts and verification are in the [train guide](../../../src/resources/som-component-library/train/README.md).

## NPC additions

`Som-Npc` and `Som-Npc-View` subclass `Thing`. The new relations are `som-known-npc` / `som-known-npc-of` (range `Som-Npc`, held by the player's situation) and `som-shop-keeper` / `som-shop-keeper-of` (range `Som-Npc`, held by a `Som-Provision-Shop`). Forward relations are N-to-1, original slots, with domain Thing. Inverses declare instance-of, cardinality, fluent-status, and text-gloss. Every added slot is fluent. The conclusion/rule pairs are on `Som-Npc-View`. `som-open-shop` is the provision helper that reads a named keeper. None uses `dont-cache-values`.

| Slot | File | Gloss |
| --- | --- | --- |
| `som-npc-name` | `Som-Npc.km` | the name of this being. |
| `som-consider-mark` | `Som-Npc.km` | shopkeeper, mota, pet, charmed, mobile, room, or refused. |
| `som-npc-type` | `Som-Npc.km` | shopkeeper, healer, trainer, practitioner, changer, pet, or charmed. |
| `som-known-npc` | `som-player-npc.km` | includes the being this player has considered. |
| `som-known-npc-of` | `som-player-npc.km` | is a being considered by. |
| `som-unattackable` | `Som-Npc-View.km` | named beings whose consider mark withholds an attack. |
| `som-unattackable-rule` | `Som-Npc-View.km` | the rule for som-unattackable. |
| `som-attackable` | `Som-Npc-View.km` | named beings whose consider mark is a kill verdict. |
| `som-attackable-rule` | `Som-Npc-View.km` | the rule for som-attackable. |
| `som-npc-needs-evidence` | `Som-Npc-View.km` | considered beings whose name, mark, or type is not yet settled. |
| `som-npc-needs-evidence-rule` | `Som-Npc-View.km` | the rule for som-npc-needs-evidence. |

Contracts and verification are in the [npc guide](../../../src/resources/som-component-library/npc/README.md).

## Class hall objects

The `class-hall` folder adds `Som-Class-Hall` and `Som-Class-Hall-View` as
Thing subclasses. The fluent N-to-1 relations have domain Thing:

| Relation | Inverse | Range | Declared in |
| --- | --- | --- | --- |
| `som-known-hall` | `som-known-hall-of` | `Som-Class-Hall` | `som-player-hall.km` |
| `som-hall-room` | `som-hall-room-of` | `Som-Explored-Room` | `som-hall-room.km` |

Input slots are `som-hall-class` in `Som-Class-Hall.km` and
`som-hall-search-from` in `Som-Class-Hall-View.km`. That view owns the following
conclusion slots and their identically named `-rule` slots:

- `som-hall-player-class` / `som-hall-player-class-rule`.
- `som-class-hall` / `som-class-hall-rule`.
- `som-hall-needs-evidence` / `som-hall-needs-evidence-rule`.
- `som-hall-excluded-room` / `som-hall-excluded-room-rule`.
- `som-hall-reachable` / `som-hall-reachable-rule`.
- `som-hall-target` / `som-hall-target-rule`.
- `som-hall-destination` / `som-hall-destination-rule`.
- `som-hall-route` / `som-hall-route-rule`.
- `som-hall-next-exit` / `som-hall-next-exit-rule`.
- `som-hall-search-status` / `som-hall-search-status-rule`.

`som-route-excluded-room` is an optional fluent N-to-1 slot on `Som-Route`.
It contains a room sequence; recursive requests inherit the same exclusions.

## Trade shops

`Som-Trade-Shop`, `Som-Shop-Offer`, and `Som-Shop-View` subclass `Thing`. The new relations are `som-known-trade` / `som-known-trade-of` (range `Som-Trade-Shop`), `som-known-offer` / `som-known-offer-of` (range `Som-Shop-Offer`), and `som-offer-shop` / `som-offer-shop-of` (range `Som-Trade-Shop`). The shop reuses `som-shop-name`, `som-shop-room`, and `som-shop-keeper`. Every added slot is fluent. None uses `dont-cache-values`.

| Slot | File | Gloss |
| --- | --- | --- |
| `som-shop-trade` | `Som-Trade-Shop.km` | magic, weapon, armor, boat, pet, or general, one sequence. |
| `som-known-trade` | `som-player-trade.km` | includes the trade shop known to this player. |
| `som-known-trade-of` | `som-player-trade.km` | is a trade shop known to. |
| `som-offer-name` | `Som-Shop-Offer.km` | the listed name of this good. |
| `som-offer-level` | `Som-Shop-Offer.km` | the listed level of this good. |
| `som-offer-price` | `Som-Shop-Offer.km` | the listed price in silver. |
| `som-offer-count` | `Som-Shop-Offer.km` | the listed count, or unlimited when the line shows none. |
| `som-offer-shop` | `Som-Shop-Offer.km` | the trade shop that sells this good. |
| `som-offer-shop-of` | `Som-Shop-Offer.km` | sells this listed good. |
| `som-known-offer` | `som-player-offer.km` | includes the listed good known to this player. |
| `som-known-offer-of` | `som-player-offer.km` | is a listed good known to. |
| `som-sought-name` | `Som-Shop-View.km` | the listed name to find. |
| `som-sought-shop` | `Som-Shop-View.km` | the one shop to search, when the caller names one. |
| `som-sought-trade` | `Som-Shop-View.km` | magic, weapon, armor, boat, pet, or general. |
| `som-open-trade` | `Som-Shop-View.km` | indexed trade shops with a room whose keeper, when named, is a shopkeeper. |
| `som-open-trade-rule` | `Som-Shop-View.km` | the rule for som-open-trade. |
| `som-priced-offer` | `Som-Shop-View.km` | listed lines with a price, a count, and an open shop. |
| `som-priced-offer-rule` | `Som-Shop-View.km` | the rule for som-priced-offer. |
| `som-item-offer` | `Som-Shop-View.km` | listed lines of the sought name, at the sought shop when one is named. |
| `som-item-offer-rule` | `Som-Shop-View.km` | the rule for som-item-offer. |
| `som-item-shop` | `Som-Shop-View.km` | open shops that sell the sought name. |
| `som-item-shop-rule` | `Som-Shop-View.km` | the rule for som-item-shop. |
| `som-shops-of-trade` | `Som-Shop-View.km` | open shops whose trade sequence names the sought trade. |
| `som-shops-of-trade-rule` | `Som-Shop-View.km` | the rule for som-shops-of-trade. |
| `som-trade-gap` | `Som-Shop-View.km` | incomplete offers, shops that are not open, and open shops with no trade. |
| `som-trade-gap-rule` | `Som-Shop-View.km` | the rule for som-trade-gap. |

Contracts are in the [trade guide](../../../src/resources/som-component-library/trade/README.md).

## Other players

`Som-Other-Player`, `Som-Murder-Attempt`, and `Som-Social-View` subclass `Thing`. The relations are `som-known-player` / `som-known-player-of` (range `Som-Other-Player`) and `som-player-attempt` / `som-player-attempt-of` (range `Som-Murder-Attempt`). `som-social-room` and `som-entered-player` are inputs and declare no inverse. Every added slot is fluent. None uses `dont-cache-values`.

| Slot | File | Gloss |
| --- | --- | --- |
| `som-other-name` | `Som-Other-Player.km` | the name of this other player. |
| `som-hostile-count` | `Som-Other-Player.km` | how many dated murder attempts are recorded for this attacker. |
| `som-trust-mark` | `Som-Other-Player.km` | trusted, uncertain, or untrustworthy. |
| `som-attempt-at` | `Som-Murder-Attempt.km` | the date-time of this murder attempt. |
| `som-player-attempt` | `som-player-attempt.km` | includes this player's murder attempts in occurrence order. |
| `som-player-attempt-of` | `som-player-attempt.km` | is a murder attempt of. |
| `som-known-player` | `som-known-player.km` | includes the other player known to this player. |
| `som-known-player-of` | `som-known-player.km` | is an other player known to. |
| `som-social-room` | `Som-Social-View.km` | the explored room that was entered. |
| `som-entered-player` | `Som-Social-View.km` | the other player who entered that room. |
| `som-room-stance` | `Som-Social-View.km` | leave, attack, or stand, or (:seq) when no stance is required. |
| `som-room-stance-rule` | `Som-Social-View.km` | the rule for som-room-stance. |
| `som-social-gap` | `Som-Social-View.km` | players missing trust facts, and an explored room whose safety is unset. |
| `som-social-gap-rule` | `Som-Social-View.km` | the rule for som-social-gap. |

Contracts are in the [social guide](../../../src/resources/som-component-library/social/README.md).
