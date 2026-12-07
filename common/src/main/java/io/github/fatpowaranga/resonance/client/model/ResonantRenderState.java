package io.github.fatpowaranga.resonance.client.model;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** Render state shared by the mod's creatures. */
public class ResonantRenderState extends LivingEntityRenderState {
    /** Frostfleece only: the fleece has been shorn. */
    public boolean sheared;
}
