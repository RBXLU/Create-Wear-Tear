# Engineer's Goggles

Look at a part through Create's **Engineer's Goggles** and its condition appears below the usual kinetic stats.

![A worn cogwheel seen through goggles](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/07_goggles_worn.png)

## What it shows

**Part Condition:** a bar with the condition left, from 100% (new) down to 0% (broken). The color follows the stage: green, yellow, gold, red.

Below the bar:

- **Stage:** Like new, Scratched, Badly worn, or for a broken part how it failed: Teeth stripped, Seized up, Ground smooth.
- **Hardened:** shown next to the stage for coated parts.
- **Wearing faster:** everything that currently speeds up wear (see [Misuse](Misuse.md)):

  | Line | Meaning |
  |---|---|
  | Overspeed: 256 of 128 RPM | running above the rated speed |
  | Gear ratio strain | driven at a different speed than its driver |
  | Network close to its stress limit | the network uses more than 75% of its capacity |
  | Corrosion in water | the part is waterlogged |
  | Wheels slipping, speeds differ | a crushing wheel pair turns at different speeds |
  | Recent jolt | a reversal or speed jump in the last five seconds |

- **Lasts about:** how long the part has left at the current rate, for example `~1 h 12 min`. This is an estimate: it changes as soon as the speed, the load or the stage changes, and it does not include [sudden failures](Sudden-Failures.md).
- **Idle, not wearing:** shown when you sneak while looking at a part that stands still.

## Broken and failing parts

- A **broken** part shows *Replace this part*. Looking at it also shows a short explanation **without goggles**.
- A **failing** part shows a red countdown, `⚠ About to fail! 4 s`. Stop its network before it reaches zero, see [Sudden Failures](Sudden-Failures.md).

![A stripped gear](https://raw.githubusercontent.com/RBXLU/Create-Wear-Tear/main/docs/gallery/08_goggles_broken.png)

## Items

Mined parts show their condition in the item tooltip (**Condition:** with a bar) and **Hardened coating** if they are coated. No goggles needed.
