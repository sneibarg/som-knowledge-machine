# Food and drink sources

This package names the known sources that can supply food and the known sources that can supply drink. The caller asserts shops, foods, and drinks inside one `Som-Agentic-Player` situation. `Som-Provision-View` keeps every complete source, in the caller's index order.

Hunger and thirst stay with the caller. On the server, hunger at 0 halves hit, mana, and movement recovery, and thirst at 0 halves each of those again, including while the character is resting. The caller sees that in score lines such as "You are hungry." and "You are thirsty." This package stores the sources. It leaves the recovery amount with the caller.

A waterskin is a container name on the shop that sells it. A fountain is the room where that container is filled. A drink bought at a shop, and a food bought at a shop, point at that shop. `som-shop-keeper`, when the caller sets it, is the shopkeeper described in the [npc guide](../npc/README.md). The conclusions are the source records. A later step can turn a source into `buy`, `fill`, or use. This package stops at the sources.

Load the complete `src/resources/som-component-library` with `(load-lib)`. The files are `Som-Provision-Shop.km`, `Som-Food-Source.km`, `Som-Drink-Source.km`, `som-supply-shop.km`, `som-player-shop.km`, `som-player-food.km`, `som-player-drink.km`, and `Som-Provision-View.km`.

## Assert sources in the player's situation

Replace an index, or a shop's container sequence, with `now-has`. A second `has` keeps the first sequence.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*Market has (instance-of (Som-Explored-Room))))
(in-situation *PlayerA
  (*Square has (instance-of (Som-Explored-Room))))
(in-situation *PlayerA
  (*Fountain-room has (instance-of (Som-Explored-Room))))
(in-situation *PlayerA
  (*Baker has (instance-of (Som-Provision-Shop))
             (som-shop-room (*Market))
             (som-shop-vessel ((:seq "waterskin")))))
(in-situation *PlayerA
  (*Tavern has (instance-of (Som-Provision-Shop))
              (som-shop-room (*Square))
              (som-shop-vessel ((:seq)))))
(in-situation *PlayerA
  (*Bread has (instance-of (Som-Food-Source))
             (som-food-name ("bread"))
             (som-supply-shop (*Baker))))
(in-situation *PlayerA
  (*Ale has (instance-of (Som-Drink-Source))
           (som-drink-name ("ale"))
           (som-drink-means (buy))
           (som-supply-shop (*Tavern))))
(in-situation *PlayerA
  (*Water has (instance-of (Som-Drink-Source))
             (som-drink-name ("water"))
             (som-drink-means (fill))
             (som-fountain-room (*Fountain-room))
             (som-drink-vessel ("waterskin"))))
(in-situation *PlayerA
  (*PlayerA has (som-known-shop ((:seq *Baker *Tavern)))
               (som-known-food ((:seq *Bread)))
               (som-known-drink ((:seq *Ale *Water)))))
```

`som-shop-vessel` is one sequence of container-name strings. Unset and `(:seq)` both sell no known container. `som-drink-vessel` is one string. `som-drink-means` is the symbol `buy` or the symbol `fill`.

## Ask from a provision view

```lisp
(in-situation *PlayerA
  (*Stock has (instance-of (Som-Provision-View))))
(in-situation *PlayerA (the som-food-supply of *Stock))
(in-situation *PlayerA (the som-drink-supply of *Stock))
(in-situation *PlayerA (the som-provision-needs-evidence of *Stock))
```

For the assertions above, food is `(:seq *Bread)` and drink is `(:seq *Ale *Water)`. Both shops have rooms and neither names a keeper, so the evidence sequence is `(:seq)`.

## Conclusion contracts

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The consumer is an agent that already knows the character needs food or drink. Class rules stay in `*Global`. Evidence and computed values stay in the player's situation. Another player's situation has its own indexes.

| Conclusion | Question and evidence | Selection, absence, and limits |
| --- | --- | --- |
| `som-open-shop` | Which indexed shops have a room, and, when `som-shop-keeper` is set, an indexed NPC with a name, the consider mark `shopkeeper`, and a type of `shopkeeper` or unset? | Caller order. An unset keeper leaves the room test in place. `(:seq)` means none, or the shop index is missing or empty. |
| `som-food-supply` | Which indexed foods are sold by an open shop? | Caller order. `(:seq)` means none are complete, or the food index or the shop index is missing or empty. A shop that is not on `som-known-shop` does not complete the food. |
| `som-drink-supply` | Which indexed drinks can be bought, or filled? A bought drink uses `som-drink-means` `buy` and an open shop. A filled drink uses `fill`, a fountain room, a container name other than `""`, and an open shop that lists that name in `som-shop-vessel`. | Caller order. `(:seq)` means none are complete, or the drink index or the shop index is missing or empty. With no indexed shop, no drink is complete. |
| `som-provision-needs-evidence` | Which indexed foods are outside `som-food-supply`, which indexed drinks are outside `som-drink-supply`, and which indexed shops are outside `som-open-shop`? | Food gaps, then drink gaps, then shop gaps, each in index order. A source that is in its supply is absent here. An open shop is absent here even when it sells nothing. `(:seq)` means every indexed record is complete, or every index is missing or empty. |

A complete source stays in its supply while other records remain incomplete. `som-danger-wanderer` stays empty until every aggressive record is complete. These two answers use different absence rules. Nil is not the public "none" for a provision supply.

The rules do not rank by price, distance, or recovery. They do not search a path to the shop or the fountain. They do not read `Som-Gear-Source`. The level hunt, the regear planner, the route search, and `Som-Aggression-View` do not read this package. A gear shop is an equipment source. A provision shop is a food, drink, or container source.

The first read of a view keeps that answer. After `now-has` replaces an index, a container sequence, a keeper, or an NPC fact the keeper depends on, ask a new `Som-Provision-View`. The view already read keeps its previous sequences.

A healer, a trainer, a practitioner, a changer, a pet, a charmed creature, and a being whose consider mark is `mobile` do not keep a shop. The npc guide lists the consider lines. Healer spells and the money changer stay out of these supplies.

## Verification

Run `clojure -M:test -n som.km.provision-goal-test` from the repository root. The catalog covers a bakery that sells a waterskin, a tavern that sells ale and no container, a fountain fill, a shop with no room, a food whose shop is not indexed, a container no shop sells, a drink with no means, and a fill whose container name is `""`. A second player sees only the sources asserted in that player's situation. Replacing the tavern's container sequence with `now-has` leaves the first view's drink sequence in place and includes the newly sold container on a new view.
