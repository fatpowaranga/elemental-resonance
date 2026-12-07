# Elemental Resonance

An elemental magic and tech mod for Minecraft, on **Fabric and NeoForge**, built around one idea: elements that sit
next to each other on the wheel **harmonize**, opposites **clash**. Harmony is safe and efficient; clash is fast,
powerful and unstable. Progress runs through six Ages that build on vanilla progression and can't be skipped.

> Status: **Phase 0 (foundation)**. There is no gameplay yet beyond the Tuning Fork and the Codex skeleton.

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
