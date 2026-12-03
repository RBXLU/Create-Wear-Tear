# Parts

These Create blocks wear out. Any other block does not, unless a datapack adds it (see [Datapacks](Datapacks.md)).

- **Lifetime** is how long a part runs at the reference speed of 64 RPM, before build quality (±25%) and misuse.
- **Rated speed** is the fastest a part can run without the [overspeed](Misuse.md#overspeed) penalty.
- **Failure** is what happens at 100% wear, see [Breakdowns](Breakdowns.md).

The last three columns show how long a part with average quality lasts at a constant speed, with overspeed included and no other misuse.

| Part | Lifetime | Rated speed | Failure | 32 RPM | 128 RPM | 256 RPM |
|---|---|---|---|---|---|---|
| Shaft | 5 h | 192 | seize | 8 h 25 min | 2 h 58 min | 1 h 20 min |
| Cogwheel | 2 h 30 min | 128 | teeth | 4 h 12 min | 1 h 29 min | 27 min |
| Large Cogwheel | 3 h | 96 | teeth | 5 h 3 min | 1 h 20 min | 24 min |
| Andesite Encased Shaft | 6 h | 192 | seize | 10 h 5 min | 3 h 34 min | 1 h 35 min |
| Brass Encased Shaft | 7 h | 192 | seize | 11 h 46 min | 4 h 10 min | 1 h 51 min |
| Metal Girder Encased Shaft | 5 h | 192 | seize | 8 h 25 min | 2 h 58 min | 1 h 20 min |
| Andesite Encased Cogwheel | 3 h 40 min | 128 | teeth | 6 h 10 min | 2 h 11 min | 39 min |
| Brass Encased Cogwheel | 4 h 20 min | 128 | teeth | 7 h 17 min | 2 h 35 min | 46 min |
| Andesite Encased Large Cogwheel | 4 h | 96 | teeth | 6 h 44 min | 1 h 47 min | 32 min |
| Brass Encased Large Cogwheel | 4 h 40 min | 96 | teeth | 7 h 51 min | 2 h 5 min | 37 min |
| Gearbox | 4 h | 160 | seize | 6 h 44 min | 2 h 23 min | 53 min |
| Clutch | 4 h | 192 | seize | 6 h 44 min | 2 h 23 min | 1 h 4 min |
| Gearshift | 4 h | 192 | seize | 6 h 44 min | 2 h 23 min | 1 h 4 min |
| Encased Chain Drive | 3 h 20 min | 160 | teeth | 5 h 36 min | 1 h 59 min | 44 min |
| Adjustable Chain Gearshift | 3 h 20 min | 160 | teeth | 5 h 36 min | 1 h 59 min | 44 min |
| Crushing Wheel | 3 h 20 min | 128 | smooth | 5 h 36 min | 1 h 59 min | 35 min |
| Millstone | 4 h | 128 | seize | 6 h 44 min | 2 h 23 min | 42 min |
| Mechanical Press | 4 h | 128 | seize | 6 h 44 min | 2 h 23 min | 42 min |
| Mechanical Mixer | 4 h | 128 | seize | 6 h 44 min | 2 h 23 min | 42 min |
| Mechanical Saw | 3 h 20 min | 192 | seize | 5 h 36 min | 1 h 59 min | 53 min |
| Mechanical Drill | 3 h 20 min | 192 | seize | 5 h 36 min | 1 h 59 min | 53 min |
| Encased Fan | 5 h | 192 | seize | 8 h 25 min | 2 h 58 min | 1 h 20 min |
| Mechanical Pump | 5 h | 192 | seize | 8 h 25 min | 2 h 58 min | 1 h 20 min |

A hardened part lasts 1 / 0.35 ≈ 2.9 times as long as shown here.

## What does not wear

Motors, water wheels, windmills, steam engines and other generators, belts, chain conveyors, deployers, mechanical arms, bearings, pistons and everything else not in the table.

## Reading the table

- Gears are the weak spot. A cogwheel at 128 RPM lasts about an hour and a half, a large cogwheel above 96 RPM even less.
- Casings protect: an encased cogwheel lasts 1.3 to 1.5 times as long as a bare one, brass a bit longer than andesite.
- Large cogwheels have the lowest rated speed. Keep them on the slow side of a speed step-up.
