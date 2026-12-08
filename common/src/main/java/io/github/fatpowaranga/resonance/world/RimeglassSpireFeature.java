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
 * The signature of the Rimeglass Fields: a leaning spire of packed ice with a glowing Rimeglass core, crusted with
 * Rimeglass clusters. Ordinary spires stand 6 to 16 blocks tall. The rare great spire stands 26 to 44 blocks, is
 * streaked with blue ice and is ringed by smaller shards: the landmark you see from far across the fields.
 */
public class RimeglassSpireFeature extends Feature<NoneFeatureConfiguration> {
    private final int minHeight;
    private final int extraHeight;
    private final float minRadius;
    private final float extraRadius;
    private final boolean great;

    public RimeglassSpireFeature(boolean great) {
        super(NoneFeatureConfiguration.CODEC);
        this.great = great;
        this.minHeight = great ? 26 : 6;
        this.extraHeight = great ? 19 : 11;
        this.minRadius = great ? 4.0F : 1.6F;
        this.extraRadius = great ? 2.0F : 1.4F;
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
        int height = minHeight + random.nextInt(extraHeight);
        float radius = minRadius + random.nextFloat() * extraRadius;
        spire(level, random, origin, height, radius, great);
        if (great) {
            // A ring of smaller shards around the great spire, leaning outwards.
            int shards = 4 + random.nextInt(4);
            for (int i = 0; i < shards; i++) {
                double angle = (Math.PI * 2 * i) / shards + random.nextDouble() * 0.6;
                int distance = (int) radius + 4 + random.nextInt(4);
                int x = origin.getX() + (int) Math.round(Math.cos(angle) * distance);
                int z = origin.getZ() + (int) Math.round(Math.sin(angle) * distance);
                int y = groundTop(level, x, z, origin.getY()) + 1;
                spire(level, random, new BlockPos(x, y, z), 5 + random.nextInt(8), 1.2F + random.nextFloat(), false);
            }
        }
        // Clusters grow on the outside of the spire and on the ground around it.
        int spread = (int) radius + 2;
        for (int i = 0; i < (great ? 60 : 10) + random.nextInt(10); i++) {
            BlockPos pos = origin.offset(random.nextInt(spread * 2 + 1) - spread, random.nextInt(height), random.nextInt(spread * 2 + 1) - spread);
            growCluster(level, pos, random);
        }
        return true;
    }

    private static void spire(WorldGenLevel level, RandomSource random, BlockPos origin, int height, float radius, boolean veined) {
        // A gentle lean, so a field of spires doesn't look like a row of posts.
        // Tall spires lean less, so their tips stay over their roots.
        double lean = height > 20 ? 0.2 : 0.5;
        double leanX = (random.nextDouble() - 0.5) * lean;
        double leanZ = (random.nextDouble() - 0.5) * lean;
        BlockState core = ModBlocks.RIMEGLASS.defaultBlockState();
        // Roots: sink the base into the ground so spires on slopes don't float.
        for (int down = 1; down <= 3; down++) {
            disc(level, origin.below(down), radius + 0.5F, shell(random, veined), core);
        }
        for (int y = 0; y < height; y++) {
            float t = (float) y / height;
            float r = radius * (1.0F - t) + 0.4F;
            BlockPos center = origin.offset((int) Math.round(leanX * y), y, (int) Math.round(leanZ * y));
            disc(level, center, r, shell(random, veined), core);
        }
    }

    /** Packed ice, with bands of blue ice running through the great spire. */
    private static BlockState shell(RandomSource random, boolean veined) {
        return veined && random.nextInt(4) == 0 ? Blocks.BLUE_ICE.defaultBlockState() : Blocks.PACKED_ICE.defaultBlockState();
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
            if (state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE) || state.is(ModBlocks.RIMEGLASS)) {
                level.setBlock(pos, ModBlocks.RIMEGLASS_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, direction),
                        Block.UPDATE_CLIENTS);
                return;
            }
        }
    }

    /** The highest non-air block near {@code nearY} in a column, or one below {@code nearY} if the column is empty there. */
    static int groundTop(WorldGenLevel level, int x, int z, int nearY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, nearY + 16, z);
        for (; pos.getY() > nearY - 24; pos.move(0, -1, 0)) {
            if (!level.getBlockState(pos).isAir()) {
                return pos.getY();
            }
        }
        return nearY - 1;
    }
}
