package io.github.fatpowaranga.resonance.world;

import io.github.fatpowaranga.resonance.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * The landmark of the Rimeglass Fields: a leaning spire of packed ice with a glowing Rimeglass core, crusted with
 * Rimeglass clusters. Spires stand 6 to 16 blocks tall and can be seen from a long way off at night.
 */
public class RimeglassSpireFeature extends Feature<NoneFeatureConfiguration> {
    public RimeglassSpireFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        BlockState ground = level.getBlockState(origin.below());
        if (!ground.isSolid() || !level.getFluidState(origin).isEmpty()) {
            return false;
        }
        int height = 6 + random.nextInt(11);
        float radius = 1.6F + random.nextFloat() * 1.4F;
        // A gentle lean, so a field of spires doesn't look like a row of posts.
        double leanX = (random.nextDouble() - 0.5) * 0.5;
        double leanZ = (random.nextDouble() - 0.5) * 0.5;
        BlockState shell = Blocks.PACKED_ICE.defaultBlockState();
        BlockState core = ModBlocks.RIMEGLASS.defaultBlockState();

        // Roots: sink the base into the ground so spires on slopes don't float.
        for (int down = 1; down <= 3; down++) {
            disc(level, origin.below(down), radius + 0.5F, shell, core);
        }
        for (int y = 0; y < height; y++) {
            float t = (float) y / height;
            float r = radius * (1.0F - t) + 0.4F;
            BlockPos center = origin.offset((int) Math.round(leanX * y), y, (int) Math.round(leanZ * y));
            disc(level, center, r, shell, core);
        }
        // Clusters grow on the outside of the spire and on the ground around it.
        for (int i = 0; i < 10 + random.nextInt(10); i++) {
            BlockPos pos = origin.offset(random.nextInt(7) - 3, random.nextInt(height), random.nextInt(7) - 3);
            growCluster(level, pos, random);
        }
        return true;
    }

    private static void disc(WorldGenLevel level, BlockPos center, float radius, BlockState shell, BlockState core) {
        int r = (int) Math.ceil(radius);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                float distance = (float) Math.sqrt(dx * dx + dz * dz);
                if (distance > radius) {
                    continue;
                }
                BlockPos pos = center.offset(dx, 0, dz);
                BlockState existing = level.getBlockState(pos);
                if (existing.is(Blocks.BEDROCK) || existing.is(ModBlocks.EMBER_SHRINE) || existing.is(ModBlocks.FROST_SHRINE)) {
                    continue;
                }
                level.setBlock(pos, distance < radius * 0.55F ? core : shell, Block.UPDATE_CLIENTS);
            }
        }
    }

    private static void growCluster(WorldGenLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockState(pos).isAir()) {
            return;
        }
        for (Direction direction : Direction.values()) {
            BlockPos support = pos.relative(direction.getOpposite());
            BlockState state = level.getBlockState(support);
            if (state.is(Blocks.PACKED_ICE) || state.is(ModBlocks.RIMEGLASS)) {
                level.setBlock(pos, ModBlocks.RIMEGLASS_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, direction),
                        Block.UPDATE_CLIENTS);
                return;
            }
        }
    }
}
