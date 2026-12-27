# Class guild halls

The component library can identify evidenced guild rooms for the player's class, distinguish missing membership or location evidence, select an explored destination, and answer a conditional route and next exit. The new `class-hall` package uses the existing player class link, room frames, and route inference. It keeps a current-room hall before distant candidates and otherwise preserves caller order.

ROM24's source behavior is `act_move.c` guild entry checking, `const.c` class guild lists, and `merc.h` guild cardinality. These files come from the ROM24 gameplay reference; this is a component-library maintenance addition, not a new port of a KM Lisp module. The [parity report](../reports/rom24-class-guild-halls.md) records the Python comparison and a snapshot discrepancy. KM situation and slot evaluation behavior remains the existing Lisp-derived implementation.

`Som-Route` accepts an optional `som-route-excluded-room` sequence. It skips excluded entry rooms, propagates that sequence into recursive requests, and keeps the existing root-scoped cache behavior. Hall searches use it for known foreign-class and unresolved guild memberships. Requests without exclusions preserve the existing route policy.

No live discovery, hidden room table lookup, movement command, service availability, shortest-path selection, or automatic training is added. The caller supplies observations and asks a new view after evidence changes. The [package contract](../../src/resources/som-component-library/class-hall/README.md) includes an assertion/query example and the result meanings.

Try the same KM expressions at `KM>` or `POST /query`; both reach the unchanged `som.km.engine/evaluate`. Run `clojure -M:test -n som.km.class-hall-goal-test` for focused acceptance and `clojure -M:test` for the complete suite.

## Validation

The complete `clojure -M:test` suite passed: 514 tests, 11,111 assertions,
zero failures and zero errors. The test JVM used a writable temporary directory.
The focused hall suite passed 12 tests and 820 assertions. The existing Python
guild-entry regression passed, and the documented 11-expression example ran
through the engine and returned the stated route. Startup path checks now cover
the existing nested level component and the new hall view.
