package io.github.fatpowaranga.resonance.forge;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.registry.ModBlockEntities;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModCreativeTabs;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModFeatures;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.signature.Signatures;
import io.github.fatpowaranga.resonance.world.ModBiomes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;
import terrablender.api.SurfaceRuleManager;

@Mod(ElementalResonance.MOD_ID)
public class ElementalResonanceForge {
    @SuppressWarnings("removal")
    public ElementalResonanceForge() {
        ElementalResonance.init();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        modBus.addListener(ElementalResonanceForge::register);
        modBus.addListener(ElementalResonanceForge::createAttributes);
        modBus.addListener(ElementalResonanceForge::registerSpawnPlacements);
        modBus.addListener(ElementalResonanceForge::commonSetup);
        modBus.addListener(ElementalResonanceForge::registerGameTests);

        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
                ElementalResonance.serverReloadListeners().values().forEach(event::addListener));
        MinecraftForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> Signatures.clearCaches());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerAboutToStartEvent event) ->
                TerraBlenderLands.onServerStarting(event.getServer()));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ServerTickEvent event) -> {
            if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) {
                io.github.fatpowaranga.resonance.world.BiomeArrival.tick(event.getServer());
            }
        });

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ElementalResonanceForgeClient.init(modBus);
        }
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> ModBlocks.register(helper::register));
        event.register(Registries.ENTITY_TYPE, helper -> ModEntities.register(helper::register));
        event.register(Registries.ITEM, helper -> ModItems.register(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> ModBlockEntities.register(helper::register));
        event.register(Registries.FEATURE, helper -> ModFeatures.register(helper::register));
        event.register(Registries.STRUCTURE_TYPE, helper -> io.github.fatpowaranga.resonance.registry.ModStructures.registerTypes(helper::register));
        event.register(Registries.STRUCTURE_PIECE, helper -> io.github.fatpowaranga.resonance.registry.ModStructures.registerPieces(helper::register));
        event.register(Registries.BIOME_SOURCE, helper -> io.github.fatpowaranga.resonance.world.ElementLandsBiomeSource.register(helper::register));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> ModCreativeTabs.register(helper::register));
    }

    private static void createAttributes(EntityAttributeCreationEvent event) {
        ModEntities.registerAttributes(event::put);
    }

    private static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        ModEntities.registerSpawnPlacements(new ModEntities.SpawnPlacementRegistrar() {
            @Override
            public <T extends Mob> void register(EntityType<T> type, SpawnPlacements.Type placement, Heightmap.Types heightmap,
                                                 SpawnPlacements.SpawnPredicate<T> predicate) {
                event.register(type, placement, heightmap, predicate, SpawnPlacementRegisterEvent.Operation.REPLACE);
            }
        });
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, ElementalResonance.MOD_ID,
                    ModBiomes.surfaceRules());
        });
    }

    private static void registerGameTests(RegisterGameTestsEvent event) {
        event.register(ForgeGameTests.class);
    }
}
