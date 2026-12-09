package io.github.fatpowaranga.resonance.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.registry.Registrar;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * The overworld's biomes with the element lands laid over them.
 * <p>
 * Biome mods that slot their biomes into the vanilla climate map (TerraBlender regions) get biomes about the size of
 * vanilla's, and only in patches. The element lands are meant to be rare and huge instead, so they are placed the way
 * Alex's Caves places its cave biomes: by a layer of their own on top of the normal biomes. The world is cut into big
 * square cells; a cell may hold one land, a rough disc well over a kilometre across centred somewhere in it, and the
 * land's element follows the climate at its centre (hot ground becomes the Cinder Steppes, cold ground the Rimeglass
 * Fields), so a land still sits among the vanilla biomes that tease it. Oceans are left alone. Everything else asks the
 * base biome source, so TerraBlender and the biome mods that use it carry on working underneath.
 * <p>
 * Used by the mod's copies of the overworld world presets ({@code worldgen/world_preset}):
 * <pre>{@code
 * "biome_source": { "type": "elemental_resonance:element_lands",
 *                   "base": { "type": "minecraft:multi_noise", "preset": "minecraft:overworld" },
 *                   "ember": "elemental_resonance:cinder_steppes", "frost": "elemental_resonance:rimeglass_fields",
 *                   "cell_size": 2560, "radius": 720, "chance": 0.85 }
 * }</pre>
 */
public class ElementLandsBiomeSource extends BiomeSource {
    public static final Codec<ElementLandsBiomeSource> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BiomeSource.CODEC.fieldOf("base").forGetter(source -> source.base),
            Biome.CODEC.fieldOf("ember").forGetter(source -> source.ember),
            Biome.CODEC.fieldOf("frost").forGetter(source -> source.frost),
            Codec.intRange(512, 32768).optionalFieldOf("cell_size", 2560).forGetter(source -> source.cellSize),
            Codec.intRange(64, 8192).optionalFieldOf("radius", 720).forGetter(source -> source.radius),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 0.85F).forGetter(source -> source.chance)
    ).apply(instance, ElementLandsBiomeSource::new));

    /** Lands only reach down to y = 0, so deep caves keep their own biomes (and the deep dark its cities). */
    private static final int MIN_QUART_Y = 0;
    /** Hot enough for the Cinder Steppes: vanilla's warm and hot bands (savannas, deserts, badlands). */
    private static final long HOT = Climate.quantizeCoord(0.2F);
    /** Cold enough for the Rimeglass Fields: vanilla's frozen and cold bands (snowy plains, taigas). */
    private static final long COLD = Climate.quantizeCoord(-0.15F);
    /** Below this continentalness is ocean, which lands leave alone. */
    private static final long OCEAN = Climate.quantizeCoord(-0.19F);
    /** A land's centre must be well inland, or most of it would be sea. */
    private static final long INLAND = Climate.quantizeCoord(-0.11F);
    /** How far the wobbly edge can reach past the land's radius. */
    private static final double MAX_WOBBLE = 1.34;

    private final BiomeSource base;
    private final Holder<Biome> ember;
    private final Holder<Biome> frost;
    private final int cellSize;
    private final int radius;
    private final float chance;
    private final Map<Long, Optional<Land>> lands = new ConcurrentHashMap<>();
    private volatile long seed;

    public ElementLandsBiomeSource(BiomeSource base, Holder<Biome> ember, Holder<Biome> frost, int cellSize, int radius, float chance) {
        this.base = base;
        this.ember = ember;
        this.frost = frost;
        this.cellSize = cellSize;
        this.radius = Math.min(radius, (int) (cellSize / MAX_WOBBLE));
        this.chance = chance;
    }

    public static void register(Registrar<Codec<? extends BiomeSource>> registrar) {
        registrar.register(ElementalResonance.id("element_lands"), CODEC);
    }

    public BiomeSource base() {
        return base;
    }

    /** The world seed, which the loaders hand over as the server starts, before any chunk is made. */
    public void setSeed(long seed) {
        if (this.seed != seed) {
            this.seed = seed;
            lands.clear();
        }
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(base.possibleBiomes().stream(), Stream.of(ember, frost)).distinct();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        if (y >= MIN_QUART_Y) {
            Land land = landAt(x << 2, z << 2, sampler);
            if (land != null && sampler.sample(x, y, z).continentalness() >= OCEAN) {
                return land.biome;
            }
        }
        return base.getNoiseBiome(x, y, z, sampler);
    }

    /** The land covering this block column, if any. */
    @Nullable
    public Land landAt(int blockX, int blockZ, Climate.Sampler sampler) {
        int cellX = Math.floorDiv(blockX, cellSize);
        int cellZ = Math.floorDiv(blockZ, cellSize);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Land land = land(cellX + dx, cellZ + dz, sampler);
                if (land != null && land.covers(blockX, blockZ)) {
                    return land;
                }
            }
        }
        return null;
    }

    /** The land in a cell, worked out once per cell. Public so tests can find one. */
    @Nullable
    public Land land(int cellX, int cellZ, Climate.Sampler sampler) {
        long key = ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        return lands.computeIfAbsent(key, k -> Optional.ofNullable(makeLand(cellX, cellZ, sampler))).orElse(null);
    }

    @Nullable
    private Land makeLand(int cellX, int cellZ, Climate.Sampler sampler) {
        RandomSource random = new XoroshiroRandomSource(seed ^ 0x5EEDE1E5L, cellX * 341873128712L + cellZ * 132897987541L);
        if (random.nextFloat() >= chance) {
            return null;
        }
        int x = cellX * cellSize + (int) (cellSize * (0.2 + 0.6 * random.nextDouble()));
        int z = cellZ * cellSize + (int) (cellSize * (0.2 + 0.6 * random.nextDouble()));
        Climate.TargetPoint climate = sampler.sample(x >> 2, 16, z >> 2);
        if (climate.continentalness() < INLAND) {
            return null;
        }
        Holder<Biome> biome = climate.temperature() >= HOT ? ember : climate.temperature() <= COLD ? frost : null;
        if (biome == null) {
            return null;
        }
        double size = radius * (0.85 + 0.3 * random.nextDouble());
        return new Land(biome, x, z, size, random.nextDouble() * Mth.TWO_PI, random.nextDouble() * Mth.TWO_PI,
                random.nextDouble() * Mth.TWO_PI);
    }

    /** One element land: a disc with a wobbly edge, so it reads as a country rather than a circle. */
    public record Land(Holder<Biome> biome, int x, int z, double radius, double phase3, double phase5, double phase8) {
        public boolean covers(int blockX, int blockZ) {
            double dx = blockX - x;
            double dz = blockZ - z;
            double distanceSq = dx * dx + dz * dz;
            double max = radius * MAX_WOBBLE;
            if (distanceSq > max * max) {
                return false;
            }
            double angle = Math.atan2(dz, dx);
            double edge = radius * (1.0 + 0.18 * Math.sin(3 * angle + phase3) + 0.1 * Math.sin(5 * angle + phase5)
                    + 0.06 * Math.sin(8 * angle + phase8));
            return distanceSq < edge * edge;
        }
    }
}
