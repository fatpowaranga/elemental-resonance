package io.github.fatpowaranga.resonance.world;

import io.github.fatpowaranga.resonance.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * The landmark of the Cinder Steppes: a caldera 17 to 25 blocks across. A raised rim of basalt and blackstone,
 * studded with basalt columns, rings a bowl of magma and smouldering vents around a lake of lava. Rare, and meant to
 * be seen glowing from a long way off at night.
 */
public class CinderCalderaFeature extends Feature<NoneFeatureConfiguration> {
    /** The rim reaches out to this many times the bowl's radius. */
    private static final float RIM = 1.3F;

    public CinderCalderaFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!level.getBlockState(origin.below()).isSolid() || !level.getFluidState(origin.below()).isEmpty()) {
            return false;
        }
        // Radius up to 11, so the rim (1.3x) stays within the chunks a feature may write to.
        float radius = 8.5F + random.nextFloat() * 3.0F;
        int depth = 5 + random.nextInt(3);
        int surface = origin.getY() - 1;
        int lavaLevel = surface - depth + 2;
        int reach = (int) Math.ceil(radius * RIM);

        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                // A little wobble so the caldera isn't a perfect circle.
                float d = (float) Math.sqrt(dx * dx + dz * dz) / (radius + (random.nextFloat() - 0.5F) * 0.8F);
                if (d >= RIM) {
                    continue;
                }
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int top = groundTop(level, x, z, origin.getY());
                if (d < 1.0F) {
                    bowl(level, random, x, z, top, d, surface - Math.round(depth * (1.0F - d * d)), lavaLevel);
                } else {
                    rim(level, random, x, z, top, surface + 1 + Math.round(2.0F * (RIM - d) / (RIM - 1.0F)));
                }
            }
        }
        // Basalt columns stand on the rim like broken teeth.
        int columns = 5 + random.nextInt(4);
        for (int i = 0; i < columns; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * radius * 1.12);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * radius * 1.12);
            int y = groundTop(level, x, z, origin.getY()) + 1;
            BlockState basalt = Blocks.BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            for (int h = 0, height = 3 + random.nextInt(5); h < height; h++) {
                set(level, new BlockPos(x, y + h, z), basalt);
            }
        }
        return true;
    }

    private static void bowl(WorldGenLevel level, RandomSource random, int x, int z, int top, float d, int floor, int lavaLevel) {
        // Clear everything above the floor, up to the old ground and a little over it for grass and flowers.
        for (int y = floor + 1; y <= Math.max(top, floor) + 2; y++) {
            set(level, new BlockPos(x, y, z), y <= lavaLevel ? Blocks.LAVA.defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
        // A solid floor, even where the bowl hangs over a dip in the land, so the lava stays put.
        for (int y = floor - 2; y <= floor; y++) {
            set(level, new BlockPos(x, y, z), floorBlock(random, d, y == floor && floor >= lavaLevel));
        }
    }

    private static BlockState floorBlock(RandomSource random, float d, boolean exposed) {
        if (d < 0.5F) {
            return Blocks.MAGMA_BLOCK.defaultBlockState();
        }
        if (exposed && random.nextInt(9) == 0) {
            return ModBlocks.SMOULDERING_VENT.defaultBlockState();
        }
        int roll = random.nextInt(10);
        if (roll < 3) {
            return Blocks.MAGMA_BLOCK.defaultBlockState();
        }
        if (roll < 6) {
            return Blocks.BASALT.defaultBlockState();
        }
        return roll < 8 ? Blocks.BLACKSTONE.defaultBlockState() : ModBlocks.CINDER_ASH.defaultBlockState();
    }

    private static void rim(WorldGenLevel level, RandomSource random, int x, int z, int top, int rimTop) {
        // Fill up from the ground to the rim, so the rim also holds where the land dips away.
        for (int y = Math.min(top, rimTop) - 1; y <= rimTop; y++) {
            BlockState state;
            int roll = random.nextInt(10);
            if (y == rimTop) {
                state = roll < 6 ? ModBlocks.CINDER_ASH.defaultBlockState() : roll < 8 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState();
            } else {
                state = roll < 5 ? Blocks.BASALT.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
            }
            set(level, new BlockPos(x, y, z), state);
        }
        // Clear what stood on the old ground under the new rim top (grass, flowers) above the rim.
        for (int y = rimTop + 1; y <= top + 2; y++) {
            if (!level.getBlockState(new BlockPos(x, y, z)).isSolid()) {
                set(level, new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        BlockState existing = level.getBlockState(pos);
        if (existing.is(Blocks.BEDROCK) || existing.is(ModBlocks.EMBER_SHRINE) || existing.is(ModBlocks.FROST_SHRINE)) {
            return;
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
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
