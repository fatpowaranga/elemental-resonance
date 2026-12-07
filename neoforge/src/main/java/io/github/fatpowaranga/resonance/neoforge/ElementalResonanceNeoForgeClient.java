package io.github.fatpowaranga.resonance.neoforge;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.client.ModClient;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-only registrations on NeoForge. */
@Mod(value = ElementalResonance.MOD_ID, dist = Dist.CLIENT)
public class ElementalResonanceNeoForgeClient {
    public ElementalResonanceNeoForgeClient(IEventBus modBus) {
        modBus.addListener(ElementalResonanceNeoForgeClient::registerLayers);
        modBus.addListener(ElementalResonanceNeoForgeClient::registerRenderers);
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
