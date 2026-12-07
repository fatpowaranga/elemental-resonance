package io.github.fatpowaranga.resonance.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.fatpowaranga.resonance.client.model.ResonantQuadrupedModel;
import io.github.fatpowaranga.resonance.client.model.ResonantRenderState;
import io.github.fatpowaranga.resonance.entity.Frostfleece;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/**
 * Renders any of the mod's four-legged creatures: one model layer, one texture, shrunk for babies.
 */
public class ResonantMobRenderer<T extends Mob> extends MobRenderer<T, ResonantRenderState, ResonantQuadrupedModel> {
    private final Identifier texture;

    public ResonantMobRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, Identifier texture, float shadow) {
        super(context, new ResonantQuadrupedModel(context.bakeLayer(layer)), shadow);
        this.texture = texture;
    }

    @Override
    public Identifier getTextureLocation(ResonantRenderState state) {
        return texture;
    }

    @Override
    public ResonantRenderState createRenderState() {
        return new ResonantRenderState();
    }

    @Override
    public void extractRenderState(T entity, ResonantRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.sheared = entity instanceof Frostfleece fleece && fleece.isSheared();
    }

    @Override
    protected void scale(ResonantRenderState state, PoseStack poseStack) {
        if (state.ageScale != 1.0F) {
            poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
        }
    }
}
