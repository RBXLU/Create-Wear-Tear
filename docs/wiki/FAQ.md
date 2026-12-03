# FAQ

## Playing

**A gear still spins, but the gears next to it stopped.**
Its teeth are stripped. It keeps turning with its own shaft but no longer drives meshed gears or chains. Replace it. See [Breakdowns](Breakdowns.md).

**A whole line stopped and nothing is overstressed.**
Look for a seized shaft, gearbox or machine. It is marked with a warning when you look at it, even without goggles.

**My crushing wheels spin but nothing gets crushed.**
They are ground smooth, often because the two wheels ran at different speeds. Replace them and make sure both wheels get the same speed. See [Misuse](Misuse.md#slipping-crushing-wheels).

**A brand-new part broke after a few minutes.**
Three likely reasons: a [sudden failure](Sudden-Failures.md) (rare for new parts, but possible), heavy [misuse](Misuse.md) such as 256 RPM through a large cogwheel, or a series of jolts from reversing a loaded line.

**Can I repair a part?**
No. Worn parts keep wearing and broken parts have to be replaced. You can slow wear down with [Hardening Compound](Hardening-Compound.md) before it gets bad.

**Can I reset wear by mining a part and placing it again?**
No. The item remembers its wear and coating. The same goes for putting a casing on and taking it off.

**How do I know how long a part has left?**
Look at it through [Engineer's Goggles](Engineers-Goggles.md). They show the condition and an estimate of the time left at the current speed and load.

**Parts wear too fast or too slow for me.**
Ask the server owner to change `wearMultiplier`, or change it yourself in single player. See [Configuration](Configuration.md).

## Installing

**Which mods do I need?**
Only Create 6.0.10 or newer (below 6.1) on NeoForge 21.1.219 or newer for Minecraft 1.21.1.

**Does it go on the server, the client or both?**
Both. The server simulates wear, the client draws the worn parts and the goggle overlay.

**Can I add it to an existing world?**
Yes. All parts start like new.

**Can I remove it again?**
Placed parts turn back into normal Create parts. As with any mod, back up the world first.

## Looks and compatibility

**Does the mod contain Create's textures?**
No. The worn textures and models are generated in memory from your installed copy of Create when resources load, which takes about half a second. The mod itself only contains original art and sounds.

**I use a resource pack that retextures Create. Do worn parts use it?**
No. Worn variants are made from the textures inside the Create jar. Parts that are like new keep your resource pack's look. Scratched and worn parts switch to Create's original textures with wear on top.

**Does it work with Flywheel?**
Yes. Worn models work with Flywheel's instanced rendering and with Create's own renderer that is used when Flywheel's backend is off.

**Does it work with parts from other Create addons?**
Most of them can wear, but a datapack has to add them first. See [Datapacks](Datapacks.md#parts-from-other-addons).

**Is it heavy on performance?**
Each wearing part updates once per second. Worn models are generated once at load and cached.

**Which languages are supported?**
English and Russian.

## Something else?

Open an issue on [GitHub](https://github.com/RBXLU/Create-Wear-Tear/issues) and include your mod list and the log.
