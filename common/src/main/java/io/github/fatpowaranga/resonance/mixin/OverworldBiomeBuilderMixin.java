package io.github.fatpowaranga.resonance.mixin;

import com.mojang.datafixers.util.Pair;
import io.github.fatpowaranga.resonance.world.ModBiomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;

/**
 * Places the mod's overworld biomes. Neither Fabric nor NeoForge has an API for this, so the vanilla biome list is
 * passed through {@link ModBiomes#place} on its way out. This is the mod's only mixin.
 */
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
    @ModifyVariable(method = "addBiomes", at = @At("HEAD"), argsOnly = true)
    private Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> elemental_resonance$placeBiomes(
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes) {
        return ModBiomes.place(biomes);
    }
}
