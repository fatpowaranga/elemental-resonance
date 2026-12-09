package io.github.fatpowaranga.resonance.client;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.client.model.ResonantQuadrupedModel;
import io.github.fatpowaranga.resonance.client.renderer.ResonantMobRenderer;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import io.github.fatpowaranga.resonance.item.LodestarItem;
import io.github.fatpowaranga.resonance.registry.ModItems;
import net.minecraft.world.item.Item;
import java.util.List;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

/**
 * Client-only registrations. Each loader calls these from its client entry point with its own registry hooks.
 */
public final class ModClient {
    public static final ModelLayerLocation KILNBACK_TORTOISE = layer("kilnback_tortoise");
    public static final ModelLayerLocation FROSTFLEECE = layer("frostfleece");
    public static final ModelLayerLocation SLAG_CRAWLER = layer("slag_crawler");
    public static final ModelLayerLocation RIME_STALKER = layer("rime_stalker");

    private ModClient() {
    }

    public interface LayerRegistrar {
        void register(ModelLayerLocation location, Supplier<LayerDefinition> definition);
    }

    public interface RendererRegistrar {
        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    /** Sets how a block is drawn: {@code cutout} or {@code translucent}. */
    public interface RenderLayerRegistrar {
        void register(Block block, RenderType type);
    }

    /** Only Fabric needs this; Forge reads {@code render_type} from the block models. */
    public static void registerRenderLayers(RenderLayerRegistrar registrar) {
        ModBlocks.cutout().forEach(block -> registrar.register(block, RenderType.cutout()));
        ModBlocks.translucent().forEach(block -> registrar.register(block, RenderType.translucent()));
    }

    public interface ItemPropertyRegistrar {
        void register(Item item, ResourceLocation id, ClampedItemPropertyFunction function);
    }

    /** Lodestar needles point at the biome they found, and spin while they have nothing to point at. */
    public static void registerItemProperties(ItemPropertyRegistrar registrar) {
        for (Item item : List.of(ModItems.EMBER_LODESTAR, ModItems.FROST_LODESTAR)) {
            registrar.register(item, new ResourceLocation("angle"),
                    new CompassItemPropertyFunction((level, stack, entity) -> LodestarItem.target(stack)));
        }
    }

    public static void registerLayers(LayerRegistrar registrar) {
        registrar.register(KILNBACK_TORTOISE, ResonantQuadrupedModel::tortoise);
        registrar.register(FROSTFLEECE, ResonantQuadrupedModel::frostfleece);
        registrar.register(SLAG_CRAWLER, ResonantQuadrupedModel::slagCrawler);
        registrar.register(RIME_STALKER, ResonantQuadrupedModel::rimeStalker);
    }

    public static void registerRenderers(RendererRegistrar registrar) {
        registrar.register(ModEntities.KILNBACK_TORTOISE, context -> new ResonantMobRenderer<>(context, KILNBACK_TORTOISE, texture("kilnback_tortoise"), 0.7F));
        registrar.register(ModEntities.FROSTFLEECE, context -> new ResonantMobRenderer<>(context, FROSTFLEECE, texture("frostfleece"), 0.6F));
        registrar.register(ModEntities.SLAG_CRAWLER, context -> new ResonantMobRenderer<>(context, SLAG_CRAWLER, texture("slag_crawler"), 0.5F));
        registrar.register(ModEntities.RIME_STALKER, context -> new ResonantMobRenderer<>(context, RIME_STALKER, texture("rime_stalker"), 0.5F));
        registrar.register(ModEntities.EMBERKIN, io.github.fatpowaranga.resonance.client.renderer.KinRenderer::new);
        registrar.register(ModEntities.RIMEKIN, io.github.fatpowaranga.resonance.client.renderer.KinRenderer::new);
    }

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ElementalResonance.id(name), "main");
    }

    private static ResourceLocation texture(String name) {
        return ElementalResonance.id("textures/entity/" + name + ".png");
    }
}
