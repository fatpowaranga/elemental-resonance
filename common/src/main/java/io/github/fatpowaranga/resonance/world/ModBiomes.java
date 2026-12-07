package io.github.fatpowaranga.resonance.world;

import com.mojang.datafixers.util.Pair;
import io.github.fatpowaranga.resonance.ElementalResonance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

import java.util.function.Consumer;

/**
 * The Age I biomes and where they go in the overworld.
 * <p>
 * Neither loader has an API for adding overworld biomes, so {@code OverworldBiomeBuilderMixin} passes every
 * vanilla climate point through {@link #place}. Each of our biomes takes over the "variant" half (weirdness at or
 * above zero) of one vanilla slot that has no variant of its own, which keeps them next to the biomes the design
 * puts them beside and leaves the rest of the world alone.
 */
public final class ModBiomes {
    public static final ResourceKey<Biome> CINDER_STEPPES = key("cinder_steppes");
    public static final ResourceKey<Biome> RIMEGLASS_FIELDS = key("rimeglass_fields");

    /** Driest humidity band: savannas here sit beside deserts and badlands. */
    private static final Climate.Parameter DRIEST = Climate.Parameter.span(-1.0F, -0.35F);
    /** Second humidity band: in the coldest band this is plain snowy plains, beside ice spikes. */
    private static final Climate.Parameter DRY = Climate.Parameter.span(-0.35F, -0.1F);

    private ModBiomes() {
    }

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, ElementalResonance.id(name));
    }

    /** Wraps the vanilla overworld biome consumer so our biomes replace their slots. */
    public static Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> place(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        return pair -> biomes.accept(pair.mapSecond(biome -> replace(pair.getFirst(), biome)));
    }

    static ResourceKey<Biome> replace(Climate.ParameterPoint point, ResourceKey<Biome> biome) {
        boolean variant = point.weirdness().max() >= 0L;
        if (!variant) {
            return biome;
        }
        if ((biome == Biomes.SAVANNA || biome == Biomes.SAVANNA_PLATEAU) && point.humidity().equals(DRIEST)) {
            return CINDER_STEPPES;
        }
        if (biome == Biomes.SNOWY_PLAINS && point.humidity().equals(DRY)) {
            return RIMEGLASS_FIELDS;
        }
        return biome;
    }
}
