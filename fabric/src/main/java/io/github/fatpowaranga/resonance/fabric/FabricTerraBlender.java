package io.github.fatpowaranga.resonance.fabric;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.world.ModBiomes;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;
import terrablender.api.TerraBlenderApi;

/** TerraBlender calls this on Fabric once it is ready for regions. */
public class FabricTerraBlender implements TerraBlenderApi {
    @Override
    public void onTerraBlenderInitialized() {
        Regions.register(new ResonanceRegion());
        SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, ElementalResonance.MOD_ID, ModBiomes.surfaceRules());
    }
}
