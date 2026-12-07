package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.block.AttunementBenchBlock;
import io.github.fatpowaranga.resonance.block.ElementShrineBlock;
import io.github.fatpowaranga.resonance.element.Element;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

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

    private static final List<Block> ALL = new ArrayList<>();

    private ModBlocks() {
    }

    public static void register(Registrar<Block> registrar) {
        RESONITE_ORE = create(registrar, "resonite_ore", p -> new DropExperienceBlock(UniformInt.of(1, 4), p),
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BELL)
                        .requiresCorrectToolForDrops().strength(3.0F, 3.0F).sound(SoundType.AMETHYST).lightLevel(state -> 3));
        DEEPSLATE_RESONITE_ORE = create(registrar, "deepslate_resonite_ore", p -> new DropExperienceBlock(UniformInt.of(1, 4), p),
                BlockBehaviour.Properties.ofLegacyCopy(RESONITE_ORE).mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F)
                        .sound(SoundType.DEEPSLATE));
        RIMEWOOL = create(registrar, "rimewool", Block::new,
                BlockBehaviour.Properties.ofFullCopy(Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE)).mapColor(MapColor.ICE));
        ATTUNEMENT_BENCH = create(registrar, "attunement_bench", AttunementBenchBlock::new,
                BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).instrument(NoteBlockInstrument.BELL)
                        .requiresCorrectToolForDrops().strength(2.5F, 6.0F).sound(SoundType.AMETHYST).noOcclusion()
                        .lightLevel(state -> 5));
        EMBER_SHRINE = create(registrar, "ember_shrine", p -> new ElementShrineBlock(Element.EMBER, p), shrineProperties(MapColor.FIRE));
        FROST_SHRINE = create(registrar, "frost_shrine", p -> new ElementShrineBlock(Element.FROST, p), shrineProperties(MapColor.ICE));
    }

    private static BlockBehaviour.Properties shrineProperties(MapColor color) {
        // Shrines are found, not crafted: as hard as obsidian so a trial can't be skipped by breaking the core.
        return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BELL).requiresCorrectToolForDrops()
                .strength(50.0F, 1200.0F).sound(SoundType.AMETHYST).lightLevel(ElementShrineBlock::lightLevel)
                .pushReaction(PushReaction.IMMOVEABLE);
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

    private static Block create(Registrar<Block> registrar, String name, Function<BlockBehaviour.Properties, Block> factory,
                                BlockBehaviour.Properties properties) {
        Identifier id = ElementalResonance.id(name);
        Block block = factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id)));
        registrar.register(id, block);
        ALL.add(block);
        return block;
    }
}
