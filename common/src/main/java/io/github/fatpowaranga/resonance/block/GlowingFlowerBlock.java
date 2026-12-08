package io.github.fatpowaranga.resonance.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A small glowing flower of an element land: the Emberbloom of the Cinder Steppes and the Frostbell of the Rimeglass
 * Fields. It gives off its element's particles, and grows on the ash, sand, snow and ice of those lands as well as dirt.
 */
public class GlowingFlowerBlock extends FlowerBlock {
    private final SimpleParticleType particle;

    public GlowingFlowerBlock(MobEffect stewEffect, int stewSeconds, SimpleParticleType particle, Properties properties) {
        super(stewEffect, stewSeconds, properties);
        this.particle = particle;
    }

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(ground, level, pos) || ground.is(BlockTags.SAND) || ground.is(BlockTags.SNOW)
                || ground.is(Blocks.PACKED_ICE) || ground.is(io.github.fatpowaranga.resonance.registry.ModBlocks.CINDER_ASH);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            Vec3 offset = state.getOffset(level, pos);
            level.addParticle(particle, pos.getX() + 0.5 + offset.x + (random.nextDouble() - 0.5) * 0.3,
                    pos.getY() + 0.6 + random.nextDouble() * 0.3, pos.getZ() + 0.5 + offset.z + (random.nextDouble() - 0.5) * 0.3,
                    0.0, 0.01, 0.0);
        }
    }
}
