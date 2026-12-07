# Elemental Resonance

An elemental magic and tech mod for Minecraft, on **Fabric and NeoForge**, built around one idea: elements that sit
next to each other on the wheel **harmonize**, opposites **clash**. Harmony is safe and efficient; clash is fast,
powerful and unstable. Progress runs through six Ages that build on vanilla progression and can't be skipped.

> Status: **Phase 1 (Age I vertical slice)**. Resonite, two biomes, four creatures, the Attunement Bench, Element
> Shrines and the first backlash are in. Everything else in the design is still to come.

## Phase 0 contents

| Piece | Where |
| --- | --- |
| Element wheel (Ember, Terra, Tide, Frost, Gale, Volt, plus Aether) and harmony/clash rules | `common/.../element` |
| Element signatures for blocks, items, entity types and biomes, loaded from data packs | `common/.../signature` |
| Resonance field sampling (on demand for now; cached per chunk section in Phase 2) | `common/.../field` |
| Tuning Fork: use on a block to read its signature and the field; use in the air to read the biome | `common/.../item` |
| Resonance Codex skeleton: data-driven, Age-gated entries, listed in chat until the book screen lands | `common/.../codex` |
| Data generation for signatures and Codex entries | `common/.../data`, run from NeoForge |
| Game tests shared by both loaders, run in CI | `common/.../gametest` |

## Versions

| | |
| --- | --- |
| Minecraft | 26.3 (Mojang names) |
| Java | 25 |
| Fabric Loader / Fabric API | 0.20.1 / 0.169.0+26.3 |
| NeoForge | 26.3.0.119 |
| Loom / ModDevGradle / Gradle | 1.19.7 / 2.0.149 / 9.9.3 |

## Building

```sh
./gradlew build                        # both jars; also runs the Fabric game tests
./gradlew :neoforge:runGameTestServer  # NeoForge game tests
./gradlew :neoforge:runData            # regenerate common/src/generated (commit the result)
./gradlew :fabric:runClient            # or :neoforge:runClient
```

Jars land in `fabric/build/libs` and `neoforge/build/libs`.

## Phase 1 contents (Age I vertical slice)

| Piece | What it does |
| --- | --- |
| Resonite ore (stone and deepslate) | Drops Raw Resonite, plus a shard of the local element in element-heavy biomes |
| Elemental shards | One per primal element; the currency of attunement |
| Cinder Steppes | Hot, dry Ember biome where savannas would be: basalt outcrops, smouldering vents, Ember shrines |
| Rimeglass Fields | Frost biome beside the snowy plains: ice spikes, Frostfleece herds, Frost shrines |
| Kilnback Tortoise, Frostfleece | Passive. Feed the tortoise coal for a Cinder Scale; shear the Frostfleece for Rimewool |
| Slag Crawler, Rime Stalker | Hostile. The crawler sets things alight; the stalker freezes you and the water around you |
| Attunement Bench | Turns Raw Resonite into shards of whatever element dominates the blocks around it. Harmony adds a shard and calms the area; clash adds a shard but builds Instability. Use it empty-handed to preview |
| Instability and the Resonant Discharge | Clash builds Instability in the chunk. At 100 it discharges: damage, knockback, and fire or frost depending on the clashing elements. The Tuning Fork shows the current level |
| Element Shrine | Offer a matching shard to start a trial; beat the guardians to attune everyone nearby to that element |
| Creative tabs | The mod has its own Tools, Materials and World tabs and adds nothing to vanilla tabs |

## For pack authors: attunement recipes and ore shards

The bench's inputs are data-driven, under `data/<namespace>/elemental_resonance/attunement/<name>.json`:

```json
{ "input": "minecraft:amethyst_shard", "yield": 1 }
```

`input` is an item id or a `#tag`. Which shard Resonite ore drops is set by the biome tags
`#elemental_resonance:attunes_resonite/<element>`, and the ore generates in `#elemental_resonance:has_resonite_ore`.

## For pack authors: element signatures

Signatures are plain JSON in any data pack, under
`data/<namespace>/elemental_resonance/signatures/<registry>/<name>.json`, where `<registry>` is `block`, `item`,
`entity_type` or `worldgen/biome`:

```json
{
  "replace": false,
  "values": {
    "minecraft:magma_block": { "ember": 2, "terra": 1 },
    "#c:ores/tin": { "terra": 1, "volt": 1 }
  }
}
```

Keys are ids, or tags when they start with `#`. An exact id wins over tags; several matching tags merge by taking
the strongest value of each element. Items without their own signature use their block's. Strengths run from 1 to 64.

## Layout

Based on the [MultiLoader Template](https://github.com/jaredlll08/MultiLoader-Template): `common` holds all game
logic and data and compiles against vanilla; `fabric` and `neoforge` are thin loader layers. Common code reaches the
loader only through service interfaces in `common/.../platform`.

## Licence

MIT. See [LICENSE](LICENSE).
