package io.github.fatpowaranga.resonance.fabric;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.registry.ModBlockEntities;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModCreativeTabs;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModFeatures;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.registry.ModStructures;
import io.github.fatpowaranga.resonance.registry.Registrar;
import io.github.fatpowaranga.resonance.signature.Signatures;
import io.github.fatpowaranga.resonance.world.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import io.github.fatpowaranga.resonance.world.BiomeArrival;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.GenerationStep;

public class ElementalResonanceFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ElementalResonance.init();

        ModBlocks.register(registrar(BuiltInRegistries.BLOCK));
        ModEntities.register(registrar(BuiltInRegistries.ENTITY_TYPE));
        ModItems.register(registrar(BuiltInRegistries.ITEM));
        ModBlockEntities.register(registrar(BuiltInRegistries.BLOCK_ENTITY_TYPE));
        ModFeatures.register(registrar(BuiltInRegistries.FEATURE));
        ModStructures.registerTypes(registrar(BuiltInRegistries.STRUCTURE_TYPE));
        ModStructures.registerPieces(registrar(BuiltInRegistries.STRUCTURE_PIECE));
        ModCreativeTabs.register(registrar(BuiltInRegistries.CREATIVE_MODE_TAB));

        ModEntities.registerAttributes(FabricDefaultAttributeRegistry::register);
        // SpawnPlacements.register is private in vanilla; the mod's access widener opens it for Fabric.
        ModEntities.registerSpawnPlacements(SpawnPlacements::register);
        FabricTerraBlender.addSurfaceRules();

        // Resonite in every overworld biome. Forge does the same with biome modifier data files.
        BiomeModifications.addFeature(BiomeSelectors.tag(ModWorldgen.HAS_RESONITE_ORE), GenerationStep.Decoration.UNDERGROUND_ORES,
                ModWorldgen.RESONITE_ORE);
        BiomeModifications.addFeature(BiomeSelectors.tag(ModWorldgen.HAS_RESONITE_ORE), GenerationStep.Decoration.UNDERGROUND_ORES,
                ModWorldgen.RESONITE_ORE_BURIED);
        BiomeModifications.addFeature(BiomeSelectors.tag(ModWorldgen.HAS_EMBER_WAYSTONE), GenerationStep.Decoration.SURFACE_STRUCTURES,
                ModWorldgen.EMBER_WAYSTONE);
        BiomeModifications.addFeature(BiomeSelectors.tag(ModWorldgen.HAS_FROST_WAYSTONE), GenerationStep.Decoration.SURFACE_STRUCTURES,
                ModWorldgen.FROST_WAYSTONE);

        ResourceManagerHelper serverData = ResourceManagerHelper.get(PackType.SERVER_DATA);
        ElementalResonance.serverReloadListeners().forEach((id, listener) ->
                serverData.registerReloadListener(new FabricReloadListener(id, listener)));
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> Signatures.clearCaches());
        ServerTickEvents.END_SERVER_TICK.register(BiomeArrival::tick);
    }

    private static <T> Registrar<T> registrar(Registry<T> registry) {
        return (id, value) -> Registry.register(registry, id, value);
    }
}
