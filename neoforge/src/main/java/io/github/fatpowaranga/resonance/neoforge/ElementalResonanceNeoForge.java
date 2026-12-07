package io.github.fatpowaranga.resonance.neoforge;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.data.CodexProvider;
import io.github.fatpowaranga.resonance.data.SignatureProvider;
import io.github.fatpowaranga.resonance.gametest.ResonanceGameTests;
import io.github.fatpowaranga.resonance.registry.ModBlockEntities;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModCreativeTabs;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModFeatures;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.signature.Signatures;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(ElementalResonance.MOD_ID)
public class ElementalResonanceNeoForge {
    public ElementalResonanceNeoForge(IEventBus modBus) {
        ElementalResonance.init();

        modBus.addListener(ElementalResonanceNeoForge::register);
        modBus.addListener(ElementalResonanceNeoForge::createAttributes);
        modBus.addListener(ElementalResonanceNeoForge::registerSpawnPlacements);
        modBus.addListener(ElementalResonanceNeoForge::gatherData);
        modBus.addListener(RegisterGameTestsEvent.class, NeoForgeGameTests::register);

        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class,
                event -> ElementalResonance.serverReloadListeners().forEach(event::addListener));
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, event -> Signatures.clearCaches());
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> ModBlocks.register(helper::register));
        event.register(Registries.ENTITY_TYPE, helper -> ModEntities.register(helper::register));
        event.register(Registries.ITEM, helper -> ModItems.register(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> ModBlockEntities.register(helper::register));
        event.register(Registries.FEATURE_TYPE, helper -> ModFeatures.register(helper::register));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> ModCreativeTabs.register(helper::register));
        event.register(Registries.TEST_FUNCTION, helper ->
                ResonanceGameTests.TESTS.forEach((name, test) -> helper.register(ElementalResonance.id(name), test)));
    }

    private static void createAttributes(EntityAttributeCreationEvent event) {
        ModEntities.registerAttributes(event::put);
    }

    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        ModEntities.registerSpawnPlacements(new ModEntities.SpawnPlacementRegistrar() {
            @Override
            public <T extends net.minecraft.world.entity.Mob> void register(net.minecraft.world.entity.EntityType<T> type,
                                                                            net.minecraft.world.entity.SpawnPlacementType placement,
                                                                            net.minecraft.world.level.levelgen.Heightmap.Types heightmap,
                                                                            net.minecraft.world.entity.SpawnPlacements.SpawnPredicate<T> predicate) {
                event.register(type, placement, heightmap, predicate, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            }
        });
    }

    private static void gatherData(GatherDataEvent.Server event) {
        event.createProvider(SignatureProvider::new);
        event.createProvider(CodexProvider::new);
    }
}
