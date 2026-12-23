# Hardening Compound

A heavy slurry of andesite alloy, gold and iron. Coated parts wear about three times slower.

![A pool of Hardening Compound](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/screenshots/fluid.png)

## Making it

Mixing recipe, **no heat needed**:

| Input | Amount |
|---|---|
| Water | 1000 mB |
| Andesite Alloy | 1 |
| Gold Ingot (any `c:ingots/gold`) | 1 |
| Iron Ingot (any `c:ingots/iron`) | 1 |
| **Result** | **1000 mB Hardening Compound** |

1. Place a **Basin** under a **Mechanical Mixer**.
2. Fill the basin with water: pour a water bucket into it or pipe water in.
3. Throw in the andesite alloy, the gold ingot and the iron ingot.
4. Run the mixer.
5. Take the compound out of the basin with an **empty bucket**, or pump it out into a tank.

The recipe shows up in JEI under Create's mixing category.

## Coating a placed part

Right-click any placed part with a **Hardening Compound Bucket**. The part is coated and you get the empty bucket back.

- Only parts from the [Parts](Parts.md) list can be coated. On any other block the bucket places the fluid like a normal bucket.
- A part can only be coated once. The bucket says so if you try again.
- **Broken parts are beyond saving.** The bucket refuses them.
- A worn part can be coated too. It keeps its current wear and wears slower from then on.

## Coating new parts with a Spout

For a whole factory, let a **Spout** do it. 250 mB coats one **brand-new** part item on a belt or depot, so one bucket covers four parts.

Parts the spout can coat: Shaft, Cogwheel, Large Cogwheel, Gearbox, Clutch, Gearshift, Encased Chain Drive, Adjustable Chain Gearshift, Crushing Wheel, Millstone, Mechanical Press, Mechanical Mixer, Mechanical Saw, Mechanical Drill, Encased Fan and Mechanical Pump.

The spout only accepts parts that were never used and never coated. Worn items have to be coated with a bucket after placing them.

Encased shafts and cogwheels have no item of their own: coat the shaft or cogwheel, then put the casing on. The coating stays.

## What it does

| | Untreated | Hardened |
|---|---|---|
| Wear rate | ×1 | ×0.35 (lasts ~2.9 times as long) |
| Damage from jolts | full | half |
| Chance of a sudden failure | ×1 | ×0.35 |
| Wear from a neighbour's sudden failure | 3% | 1.5% |
| Grinding of slipping crushing wheels | ×1 | ×0.35 |

The coating does not lift a part's rated speed and does not protect against the other kinds of misuse by itself: an overspeeding hardened gear still wears faster than a hardened gear at a sensible speed.

## How to recognise a hardened part

- The part carries dried runs of dark compound with a golden fringe. When it cracks, the cracks show as golden seams.
- Goggles show **Hardened** next to the condition.
- A mined hardened part keeps its coating, and its tooltip says **Hardened coating**.

![Stages of wear, the last large cogwheel is hardened](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/03_large_cogs.png)
