package io.github.fatpowaranga.resonance.world;

import io.github.fatpowaranga.resonance.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A crack across the Cinder Steppes: a winding line of lava sunk into the ground, rimmed with magma and basalt, with
 * Smouldering Vents along its edges. Fissures glow at night and are the steppes' main hazard.
 */
public class LavaFissureFeature extends Feature<NoneFeatureConfiguration> {
    public LavaFissureFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int length = 6 + random.nextInt(10);
        double angle = random.nextDouble() * Math.PI * 2;
        double x = origin.getX();
        double z = origin.getZ();
        boolean placed = false;
        for (int step = 0; step < length; step++) {
            angle += (random.nextDouble() - 0.5) * 0.8;
            x += Math.cos(angle);
            z += Math.sin(angle);
            int bx = (int) Math.floor(x);
            int bz = (int) Math.floor(z);
            // Stay within the 3x3 chunks a feature may touch.
            if (Math.abs(bx - origin.getX()) > 14 || Math.abs(bz - origin.getZ()) > 14) {
                break;
            }
            BlockPos ground = surface(level, bx, origin.getY(), bz);
            if (ground == null || !level.getFluidState(ground.above()).isEmpty()) {
                continue;
            }
            placed |= crack(level, ground, random);
        }
        return placed;
    }

    /** The top solid block within four blocks of {@code y}, with air above it, or null. */
    private static BlockPos surface(WorldGenLevel level, int x, int y, int z) {
        for (int dy = 4; dy >= -4; dy--) {
            BlockPos pos = new BlockPos(x, y + dy, z);
            if (level.getBlockState(pos).isSolid() && level.getBlockState(pos.above()).isAir()) {
                return pos;
            }
        }
        return null;
    }

    private static boolean crack(WorldGenLevel level, BlockPos ground, RandomSource random) {
        BlockPos lava = ground.below();
        // Every side of the lava must be solid, or it would spill.
        for (BlockPos side : new BlockPos[]{lava.north(), lava.south(), lava.east(), lava.west(), lava.below()}) {
            if (!level.getBlockState(side).isSolid() && !level.getBlockState(side).is(Blocks.LAVA)) {
                return false;
            }
        }
        level.setBlock(ground, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(lava, Blocks.LAVA.defaultBlockState(), Block.UPDATE_CLIENTS);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                BlockPos rim = ground.offset(dx, 0, dz);
                BlockState state = level.getBlockState(rim);
                if (!state.isSolid() || state.is(Blocks.LAVA)) {
                    continue;
                }
                int roll = random.nextInt(10);
                BlockState block = roll < 4 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                        : roll < 8 ? Blocks.BASALT.defaultBlockState() : ModBlocks.CINDER_ASH.defaultBlockState();
                if (random.nextInt(14) == 0) {
                    block = ModBlocks.SMOULDERING_VENT.defaultBlockState();
                }
                level.setBlock(rim, block, Block.UPDATE_CLIENTS);
            }
        }
        return true;
    }
}
