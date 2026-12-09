package io.github.fatpowaranga.resonance.client.renderer;

import io.github.fatpowaranga.resonance.client.model.ResonantQuadrupedModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * Renders any of the mod's four-legged creatures: one model layer and one texture. The model shrinks babies itself.
 */
public class ResonantMobRenderer<T extends Mob> extends MobRenderer<T, ResonantQuadrupedModel<T>> {
    private final ResourceLocation texture;

    public ResonantMobRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, ResourceLocation texture, float shadow) {
        super(context, new ResonantQuadrupedModel<>(context.bakeLayer(layer)), shadow);
        this.texture = texture;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
