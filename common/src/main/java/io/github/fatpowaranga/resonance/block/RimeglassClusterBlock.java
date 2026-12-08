package io.github.fatpowaranga.resonance.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A cluster of Rimeglass crystals growing off ice and Rimeglass, the way amethyst clusters grow in a geode.
 */
public class RimeglassClusterBlock extends AmethystClusterBlock {
    public RimeglassClusterBlock(Properties properties) {
        super(7, 3, properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6,
                    pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.6, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6,
                    0.0, 0.0, 0.0);
        }
    }
}
