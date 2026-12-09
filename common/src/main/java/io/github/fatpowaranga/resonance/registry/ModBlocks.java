package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.block.AttunementBenchBlock;
import io.github.fatpowaranga.resonance.block.BountyBoardBlock;
import io.github.fatpowaranga.resonance.block.ElementShrineBlock;
import io.github.fatpowaranga.resonance.block.GlowingFlowerBlock;
import io.github.fatpowaranga.resonance.block.RimeglassBlock;
import io.github.fatpowaranga.resonance.block.RimeglassClusterBlock;
import io.github.fatpowaranga.resonance.block.SmoulderingVentBlock;
import io.github.fatpowaranga.resonance.element.Element;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Every block in the mod. Like {@link ModItems}, blocks are created inside the loader's registration window.
 */
public final class ModBlocks {
    public static Block RESONITE_ORE;
    public static Block DEEPSLATE_RESONITE_ORE;
    public static Block RIMEWOOL;
    public static Block ATTUNEMENT_BENCH;
    public static Block EMBER_SHRINE;
    public static Block FROST_SHRINE;

    // Cinder Steppes
    public static Block CINDER_ASH;
    public static Block SMOULDERING_VENT;
    public static Block EMBERBLOOM;

    // Rimeglass Fields
    public static Block RIMEGLASS;
    public static Block RIMEGLASS_CLUSTER;
    public static Block FROSTBELL;
    public static Block EMBER_BOUNTY_BOARD;
    public static Block FROST_BOUNTY_BOARD;

    private static final List<Block> ALL = new ArrayList<>();

    private ModBlocks() {
    }

    public static void register(Registrar<Block> registrar) {
        RESONITE_ORE = create(registrar, "resonite_ore", new DropExperienceBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BELL)
                        .requiresCorrectToolForDrops().strength(3.0F, 3.0F).sound(SoundType.AMETHYST).lightLevel(state -> 3),
                UniformInt.of(1, 4)));
        DEEPSLATE_RESONITE_ORE = create(registrar, "deepslate_resonite_ore", new DropExperienceBlock(
                BlockBehaviour.Properties.copy(RESONITE_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F)
                        .sound(SoundType.DEEPSLATE),
                UniformInt.of(1, 4)));
        RIMEWOOL = create(registrar, "rimewool", new Block(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).mapColor(MapColor.ICE)));
        ATTUNEMENT_BENCH = create(registrar, "attunement_bench", new AttunementBenchBlock(
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).instrument(NoteBlockInstrument.BELL)
                        .requiresCorrectToolForDrops().strength(2.5F, 6.0F).sound(SoundType.AMETHYST).noOcclusion()
                        .lightLevel(state -> 5)));
        EMBER_SHRINE = create(registrar, "ember_shrine", new ElementShrineBlock(Element.EMBER, shrineProperties(MapColor.FIRE)));
        FROST_SHRINE = create(registrar, "frost_shrine", new ElementShrineBlock(Element.FROST, shrineProperties(MapColor.ICE)));

        CINDER_ASH = create(registrar, "cinder_ash", new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                .strength(0.5F).sound(SoundType.SAND)));
        SMOULDERING_VENT = create(registrar, "smouldering_vent", new SmoulderingVentBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.NETHER).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
                .strength(1.5F, 6.0F).sound(SoundType.BASALT).lightLevel(state -> 6).emissiveRendering((state, level, pos) -> true)));
        EMBERBLOOM = create(registrar, "emberbloom", new GlowingFlowerBlock(MobEffects.FIRE_RESISTANCE, 5, ParticleTypes.SMALL_FLAME,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).noCollission().instabreak().sound(SoundType.GRASS)
                        .lightLevel(state -> 7).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));

        RIMEGLASS = create(registrar, "rimeglass", new RimeglassBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE)
                .strength(1.5F).sound(SoundType.AMETHYST).noOcclusion().lightLevel(state -> 7).friction(0.98F)
                .isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false)));
        RIMEGLASS_CLUSTER = create(registrar, "rimeglass_cluster", new RimeglassClusterBlock(BlockBehaviour.Properties.of()
                .mapColor(MapColor.ICE).forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER).strength(1.5F)
                .lightLevel(state -> 5).pushReaction(PushReaction.DESTROY)));
        FROSTBELL = create(registrar, "frostbell", new GlowingFlowerBlock(MobEffects.MOVEMENT_SPEED, 5, ParticleTypes.SNOWFLAKE,
                BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).noCollission().instabreak().sound(SoundType.GRASS)
                        .lightLevel(state -> 4).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));
        EMBER_BOUNTY_BOARD = create(registrar, "ember_bounty_board", new BountyBoardBlock(Element.EMBER,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.5F).sound(SoundType.WOOD).noOcclusion().lightLevel(state -> 6)));
        FROST_BOUNTY_BOARD = create(registrar, "frost_bounty_board", new BountyBoardBlock(Element.FROST,
                BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(2.5F).sound(SoundType.WOOD).noOcclusion().lightLevel(state -> 6)));
    }

    private static BlockBehaviour.Properties shrineProperties(MapColor color) {
        // Shrines are found, not crafted: as hard as obsidian so a trial can't be skipped by breaking the core.
        return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BELL).requiresCorrectToolForDrops()
                .strength(50.0F, 1200.0F).sound(SoundType.AMETHYST).lightLevel(ElementShrineBlock::lightLevel)
                .pushReaction(PushReaction.BLOCK);
    }

    public static ElementShrineBlock shrine(Element element) {
        return switch (element) {
            case EMBER -> (ElementShrineBlock) EMBER_SHRINE;
            case FROST -> (ElementShrineBlock) FROST_SHRINE;
            default -> null;
        };
    }

    public static List<Block> all() {
        return Collections.unmodifiableList(ALL);
    }

    /** Blocks drawn with see-through pixels (cut out) on the client. */
    public static List<Block> cutout() {
        return List.of(EMBERBLOOM, FROSTBELL, RIMEGLASS_CLUSTER, ATTUNEMENT_BENCH, EMBER_BOUNTY_BOARD, FROST_BOUNTY_BOARD);
    }

    /** Blocks drawn half see-through (translucent) on the client. */
    public static List<Block> translucent() {
        return List.of(RIMEGLASS);
    }

    private static Block create(Registrar<Block> registrar, String name, Block block) {
        ResourceLocation id = ElementalResonance.id(name);
        registrar.register(id, block);
        ALL.add(block);
        return block;
    }
}
