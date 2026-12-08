package io.github.fatpowaranga.resonance.fabric;

import com.mojang.datafixers.util.Pair;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.world.ModBiomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

/** The mod's overworld region: vanilla's layout with the Age I biomes swapped in. See {@link ModBiomes}. */
class ResonanceRegion extends Region {
    ResonanceRegion() {
        super(ElementalResonance.id("overworld"), RegionType.OVERWORLD, ModBiomes.REGION_WEIGHT);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        addModifiedVanillaOverworldBiomes(mapper, builder -> ModBiomes.replacements().forEach(builder::replaceBiome));
    }
}
