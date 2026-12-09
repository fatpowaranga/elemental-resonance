package io.github.fatpowaranga.resonance.client.renderer;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.entity.ElementKin;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Emberkin and Rimekin use the villager's shape with their own robes and faces. */
public class KinRenderer extends MobRenderer<ElementKin, VillagerModel<ElementKin>> {
    private static final ResourceLocation EMBERKIN = ElementalResonance.id("textures/entity/emberkin.png");
    private static final ResourceLocation RIMEKIN = ElementalResonance.id("textures/entity/rimekin.png");

    public KinRenderer(EntityRendererProvider.Context context) {
        super(context, new VillagerModel<>(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ElementKin kin) {
        return kin.element() == Element.FROST ? RIMEKIN : EMBERKIN;
    }
}
