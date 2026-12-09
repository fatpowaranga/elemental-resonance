package io.github.fatpowaranga.resonance.fabric;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.world.ModBiomes;
import terrablender.api.SurfaceRuleManager;

/** The mod's surface rules, through TerraBlender. The element lands themselves are placed by ElementLandsBiomeSource. */
public final class FabricTerraBlender {
    private FabricTerraBlender() {
    }

    /** Surface rules name the mod's blocks, so the main initializer adds them once the blocks are registered. */
    public static void addSurfaceRules() {
        SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, ElementalResonance.MOD_ID, ModBiomes.surfaceRules());
    }
}
