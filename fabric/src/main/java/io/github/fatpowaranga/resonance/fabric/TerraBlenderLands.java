package io.github.fatpowaranga.resonance.fabric;

import io.github.fatpowaranga.resonance.world.ElementLandsBiomeSource;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import terrablender.util.LevelUtils;
import terrablender.worldgen.IExtendedBiomeSource;

import java.util.List;
import java.util.Map;

/**
 * Readies the element lands as the server starts: hands each one the world seed, and lets TerraBlender set up the
 * biome source underneath it. TerraBlender only sets up worlds whose biome source is its own multi-noise one, so
 * without this the lands would switch off other mods' TerraBlender regions and the mod's own surface rules.
 */
final class TerraBlenderLands {
    private TerraBlenderLands() {
    }

    static void onServerStarting(MinecraftServer server) {
        RegistryAccess access = server.registryAccess();
        long seed = server.getWorldData().worldGenOptions().seed();
        for (Map.Entry<ResourceKey<LevelStem>, LevelStem> entry : access.registryOrThrow(Registries.LEVEL_STEM).entrySet()) {
            LevelStem stem = entry.getValue();
            if (!(stem.generator() instanceof NoiseBasedChunkGenerator noise) || !(noise.getBiomeSource() instanceof ElementLandsBiomeSource lands)) {
                continue;
            }
            lands.setSeed(seed);
            if (lands.base() instanceof MultiNoiseBiomeSource) {
                LevelUtils.initializeBiomes(access, stem.type(), entry.getKey(),
                        new NoiseBasedChunkGenerator(lands.base(), noise.generatorSettings()), seed);
            }
            ((IExtendedBiomeSource) lands).appendDeferredBiomesList(List.copyOf(lands.base().possibleBiomes()));
        }
    }
}
