# Elemental Resonance

An elemental magic and tech mod for Minecraft **1.20.1**, on **Fabric and Forge**, built around one idea: elements
that sit next to each other on the wheel **harmonize**, opposites **clash**. Harmony is safe and efficient; clash is
fast, powerful and unstable. Progress runs through six Ages that build on vanilla progression and can't be skipped.

> Status: **Phase 1 (Age I vertical slice)**. Resonite, two biomes, four creatures, the Attunement Bench, Element
> Shrines and the first backlash are in. Everything else in the design is still to come.

## Requirements

| | Fabric | Forge |
| --- | --- | --- |
| Minecraft | 1.20.1 | 1.20.1 |
| Loader | Fabric Loader 0.16.14+ with Fabric API 0.92.10+1.20.1 | Forge 47.4.24+ |
| [Patchouli](https://modrinth.com/mod/patchouli) | 1.20.1-84.1-FABRIC or later | 1.20.1-84.1-FORGE or later |
| [TerraBlender](https://modrinth.com/mod/terrablender) | 1.20.1-3.0.1.11 or later | 1.20.1-3.0.1.11 or later |

Patchouli draws the guide book (the **Resonance Codex**: craft a book with an amethyst shard). TerraBlender supplies
the biomes' ground (surface rules), and other mods' TerraBlender biomes keep working around the element lands.

## Contents (Age I)

| Piece | What it does |
| --- | --- |
| Element wheel (Ember, Terra, Tide, Frost, Gale, Volt, plus Aether) and harmony/clash rules | Data-driven element signatures for blocks, items, entity types and biomes |
| Tuning Fork | Use on a block to read its signature and the field around it; use in the air to read the biome and the chunk's Instability |
| Resonance Codex | Patchouli guide book with the wheel, the tools, Resonite, the bench, shrines and both biomes |
| Resonite ore (stone and deepslate) | Drops Raw Resonite, plus a shard of the local element when mined in an element's land |
| Elemental shards | One per primal element; the currency of attunement |
| Cinder Steppes | Rare, vast Ember biome that takes the whole hot band (savanna, desert, badlands). Its landmark is the Cinder Caldera, a lava-lake crater 20+ blocks across. Ash ground, lava fissures, basalt spires, blackstone boulders, Smouldering Vents, glowing Emberbloom, orange haze and falling ash |
| Rimeglass Fields | Rare, vast Frost biome that takes the whole frozen band and the taigas. Its landmark is the Great Spire, up to 44 blocks of veined ice. Packed and blue ice ground, packed-ice spires with Rimeglass cores, Rimeglass clusters, frozen ponds, Frostbell flowers, powder snow traps and falling snow |
| Waystones | Lone obelisks in the vanilla biomes next to each element land (deserts, savannas and badlands for Ember; snowy plains and taigas for Frost), ringed with that land's ground and flowers. Their chest always holds a Heartstone |
| Ashen Kiln, Frozen Watchtower | Ruins inside the Cinder Steppes and Rimeglass Fields, with richer chests (Heartstones included) |
| Cinder Foundry, Frozen Archive | Procedural dungeons under each element land, grown fresh like a fortress: a gatehouse and shaft down into 10 to 16 rooms (forge halls or archive shelves, lava crucibles or powder-snow traps, storerooms, spawner rooms), ending in the Heart with its keeper and best chest |
| Emberkin and Rimekin villages | Huts around a plaza with a Bounty Board. No emeralds: villagers take offerings (shards, Resonite, local goods), priced by your attunement (kindred, harmonious, neutral, clashing; a clashing stranger is refused). Bounties earn Kinship (Stranger, Known, Trusted, Kin), which unlocks rarer wares and lowers prices |
| Ember and Frost Lodestars | Compass + 2 Heartstones + 2 shards. Use one to find the nearest land of its element (up to 6400 blocks); the needle points there and it tells you roughly how far |
| Kilnback Tortoise, Frostfleece | Passive. Feed the tortoise coal for a Cinder Scale; shear the Frostfleece for Rimewool |
| Slag Crawler, Rime Stalker | Hostile. The crawler sets things alight; the stalker freezes you and the water around you |
| Attunement Bench | Turns Raw Resonite into shards of whatever element dominates the blocks around it. Harmony adds a shard and calms the area; clash adds a shard but builds Instability. Use it empty-handed to preview |
| Instability and the Resonant Discharge | Clash builds Instability in the chunk. At 100 it discharges: damage, knockback, and fire or frost depending on the clashing elements |
| Element Shrine | Offer a matching shard to start a trial; beat the guardians to attune everyone nearby to that element |
| Creative tabs | The mod has its own Tools, Materials and World tabs and adds nothing to vanilla tabs |

## Building

```sh
./gradlew :fabric:build                 # Fabric jar; also runs the game tests on a headless server
./gradlew :forge:build                  # Forge jar (reobfuscated)
./gradlew :forge:runGameTestServer      # Forge game tests
./gradlew :fabric:runClient             # or :forge:runClient
python3 tools/data.py                   # rewrite the JSON assets and data
python3 tools/book.py                   # rewrite the Patchouli book and its lang keys
python3 tools/textures.py               # redraw the textures
```

Jars land in `fabric/build/libs` and `forge/build/libs`. The build needs Java 17 (Gradle runs on Java 17 or 21).

## For pack authors: biomes

The biomes are **element lands**: rare, roughly round countries 1.2 to 2 km across, laid over the normal overworld the
way Alex's Caves places its cave biomes. The world is cut into cells of 2560 blocks; a cell may hold one land, and the
climate at its centre picks the element (hot ground: Cinder Steppes; cold ground: Rimeglass Fields). Oceans and deep
caves (below y 0) are left alone. The mod ships its own copies of the `normal`, `amplified` and `large_biomes` world
presets with the biome source `elemental_resonance:element_lands` wrapped round vanilla's; `cell_size`, `radius` and
`chance` can be changed there by a data pack. A world made before this version keeps its old layout.

Their ground comes from a TerraBlender surface rule set, and they are tagged `#forge:is_hot`/`#c:hot`,
`#forge:is_snowy`/`#c:snowy` and so on.

## For pack authors: structures

Every build is a structure in a structure set, so copies keep their distance (spacing / separation in chunks):

| Structure | Where | Spacing |
| --- | --- | --- |
| Ember and Frost Waystones | the vanilla biomes next to each land, and the land | 40 / 16 |
| Ashen Kiln, Frozen Watchtower | their land | 24 / 8 |
| Cinder Caldera, Great Rimeglass Spire | their land | 32 / 12 |
| Emberkin and Rimekin villages | their land | 40 / 14 |
| Cinder Foundry, Frozen Archive | under their land | 48 / 16 |

Where each may go is the biome tag `#elemental_resonance:has_structure/<name>`. Chest loot is in
`data/elemental_resonance/loot_tables/chests/`.

## For pack authors: village trades and bounties

Each element's offerings and bounties are data, under `data/<namespace>/elemental_resonance/kin/<name>.json`
(see `KinTrades` for the format). Several files for the same element add up.

## For pack authors: attunement recipes and ore shards

The bench's inputs are data-driven, under `data/<namespace>/elemental_resonance/attunement/<name>.json`:

```json
{ "input": "minecraft:amethyst_shard", "yield": 1 }
```

`input` is an item id or a `#tag`. Which shard Resonite ore drops, and where, is set in its loot tables
(`data/elemental_resonance/loot_tables/blocks/*resonite_ore.json`), and the ore generates in the biome tag
`#elemental_resonance:has_resonite_ore`.

## For pack authors: element signatures

Signatures are plain JSON in any data pack, under
`data/<namespace>/elemental_resonance/signatures/<registry>/<name>.json`, where `<registry>` is `block`, `item`,
`entity_type` or `worldgen/biome`:

```json
{
  "replace": false,
  "values": {
    "minecraft:magma_block": { "ember": 2, "terra": 1 },
    "#forge:ores/tin": { "terra": 1, "volt": 1 }
  }
}
```

Keys are ids, or tags when they start with `#`. An exact id wins over tags; several matching tags merge by taking
the strongest value of each element. Items without their own signature use their block's. Strengths run from 1 to 64.

## Layout

Based on the [MultiLoader Template](https://github.com/jaredlll08/MultiLoader-Template): `common` holds all game
logic and data and compiles against vanilla (Mojang names); `fabric` (Loom) and `forge` (ModDevGradle legacyforge)
are thin loader layers. Common code reaches the loader only through service interfaces in `common/.../platform`.

## Licence

MIT. See [LICENSE](LICENSE).
