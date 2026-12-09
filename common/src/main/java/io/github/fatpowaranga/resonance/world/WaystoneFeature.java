package io.github.fatpowaranga.resonance.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * A waystone: a lone obelisk in the element's colours, left by whoever walked to the element land before you. They
 * stand in the vanilla biomes that border an element land (deserts and savannas for Ember, snowy plains and taigas
 * for Frost), with a patch of that land's ground and flowers around them as a hint of what lies beyond. The chest at
 * the foot holds a Heartstone, the rare piece of a Lodestar that leads to the land itself.
 */
public class WaystoneFeature extends Feature<WaystoneFeature.Config> {
    public record Config(Element element) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Element.CODEC.fieldOf("element").forGetter(Config::element)
        ).apply(instance, Config::new));
    }

    public WaystoneFeature() {
        super(Config.CODEC);
    }

    public static ResourceLocation lootTable(Element element) {
        return ElementalResonance.id("chests/" + element.getSerializedName() + "_waystone");
    }

    private record Palette(BlockState base, BlockState worn, BlockState stone, BlockState inlay, BlockState crown,
                           BlockState ground, BlockState flower) {
    }

    private static Palette palette(Element element) {
        if (element == Element.FROST) {
            return new Palette(Blocks.PACKED_ICE.defaultBlockState(), Blocks.SNOW_BLOCK.defaultBlockState(),
                    Blocks.CALCITE.defaultBlockState(), ModBlocks.RIMEGLASS.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState(),
                    Blocks.PACKED_ICE.defaultBlockState(), ModBlocks.FROSTBELL.defaultBlockState());
        }
        return new Palette(Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                Blocks.POLISHED_BASALT.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState(), ModBlocks.SMOULDERING_VENT.defaultBlockState(),
                ModBlocks.CINDER_ASH.defaultBlockState(), ModBlocks.EMBERBLOOM.defaultBlockState());
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos ground = context.origin().below();
        Element element = context.config().element();
        if (!level.getBlockState(ground).isSolid() || !level.getFluidState(ground.above()).isEmpty()) {
            return false;
        }
        Palette palette = palette(element);

        // A ring of the element land's ground, frayed at the edge, with a few of its flowers.
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > 5 || (d > 3 && random.nextFloat() < (d - 3) / 2.5)) {
                    continue;
                }
                BlockPos top = surface(level, ground.offset(dx, 0, dz));
                if (top == null) {
                    continue;
                }
                level.setBlock(top, palette.ground(), Block.UPDATE_CLIENTS);
                if (d > 2 && random.nextInt(6) == 0 && level.getBlockState(top.above()).isAir()) {
                    level.setBlock(top.above(), palette.flower(), Block.UPDATE_CLIENTS);
                }
            }
        }
        // The plinth: 3x3, filled down so it never floats.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = ground.offset(dx, 0, dz);
                level.setBlock(pos, random.nextInt(4) == 0 ? palette.worn() : palette.base(), Block.UPDATE_CLIENTS);
                for (int down = 1; down <= 4 && !level.getBlockState(pos.below(down)).isSolid(); down++) {
                    level.setBlock(pos.below(down), palette.base(), Block.UPDATE_CLIENTS);
                }
                for (int up = 1; up <= 3; up++) {
                    if (dx != 0 || dz != 0) {
                        level.setBlock(pos.above(up), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
        // The obelisk, with a band of inlay and a crown.
        int height = 5 + random.nextInt(3);
        for (int up = 1; up <= height; up++) {
            level.setBlock(ground.above(up), up == height - 1 ? palette.inlay() : palette.stone(), Block.UPDATE_CLIENTS);
        }
        BlockPos crown = ground.above(height + 1);
        level.setBlock(crown, palette.crown(), Block.UPDATE_CLIENTS);
        if (element == Element.FROST) {
            level.setBlock(crown.above(), ModBlocks.RIMEGLASS_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP),
                    Block.UPDATE_CLIENTS);
        }
        // The chest, at the obelisk's foot, facing out.
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockPos chest = ground.above().relative(facing);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), Block.UPDATE_CLIENTS);
        RandomizableContainerBlockEntity.setLootTable(level, random, chest, lootTable(element));
        return true;
    }

    /** The top solid block of a column within a few blocks of {@code near}, or null over a drop or under water. */
    static BlockPos surface(WorldGenLevel level, BlockPos near) {
        BlockPos.MutableBlockPos pos = near.above(3).mutable();
        for (int i = 0; i < 7; i++, pos.move(Direction.DOWN)) {
            BlockState state = level.getBlockState(pos);
            if (state.isSolid() && !level.getBlockState(pos.above()).isSolid()) {
                return level.getFluidState(pos.above()).isEmpty() ? pos.immutable() : null;
            }
        }
        return null;
    }
}
