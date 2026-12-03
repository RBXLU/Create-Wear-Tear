# Misuse

A part that is run badly wears much faster than its normal rate. The goggles list everything that is currently speeding up wear under **Wearing faster** (see [Engineer's Goggles](Engineers-Goggles.md)).

The multipliers below stack: a part that is both overspeeding and overloaded multiplies both. They also raise the chance of a [sudden failure](Sudden-Failures.md) by the same factor. All numbers are the defaults from the `[misuse]`, `[shocks]` and `[crushing]` sections of the [Configuration](Configuration.md).

## Overspeed

Every part has a rated speed (see [Parts](Parts.md)). Above it, wear is multiplied by

`1 + (speed / rated − 1) × overspeedPenalty`

| Part | Rated | At 192 RPM | At 256 RPM |
|---|---|---|---|
| Cogwheel | 128 | ×1.5 | ×2 |
| Large Cogwheel | 96 | ×2 | ×2.67 |
| Gearbox, chain drives | 160 | ×1.2 | ×1.6 |
| Shafts, saw, drill, fan, pump | 192 | none | ×1.33 |

This comes on top of the normal speed scaling, so a cogwheel at 256 RPM breaks in about 27 minutes instead of 2.5 hours.

## Gear ratio strain

A part driven at a different speed than the part driving it carries more load on its teeth. This is what happens behind a large-to-small cogwheel pair or a speed controller. The driven part's wear is multiplied by

`1 + (ratio − 1) × gearRatioStrain`, at most ×3.

| Ratio | Multiplier |
|---|---|
| 1:1 | none |
| 2:1 or 1:2 | ×1.25 |
| 4:1 | ×1.75 |
| 8:1 | ×2.75 |
| 16:1 (16 → 256 RPM) | ×3 |

Big jumps hurt the most. A cogwheel spun from 16 up to 256 RPM in one step gets the full ×3 on top of overspeed. Spreading a step-up over several stages keeps each one gentle.

## Overload

When a network uses more than 75% of its stress capacity, every part in it wears faster:

`1 + (usage − 0.75) × overloadPenalty`

| Stress used | Multiplier |
|---|---|
| 75% or less | none |
| 85% | ×1.4 |
| 90% | ×1.6 |
| 100% | ×2 |

Add another generator or split the network to stay below 75%.

## Corrosion

Waterlogged parts wear 1.3 times as fast. Keep shafts and cogwheels out of water, or harden the ones that have to be there.

## Jolts

Sudden speed changes under load chip the teeth instantly. The part sparks, makes a knock, and the goggles show **Recent jolt** for five seconds.

- **Reversal**: the speed flips direction while both the old and the new speed are at least 16 RPM. It deals `reversalDamage × (|old| + |new|) / 512` wear: 6% for 256 → −256 RPM, 1.5% for 64 → −64 RPM.
- **Speed jump**: the speed changes by at least 64 RPM in the same direction. It deals `jumpDamage × jump / 256` wear: about 2.6% for 32 → 256 RPM and 1.5% for 64 → 192 RPM.

Starting a stopped line and stopping a running one never counts as a jolt. Hardened parts take half the damage.

How to avoid jolts:

- Stop a line before you reverse it, for example with a clutch, then flip the gearshift, then start it again.
- Change speed in small steps with the speed controller instead of jumping from 16 to 256 RPM.

## Slipping crushing wheels

The two wheels of a crushing pair must spin at the same speed. If one turns faster than the other (by more than 2%), their plates slip against each other and grind down quickly. With the default `slipMinutes = 3`, a wheel at 64 RPM paired with one at 32 or 128 RPM is ground perfectly round in about three minutes.

Example: a pair at 20 and 50 RPM grinds the fast wheel smooth in about 3 minutes and the slow one in about 4.5 minutes, on top of their normal wear.

While crushing wheels wear, they also crush slower:

| Condition | Crushing speed |
|---|---|
| Like new or scratched | 100% |
| Badly worn | 60% |
| Ground smooth (broken) | the wheel spins but crushes nothing |

Hardening Compound slows the slipping down as well, by the same factor as normal wear.

![Goggles on a slipping crushing wheel](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/09_goggles_slip.png)
