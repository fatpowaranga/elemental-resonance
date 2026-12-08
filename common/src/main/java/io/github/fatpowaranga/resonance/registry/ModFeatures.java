package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.world.LavaFissureFeature;
import io.github.fatpowaranga.resonance.world.RimeglassSpireFeature;
import io.github.fatpowaranga.resonance.world.ShrineFeature;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * World generation feature types. The configured and placed features themselves are data
 * ({@code worldgen/configured_feature} and {@code worldgen/placed_feature}).
 */
public final class ModFeatures {
    public static ShrineFeature ELEMENT_SHRINE;
    public static RimeglassSpireFeature RIMEGLASS_SPIRE;
    public static LavaFissureFeature LAVA_FISSURE;

    private ModFeatures() {
    }

    public static void register(Registrar<Feature<?>> registrar) {
        ELEMENT_SHRINE = new ShrineFeature();
        RIMEGLASS_SPIRE = new RimeglassSpireFeature();
        LAVA_FISSURE = new LavaFissureFeature();
        registrar.register(ElementalResonance.id("element_shrine"), ELEMENT_SHRINE);
        registrar.register(ElementalResonance.id("rimeglass_spire"), RIMEGLASS_SPIRE);
        registrar.register(ElementalResonance.id("lava_fissure"), LAVA_FISSURE);
    }
}
