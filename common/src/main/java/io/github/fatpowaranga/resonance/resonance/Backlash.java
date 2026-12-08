package io.github.fatpowaranga.resonance.resonance;

import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.element.ElementSignature;
import io.github.fatpowaranga.resonance.element.Relation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Set;

/**
 * Backlash: what happens when a chunk's {@link Instability} boils over. Phase 1 has one backlash type, the
 * <b>Resonant Discharge</b>: a burst that hurts and throws back everything nearby, flavoured by the clashing elements
 * in the field. Ember sets fires and burns; Frost flash-freezes water and chills whoever is caught in it.
 * Other clashing pairs get their own flavours in later phases; until then they discharge as a plain burst.
 */
public final class Backlash {
    public static final double RADIUS = 4.5;
    public static final float DAMAGE = 4.0F;

    private Backlash() {
    }

    /** Elements that are part of a clashing pair in this field. */
    public static Set<Element> clashingElements(ElementSignature field) {
        Set<Element> result = EnumSet.noneOf(Element.class);
        for (Element a : field.strengths().keySet()) {
            for (Element b : field.strengths().keySet()) {
                if (a.relationTo(b) == Relation.CLASH) {
                    result.add(a);
                    result.add(b);
                }
            }
        }
        return result;
    }

    public static void discharge(ServerLevel level, BlockPos pos, ElementSignature field, int instability) {
        Set<Element> clashing = clashingElements(field);
        boolean ember = clashing.contains(Element.EMBER);
        boolean frost = clashing.contains(Element.FROST);
        Vec3 center = Vec3.atCenterOf(pos);

        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 1.6F, 0.6F);
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.8F, 1.4F);
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.5, center.z, 1, 0.0, 0.0, 0.0, 0.0);
        for (Element element : clashing.isEmpty() ? Set.of(Element.AETHER) : clashing) {
            level.sendParticles(element.dust(1.6F), center.x, center.y + 0.8, center.z, 40,
                    RADIUS / 2, 1.0, RADIUS / 2, 0.0);
        }
        if (ember) {
            level.sendParticles(ParticleTypes.FLAME, center.x, center.y + 0.5, center.z, 40, 1.5, 0.8, 1.5, 0.05);
        }
        if (frost) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y + 0.5, center.z, 60, 1.5, 0.8, 1.5, 0.05);
        }

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(RADIUS))) {
            double distance = entity.position().distanceTo(center);
            if (distance > RADIUS || entity.isSpectator()) {
                continue;
            }
            float scale = (float) (1.0 - distance / (RADIUS + 1.0));
            entity.hurt(level.damageSources().magic(), DAMAGE * scale + 1.0F);
            Vec3 away = entity.position().subtract(center);
            Vec3 push = away.normalize().scale(0.8 * scale + 0.2).add(0.0, 0.3 * scale, 0.0);
            entity.push(push.x, push.y, push.z);
            entity.hurtMarked = true;
            if (ember) {
                entity.setSecondsOnFire(4);
            }
            if (frost) {
                entity.setTicksFrozen(entity.getTicksRequiredToFreeze() + 100);
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            }
        }

        RandomSource random = level.getRandom();
        int reach = (int) RADIUS;
        if (ember) {
            for (int i = 0; i < 6; i++) {
                BlockPos target = pos.offset(random.nextInt(reach * 2 + 1) - reach, random.nextInt(3) - 1, random.nextInt(reach * 2 + 1) - reach);
                if (level.getBlockState(target).isAir() && level.getBlockState(target.below()).isFaceSturdy(level, target.below(), Direction.UP)) {
                    level.setBlockAndUpdate(target, BaseFireBlock.getState(level, target));
                }
            }
        }
        if (frost) {
            for (BlockPos target : BlockPos.betweenClosed(pos.offset(-reach, -2, -reach), pos.offset(reach, 2, reach))) {
                if (target.distSqr(pos) > RADIUS * RADIUS) {
                    continue;
                }
                BlockState state = level.getBlockState(target);
                if (state.is(Blocks.WATER) && state.getFluidState().is(Fluids.WATER) && state.getFluidState().isSource()) {
                    level.setBlockAndUpdate(target, Blocks.ICE.defaultBlockState());
                } else if (state.isAir() && random.nextInt(3) == 0 && Blocks.SNOW.defaultBlockState().canSurvive(level, target)) {
                    level.setBlockAndUpdate(target.immutable(), Blocks.SNOW.defaultBlockState());
                }
            }
        }
    }
}
