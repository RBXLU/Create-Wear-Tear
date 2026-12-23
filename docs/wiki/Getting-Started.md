# Getting Started

## Installation

1. Install NeoForge 21.1.219 or newer for Minecraft 1.21.1.
2. Put **Create** 6.0.10 or newer (below 6.1) into the `mods` folder.
3. Put `create_wear-1.21.1-1.0.0.jar` next to it.

Create is the only dependency. On a server, install the mod on the server **and** on every client: the server simulates wear, the client draws worn models, particles and the goggle overlay.

You can add the mod to an existing world. Every part starts like new and begins to wear from the moment the world loads.

## What changes in your world

Nothing happens to parts that stand still. As soon as a part turns, it starts to wear:

- a small cogwheel at 64 RPM lasts about **2.5 hours** of running,
- shafts, gearboxes, encased parts and machines last longer,
- every part rolls its own build quality (±25% lifetime), so a factory never fails all at once.

You will notice wear on the part itself: scratches at 30%, oil, rust and cracks at 65%, and gears start losing teeth. At 100% the part breaks. See [How Wear Works](How-Wear-Works.md).

## A first look

1. Build a small line: a motor, a shaft and a few cogwheels.
2. Put on **Engineer's Goggles** and look at a cogwheel. Under Create's usual stats you will find **Part Condition**, the estimated time left and anything that makes it wear faster. See [Engineer's Goggles](Engineers-Goggles.md).
3. Want to see a breakdown right away? With cheats on, run `/createwear set <pos> 99` on a running cogwheel and watch its teeth go. See [Commands](Commands.md).

## Keeping a factory alive

- **Don't overspeed.** Each part has a rated speed. Above it, wear climbs fast. See [Misuse](Misuse.md).
- **Leave stress headroom.** Networks above 75% of their stress capacity grind their parts down.
- **Avoid jolts.** Reversing a loaded line or jumping speeds chips the teeth.
- **Harden key parts.** A bucket of [Hardening Compound](Hardening-Compound.md) makes a part last about three times longer.
- **Listen.** A part that creaks and sparks is about to fail. Stop its network within a few seconds to save it. See [Sudden Failures](Sudden-Failures.md).
- **Replace broken parts.** Mine the broken part (it drops Mechanical Scrap) and put in a new one. See [Breakdowns](Breakdowns.md).

## Don't like the pace?

Everything is configurable per server. To make parts last twice as long, set `wearMultiplier = 0.5` in `config/create_wear-server.toml`. To switch off random failures, set `enabled = false` in the `[sudden]` section. See [Configuration](Configuration.md).
