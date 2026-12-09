package io.github.fatpowaranga.resonance.world;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * The ruins inside the element lands, each with a chest worth the trip:
 * <ul>
 *     <li>Ember: an <b>Ashen Kiln</b>, a round, roofless kiln of blackstone and brick around a magma hearth, with a
 *     blast furnace and a chest of what the kiln-keepers left.</li>
 *     <li>Frost: a <b>Frozen Watchtower</b>, a square tower of spruce and packed ice, half fallen, with a ladder up to
 *     a lookout and a chest at its foot.</li>
 * </ul>
 * Uses the same config as {@link WaystoneFeature}: {@code { "element": "ember" }}.
 */
public class ElementRuinFeature extends Feature<WaystoneFeature.Config> {
    public ElementRuinFeature() {
        super(WaystoneFeature.Config.CODEC);
    }

    public static ResourceLocation lootTable(Element element) {
        return ElementalResonance.id(element == Element.FROST ? "chests/frozen_watchtower" : "chests/ashen_kiln");
    }

    @Override
    public boolean place(FeaturePlaceContext<WaystoneFeature.Config> context) {
        WorldGenLevel level = context.level();
        BlockPos ground = context.origin().below();
        if (!level.getBlockState(ground).isSolid() || !level.getFluidState(ground.above()).isEmpty()) {
            return false;
        }
        if (context.config().element() == Element.FROST) {
            watchtower(level, context.random(), ground);
        } else {
            kiln(level, context.random(), ground);
        }
        return true;
    }

    private static void kiln(WorldGenLevel level, RandomSource random, BlockPos ground) {
        int radius = 4;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius + 0.5) {
                    continue;
                }
                BlockPos floor = ground.offset(dx, 0, dz);
                foundation(level, floor, Blocks.BLACKSTONE.defaultBlockState());
                level.setBlock(floor, d < 1.5 ? Blocks.MAGMA_BLOCK.defaultBlockState()
                        : random.nextInt(3) == 0 ? ModBlocks.CINDER_ASH.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                        Block.UPDATE_CLIENTS);
                clearAbove(level, floor, 6);
                if (d > radius - 0.5) {
                    // The wall, broken to a different height all the way round.
                    int height = 1 + random.nextInt(5);
                    for (int up = 1; up <= height; up++) {
                        BlockState wall = random.nextInt(3) == 0 ? Blocks.BRICKS.defaultBlockState()
                                : random.nextInt(4) == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                                : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
                        level.setBlock(floor.above(up), wall, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        // A gap in the wall to walk in by.
        Direction door = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int up = 1; up <= 3; up++) {
            level.setBlock(ground.relative(door, radius).above(up), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        level.setBlock(ground.above(), Blocks.CAMPFIRE.defaultBlockState(), Block.UPDATE_CLIENTS);
        Direction back = door.getOpposite();
        BlockPos furnace = ground.relative(back, 2).above();
        level.setBlock(furnace, Blocks.BLAST_FURNACE.defaultBlockState().setValue(AbstractFurnaceBlock.FACING, door), Block.UPDATE_CLIENTS);
        BlockPos chest = furnace.relative(back.getClockWise());
        level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, door), Block.UPDATE_CLIENTS);
        RandomizableContainerBlockEntity.setLootTable(level, random, chest, lootTable(Element.EMBER));
        level.setBlock(furnace.relative(back.getCounterClockWise()), ModBlocks.SMOULDERING_VENT.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private static void watchtower(WorldGenLevel level, RandomSource random, BlockPos ground) {
        int half = 2;
        int height = 7 + random.nextInt(4);
        // One side has fallen: walls on that side stop low.
        Direction fallen = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockState log = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        for (int dx = -half - 1; dx <= half + 1; dx++) {
            for (int dz = -half - 1; dz <= half + 1; dz++) {
                BlockPos floor = ground.offset(dx, 0, dz);
                foundation(level, floor, Blocks.PACKED_ICE.defaultBlockState());
                boolean apron = Math.abs(dx) > half || Math.abs(dz) > half;
                level.setBlock(floor, apron ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS);
                clearAbove(level, floor, height + 2);
                if (apron) {
                    continue;
                }
                boolean corner = Math.abs(dx) == half && Math.abs(dz) == half;
                boolean wall = Math.abs(dx) == half || Math.abs(dz) == half;
                if (!wall) {
                    continue;
                }
                boolean onFallenSide = dx * fallen.getStepX() + dz * fallen.getStepZ() == half;
                int top = corner ? height : onFallenSide ? 1 + random.nextInt(2) : height - 2 - random.nextInt(3);
                for (int up = 1; up <= top; up++) {
                    BlockState block = corner ? log : random.nextInt(5) == 0 ? ModBlocks.RIMEGLASS.defaultBlockState()
                            : up % 3 == 0 ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Blocks.PACKED_ICE.defaultBlockState();
                    level.setBlock(floor.above(up), block, Block.UPDATE_CLIENTS);
                }
            }
        }
        // A door opposite the fallen side, a ladder inside it up to a lookout floor.
        Direction door = fallen.getOpposite();
        for (int up = 1; up <= 2; up++) {
            level.setBlock(ground.relative(door, half).above(up), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        BlockPos ladderWall = ground.relative(door.getClockWise(), half);
        for (int up = 1; up < height; up++) {
            level.setBlock(ladderWall.above(up), Blocks.PACKED_ICE.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        for (int up = 1; up < height - 1; up++) {
            level.setBlock(ladderWall.relative(door.getCounterClockWise()).above(up),
                    Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, door.getCounterClockWise()), Block.UPDATE_CLIENTS);
        }
        for (int dx = -half + 1; dx <= half - 1; dx++) {
            for (int dz = -half + 1; dz <= half - 1; dz++) {
                BlockPos lookout = ground.offset(dx, height - 1, dz);
                if (level.getBlockState(lookout).isAir() && !(lookout.getX() == ladderWall.relative(door.getCounterClockWise()).getX()
                        && lookout.getZ() == ladderWall.relative(door.getCounterClockWise()).getZ())) {
                    level.setBlock(lookout, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP), Block.UPDATE_CLIENTS);
                }
            }
        }
        level.setBlock(ground.offset(0, height, 0), Blocks.LANTERN.defaultBlockState(), Block.UPDATE_CLIENTS);
        BlockPos chest = ground.relative(fallen).above();
        level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, door), Block.UPDATE_CLIENTS);
        RandomizableContainerBlockEntity.setLootTable(level, random, chest, lootTable(Element.FROST));
    }

    private static void foundation(WorldGenLevel level, BlockPos floor, BlockState fill) {
        for (int down = 1; down <= 4 && !level.getBlockState(floor.below(down)).isSolid(); down++) {
            level.setBlock(floor.below(down), fill, Block.UPDATE_CLIENTS);
        }
    }

    private static void clearAbove(WorldGenLevel level, BlockPos floor, int height) {
        for (int up = 1; up <= height; up++) {
            level.setBlock(floor.above(up), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
