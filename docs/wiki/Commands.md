# Commands

`/createwear` reads and changes the condition of a placed part. It needs permission level 2 (operators, or single player with cheats on).

`<pos>` is a block position. Use `~ ~ ~` style coordinates or press Tab to fill in the block you are looking at.

| Command | What it does |
|---|---|
| `/createwear get <pos>` | Shows the wear, the stage and whether the part is hardened. The command result is the wear in percent, so it works with `execute store`. |
| `/createwear set <pos> <percent>` | Sets the wear, from `0` to `100`. Crossing a stage plays its effects, so teeth snap off. `100` breaks the part. |
| `/createwear repair <pos>` | Sets the wear to 0. A broken part reconnects to its network. |
| `/createwear fail <pos>` | Starts a [sudden failure](Sudden-Failures.md) with the usual warning. Stop the network to save the part. |
| `/createwear reinforce <pos>` | Coats the part, like a bucket of [Hardening Compound](Hardening-Compound.md). |
| `/createwear reinforce <pos> false` | Removes the coating. |

The command only works on blocks that wear (see [Parts](Parts.md)). On any other block it answers *That block does not wear*.

## Examples

Break the cogwheel at 10 64 10:

```
/createwear set 10 64 10 100
```

Show a set of gears in every stage, for a screenshot or a museum:

```
/createwear set 10 64 10 0
/createwear set 11 64 10 40
/createwear set 12 64 10 80
/createwear set 13 64 10 100
```

Run a command block when a part gets badly worn:

```
execute store result score #gear wear run createwear get 10 64 10
execute if score #gear wear matches 65.. run say The main gear needs replacing!
```

For items, use the components instead, see [Datapacks](Datapacks.md#ids-and-tags).
