# KM lambda execution

Status: implemented. The contract is in [Architecture](../reference/Architecture.md).

Proposal. Knowledge Machine 2.5.45 calls a Lisp function at four places in a query. This note records that contract from the Users Manual and the Lisp sources, records what the Clojure port already does, and proposes the same four calls for the port. The procedure at each call is a Clojure function the caller registers. After that addition is implemented and tested, the lasting note moves to [docs/reference](../reference/Architecture.md). Names in [What can be added](#what-can-be-added) are proposals. They are not declared in the engine today.

The specification is KM 2.5.45. The Users Manual sections are 25 (procedural attachment), 26 (the top-level `km` and `km-unique` API), 29.13 (`:function`), 29.15 (user-defined set aggregation), and 29.16 (user-defined infix operators). The handlers are in `src/knowledge-machine/packages/interpreter.lisp` and `constraints.lisp`. `set-filter` is engine behavior. The Users Manual's constraint discussion names `at-least`, `at-most`, `exactly`, and `set-constraint`.

## Boundary

A registered function runs when a query reaches its name. Reading a file that contains `#'` stores the form. `(load-lib)` loads `.km` files and records `.lisp` paths on `:lisp`. Those `.lisp` files stay unevaluated. Startup continues to load both libraries with an empty error list. The prompt and HTTP keep passing an empty `#t` map and no function registry. `#.`, `#=`, top-level backquote, `(eval ...)`, `(setq ...)`, and `fastsave-kb` stay refused. [The outcome review](../port-outcome-review-2.md) records that there is no Common Lisp image. This proposal does not install one, and it does not evaluate the prompt command list in `*km-lisp-exprs*`.

The stored Lisp in `#'(LAMBDA ...)` stays data. The port does not interpret that body, does not expand `bq-backquote`, `bq-comma`, `bq-comma-at`, or `bq-comma-dot`, and does not provide `CAR`, `LET`, `IF`, `SETF`, or the other heads those bodies call. A query that reaches a Lisp lambda records a user error. A load does not. The form is ignored, and a constraint that called it is skipped, so the violation is not recorded. The load of the file still succeeds.

`(function ...)` is the Lisp function form. The reader builds it from `#'`. `(:function ...)` is a structured value, a synonym for `:seq`. The two heads are different. `participants` in `prototypes.lisp` is an engine procedure, depth-limited to 10. This proposal leaves it alone.

The knowledge base stays a value the caller holds. A callback re-enters that value. One caller uses a given value at a time.

## What KM evaluates

| Site | When it runs | What the function receives | What KM does with the return |
| --- | --- | --- | --- |
| `(function lispcode)` on a slot, Users Manual §25 | The slot is queried. The handler pattern is `(function ?lispcode)`, and the comment records that this is Lisp `function`, the `#'` reader. | Zero arguments. `Self` has already been replaced. | `listify` the primary value. Every element must pass `fully-evaluatedp`. |
| Quoted `aggregation-function` on a `Set-Aggregation-Slot`, Users Manual §29.15 | `(the SLOT of values)` and the slot's class includes `Set-Aggregation-Slot`. | The whole list of values, as one argument. | A one-element list holding that single return. |
| A name in `*user-defined-infix-operators*`, Users Manual §29.16 | A three-element path whose middle symbol is registered. | The two evaluated sides, one argument each. | The same `listify` and `fully-evaluatedp` check as a zero-argument attachment. |
| `(set-filter designator)` in `constraints.lisp` | A slot read enforces the constraint. The interpreter handler only records it. | The whole value list, as one argument. | See [set-filter](#set-filter). The flag decides whether the kept list replaces the values. |

`funcall` and `apply` keep the primary return. Further Common Lisp values are dropped. A Clojure function has one return value, so that rule is already met. `listify` leaves a list as a list. Nil is a list, so a nil return stays nil. Any other atom becomes a one-element list.

### Zero-argument attachment

The Users Manual requires a Lisp function of zero arguments, written `#'(LAMBDA () ...)` or `(FUNCTION (LAMBDA () ...))`. KM substitutes the instance for `Self` before evaluation when the instance inherits the function. In 2.5.45, `bind-self` is `subst`. A `Self` inside a quote is replaced too, and so is a `Self` inside the lambda body. The function handler does not substitute again.

The handler evaluates `(function lispcode)` and calls it:

```lisp
(answer0 (funcall (eval (list 'function lispcode))))
(answer (listify answer0))
```

When every element of `answer` is `fully-evaluatedp`, that list is the slot value. Otherwise KM reports a user error. The message names the procedure and the raw return, `answer0`, and says the procedure should return a list of fully evaluated KM objects, for example instances, or a `:seq`, `:bag`, or `:pair` of instances.

```text
In call to external Lisp procedure
  <procedure>
Lisp procedure should return a list of fully evaluated KM objects (e.g.,
instances, or :seq/:bag/:pair of instances), but instead returned:
   <answer0>
```

`fully-evaluatedp` is true for an atom other than `*`, a quote that contains no nested `unquote`, a `(the-class ...)`, a `:set` only when it is already inside a structured value, and a structured list whose elements are fully evaluated. The predicate has no separate clause for a function object or a constraint. A constraint list fails the test. An atom passes the atom clause. The port's `fully-evaluated?` already follows this predicate, and `listify` already leaves nil as nil.

The manual's database example is a zero-argument lambda that calls `KM-UNIQUE0` for `(the material of Self)` and then `GET-DB`. The manual's graph-search example returns `(:seq ...)` from a path function. A body may itself build and call further lambdas. `core/has-example.km` does that: a zero-argument lambda calls `MAPCAR` on `#'(LAMBDA (CONCEPT) ...)` and `#'(LAMBDA (X Y) ...)`.

### Callbacks

The Users Manual tells an attached procedure and an infix body to call `km0` and `km-unique0`. Section 25 says those names are the within-reasoning calls and do not reset the goal stack, and that `km` and `km-unique` are the top-level calls and do reset it. Section 26 describes that top-level pair: they reinitialize the inference engine, return a list or one value, and take `:fail-mode` `error` or `fail`.

In 2.5.45 the definitions make `km0` synonymous with `km` and `km-unique0` synonymous with `km-unique`. Each function resets only when `*am-reasoning*` is nil. A query sets that flag, so a callback made while the query is running reaches `km-int` or `km-unique-int` and leaves the goal stack in place. A top-level call still resets. `tools/user-defined-operators.lisp` repeats the manual's instruction to call `km0` and `km-unique0` from an operator body.

`km-unique-int` expects one value. Several values produce a user error and the first value is kept. No value, with fail-mode `error`, produces a user error. Fail-mode `fail` returns nil.

The KM reader is case-sensitive. A name written in a `.km` file keeps the case that was written. The manual says Lisp names in such a file are written in upper case, and that a callback written in a `.lisp` file must protect its case with vertical bars or `#$`, because the Lisp reader folds case. The shipped library follows that: the calls are `KM-UNIQUE0` and `KM0`.

### The structured value

Section 29.13 defines `(:function ...)` as a synonym for `:seq`. The handler evaluates each element with `vals-to-val` and wraps `(:function ...)`. The same handler shape builds `:seq` and `:bag`. `km-functionp` is true for a list headed by `:function`. Taking a slot of that value is a user error. The port already wraps `:function`, already treats it as a structured list, and already reports that slot error. This proposal leaves that path in place.

### Set aggregation

Section 29.15 lets the user define a set aggregation slot. `sum`, `difference`, `product`, `quotient`, `max`, and `min` are built-in bag aggregation slots. `number` is a built-in set aggregation slot. A user slot is an instance of `Set-Aggregation-Slot` and stores `aggregation-function` as a quoted function. The manual's example is:

```km
(max-plus-one has (instance-of (Set-Aggregation-Slot))
              (aggregation-function ('#'(LAMBDA (VALS) (+ (APPLY #'MAX VALS) 1)))))
```

`(the max-plus-one of (:set 1 2 3))` answers `(4)`.

The handler reads `(the aggregation-function of SLOT)` with `km-unique-int`. The value must be a quoted expression: a list of length 2 headed by `quote`. KM then evaluates the second element, requires `functionp`, and calls `(apply function (list frames))`. The lambda's one argument is the whole list of values. The handler returns that result as a one-element list. This path does not call `listify` and does not call `fully-evaluatedp`.

Three user errors cover a missing definition, a value that is not quoted, and a quoted value that does not evaluate to a function. The quoted-function example in those messages is `(sum has (aggregation-function ('#'+)))`.

```text
No aggregation-function definition given for the Aggregation-Slot <slot>!
Function definition for Aggregation-Slot <slot> should be a
quoted function (eg. "(sum has (aggregation-function ('#'+)))"
Function definition for Aggregation-Slot <slot> should be
a function! (eg. "(sum has (aggregation-function ('#'+)))"
```

The manual says only set aggregation can be user-defined. Bag and sequence aggregation functions stay built in. Those built-ins use a different apply: `aggregate-vals` spreads the numbers, `(apply function vals)`. An empty `sum` or `average` is `(0)`. Another empty arithmetic aggregate becomes `(a Number)` through a query with fail-mode `error`. `min` and `max` on a non-singleton set of values use that spread apply as well.

The shipped declarations are quoted `(PVALS)` lambdas. `core/property-sum.km` and `tools/user-defined-set-aggregation-slots.km` store `property-sum` and `property-mult` that way. The bodies call `PROPERTY-SUM-FUNCTION` and `PROPERTY-MULT-FUNCTION`, which are defined in `tools/user-defined-set-aggregation-functions.lisp`.

### Infix operators

Section 29.16 adds a three-element path operator. `*user-defined-infix-operators*` defaults to nil in `header.lisp`. Each entry is `(name function)`. The manual's registration is a Lisp `setq` after the `defun`s, so the function object is in the list. A `.km` expression does not register an operator. The header comment says these operators do not write out, and a save ignores them.

On a three-element path, the handler looks up the middle symbol. When the registered value is not `functionp`, the user error says the implementation is not a Lisp function and mentions a missing `#'` prefix. Otherwise both sides are evaluated with `km-int`, each result passes through `vals-to-val`, and the function is applied to those two values. The return uses `listify` and `fully-evaluatedp`. The user error names the function and both arguments, then uses the same fully-evaluated sentence as a zero-argument attachment, with the phrase `one/a list`. Callbacks are `km0` and `km-unique0`, as in section 25.

```text
The specified implementation of infix operator <name> is not a Lisp function! (missing "#'" prefix?)
The specified implementation was: <value>
```

The component library's registration is the `setq` at the end of `tools/user-defined-operators.lisp`. The live names are `property-eq`, `property-gt`, `property-lt`, `property-gte`, `property-lte`, `time-gte`, `time-lte`, `time-eq`, `time-gt`, `time-lt`, and `same-type`. `same-type` is implemented by `CLIB-same-type`, which calls `km0`. The file's `p-equiv` and `my-older-than` examples are commented out. The manual's worked example is `my-older-than`, which calls `km-unique0` for each age and returns `*Yes`, `*No`, or `*DontKnow`.

A three-element path whose middle symbol is not registered is a KM syntax error when linear paths are off. The port's path handler reports that syntax error for every non-atomic path it does not otherwise recognize. There is no infix branch.

### set-filter

The interpreter records `(set-filter expr)` as a constraint and does not evaluate `expr` there. Enforcement in `constraints.lisp` takes `(second constraint)` as the filter and calls `(apply filter (list vals))`. In the shipped files that second element is a symbol, and Common Lisp `apply` uses the function binding of the symbol. The filter's return is the list of values to keep. The dropped values are the set difference.

`*remove-violating-instances*` starts nil. When it is set and the read has a target, each dropped value is deleted from the instance and slot, and the kept list is the result. When the flag is nil, the filter has still been applied, and the result is the original value list. `violated-set-constraints` treats `set-filter` as no lookahead violation.

The shipped use is a symbol designator. `bsp/Required-Force-Ratio-Value.km` stores `(value ((set-filter PAIR-FILTER)))`. `pair-filter` is defined in `constraints.lisp`. It keeps the first pair of each unit and keeps a value that is not a pair. A search of the shipped `.km` tree finds that one `set-filter` form.

The port records the constraint the same way. `remove-violating-instances?` exists and starts nil. Enforcement recognizes the name `pair-filter` in any case, returns the kept pairs, and writes that list. [Stored flags](../migration/20-stored-flags.md) records this on purpose: the Lisp clause returns the original values while the flag is nil, and the port still applies the named filter. `flag_test.clj` expects `((:pair 1 *foot) (:pair 1 *yard) green)` and the same keep for `PAIR-FILTER`. An unknown name records `Unrecognized set-filter` and leaves the values. Dropped values stay on the frame.

## What the shipped library stores

A scan of `src/resources/km-component-library` found 104 `.km` files containing `#'(LAMBDA` and 286 such forms. The argument lists are 279 times `()`, 3 times `(PVALS)`, 2 times `(CONCEPT)`, and 2 times `(X Y)`. The `(PVALS)` forms are the aggregation functions above. The other two lists are the nested lambdas in `core/has-example.km`.

Those forms are Common Lisp source. This proposal leaves them as stored data. It does not claim that any of the 286 forms runs. Re-expressing a shipped helper as a registered Clojure function is a later library step. Porting `tools/*.lisp` is that later step. The chemistry files are not an acceptance query for this proposal.

Uppercase call heads in those 104 files, counted across the whole file, include text outside the lambda. The frequent heads are `KM-UNIQUE0` (194), `KM0` (152), `CAR` (59), `IF` (53), `STRING` (44), `FIRST` (37), `LET` (29), `BPS-LINKIFY-DOMSPEC-INSTANCE` (28), `LIST` (25), `SPLIT-COMPOUND-NAME-COMPONENTS` (25), `NUMBERP` (19), `GET-DB` (18), `STRING-CAPITALIZE` (17), `LOG` (16), and `SETF` (14). `KM-UNIQUE` appears 6 times. Many of those heads are helpers defined in `tools/*.lisp`, which `(load-lib)` does not execute.

Inside `#'`, the port's reader keeps backquote as data: `bq-backquote`, `bq-comma`, `bq-comma-at`, and `bq-comma-dot`. That preservation is what lets the files load. This proposal leaves those tokens as data.

The Springs of MUD library is a separate tree. Its goal tests reject the substring `lambda` in a `.km` file. This proposal does not add that text to `src/resources/som-component-library`.

## Available in the Clojure port

| Piece | Where it stands |
| --- | --- |
| `#'` reads as `(function form)`, and the writer prints `#'` | `som.km.read` and `som.km.writer`. Backquote inside `#'` is preserved. `#.` and `#=` are refused. |
| `bind-self` replaces `Self`, including `Self` inside quote | `som.km.frame`. Own values and inherited rules already pass through it. |
| `listify` and `fully-evaluated?` | `som.km.utils` and `som.km.kbutils`. Nil and a cons are lists. Any other value, including a Clojure vector or seq, is one element. |
| `(:function ...)` and the slot-of-a-function error | The handler table and `som.km.slotvals`. |
| Bag arithmetic for `sum`, `average`, `difference`, `product`, `quotient`, `min`, and `max` | `som.km.slotvals`. An empty sum is 0. A non-numeric bag becomes `(a Number)`. |
| Built-in set slots `first`, `second`, `third`, `fourth`, `fifth`, `last`, `number`, `append`, `unification`, and `set-unification` | Classified in `som.km.frame`. |
| Named `pair-filter` | `som.km.unify`, with the return `flag_test.clj` records. |
| `(function ...)` | `function-handler` records `function is not evaluated.` `interpreter_test.clj` expects that message for `(function foo)`. |
| A custom `aggregation-function` | Unread. The slot name exists as a built-in slot. The apply does not. |
| Infix registration | Absent. A three-element unknown path is `KM Syntax error`. |
| `km0`, `km-unique0`, `km`, and `km-unique` as callbacks from a user function | Absent. Top-level `evaluate` already resets for a new query. |
| Prompt `(eval ...)`, `(setq ...)`, and `fastsave-kb` | Refused. |

The goal-stack ceiling stays 400. A callback that re-enters the interpreter counts toward that ceiling.

## What can be added

The addition is the four KM calls, each one invoking a Clojure function from a caller-supplied registry. The `.km` text names the function. The Clojure code supplies it. A `.km` expression does not register a function, and a save of the knowledge base does not write the registry.

The prompt and HTTP pass an empty registry by omitting the key, on the same `evaluate` options map that already carries the empty `#t` bindings. A test, or a later library loader, supplies the names it needs.

A registry key is the symbol name as the KM reader stored it. Lookup does not fold case. The existing `pair-filter` name match stays case-insensitive, because `flag_test.clj` uses both spellings.

A registry value is a Clojure function (`fn?`). A keyword, symbol, map, set, vector, or KM list is not a function, even though several of those are callable in Clojure.

The proposed options key is `:km-functions`. It is stored on the query. `evaluate` writes it only when the options map contains the key. An empty map clears a registry already on the query. When the key is absent, a registry already on the query stays. The proposed namespace is `som.km.lambda`. The interpreter, the slot reader, and unification call into it. It does not require them. They pass the interpreter continuation in.

### Resolving a name

KM evaluates `(function lispcode)` and then checks `functionp`. The port resolves that form as follows.

| Stored form | Resolution |
| --- | --- |
| `(function NAME)`, written `#'NAME` | The registry entry for `NAME`, when the key is present and the value is a Clojure function. |
| `(function (lambda ...))`, written `#'(LAMBDA ...)` | A user error. The Lisp list is not called. |
| A name with no registry entry | A user error, `No Clojure function <name>.` |
| A registry value that is not a Clojure function | The site's existing KM error for a value that is not a function. |

The zero-argument handler then calls the resolved function with zero arguments. Aggregation, infix, and `set-filter` call it with their own argument counts. An arity exception is a user error on that query, `Clojure function <name> failed: <message>`, and the answer list is empty. The exception does not escape the query. A callback that already returned has already updated the knowledge base.

### Zero-argument handler

Replace the refusal in `function-handler`. Resolve `(function NAME)` to a Clojure function, call it with zero arguments, `listify` the return, and accept the list when every element is `fully-evaluated?`. Otherwise record the KM user error above, naming the procedure and the raw return.

The function returns nil, one KM object, or a KM list (nil or a cons). `listify` wraps any other Clojure value as one element. A vector or a seq then fails `fully-evaluated?` unless that one element already passes the predicate.

`(function foo)`, with no registry entry, records `No Clojure function foo.` The assertion in `interpreter_test.clj` that looks for `function is not evaluated` changes with the handler. `(eval ...)`, `(setq ...)`, and `fastsave-kb` stay refused.

### Callbacks and Self

`km0` and `km` re-enter the interpreter on the current `:kb` and `:query` and return the answer list. `km-unique0` and `km-unique` re-enter and return one value. Several values record the KM user error and keep the first. No value with fail-mode `error` records the user error. Fail-mode `fail` returns nil.

While the outer query is running, the callback does not reset the goal stack, the situation, or the inference counters. That is the 2.5.45 behavior of a call made when reasoning is already underway. A top-level `evaluate` keeps the reset it already performs. The situation in force is the situation on that knowledge base.

The Clojure function's parameter list is the KM argument list, so the knowledge base is not an extra parameter. The four callbacks are available only while a registered function is running. That duration is stack-scoped. Outside it, a callback reports that it is only available while a KM function is running. A callback made from inside another callback sees the same query, including the registry.

`Self` is the frame `bind-self` used for this slot read. The handler still does not substitute again inside the Clojure function. A callback substitutes that frame for the symbol `Self` in the KM expression before re-entering, including `Self` inside a quote. A zero-argument function that calls `km-unique0` on `(the material of Self)` therefore reads the frame the value was stored on. Infix and aggregation receive their KM arguments and have no separate `Self` frame unless the slot read that invoked them had one.

A callback that re-enters the same slot counts toward the goal-stack ceiling. An acceptance callback reads a different slot.

### Set aggregation

When `km-multi-slotvals` reaches a slot whose class includes `Set-Aggregation-Slot`, and the slot is not already handled as bag arithmetic or a built-in set slot, read `aggregation-function` with the unique-value call. Require a quoted expression. Resolve the second element to a Clojure function. Apply it to the value list as one argument. Return a one-element list. This path does not call `listify` and does not call `fully-evaluated?`.

The three missing, unquoted, and not-a-function errors use the slot name and the `('#'+)` example from the Lisp. A quoted `#'(LAMBDA ...)` is not a Clojure function, so it takes the not-a-function error. A quoted `#'NAME` whose name is registered is the function.

The manual's `max-plus-one` example is expressed by registering a Clojure function and quoting its name:

```km
(max-plus-one has (instance-of (Set-Aggregation-Slot))
              (aggregation-function ('#'max-plus-one)))
```

```clojure
(fn [vals] (inc (apply max (som.km.utils/elements vals))))
```

`(the max-plus-one of (:set 1 2 3))` is `(4)`. The function's one argument is the KM list of values. The test unwraps that list. The bag arithmetic path and the built-in set slots stay as they are.

### Infix

A three-element path whose middle name is in the registry evaluates both sides, passes each result through `vals-to-val`, and applies the registered Clojure function to those two values. The return uses `listify` and `fully-evaluated?`. A bad return records the KM infix user error, including both arguments. A registered value that is not a Clojure function records the missing-`#'` error. A three-element path whose middle name is not in the registry stays a KM syntax error.

The component library's eleven operators become available when a caller registers Clojure functions under those names. This proposal's acceptance registers one operator, `my-older-than`.

### set-filter

The named `pair-filter` path stays first. Either spelling returns the kept pairs `flag_test.clj` already records, and nothing is deleted. A registry entry under that name is not consulted.

Any other symbol designator is looked up in the registry with the name as stored, case preserved. The Clojure function is applied to the value list as one argument. Its return is the list of values to keep. The dropped values are the set difference, compared with the port's existing member test.

When `remove-violating-instances?` is set and the read has a target, each dropped value is deleted and the kept list is the result. When the flag is nil, the filter has still been applied, and the result is the original value list. When the function records an error, the original values stay and nothing is deleted.

An unrecognized designator, including a name that is not registered and a Lisp lambda list, records `Unrecognized set-filter` and leaves the values. `violated-set-constraints` continues to treat `set-filter` as no lookahead violation.

## Work order

| Order | Addition | Depends on |
| ---: | --- | --- |
| 1 | The registry argument on `evaluate`, and the zero-argument handler for a registered Clojure function, including `listify`, `fully-evaluated?`, and the KM user error. A Lisp lambda list is a user error. | The existing reader form `(function ...)`. |
| 2 | `km0`, `km-unique0`, `km`, and `km-unique` re-entering the current knowledge base, with `Self` substituted in the callback expression. | The handler from step 1. |
| 3 | The quoted `aggregation-function` apply on a user `Set-Aggregation-Slot`. | Step 1. The test registers the Clojure function. |
| 4 | The infix branch and one registered operator. | Steps 1 and 2, so the operator can call `km-unique0`. |
| 5 | A general `set-filter` name under the flag, leaving the named `pair-filter` return as `flag_test` records it. | Step 1. |

## Acceptance

These cases are engine tests. They register Clojure functions in the test. They do not query the chemistry files, and they do not add `lambda` to the Springs of MUD library.

| Case | Result |
| --- | --- |
| A registered zero-argument function returns one instance through `km-unique0` | The slot's value list is that instance. |
| That function calls `km-unique0` on `(the material of Self)` | The instance is the frame the value was stored on. |
| The function returns a value that fails `fully-evaluated?` | The KM user error names the procedure and the raw return. The answer list is empty. |
| The function returns nil | The value list is empty. |
| The function returns one symbol | The value list is that one symbol. |
| The slot stores `#'(LAMBDA () ...)` | The load error list stays empty. Querying the slot records a user error and does not run the Lisp body. |
| A quoted aggregation name is registered as `(fn [vals] (inc (apply max vals)))` | `(the max-plus-one of (:set 1 2 3))` is `(4)`. |
| The aggregation function is missing, unquoted, or not a Clojure function | The matching KM user error names the slot. |
| `(*Fred my-older-than *Joe)` with ages 20 and 19, and `my-older-than` registered | The answer is `(*Yes)`. The callback reads the ages from the same knowledge base. The goal stack, the situation, and the inference counters are not reset by the callback. |
| A three-element path whose middle name is not registered | `KM Syntax error`. |
| `(set-filter some-filter)` with the flag nil | The filter is applied. The slot's values stay the original list. |
| The same designator with the flag set and a target | The kept list is the result. Each dropped value is removed from the instance and slot. |
| `(set-filter pair-filter)` and `(set-filter PAIR-FILTER)` | The kept pairs from `flag_test.clj`. Nothing is deleted. |
| `(set-filter no-such-filter)` | `Unrecognized set-filter`, and the values stay. |
| A file that only stores `#'NAME` is loaded, and `NAME` is registered | The load error list stays empty. Querying the slot runs the Clojure function. |
| `(function foo)` with no registry entry | The old `function is not evaluated` message is gone. The query records `No Clojure function foo.` |
| `#.`, `#=`, a top-level backquote, `(eval ...)`, `(setq ...)`, and `fastsave-kb` | The refusals already recorded for those forms. |

`interpreter_test.clj` is updated in the same change as the handler. `flag_test.clj` stays the contract for the named `pair-filter`. The full component library is not an acceptance run for this proposal. A later step that registers Clojure functions for shipped helpers can add a query of one of those names, and that query is that step's acceptance.
