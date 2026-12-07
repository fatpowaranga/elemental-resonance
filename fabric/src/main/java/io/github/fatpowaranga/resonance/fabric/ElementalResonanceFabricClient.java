package io.github.fatpowaranga.resonance.fabric;

import io.github.fatpowaranga.resonance.client.ModClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class ElementalResonanceFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModClient.registerLayers((location, definition) -> ModelLayerRegistry.registerModelLayer(location, definition::get));
        ModClient.registerRenderers(new ModClient.RendererRegistrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                EntityRendererRegistry.register(type, provider);
            }
        });
    }
}
