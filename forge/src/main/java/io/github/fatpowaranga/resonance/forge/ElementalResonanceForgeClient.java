package io.github.fatpowaranga.resonance.forge;

import io.github.fatpowaranga.resonance.client.ModClient;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client-only registrations on Forge. Block render layers come from {@code render_type} in the block models. */
final class ElementalResonanceForgeClient {
    private ElementalResonanceForgeClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(ElementalResonanceForgeClient::registerLayers);
        modBus.addListener(ElementalResonanceForgeClient::registerRenderers);
        modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) -> event.enqueueWork(() ->
                ModClient.registerItemProperties(net.minecraft.client.renderer.item.ItemProperties::register)));
    }

    private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ModClient.registerLayers(event::registerLayerDefinition);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ModClient.registerRenderers(new ModClient.RendererRegistrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                event.registerEntityRenderer(type, provider);
            }
        });
    }
}
