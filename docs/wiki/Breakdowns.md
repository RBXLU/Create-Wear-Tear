# Breakdowns

A part breaks when its wear reaches 100%, or right away after a [sudden failure](Sudden-Failures.md). What it does next depends on its failure type (listed for every part on the [Parts](Parts.md) page).

## Teeth stripped

Cogwheels, large cogwheels (bare and encased), the encased chain drive and the adjustable chain gearshift.

The last teeth fly off and the gear is left with stubs. It **still turns with its own shaft**, but it **no longer drives** anything meshed with it: neighbouring cogwheels and chain-linked blocks spin down. Rotation that passes straight through along the shaft keeps working.

![A large cogwheel sheds its last teeth](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/02_teeth_burst.png)

## Seized up

Shafts, encased shafts, gearboxes, clutches, gearshifts, the millstone, press, mixer, saw, drill, encased fan and mechanical pump.

The part locks up and **stops passing rotation in any direction**. A machine stops working, and everything behind a seized shaft or gearbox spins down.

## Ground smooth

Crushing wheels.

The plates are worn perfectly round. The wheel **keeps spinning and still passes rotation on**, but it **cannot crush anything** anymore.

## Noticing a breakdown

- Each failure type has its own sound: splintering wood, a ringing metal clank or a long stony scrape. All sounds have subtitles.
- Looking at a broken part shows a warning **even without goggles**, with what happened and what to do.
- Through goggles, the condition bar is empty and the part is marked red.

![A stripped gear seen through goggles](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/08_goggles_broken.png)

## Replacing a part

Broken parts cannot be repaired or coated in survival. Mine the broken part and place a new one. The network reconnects as soon as the new part is in.

Tip: keep a few hardened spares in a chest near important lines.

## Mechanical Scrap

A broken part does not drop itself. It drops **Mechanical Scrap**. Encased parts still drop their casing as usual.

Scrap can be recycled:

| Machine | Output |
|---|---|
| Crushing Wheels | 2 Iron Nuggets, 50% another Iron Nugget, 25% Andesite Alloy, 50% Stick |
| Millstone | 2 Iron Nuggets, 25% Stick |

Server owners can let broken parts drop themselves instead (`brokenPartsDropScrap = false`), or make them burst into 1–2 scrap the moment they break (`shatterBrokenParts = true`). See [Configuration](Configuration.md).

## Worn but not broken

A part that is only worn drops itself, and the item keeps its wear and coating. You can carry a half-worn gear to another line, but you cannot reset it by mining and placing it again. See [How Wear Works](How-Wear-Works.md#wear-stays-with-the-part).
