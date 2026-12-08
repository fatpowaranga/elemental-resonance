package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.world.CinderCalderaFeature;
import io.github.fatpowaranga.resonance.world.ElementRuinFeature;
import io.github.fatpowaranga.resonance.world.KinVillageFeature;
import io.github.fatpowaranga.resonance.world.WaystoneFeature;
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
    public static RimeglassSpireFeature GREAT_RIMEGLASS_SPIRE;
    public static CinderCalderaFeature CINDER_CALDERA;
    public static WaystoneFeature WAYSTONE;
    public static ElementRuinFeature ELEMENT_RUIN;
    public static KinVillageFeature KIN_VILLAGE;

    private ModFeatures() {
    }

    public static void register(Registrar<Feature<?>> registrar) {
        ELEMENT_SHRINE = new ShrineFeature();
        RIMEGLASS_SPIRE = new RimeglassSpireFeature(false);
        GREAT_RIMEGLASS_SPIRE = new RimeglassSpireFeature(true);
        CINDER_CALDERA = new CinderCalderaFeature();
        WAYSTONE = new WaystoneFeature();
        ELEMENT_RUIN = new ElementRuinFeature();
        KIN_VILLAGE = new KinVillageFeature();
        LAVA_FISSURE = new LavaFissureFeature();
        registrar.register(ElementalResonance.id("element_shrine"), ELEMENT_SHRINE);
        registrar.register(ElementalResonance.id("rimeglass_spire"), RIMEGLASS_SPIRE);
        registrar.register(ElementalResonance.id("lava_fissure"), LAVA_FISSURE);
        registrar.register(ElementalResonance.id("great_rimeglass_spire"), GREAT_RIMEGLASS_SPIRE);
        registrar.register(ElementalResonance.id("cinder_caldera"), CINDER_CALDERA);
        registrar.register(ElementalResonance.id("waystone"), WAYSTONE);
        registrar.register(ElementalResonance.id("element_ruin"), ELEMENT_RUIN);
        registrar.register(ElementalResonance.id("kin_village"), KIN_VILLAGE);
    }
}
