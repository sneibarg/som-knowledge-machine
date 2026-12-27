# Trade shops

This package records a shop's listed goods and the trades that shop sells. Food, drink, and fillable containers stay on the provision package. Jewelry and gemstones stay on the fiscal package. `som-shop-name`, `som-shop-room`, and `som-shop-keeper` are the slots already declared for a shop.

`som-shop-trade` is one sequence of `magic`, `weapon`, `armor`, `boat`, `pet`, or `general`. Unset means the trade is unknown. `(:seq)` means none of those six. A shop may name more than one. The caller asserts magic, weapon, armor, boat, and general. A pet list asserts `pet`. An item list does not name a trade.

`Som-Shop-Offer` is one listed line: `som-offer-name`, `som-offer-level`, `som-offer-price`, and `som-offer-count`. The count is a number, or `unlimited` when the line shows no count. `som-offer-shop` is the `Som-Trade-Shop` that listed it. `som-known-trade` and `som-known-offer` are the player's ordered indexes. Replace each index with `now-has`.

## What a view answers

Ask a new `Som-Shop-View` after an index, an offer, a trade, a room, or a keeper changes. The answer stays on that view.

`som-open-trade` keeps each indexed shop that has a room. An unset keeper is enough. A named keeper must be an indexed shopkeeper whose type is unset or `shopkeeper`. `som-priced-offer` keeps each listed line with a nonempty name, a level that is not below 0, a price above 0, a count above 0 or `unlimited`, and a shop in `som-open-trade`.

`som-item-offer` keeps the priced lines whose name is `som-sought-name`. When `som-sought-shop` is set, the line's shop must be that shop. `(:seq)` means the named shop is indexed and sells none of that name. Empty means the name is missing or `""`, or the named shop is not on `som-known-trade`.

`som-item-shop` keeps the open shops that sell that name, in `som-open-trade` order. `som-shops-of-trade` keeps the open shops whose trade sequence contains `som-sought-trade`. An unknown symbol is `(:seq)`. A missing symbol is empty.

`som-trade-gap` appends incomplete offers, then shops that are not open, then open shops whose trade is unset. A trade of `(:seq)` is complete. Both indexes missing or empty is `(:seq)`. A missing offer index while shops exist is empty.

The rules do not emit `list` or `buy`. The level, route, mobile, and gear chains do not read these conclusions.

## A list page

The agentic player's first complete `list` writes the page into the player's situation. A later `list` replaces that shop's offers. `Pets for sale:` and `Sorry, we're out of pets right now.` set the trade to `(:seq pet)`. `You can't buy anything here.` records the shop with no offers and leaves the trade unset. An unreadable page, or a page mixed with arrival, departure, combat, exchange, or speech, writes nothing.
