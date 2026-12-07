package io.github.fatpowaranga.resonance.registry;

import com.mojang.serialization.MapCodec;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.world.ShrineFeature;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * World generation feature types. The configured features themselves are data ({@code worldgen/feature}).
 */
public final class ModFeatures {
    private ModFeatures() {
    }

    public static void register(Registrar<MapCodec<? extends Feature>> registrar) {
        registrar.register(ElementalResonance.id("element_shrine"), ShrineFeature.CODEC);
    }
}
