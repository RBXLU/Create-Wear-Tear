# Configuration

There are two config files. Both can also be edited in game from the mod list (**Mods → Create: Wear & Tear → Config**).

| File | Where | Who sets it |
|---|---|---|
| `create_wear-server.toml` | `<world>/serverconfig/`, defaults for new worlds in `defaultconfigs/` | the server; synced to every player |
| `create_wear-client.toml` | `config/` | each player for themselves |

On a dedicated server the world folder is usually `world/`. For a modpack, put a tuned `create_wear-server.toml` into `defaultconfigs/` so every new world starts with it.

## Server

### `[general]`

| Option | Default | Range | What it does |
|---|---|---|---|
| `enabled` | `true` | | Master switch. When off, parts neither wear nor break. |
| `wearMultiplier` | `1.0` | 0–100 | Scales every source of wear. `0.5` makes parts last twice as long. |
| `referenceSpeed` | `64.0` | 1–1024 | RPM at which a part lasts exactly the `lifetime` from its [profile](Datapacks.md). |
| `qualityVariance` | `0.25` | 0–0.9 | Each part rolls a random quality of ± this fraction of its lifetime. |
| `reinforcedWearFactor` | `0.35` | 0–1 | Wear rate of hardened parts. Also scales their chance of a sudden failure. |

### `[misuse]`

| Option | Default | Range | What it does |
|---|---|---|---|
| `overspeedPenalty` | `1.0` | 0–20 | Extra wear per 100% above the rated speed. |
| `gearRatioStrain` | `0.25` | 0–10 | Extra wear per step of gear ratio on the driven part (2:1 is one step). Capped at ×3. |
| `overloadThreshold` | `0.75` | 0–1 | Stress usage above which parts wear faster. |
| `overloadPenalty` | `4.0` | 0–50 | Extra wear per 100% of stress usage above the threshold. |
| `waterloggedFactor` | `1.3` | 1–10 | Wear multiplier for waterlogged parts. |

### `[shocks]`

| Option | Default | Range | What it does |
|---|---|---|---|
| `enabled` | `true` | | Reversals and speed jumps under load damage parts. |
| `reversalDamage` | `0.06` | 0–1 | Wear from a full 256 → −256 RPM reversal. Scales with speed. |
| `jumpDamage` | `0.03` | 0–1 | Wear from a 256 RPM jump in the same direction. Scales with the jump. |
| `jumpThreshold` | `64` | 1–1024 | Speed jumps smaller than this (RPM) are harmless. |

### `[crushing]`

| Option | Default | Range | What it does |
|---|---|---|---|
| `slipEnabled` | `true` | | Crushing wheel pairs at different speeds grind their plates smooth. |
| `slipMinutes` | `3.0` | 0.1–1000 | Minutes until a wheel pair with a 2:1 speed mismatch is ground round. |

### `[sudden]`

| Option | Default | Range | What it does |
|---|---|---|---|
| `enabled` | `true` | | Parts can fail on their own. See [Sudden Failures](Sudden-Failures.md). |
| `hoursBetweenFailures` | `100.0` | 0.05–100000 | Average hours of running between failures for a new part at the reference speed. |
| `warningSeconds` | `6` | 0–120 | How long a failing part creaks before it breaks. `0` means no warning. |
| `avertedWear` | `0.05` | 0–1 | Wear a part takes when its failure is averted. |
| `cascadeWear` | `0.03` | 0–1 | Wear dealt to each connected neighbour when a part breaks suddenly. Halved for hardened neighbours. |

### `[failure]`

| Option | Default | What it does |
|---|---|---|
| `shatterBrokenParts` | `false` | Broken parts burst into 1–2 Mechanical Scrap instead of staying in place. |
| `brokenPartsDropScrap` | `true` | Mining a broken part gives Mechanical Scrap instead of the part. |

## Client

| Option | Default | What it does |
|---|---|---|
| `particles` | `true` | Worn parts shed debris particles. |
| `sounds` | `true` | Worn parts grind audibly. |
| `decals` | `true` | Scratches and cracks drawn over worn casings and machines. |
| `decalDistance` | `32` | Max distance in blocks for those overlays (4–128). |

Tooth fragments, the sounds of breakdowns and jolts, and the creak of a failing part are not affected by these options.

## Presets

**Relaxed:** parts last three times longer and never fail at random.

```toml
[general]
    wearMultiplier = 0.33
[sudden]
    enabled = false
```

**Hardcore:** parts wear twice as fast, misuse hurts more, and failures come with little warning.

```toml
[general]
    wearMultiplier = 2.0
[misuse]
    overspeedPenalty = 2.0
    overloadPenalty = 8.0
[sudden]
    hoursBetweenFailures = 30.0
    warningSeconds = 3
```

