# Learned commands

This package names the known commands that serve an asked goal, and the exploration attempts hunt rules 10 and 12 send. The caller asserts each command, and one sequence of them, inside one `Som-Agentic-Player` situation. `Som-Command-Choice.km` writes the conclusions on `Som-Goal-View`. It does not declare a class of its own.

`som-known-command` is that sequence, in the order bootstrap stored the commands. The view copies it onto `som-player-command` when the sequence has a value and is not `(:seq)`. `som-command-goal` is caller-asserted on the view. The symbols are `explore`, `recover`, `survey`, `escape`, `engage`, `look`, and `checkpoint`.

Exploration reads `som-licensed-rule`, the stored commands, and the untried exits. The level directive chooses the rule and sends `(the som-exploration-attempt of Self)` for rules 10 and 12. Those attempts do not name a path. The area they serve, when one explored area fits the level, remains `som-optimal-area`.

Load the complete `src/resources/som-component-library` with `(load-lib)`.

| File | Responsibility |
| --- | --- |
| `Som-Known-Command.km` | One learned command: name, optional stored category, and optional help text. The heading and the allowed flag are conclusions. |
| `som-player-command.km` | `som-known-command` / `som-known-command-of`. The situation's ordered sequence of commands. The filename avoids colliding with `Som-Known-Command.km` on a case-insensitive volume. |
| `Som-Command-Choice.km` | The commands that serve the asked goal, and the exploration attempts, on `Som-Goal-View`. |

## Assert the commands on the situation

Replace the situation's command sequence with `now-has`. A second `has` keeps the first sequence. Assert `som-command-category` when bootstrap stored one. Leave it empty, or store `""`, when the heading is the SUMMARY row for that name. `som-command-help` may be empty. The choice does not read the help text. The names `where` and `delete` are the strings `"where"` and `"delete"`. Those spellings are reserved as symbols.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*Cmd-score has (instance-of (Som-Known-Command))
              (som-command-name (score))))
(in-situation *PlayerA
  (*Cmd-kill has (instance-of (Som-Known-Command))
             (som-command-name (kill))
             (som-command-category (movement))))
(in-situation *PlayerA
  (*Cmd-where has (instance-of (Som-Known-Command))
              (som-command-name ("where"))))
(in-situation *PlayerA
  (*Cmd-password has (instance-of (Som-Known-Command))
                 (som-command-name (password))))
(in-situation *PlayerA
  (*Cmd-save has (instance-of (Som-Known-Command))
             (som-command-name (save))))
(in-situation *PlayerA
  (*Cmd-quit has (instance-of (Som-Known-Command))
             (som-command-name (quit))))
(in-situation *PlayerA
  (*Cmd-north has (instance-of (Som-Known-Command))
              (som-command-name (north))))
(in-situation *PlayerA
  (*Cmd-bang has (instance-of (Som-Known-Command))
             (som-command-name ("!"))))
(in-situation *PlayerA
  (*Cmd-xyzzy has (instance-of (Som-Known-Command))
              (som-command-name (xyzzy))))
(in-situation *PlayerA
  (*PlayerA has (som-known-command ((:seq *Cmd-score *Cmd-kill *Cmd-where
                                           *Cmd-password *Cmd-save *Cmd-quit
                                           *Cmd-north *Cmd-bang *Cmd-xyzzy)))))
(in-situation *PlayerA
  (*View has (instance-of (Som-Goal-View))
             (som-command-goal (survey))))
```

`som-known-command` holds one sequence. The commands are members of that sequence, in the order the caller asserted them.

## Ask from the goal view

```lisp
(in-situation *PlayerA (the som-command-heading of *Cmd-north))
; => (movement)
(in-situation *PlayerA (the som-command-heading of *Cmd-kill))
; => (movement)
(in-situation *PlayerA (the som-command-heading of *Cmd-where))
; => ("information / communication")
(in-situation *PlayerA (the som-command-heading of *Cmd-bang))
; => (other)
(in-situation *PlayerA (the som-command-for-goal of *View))
; => ((:seq *Cmd-score *Cmd-where))
```

A blank category uses the SUMMARY row whose name equals `som-command-name`. The rows use `movement`, `group`, `objects`, `"information / communication"`, `combat`, and `other`. The row for `consider` is `"information / communication"`. `xyzzy` has no row, so its heading is empty. A stored category wins, including when it differs from the row: `kill` stored as `movement` stays `movement`.

`quit`, `"delete"`, `murder`, `steal`, `password`, and `"!"` are not commands the catalog may return. `quit` has an empty allowed flag. `password` has an information heading and stays out of `survey`. `"!"` has the heading `other` and stays out of `checkpoint`.

The same assertions with another goal, read on a view that has not been asked yet, answer:

| Goal | `som-command-for-goal` |
| --- | --- |
| `explore` | `((:seq *Cmd-kill *Cmd-north))` |
| `engage` | `((:seq))` |
| `checkpoint` | `((:seq *Cmd-save))` |
| `look` | `((:seq))` |

`explore` and `recover` use `movement`, so the stored category on `kill` includes it in `explore`. `engage` uses `combat`, and this listing has no combat heading, so the answer is `((:seq))`. `look` uses `objects` and is `((:seq))` for the same reason. `checkpoint` uses `other` and keeps `save`. `survey` uses `"information / communication"`. An empty goal, or a goal other than these seven, leaves the category empty and leaves `som-command-for-goal` empty.

`group` is a SUMMARY heading and is not one of those categories. `follow`, `group`, `gtell`, and `split` stay out of `som-command-for-goal`.

All package slots are fluent. Assertions and computed values stay in the player's situation. Another player's situation can use the same command names with its own categories and its own sequence. One player who stored `north` as `movement` and `score` with a blank category answers `((:seq *Cmd-north))` for `explore`. Another player who stored `north` as `combat` and `east` as `movement` answers `((:seq *Cmd-east))`. Each player's read of the other's sequence is empty.

## Conclusion contracts

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The consumer is an agent that already has the commands bootstrap stored and wants the ones that serve one goal, or the attempts hunt rules 10 and 12 send. The caller owns the commands, their order, any stored category, the asked goal, and the untried exits.

Empty means the slot has no value. `(:seq)` means the question was answered and nothing qualified.

| Conclusion | Question and evidence | Selection, absence, and limits |
| --- | --- | --- |
| `som-command-heading` | Which category does this command serve? | The stored `som-command-category` when it has a value and is not `""`. Otherwise the SUMMARY row for `som-command-name`. Empty when the name is empty or has no row. |
| `som-command-allowed` | May the catalog return this command? | `t` when the name has a value and is not `quit`, `"delete"`, `murder`, `steal`, `password`, or `"!"`. Empty for those names and for an empty name. |
| `som-player-command` | Which commands are stored on this situation? | The situation's `som-known-command` sequence when it has a value and is not `(:seq)`. Empty when that sequence is missing or `(:seq)`. |
| `som-command-category-for-goal` | Which heading does the asked goal use? | `movement` for `explore` and `recover`. `"information / communication"` for `survey`. `combat` for `escape` and `engage`. `objects` for `look`. `other` for `checkpoint`. Empty when the goal is empty or unknown. |
| `som-command-for-goal` | Which allowed known commands have that heading? | Bootstrap order. `(:seq)` when the category and the command sequence both have values and no command matches. Empty when the category is empty or the player command sequence is empty. |
| `som-movement-exit` | Which untried exits are allowed movement commands? | Exit order. An exit qualifies when some allowed command has heading `movement` and the same name. `(:seq)` when both sequences have values and no exit matches. Empty when the player command sequence or `som-untried-exits` is missing or `(:seq)`. |
| `som-recall-known` | Is `recall` an allowed movement command? | `t` when one is. Empty otherwise. |
| `som-where-known` | Is `"where"` an allowed information command? | `t` when the name is `"where"` and the heading is `"information / communication"`. Empty otherwise. |
| `som-exploration-attempt` | What do hunt rules 10 and 12 send? | Rule 10 is one `(:args travel movement <direction> "")` per movement exit, in exit order, or `(:seq)` when `som-movement-exit` has no exits. The directive still exists. Rule 12 is `(:seq (:args travel movement recall "") (:args survey "information / communication" where ""))` when both are known. Only `recall` is `(:args travel movement recall "")`. Only `"where"` is `(:args survey "information / communication" where "")`. Neither is `(:seq)`. Empty for every other licensed rule. |

The `where` command is the string `"where"`. The survey attempt names the symbol `where`. Rule 10's argument is `""`. A stored category other than `movement` leaves that exit out. A blank category uses the SUMMARY row, so `north` is `movement`.

`escape` and `engage` both use `combat`, so `som-command-for-goal` returns every allowed command with that heading. The level directive's engage attempt is `kill`.

The paired `som-command-heading-rule`, `som-command-allowed-rule`, `som-player-command-rule`, `som-command-category-for-goal-rule`, `som-command-for-goal-rule`, `som-movement-exit-rule`, `som-recall-known-rule`, `som-where-known-rule`, and `som-exploration-attempt-rule` slots hold the expressions. A read of a rule slot returns the same answer as its conclusion. `som-command-goal` has no rule.

## What the choice leaves unread

The choice reads the situation's command sequence, each command's name, stored category, heading, and allowed flag, the asked goal, the projection's untried exits, and `som-licensed-rule`. Help text, pace, the notch, and `som-optimal-area` stay unread.

A projection with untried exits `north` and `east`, `north` stored as `combat`, and `east` blank, licenses rule 10 as `(:seq (:args travel movement east ""))`. No learned commands, with `north` still untried, licenses rule 10 as `(:seq)`. `"where"` alone, when rule 12 is licensed, is `(:args survey "information / communication" where "")`. `recall` stored as `movement` and `"where"` known together are `(:seq (:args travel movement recall "") (:args survey "information / communication" where ""))`. A view that still answers `som-optimal-area` as `(*Warren)` sends `(:seq (:args travel movement north ""))` for rule 10.

The first read of a view keeps that answer. After the command sequence, the asked goal, the untried exits, or the licensed rule changes, ask a new `Som-Goal-View`. The view already read keeps its previous commands and attempts. `som-command-heading` and `som-command-allowed` are cached on the command. After a stored category or a name changes, ask from a command frame that has not been read, on a new view.

## Verification

Run `clojure -M:test -n som.km.som-agent-goal-test` from the repository root. `known-commands-serve-the-asked-goal` covers the headings, the empty allowed flag on `quit`, and the `survey`, `explore`, `engage`, `checkpoint`, and `look` sequences. `exploration-follows-the-known-commands` covers a movement exit whose stored category is `combat`, rule 10 with no learned commands, rule 12 with `"where"` alone, and rule 10 beside `som-optimal-area`. `a-players-commands-stay-in-that-situation` gives each player a different category on the same command names. `the-directive-licenses-the-first-matching-rule` covers rule 12 when `recall` and `"where"` are both known.
