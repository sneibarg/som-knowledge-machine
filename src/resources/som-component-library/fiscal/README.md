# Fiscal

This package answers which offered gemstones lower the weight of carried wealth.

| Question | Slot | Answer |
| --- | --- | --- |
| What are the coins worth in silver? | `som-coin-silver` | Gold times 100, plus silver. |
| What do those coins weigh? | `som-coin-weight` | The asserted split: silver divided by 10, plus twice the gold divided by 5. |
| What are the carried gemstones worth? | `som-held-worth` | The sum of their silver worth. No carried gemstone is 0. |
| What do the carried gemstones weigh? | `som-held-weight` | The sum of their weights. No carried gemstone is 0. |
| What is this wealth worth in silver? | `som-wealth-silver` | Coin silver plus carried worth. |
| How much does that wealth weigh? | `som-wealth-weight` | Coin weight plus carried weight. |
| Does wealth meet the target? | `som-wealth-met` | `t` when there is no target, or when wealth is at least the target. |
| Does the weight meet the ceiling? | `som-weight-met` | `t` when there is no ceiling, or when the weight is at most the ceiling. |
| Which offered gemstones lighten that wealth? | `som-light-gem` | The indexed offers whose purchase leaves a strictly lighter weight and still meets the goal. |

`som-fiscal-needs-evidence` names the required facts that are still missing. The consumer is a later decision about a purchase. This package does not send a line and does not emit `buy` or `give`.

## What the upper ontologies supplied

The upper ontology in this repository is the component library under `src/resources/km-component-library/rkf-clib/components/core`. These frames were read before the slots were chosen.

`Money.km` subclasses `Intangible-Entity`. Its purpose is a `Resource` whose event is a `Buy`, and a `Resource` whose event is a `Sell`. In both events the money is the instrument. `Buy.km` subclasses `Obtain`. Its instrument is `Money`, and the worth of that money copies the worth of the object bought. `Sell.km` likewise takes `Money` as its instrument. An instance of `Buy` is a purchase event. This package does not create one. The conclusions name gemstones. They do not name the act.

`worth.km` is an `EntityProperty` of fluent status `*Inertial-Fluent`, ranging over `Worth-Value`, with cardinal unit `UoM-Worth`. That slot is not redeclared. `UoM-Worth.km` takes `*usdollar` as its base unit. Its instances are national currencies. Gold and silver are not among them. `Mass-Value.km` is the gravitational mass of a body. Carried coin weight is a different quantity, so this package does not use `mass`.

The Springs of MUD files subclass `Thing`. They do not subclass `Money`, `Buy`, or `Sell`. This library loads on its own, and those shipped frames are present only when the component library is loaded with it.

## Evidence

Assert the coins in the player's situation. These rules do not read `som-bootstrap`. `som-gear-coins` stays the gear integer and is not read.

```
(in-situation *PlayerA
  (*PlayerA has (som-gold (0))
                (som-silver (250))))
(in-situation *PlayerA
  (*Square has (instance-of (Som-Explored-Room))))
(in-situation *PlayerA
  (*Jeweller has (instance-of (Som-Jewel-Shop))
                 (som-shop-room (*Square))))
(in-situation *PlayerA
  (*Mid has (instance-of (Som-Gemstone))
            (som-gem-worth (100))
            (som-gem-weight (12))
            (som-gem-price (100))
            (som-gem-shop (*Jeweller))))
(in-situation *PlayerA
  (*PlayerA has (som-known-jeweler ((:seq *Jeweller)))
                (som-known-gem ((:seq *Mid)))))
(in-situation *PlayerA
  (*View has (instance-of (Som-Fiscal-View))))
```

`som-gold` and `som-silver` are counts. `0` is a count. A missing count or a negative count is a gap. One gold is 100 silver. Jewelry shops are a separate index from `som-known-shop`, whose range stays `Som-Provision-Shop`. A shop reuses `som-shop-name` and `som-shop-room`. This package does not redeclare either slot.

`som-gem-worth` is the silver value counted in wealth once the gemstone is carried. `som-gem-price` is the shop price in silver. `som-gem-weight` is the carried weight. `som-gem-held` `t` means the gemstone is already carried and is not an offer. The caller asserts these numbers. The package stores no gem rate and no shop-profit rate.

`som-wealth-target`, when set on the linked `Som-Fiscal-Goal`, is the least silver value wealth may have after a purchase. `som-weight-ceiling`, when set, is the greatest wealth weight a purchase may leave. An empty target or an empty ceiling leaves that test unused. A view with no fiscal goal leaves both unused.

Replace a count, an index, or a gemstone fact with `now-has`, then ask a new view.

## Coins

`som-coin-silver` requires both counts, and both must be at least 0. The value is `(gold * 100) + silver`.

`som-coin-weight` uses that same asserted split. It does not convert the total back into a normalized purse. The weight is the integer quotient of `silver` divided by 10, plus the integer quotient of `gold * 2` divided by 5. Ten silver weigh 1. Five gold weigh 2. One gold weighs 0, because twice one gold divided by 5 is 0. Two gold and 50 silver are 250 silver and weigh 5. Two hundred fifty silver and no gold weigh 25.

Knowledge Machine `/` returns an exact ratio, so the quotients are `Som-Floor`. The bit starts at 1048576. The largest quotient is 2097151. Those twenty-one steps are written in one frame, because a recursive frame for that start bit crosses the goal-stack ceiling of 400 once a purse is built inside another rule. A smaller bit still takes one step and recurses. The bit stops at 1, so the next bit stays an integer. Callers use the divisors 10, 5, and 100. A quotient above 2097151 saturates, and that bound is not tested.

## A purchase

Payment uses coins only. The worth of a carried gemstone is not spent. The coins that remain are `som-coin-silver` minus the price. `Som-Purse` normalizes that remainder at 100 silver per gold: the gold left is the quotient of the remainder divided by 100, and the silver left is the remainder minus that gold times 100. The purse weight is the coin-weight formula applied to that new split.

The weight after the purchase is the purse weight, plus `som-held-weight`, plus the offer's `som-gem-weight`. The silver value after the purchase is the remainder, plus `som-held-worth`, plus the offer's `som-gem-worth`.

`som-light-gem` keeps the offer when all of the following hold. The gemstone is not carried. Its shop is a member of `som-known-jeweler` and that shop has a room. The price, weight, and worth are present. The price is greater than 0 and no greater than the coin silver. The weight and the worth are at least 0. The weight after the purchase is strictly less than `som-wealth-weight`. The optional target and ceiling, when set, still hold.

A price of 0 is a complete offer and is left out. An offer that is not strictly lighter is left out. An unaffordable offer is left out.

Two hundred fifty silver and no gold weigh 25 and are worth 250. An offer priced at 100, worth 100, and weighing 12 leaves 150 silver. That remainder normalizes to 1 gold and 50 silver, which weigh 5. The wealth then weighs 17, which is less than 25, so the offer is kept. The same offer weighing 30 leaves weight 35 and is left out. An offer priced at 300 is left out because the coins are 250. The same 150 silver, left unnormalized, would weigh 15, and 15 plus 12 is 27, which is not lighter than 25. The purse step is what makes the weight of 12 qualify.

Ten silver weigh 1. An offer priced at 10 and weighing 1 leaves a new weight of 1, which is not strictly less, so it is left out.

## Absence

| Situation | Wealth and light-gem | Evidence list |
| --- | --- | --- |
| Gold missing, silver present | empty | `(:seq gold)` |
| Silver missing or negative | empty | `silver`, plus any incomplete offer |
| A carried gemstone lacks worth or weight, or either is negative | empty | that gemstone |
| No gemstone index, or the index is `(:seq)` | wealth from the coins, `som-light-gem` is `(:seq)` | `(:seq)`, when the coins are complete |
| An offer lacks a shop, a room, a price, a weight, or a worth | that offer is left out of `som-light-gem` | that offer, and a roomless shop |
| A complete lighter offer sits beside an incomplete one | the lighter offer | the incomplete offer |
| No offer qualifies | `(:seq)` | `(:seq)`, when nothing is incomplete |

The evidence list is ordered gold, then silver, then incomplete carried gemstones, then incomplete offers, then jewelry shops with no room. `(:seq)` means the picture is complete. Nil means the coins or a carried gemstone are incomplete. An incomplete offer does not hide a lighter one.

A wealth of 200 against a target of 250 leaves `som-wealth-met` empty and leaves the evidence list `(:seq)` when the coins themselves are complete. A weight of 25 against a ceiling of 20 leaves `som-weight-met` empty on the same terms. Those two answers are about the wealth already carried. They do not by themselves add a name to the evidence list.

## What was left out

The money changer was examined and left out. It exchanges coins and takes a fee. That fee is not a gemstone purchase. Healer payment was examined and left out. The jeweller's profit rate was examined and is not encoded. No formula turns a gemstone's worth into its price or its weight.

## Validity

The view caches each answer on its own slots. After a coin count, an index, or a gemstone fact changes, ask a new `Som-Fiscal-View`. The view already read keeps the answer from that read.

Assertions and answers stay in the player situation that holds them. Another player's situation does not see the coins, the indexes, or the conclusions.

## Verification

```
clojure -M:test -n som.km.fiscal-goal-test
```

The Python agent does not yet assert these facts.
