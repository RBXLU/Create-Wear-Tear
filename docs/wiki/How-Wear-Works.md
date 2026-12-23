# How Wear Works

Every part listed on the [Parts](Parts.md) page keeps a **wear** value from 0% (brand new) to 100% (broken). Wear only grows while the part turns. A part that stands still does not wear at all.

## How fast

Each part has a **lifetime**: minutes of running at the reference speed of **64 RPM** before it breaks. A cogwheel has 150 minutes, a shaft 300.

Speed changes this, but less than linearly. A part running at speed `S` wears `(S / 64) ^ 0.75` times as fast:

| Speed | Wear rate | Small cogwheel lasts |
|---|---|---|
| 16 RPM | ×0.35 | 7 h 4 min |
| 32 RPM | ×0.59 | 4 h 12 min |
| 64 RPM | ×1.00 | 2 h 30 min |
| 128 RPM | ×1.68 | 1 h 29 min |
| 256 RPM | ×2.83, plus overspeed | 27 min |

So doubling the speed of a line gets you twice the output for only 1.68 times the wear. Going past a part's rated speed is another matter, see [Misuse](Misuse.md).

On top of that:

- **Build quality.** When a part first turns, it rolls a quality between 0.75 and 1.25 that scales its lifetime. Two cogwheels placed side by side will not break at the same moment. The spread is set by `qualityVariance`.
- **Misuse** multiplies the rate: overspeed, gear ratio strain, overload and water. See [Misuse](Misuse.md).
- **Hardening Compound** multiplies the rate by 0.35. See [Hardening Compound](Hardening-Compound.md).
- **The server option** `wearMultiplier` scales everything.

Wear is updated once per second per part.

## Stages

| Wear | Stage | Goggles color | What you see |
|---|---|---|---|
| 0–30% | Like new | green | Create's original look |
| 30–65% | Scratched | yellow | bright scratches, rubbed corners, bearing rings on shafts |
| 65–100% | Badly worn | gold | old oil, rust on shafts, the first cracks; gears lose their first teeth |
| 100% | Broken | red | deep cracks and chips; shafts split right around; only stubs left of the teeth |

![Cogwheels from like new to stripped, and a hardened one](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/04_cogwheels.png)

Every part picks one of three wear patterns based on its position. Neighbouring gears crack in different places, and each plate of a crushing wheel wears its own way.

![Crushing wheels: new, worn and ground round](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/05_crushing_wheels.png)

Parts in a housing (gearboxes, encased shafts and cogwheels, presses, mixers, fans and so on) get scratches and cracks drawn over the casing. These overlays can be turned off on the client with `decals = false`.

![Worn housings](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/06_housings.png)

## Teeth snap off

Cogwheels and large cogwheels lose their teeth as they wear:

- **Badly worn:** a small cogwheel loses 2–3 teeth, a large one 4–6.
- **Broken:** all the remaining teeth go at once.

Every tooth flies off where it actually was on the turning gear, as a small wooden block. It tumbles, bounces on the floor and disappears. A stub stays on the gear.

![Teeth snap off a badly worn cogwheel](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/01_teeth_snap.png)

## Sounds and debris

Badly worn parts grind audibly and shed small debris particles. Both can be switched off on the client (`sounds`, `particles`). Breakdowns, jolts, snapping teeth and the creak of a failing part each have their own sound with subtitles.

## Wear stays with the part

Wear belongs to the part, not to the spot where it stands:

- Mining a worn part (with a pickaxe or a wrench) gives you an item that remembers its wear and coating. Placing it again restores both. The item tooltip shows the condition.
- Putting a casing on a shaft or cogwheel and taking it off again keeps the wear.
- A broken part does not drop itself. It drops [Mechanical Scrap](Breakdowns.md#mechanical-scrap).

![Item tooltip with condition](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/10_item_tooltip.png)

Parts that were never used and never coated carry no extra data, so they still stack with fresh parts.
