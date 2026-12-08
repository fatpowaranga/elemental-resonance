package io.github.fatpowaranga.resonance.world;

import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.entity.ElementKin;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * A village of an element land's people, built around a plaza with a Bounty Board and a brazier, with a ring of huts
 * and paths out to them. Emberkin build round, domed huts of blackstone and brick; Rimekin build square spruce huts
 * walled with packed ice and roofed with snow. One villager lives in each hut.
 * <p>
 * Placed at the corner of a chunk and built around that chunk's centre, so the whole village stays inside the area a
 * feature may write to.
 */
public class KinVillageFeature extends Feature<WaystoneFeature.Config> {
    private static final int HUT_RADIUS = 3;

    public KinVillageFeature() {
        super(WaystoneFeature.Config.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<WaystoneFeature.Config> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        Element element = context.config().element();
        BlockPos corner = context.origin();
        int cx = (corner.getX() & ~15) + 8;
        int cz = (corner.getZ() & ~15) + 8;
        BlockPos plaza = ground(level, cx, cz, corner.getY());
        if (plaza == null) {
            return false;
        }
        boolean frost = element == Element.FROST;
        BlockState path = frost ? Blocks.PACKED_ICE.defaultBlockState() : ModBlocks.CINDER_ASH.defaultBlockState();
        BlockState paving = frost ? Blocks.POLISHED_DIORITE.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();

        // The plaza: a paved disc, levelled to the centre's height.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (dx * dx + dz * dz > 18) {
                    continue;
                }
                BlockPos pos = plaza.offset(dx, 0, dz);
                level.setBlock(pos, (dx + dz) % 3 == 0 ? path : paving, Block.UPDATE_CLIENTS);
                fill(level, pos, paving);
                clear(level, pos, 4);
            }
        }
        Direction boardFacing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        level.setBlock(plaza.above(), (frost ? ModBlocks.FROST_BOUNTY_BOARD : ModBlocks.EMBER_BOUNTY_BOARD).defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, boardFacing), Block.UPDATE_CLIENTS);
        BlockPos brazier = plaza.relative(boardFacing, 2);
        level.setBlock(brazier, frost ? Blocks.BLUE_ICE.defaultBlockState() : Blocks.MAGMA_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(brazier.above(), (frost ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE).defaultBlockState().setValue(CampfireBlock.LIT, true),
                Block.UPDATE_CLIENTS);

        // Huts in a ring, one per slot, each facing the plaza.
        int slots = 4 + random.nextInt(3);
        double turn = random.nextDouble() * Math.PI * 2;
        int huts = 0;
        for (int i = 0; i < slots; i++) {
            double angle = turn + Math.PI * 2 * i / slots;
            int distance = 10 + random.nextInt(4);
            int hx = cx + (int) Math.round(Math.cos(angle) * distance);
            int hz = cz + (int) Math.round(Math.sin(angle) * distance);
            BlockPos ground = ground(level, hx, hz, plaza.getY());
            if (ground == null || Math.abs(ground.getY() - plaza.getY()) > 6) {
                continue;
            }
            Direction door = Math.abs(cx - hx) > Math.abs(cz - hz) ? (cx > hx ? Direction.EAST : Direction.WEST)
                    : (cz > hz ? Direction.SOUTH : Direction.NORTH);
            if (frost) {
                rimekinHut(level, random, ground, door);
            } else {
                emberkinHut(level, random, ground, door);
            }
            pathTo(level, plaza, ground.relative(door, HUT_RADIUS + 1), path);
            huts++;
        }
        // The villagers gather at the plaza and stay near it.
        EntityType<ElementKin> type = frost ? ModEntities.RIMEKIN : ModEntities.EMBERKIN;
        for (int i = 0; i < Math.max(2, huts); i++) {
            ElementKin kin = type.create(level.getLevel());
            if (kin == null) {
                continue;
            }
            double angle = Math.PI * 2 * i / Math.max(2, huts);
            BlockPos at = plaza.offset((int) Math.round(Math.cos(angle) * 3), 1, (int) Math.round(Math.sin(angle) * 3));
            kin.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
            kin.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.STRUCTURE, null, null);
            kin.setPersistenceRequired();
            kin.setHome(plaza);
            level.addFreshEntityWithPassengers(kin);
        }
        return true;
    }

    private static void emberkinHut(WorldGenLevel level, RandomSource random, BlockPos ground, Direction door) {
        for (int dx = -HUT_RADIUS; dx <= HUT_RADIUS; dx++) {
            for (int dz = -HUT_RADIUS; dz <= HUT_RADIUS; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > HUT_RADIUS + 0.4) {
                    continue;
                }
                BlockPos floor = ground.offset(dx, 0, dz);
                level.setBlock(floor, Blocks.POLISHED_BLACKSTONE.defaultBlockState(), Block.UPDATE_CLIENTS);
                fill(level, floor, Blocks.BLACKSTONE.defaultBlockState());
                clear(level, floor, 6);
                boolean wall = d > HUT_RADIUS - 0.6;
                for (int y = 1; y <= 4; y++) {
                    // A dome: walls lean in as they rise.
                    double r = HUT_RADIUS - Math.max(0, y - 2) * 0.9;
                    boolean shell = d <= r + 0.4 && d > r - 0.8;
                    if ((wall && y <= 2) || (y > 2 && shell)) {
                        BlockState block = random.nextInt(4) == 0 ? Blocks.BRICKS.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
                        level.setBlock(floor.above(y), block, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        level.setBlock(ground.above(5), Blocks.BLACKSTONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM), Block.UPDATE_CLIENTS);
        doorway(level, ground, door);
        level.setBlock(ground.relative(door.getOpposite(), HUT_RADIUS - 1).above(), Blocks.BARREL.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(ground.relative(door.getClockWise(), HUT_RADIUS - 1).above(), Blocks.SMITHING_TABLE.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(4), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), Block.UPDATE_CLIENTS);
    }

    private static void rimekinHut(WorldGenLevel level, RandomSource random, BlockPos ground, Direction door) {
        BlockState log = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        for (int dx = -HUT_RADIUS; dx <= HUT_RADIUS; dx++) {
            for (int dz = -HUT_RADIUS; dz <= HUT_RADIUS; dz++) {
                BlockPos floor = ground.offset(dx, 0, dz);
                level.setBlock(floor, Blocks.SPRUCE_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS);
                fill(level, floor, Blocks.PACKED_ICE.defaultBlockState());
                clear(level, floor, 6);
                boolean edge = Math.abs(dx) == HUT_RADIUS || Math.abs(dz) == HUT_RADIUS;
                boolean corner = Math.abs(dx) == HUT_RADIUS && Math.abs(dz) == HUT_RADIUS;
                if (edge) {
                    for (int y = 1; y <= 3; y++) {
                        BlockState block = corner ? log : (y == 2 && random.nextInt(3) == 0) ? ModBlocks.RIMEGLASS.defaultBlockState()
                                : Blocks.PACKED_ICE.defaultBlockState();
                        level.setBlock(floor.above(y), block, Block.UPDATE_CLIENTS);
                    }
                }
                // A snow roof, stepped to a ridge.
                int inset = Math.max(Math.abs(dx), Math.abs(dz));
                level.setBlock(floor.above(4 + (HUT_RADIUS - inset) / 2), Blocks.SNOW_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        doorway(level, ground, door);
        level.setBlock(ground.relative(door.getOpposite(), HUT_RADIUS - 1).above(), Blocks.BARREL.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(ground.relative(door.getCounterClockWise(), HUT_RADIUS - 1).above(), Blocks.LECTERN.defaultBlockState(), Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(3), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), Block.UPDATE_CLIENTS);
    }

    private static void doorway(WorldGenLevel level, BlockPos ground, Direction door) {
        BlockPos at = ground.relative(door, HUT_RADIUS);
        for (int y = 1; y <= 2; y++) {
            level.setBlock(at.above(y), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** A worn path on the surface from the plaza to a hut's door. */
    private static void pathTo(WorldGenLevel level, BlockPos from, BlockPos to, BlockState path) {
        int steps = Math.max(Math.abs(to.getX() - from.getX()), Math.abs(to.getZ() - from.getZ()));
        for (int i = 0; i <= steps; i++) {
            int x = from.getX() + Math.round((to.getX() - from.getX()) * (float) i / Math.max(1, steps));
            int z = from.getZ() + Math.round((to.getZ() - from.getZ()) * (float) i / Math.max(1, steps));
            int px = x - from.getX();
            int pz = z - from.getZ();
            if (px * px + pz * pz <= 18) {
                continue; // the plaza is already paved, and its board and brazier must stay
            }
            BlockPos ground = ground(level, x, z, from.getY());
            if (ground != null && !level.getBlockState(ground.above()).isSolid()) {
                level.setBlock(ground, path, Block.UPDATE_CLIENTS);
            }
        }
    }

    /** The top solid block within a few blocks of {@code nearY}, if it is dry. */
    static BlockPos ground(WorldGenLevel level, int x, int z, int nearY) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, nearY + 12, z);
        for (; pos.getY() > nearY - 16; pos.move(Direction.DOWN)) {
            BlockState state = level.getBlockState(pos);
            if (state.isSolid() && !level.getBlockState(pos.above()).isSolid()) {
                return level.getFluidState(pos.above()).isEmpty() ? pos.immutable() : null;
            }
        }
        return null;
    }

    private static void fill(WorldGenLevel level, BlockPos floor, BlockState with) {
        for (int down = 1; down <= 5 && !level.getBlockState(floor.below(down)).isSolid(); down++) {
            level.setBlock(floor.below(down), with, Block.UPDATE_CLIENTS);
        }
    }

    private static void clear(WorldGenLevel level, BlockPos floor, int height) {
        for (int up = 1; up <= height; up++) {
            level.setBlock(floor.above(up), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
