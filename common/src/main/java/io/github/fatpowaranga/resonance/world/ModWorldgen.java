package io.github.fatpowaranga.resonance.world;

import io.github.fatpowaranga.resonance.ElementalResonance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Keys for data-driven world generation that code refers to.
 */
public final class ModWorldgen {
    public static final ResourceKey<PlacedFeature> RESONITE_ORE = placed("ore_resonite");
    public static final ResourceKey<PlacedFeature> RESONITE_ORE_BURIED = placed("ore_resonite_buried");
    /** Biomes that get Resonite ore. Everything in {@code #minecraft:is_overworld} by default. */
    public static final TagKey<Biome> HAS_RESONITE_ORE = TagKey.create(Registries.BIOME, ElementalResonance.id("has_resonite_ore"));

    private ModWorldgen() {
    }

    private static ResourceKey<PlacedFeature> placed(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ElementalResonance.id(name));
    }
}
