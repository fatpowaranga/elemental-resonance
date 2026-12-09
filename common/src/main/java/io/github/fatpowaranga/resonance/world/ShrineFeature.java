package io.github.fatpowaranga.resonance.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Builds a small Element Shrine: a ring of worn floor, four pillars and the shrine core on a plinth. Each element
 * has its own palette. Placed by the biome's feature list, so a data pack can move or remove shrines.
 *
 * <pre>{@code
 * { "type": "elemental_resonance:element_shrine", "config": { "element": "ember" } }
 * }</pre>
 */
public class ShrineFeature extends Feature<ShrineFeature.Config> {
    public record Config(Element element) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Element.CODEC.fieldOf("element").forGetter(Config::element)
        ).apply(instance, Config::new));
    }

    public ShrineFeature() {
        super(Config.CODEC);
    }

    private static final int RADIUS = 3;

    private record Palette(BlockState floor, BlockState worn, BlockState pillar, BlockState cap) {
    }

    private static Palette palette(Element element) {
        if (element == Element.FROST) {
            return new Palette(Blocks.PACKED_ICE.defaultBlockState(), Blocks.SNOW_BLOCK.defaultBlockState(),
                    Blocks.CALCITE.defaultBlockState(), ModBlocks.RIMEGLASS.defaultBlockState());
        }
        return new Palette(Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                Blocks.POLISHED_BASALT.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState());
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        Element element = context.config().element();
        Block core = ModBlocks.shrine(element);
        if (core == null) {
            return false;
        }
        BlockPos ground = origin.below();
        // Only on fairly flat, dry land.
        for (int dx = -RADIUS; dx <= RADIUS; dx += RADIUS) {
            for (int dz = -RADIUS; dz <= RADIUS; dz += RADIUS) {
                BlockPos corner = ground.offset(dx, 0, dz);
                if (!level.getBlockState(corner).isSolid() && !level.getBlockState(corner.below()).isSolid()) {
                    return false;
                }
                if (!level.getFluidState(corner.above()).isEmpty()) {
                    return false;
                }
            }
        }
        Palette palette = palette(element);
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (dx * dx + dz * dz > RADIUS * RADIUS + 1) {
                    continue;
                }
                BlockPos floor = ground.offset(dx, 0, dz);
                level.setBlock(floor, random.nextInt(4) == 0 ? palette.worn() : palette.floor(), Block.UPDATE_CLIENTS);
                // Fill under the floor so it doesn't float on uneven ground.
                for (int down = 1; down <= 3 && !level.getBlockState(floor.below(down)).isSolid(); down++) {
                    level.setBlock(floor.below(down), palette.floor(), Block.UPDATE_CLIENTS);
                }
                for (int up = 1; up <= 4; up++) {
                    level.setBlock(floor.above(up), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        for (int dx = -2; dx <= 2; dx += 4) {
            for (int dz = -2; dz <= 2; dz += 4) {
                int height = 2 + random.nextInt(2);
                for (int up = 1; up <= height; up++) {
                    level.setBlock(ground.offset(dx, up, dz), palette.pillar(), Block.UPDATE_CLIENTS);
                }
                level.setBlock(ground.offset(dx, height + 1, dz), palette.cap(), Block.UPDATE_CLIENTS);
            }
        }
        level.setBlock(ground.above(), palette.pillar(), Block.UPDATE_CLIENTS);
        level.setBlock(ground.above(2), core.defaultBlockState(), Block.UPDATE_CLIENTS);
        return true;
    }
}
