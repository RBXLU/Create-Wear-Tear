# Datapacks

Which blocks wear, how long they last and how they fail is plain data. A datapack can tune it, add parts from other addons and change every recipe of the mod.

## Wear profiles

The list of wearing parts is a NeoForge **data map** on blocks:

```
data/create_wear/data_maps/block/wear_profiles.json
```

```json
{
  "values": {
    "create:cogwheel": { "lifetime": 150, "rated_speed": 128, "failure": "teeth" },
    "create:shaft":    { "lifetime": 300, "rated_speed": 192, "failure": "seize" }
  }
}
```

| Field | Required | Default | Meaning |
|---|---|---|---|
| `lifetime` | yes | | Minutes of running at the reference speed (64 RPM) before the part breaks. 0.05 to 1,000,000. |
| `rated_speed` | no | `128` | RPM above which the [overspeed](Misuse.md#overspeed) penalty applies. |
| `failure` | no | `seize` | What happens at 100% wear: `teeth`, `seize` or `smooth`. See [Breakdowns](Breakdowns.md). |

The mod's own profiles are listed on the [Parts](Parts.md) page.

### Changing a part

Put a file with the same path into your datapack. Entries in it are merged with the mod's list, and yours win:

```json
{
  "values": {
    "create:cogwheel": { "lifetime": 300, "rated_speed": 160, "failure": "teeth" }
  }
}
```

### Removing a part

To make a part wear-free, remove it:

```json
{
  "remove": [ "create:mechanical_pump", "create:encased_fan" ]
}
```

### Starting from scratch

`"replace": true` throws away the mod's list, so only your entries count:

```json
{
  "replace": true,
  "values": {
    "create:cogwheel": { "lifetime": 150, "rated_speed": 128, "failure": "teeth" },
    "create:large_cogwheel": { "lifetime": 180, "rated_speed": 96, "failure": "teeth" }
  }
}
```

Keys can also be block tags, written with `#`, for example `"#mymod:turbine_parts"`.

## Parts from other addons

Any block whose block entity is a Create kinetic block entity can wear. That covers most kinetic blocks of Create addons. Add it to the data map like a Create part:

```json
{
  "values": {
    "mymod:turbine_shaft": { "lifetime": 600, "rated_speed": 256, "failure": "seize" },
    "mymod:bronze_gear":   { "lifetime": 240, "rated_speed": 128, "failure": "teeth" }
  }
}
```

What such a part gets:

- wear, misuse, jolts, sudden failures, Hardening Compound and the goggle overlay, exactly like Create's parts;
- `teeth`: on breaking it keeps the connections along its own shaft and loses all the others;
- `seize`: on breaking it loses every connection;
- `smooth` is meant for crushing wheels. On other blocks it only marks the part as broken, it keeps working;
- scratch and crack overlays on the block, if it is drawn as a normal block model.

What it does not get: the worn models with snapping teeth. Those are made only for Create's own cogwheels, shafts and crushing wheels.

Blocks that are not kinetic block entities are ignored even if they are in the data map.

## Recipes

All recipes are normal Create recipes and can be replaced in a datapack by using the same path.

| Recipe | Path |
|---|---|
| Hardening Compound (mixing) | `data/create_wear/recipe/mixing/hardening_compound.json` |
| Spout coating, one per part | `data/create_wear/recipe/filling/hardened_<part>.json` |
| Scrap in crushing wheels | `data/create_wear/recipe/crushing/mechanical_scrap.json` |
| Scrap in the millstone | `data/create_wear/recipe/milling/mechanical_scrap.json` |

For example, a more expensive compound that needs a heated basin and a gold block:

```json
{
  "type": "create:mixing",
  "heat_requirement": "heated",
  "ingredients": [
    { "item": "create:andesite_alloy" },
    { "item": "minecraft:gold_block" },
    { "tag": "c:ingots/iron" },
    { "type": "neoforge:single", "amount": 1000, "fluid": "minecraft:water" }
  ],
  "results": [
    { "id": "create_wear:hardening_compound", "amount": 1000 }
  ]
}
```

A spout coating recipe for a part from another addon. `strict: true` with empty `components` means only brand-new items are accepted:

```json
{
  "type": "create:filling",
  "ingredients": [
    { "type": "neoforge:components", "items": "mymod:bronze_gear", "components": {}, "strict": true },
    { "type": "neoforge:single", "amount": 250, "fluid": "create_wear:hardening_compound" }
  ],
  "results": [
    { "id": "mymod:bronze_gear", "components": { "create_wear:reinforced": true } }
  ]
}
```

## IDs and tags

| What | ID |
|---|---|
| Hardening Compound fluid | `create_wear:hardening_compound` (flowing: `create_wear:flowing_hardening_compound`) |
| Hardening Compound Bucket | `create_wear:hardening_compound_bucket` |
| Mechanical Scrap | `create_wear:mechanical_scrap` |
| Fluid tag | `c:hardening_compound` |
| Item tags | `c:buckets`, `c:buckets/hardening_compound` |
| Item component: wear, 0.0–1.0 | `create_wear:wear` |
| Item component: hardened | `create_wear:reinforced` |
| Global loot modifier | `create_wear:wear_data` |

The two item components can be used anywhere components are accepted. For example, a hardened half-worn cogwheel:

```
/give @s create:cogwheel[create_wear:wear=0.5f,create_wear:reinforced=true]
```

The loot modifier `create_wear:wear_data` is what keeps wear on mined parts and turns broken parts into scrap.
