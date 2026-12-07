package io.github.fatpowaranga.resonance.fabric;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.registry.ModBlockEntities;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModCreativeTabs;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModFeatures;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.registry.Registrar;
import io.github.fatpowaranga.resonance.signature.Signatures;
import io.github.fatpowaranga.resonance.world.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.levelgen.GenerationStep;

public class ElementalResonanceFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ElementalResonance.init();

        // Same order as the vanilla registries, which is also the order NeoForge fires its register events in.
        ModBlocks.register(registrar(BuiltInRegistries.BLOCK));
        ModEntities.register(registrar(BuiltInRegistries.ENTITY_TYPE));
        ModItems.register(registrar(BuiltInRegistries.ITEM));
        ModBlockEntities.register(registrar(BuiltInRegistries.BLOCK_ENTITY_TYPE));
        ModFeatures.register(registrar(BuiltInRegistries.FEATURE_TYPE));
        ModCreativeTabs.register(registrar(BuiltInRegistries.CREATIVE_MODE_TAB));

        ModEntities.registerAttributes(FabricDefaultAttributeRegistry::register);
        ModEntities.registerSpawnPlacements(FabricSpawnPlacements::register);

        // Resonite in every overworld biome. NeoForge does the same with a biome modifier data file.
        BiomeModifications.addFeature(BiomeSelectors.tag(ModWorldgen.HAS_RESONITE_ORE), GenerationStep.Decoration.UNDERGROUND_ORES,
                ModWorldgen.RESONITE_ORE);
        BiomeModifications.addFeature(BiomeSelectors.tag(ModWorldgen.HAS_RESONITE_ORE), GenerationStep.Decoration.UNDERGROUND_ORES,
                ModWorldgen.RESONITE_ORE_BURIED);

        ResourceLoader serverData = ResourceLoader.get(PackType.SERVER_DATA);
        ElementalResonance.serverReloadListeners().forEach(serverData::registerReloadListener);
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> Signatures.clearCaches());
    }

    private static <T> Registrar<T> registrar(Registry<T> registry) {
        return (id, value) -> Registry.register(registry, id, value);
    }
}
