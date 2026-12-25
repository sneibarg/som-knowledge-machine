# Considered beings

This package separates beings that cannot be attacked from beings a consider verdict says can be attacked. The caller asserts one `Som-Npc` for each being it considered, inside one `Som-Agentic-Player` situation. `Som-Npc-View` keeps the protected beings, the mobiles, and the records whose type is still open, in the caller's index order.

A look line does not make this distinction. A capitalized name and an article-led description are both filed here until consider supplies `som-consider-mark`. The mark is the reason line from consider. Springs appends `Don't even think about it.` after that reason. The trailer is not a type. The caller stores `refused` when that trailer is the only line.

Load the complete `src/resources/som-component-library` with `(load-lib)`. The files are `Som-Npc.km`, `som-player-npc.km`, and `Som-Npc-View.km`. `som-shop-keeper` is declared on `Som-Provision-Shop`.

## What consider reports

`is_safe` in ROM and in Springs refuses the attack before the seven kill verdicts. The sentences below are the reason. The seven verdicts, from `You can kill ... naked and weaponless.` through `Death will thank you for your gift.`, are the mark `mobile`.

| Mark | Server reason | What the caller may store as `som-npc-type` |
| --- | --- | --- |
| `shopkeeper` | `The shopkeeper wouldn't like that.` | `shopkeeper`, or leave the type unset. A shop is tested before the act bits, so a keeper who also heals still considers as a shopkeeper. |
| `mota` | `I don't think Mota would approve.` | One of `healer`, `trainer`, `practitioner`, or `changer`. The sentence is the same for `ACT_IS_HEALER`, `ACT_TRAIN`, `ACT_PRACTICE`, and `ACT_IS_CHANGER`. |
| `pet` | Springs: `But they look so cute and cuddly...` ROM names the victim in that sentence. | `pet`, or leave the type unset. |
| `charmed` | `You don't own that monster.` | `charmed`, or leave the type unset. |
| `mobile` | One of the seven kill verdicts. | Leave the type unset. A service type on this mark is stale. |
| `room` | `Not in this room.` | This is the room. It does not classify the being. |
| `refused` | `Don't even think about it.` with no reason line, or a position refusal. | This does not classify the being. |

The four services behind `mota` are identified by the later command that finds them. `heal` with no argument lists spells when `ACT_IS_HEALER` is in the room. `train` finds `ACT_TRAIN`. `practice` of a skill finds `ACT_PRACTICE`. Giving coins to `ACT_IS_CHANGER` exchanges them. The caller asserts that one type. This package does not send `heal`, `train`, `practice`, or `give`.

ROM's special functions were examined and left on the mobile. `spec_breath_any`, `spec_breath_acid`, `spec_breath_fire`, `spec_breath_frost`, `spec_breath_gas`, `spec_breath_lightning`, `spec_cast_adept`, `spec_cast_cleric`, `spec_cast_judge`, `spec_cast_mage`, `spec_cast_undead`, `spec_executioner`, `spec_fido`, `spec_guard`, `spec_janitor`, `spec_mayor`, `spec_poison`, `spec_thief`, `spec_nasty`, `spec_troll_member`, `spec_ogre_member`, and `spec_patrolman` are behaviors of a mobile. Consider returns a kill verdict for them unless the mobile also has a shop or one of the four protected act bits. A guard stays a mobile. `spec_cast_adept` does not by itself make a healer.

A safe room, a pet, and a charmed creature are protected by the same consider path. The pet and the charmed creature are types on this package so they stay out of an attack. The safe room is not a type. The caller records that room on the explored room with `som-safe-room`. The [route guide](../route/README.md) answers which indexed rooms in an area are safe, and which areas those rooms name.

## Assert the beings in the player's situation

Replace the index with `now-has`. A second `has` keeps the first sequence.

```lisp
(*PlayerA has (instance-of (Som-Agentic-Player)))
(in-situation *PlayerA
  (*Baker has (instance-of (Som-Npc))
             (som-npc-name ("baker"))
             (som-consider-mark (shopkeeper))))
(in-situation *PlayerA
  (*Healer has (instance-of (Som-Npc))
              (som-npc-name ("healer"))
              (som-consider-mark (mota))
              (som-npc-type (healer))))
(in-situation *PlayerA
  (*Goblin has (instance-of (Som-Npc))
              (som-npc-name ("goblin"))
              (som-consider-mark (mobile))))
(in-situation *PlayerA
  (*PlayerA has (som-known-npc ((:seq *Baker *Healer *Goblin)))))
```

`som-npc-name` is one string. `""` is not a name. `som-consider-mark` is one of the seven symbols in the table. `som-npc-type` is `shopkeeper`, `healer`, `trainer`, `practitioner`, `changer`, `pet`, or `charmed`.

## Ask from an NPC view

```lisp
(in-situation *PlayerA
  (*Roles has (instance-of (Som-Npc-View))))
(in-situation *PlayerA (the som-unattackable of *Roles))
(in-situation *PlayerA (the som-attackable of *Roles))
(in-situation *PlayerA (the som-npc-needs-evidence of *Roles))
```

For the assertions above, the unattackable sequence is `(:seq *Baker *Healer)`, the attackable sequence is `(:seq *Goblin)`, and the evidence sequence is `(:seq)`.

## Conclusion contracts

These contracts follow [Conclusion Driven Development](../../../../docs/reference/ConclusionDrivenDevelopment.md). The consumer is an agent choosing a target. Class rules stay in `*Global`. Evidence and computed values stay in the player's situation. Another player's situation has its own index.

| Conclusion | Question and evidence | Selection, absence, and limits |
| --- | --- | --- |
| `som-unattackable` | Which indexed beings have a name and a mark of `shopkeeper`, `mota`, `pet`, or `charmed`? | Caller order. A missing or clashing type stays in this sequence. `(:seq)` means none, or the index is missing or empty. |
| `som-attackable` | Which indexed beings have a name and the mark `mobile`? | Caller order. A stale type stays in this sequence and is also listed as evidence. `(:seq)` means none, or the index is missing or empty. |
| `som-npc-needs-evidence` | Which indexed beings lack a name, use a mark outside the seven, use `room` or `refused`, use `mota` without `healer`, `trainer`, `practitioner`, or `changer`, or pair a named mark with a different type? | Caller order. A being in `som-unattackable` or `som-attackable` can also be listed here. `(:seq)` means every indexed record is settled, or the index is missing or empty. |

`som-unattackable` is the set that must not be attacked. The level directive, the aggression view, and the mobile choice do not read it. The caller keeps those beings off `som-known-mobile` and off `som-reading`. A kill verdict stays on `Som-Mobile-Reading` as the outlook. This package stores the mark `mobile` and does not copy the outlook.

The first read of a view keeps that answer. After `now-has` replaces an index, a mark, or a type, ask a new `Som-Npc-View`. The view already read keeps its previous sequences.

## Shops

A provision shop may name `som-shop-keeper`. When that slot is unset, a room is enough for the shop to stay open. When it is set, the keeper is an indexed `Som-Npc` with a name, the mark `shopkeeper`, and a type of `shopkeeper` or unset. A healer, a trainer, a practitioner, a changer, a pet, a charmed creature, or a mobile mark leaves the shop out of `som-open-shop`. Food and drink from that shop leave the supplies, and the shop is listed in `som-provision-needs-evidence`.

The [provision guide](../provision/README.md) holds the food and drink contracts. Healer spells and the money changer stay out of those supplies. The fiscal package already leaves the changer and healer payment out of gemstone purchases.

## Verification

Run `clojure -M:test -n som.km.npc-goal-test` from the repository root. The catalog covers a shopkeeper, each `mota` service, an unset `mota` type, a `mota` type that is not one of the four services, a shopkeeper typed as a healer, a kill verdict, a kill verdict with a stale healer type, a pet, a pet typed as a healer, a charmed creature, a safe room, a trailer with no reason, a blank name, and a missing mark. A second player sees only the beings asserted in that player's situation. Replacing the adept's type with `now-has` leaves the first view's evidence in place and drops the adept from the evidence of a new view.

The same namespace covers keepers. A shopkeeper with the type set and a shopkeeper with the type unset both keep an open shop, and a shop with no keeper stays open. A healer, a changer, a mobile, and a shopkeeper who is not on `som-known-npc` leave their foods out of the supply. A waterskin sold by an open shop still fills. Replacing an open shop's keeper with a mobile leaves the first view's food sequence in place.
