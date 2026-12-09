package io.github.fatpowaranga.resonance.world;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.Noises;


/**
 * The Age I biomes and their ground.
 * <p>
 * Where they go is {@link ElementLandsBiomeSource}'s job: each is a rare element land well over a kilometre across.
 * Their ground comes from the surface rules below, which TerraBlender adds to the overworld's for the mod's biomes.
 */
public final class ModBiomes {
    public static final ResourceKey<Biome> CINDER_STEPPES = key("cinder_steppes");
    public static final ResourceKey<Biome> RIMEGLASS_FIELDS = key("rimeglass_fields");

    private ModBiomes() {
    }

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, ElementalResonance.id(name));
    }

    /**
     * The ground of each biome, which is what makes it recognisable at a glance:
     * <ul>
     *     <li>Cinder Steppes: rust-red grass broken by drifts of grey Cinder Ash, coarse dirt and red sand.</li>
     *     <li>Rimeglass Fields: snow broken by sheets of packed ice and blue ice, with the odd pocket of powder snow.</li>
     * </ul>
     */
    public static SurfaceRules.RuleSource surfaceRules() {
        SurfaceRules.ConditionSource surface = SurfaceRules.abovePreliminarySurface();
        SurfaceRules.ConditionSource dry = SurfaceRules.waterBlockCheck(-1, 0);

        SurfaceRules.RuleSource cinderFloor = SurfaceRules.sequence(
                SurfaceRules.ifTrue(noise(1.4, 10.0), block(ModBlocks.CINDER_ASH)),
                SurfaceRules.ifTrue(noise(0.9, 1.4), block(Blocks.COARSE_DIRT)),
                SurfaceRules.ifTrue(noise(-10.0, -1.6), block(Blocks.RED_SAND)),
                SurfaceRules.ifTrue(noise(-0.25, 0.05), block(ModBlocks.CINDER_ASH)),
                block(Blocks.GRASS_BLOCK));
        SurfaceRules.RuleSource cinderUnder = SurfaceRules.sequence(
                SurfaceRules.ifTrue(noise(1.4, 10.0), block(ModBlocks.CINDER_ASH)),
                SurfaceRules.ifTrue(noise(-10.0, -1.6), block(Blocks.RED_SANDSTONE)),
                block(Blocks.DIRT));

        SurfaceRules.RuleSource rimeFloor = SurfaceRules.sequence(
                SurfaceRules.ifTrue(noise(1.6, 10.0), block(Blocks.BLUE_ICE)),
                SurfaceRules.ifTrue(noise(0.9, 1.6), block(Blocks.PACKED_ICE)),
                SurfaceRules.ifTrue(noise(-0.12, 0.0), block(Blocks.POWDER_SNOW)),
                SurfaceRules.ifTrue(noise(-10.0, -1.2), block(Blocks.SNOW_BLOCK)),
                block(Blocks.GRASS_BLOCK));
        SurfaceRules.RuleSource rimeUnder = SurfaceRules.sequence(
                SurfaceRules.ifTrue(noise(0.9, 10.0), block(Blocks.PACKED_ICE)),
                SurfaceRules.ifTrue(noise(-10.0, -1.2), block(Blocks.SNOW_BLOCK)),
                block(Blocks.DIRT));

        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.isBiome(CINDER_STEPPES), SurfaceRules.ifTrue(surface, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.ifTrue(dry, cinderFloor)),
                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, true, 0, CaveSurface.FLOOR),
                                SurfaceRules.ifTrue(dry, cinderUnder))))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(RIMEGLASS_FIELDS), SurfaceRules.ifTrue(surface, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.ifTrue(dry, rimeFloor)),
                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, true, 0, CaveSurface.FLOOR),
                                SurfaceRules.ifTrue(dry, rimeUnder))))));
    }

    private static SurfaceRules.ConditionSource noise(double min, double max) {
        return SurfaceRules.noiseCondition(Noises.SURFACE, min / 8.25, max / 8.25);
    }

    private static SurfaceRules.RuleSource block(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }
}
