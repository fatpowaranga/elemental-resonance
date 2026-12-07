package io.github.fatpowaranga.resonance.gametest;

import io.github.fatpowaranga.resonance.codex.CodexManager;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.element.ElementSignature;
import io.github.fatpowaranga.resonance.element.Relation;
import io.github.fatpowaranga.resonance.item.TuningForkReading;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.signature.Signatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Game tests shared by both loaders. Each loader wraps these in its own test registration, so the same checks run
 * on Fabric and on NeoForge in CI.
 */
public final class ResonanceGameTests {
    /** Test name to test body, in run order. */
    public static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("wheel_relations", ResonanceGameTests::wheelRelations);
        TESTS.put("vanilla_block_signatures", ResonanceGameTests::vanillaBlockSignatures);
        TESTS.put("tag_signatures", ResonanceGameTests::tagSignatures);
        TESTS.put("item_and_entity_signatures", ResonanceGameTests::itemAndEntitySignatures);
        TESTS.put("tuning_fork_reads_vanilla_blocks", ResonanceGameTests::tuningForkReadsVanillaBlocks);
        TESTS.put("codex_entries_loaded", ResonanceGameTests::codexEntriesLoaded);
        Phase1GameTests.register(TESTS);
    }

    private ResonanceGameTests() {
    }

    public static void wheelRelations(GameTestHelper helper) {
        check(helper, Element.EMBER.relationTo(Element.TERRA) == Relation.HARMONY, "Ember and Terra should harmonize");
        check(helper, Element.VOLT.relationTo(Element.EMBER) == Relation.HARMONY, "Volt and Ember should harmonize (the wheel wraps)");
        check(helper, Element.EMBER.relationTo(Element.TIDE) == Relation.NEUTRAL, "Ember and Tide should be neutral");
        check(helper, Element.EMBER.relationTo(Element.FROST) == Relation.CLASH, "Ember and Frost should clash");
        check(helper, Element.TERRA.relationTo(Element.GALE) == Relation.CLASH, "Terra and Gale should clash");
        check(helper, Element.TIDE.relationTo(Element.VOLT) == Relation.CLASH, "Tide and Volt should clash");
        for (Element element : Element.values()) {
            check(helper, Element.AETHER.relationTo(element) != Relation.CLASH, "Aether should never clash");
            if (element.isPrimal()) {
                check(helper, element.opposite().opposite() == element, "Opposites should pair up");
                check(helper, element.relationTo(element.opposite()) == Relation.CLASH, "An element should clash with its opposite");
            }
        }
        ElementSignature steam = ElementSignature.of(Element.EMBER, 3, Element.FROST, 2);
        check(helper, steam.clash() == 2 && steam.harmony() == 0, "Ember 3 + Frost 2 should clash by 2");
        helper.succeed();
    }

    public static void vanillaBlockSignatures(GameTestHelper helper) {
        expectBlock(helper, Blocks.LAVA, Element.EMBER);
        expectBlock(helper, Blocks.MAGMA_BLOCK, Element.EMBER);
        expectBlock(helper, Blocks.WATER, Element.TIDE);
        expectBlock(helper, Blocks.BLUE_ICE, Element.FROST);
        expectBlock(helper, Blocks.HEAVY_CORE, Element.GALE);
        expectBlock(helper, Blocks.REDSTONE_BLOCK, Element.VOLT);
        expectBlock(helper, Blocks.END_STONE, Element.AETHER);
        check(helper, Signatures.of(Blocks.GLASS.defaultBlockState()).isEmpty(), "Glass should have no signature");
        helper.succeed();
    }

    public static void tagSignatures(GameTestHelper helper) {
        // Matched through #minecraft:logs, #minecraft:base_stone_overworld and the c:ores convention tags.
        expectBlock(helper, Blocks.OAK_LOG, Element.TERRA);
        expectBlock(helper, Blocks.STONE, Element.TERRA);
        expectBlock(helper, Blocks.DEEPSLATE, Element.TERRA);
        expectBlock(helper, Blocks.COPPER_ORE, Element.VOLT);
        helper.succeed();
    }

    public static void itemAndEntitySignatures(GameTestHelper helper) {
        check(helper, Signatures.of(new ItemStack(Items.BLAZE_ROD)).get(Element.EMBER) > 0, "Blaze rods should carry Ember");
        check(helper, Signatures.of(new ItemStack(Items.MAGMA_BLOCK)).get(Element.EMBER) > 0,
                "Block items should fall back to their block's signature");
        check(helper, Signatures.of(BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("breeze"))).get(Element.GALE) > 0, "Breezes should carry Gale");
        helper.succeed();
    }

    public static void tuningForkReadsVanillaBlocks(GameTestHelper helper) {
        BlockPos magma = new BlockPos(1, 1, 1);
        BlockPos ice = new BlockPos(3, 1, 1);
        helper.setBlock(magma, Blocks.MAGMA_BLOCK);
        helper.setBlock(ice, Blocks.BLUE_ICE);

        TuningForkReading reading = TuningForkReading.ofBlock(helper.getLevel(), helper.absolutePos(magma));
        check(helper, reading.signature().get(Element.EMBER) > 0, "The fork should read Ember from magma");
        check(helper, reading.field().total().get(Element.FROST) > 0, "The field around the magma should include the nearby ice");
        check(helper, reading.field().total().clash() > 0, "Magma next to blue ice should clash");
        check(helper, !reading.lines().isEmpty(), "The fork should report something");

        // Use the real item on the block, the way a player would.
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack fork = new ItemStack(ModItems.TUNING_FORK);
        player.setItemInHand(InteractionHand.MAIN_HAND, fork);
        BlockPos absolute = helper.absolutePos(magma);
        InteractionResult result = fork.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)));
        check(helper, result.consumesAction(), "Using the fork on a block should succeed, got " + result);
        helper.succeed();
    }

    public static void codexEntriesLoaded(GameTestHelper helper) {
        check(helper, CodexManager.INSTANCE.entries().size() >= 10, "Codex entries should load from data");
        check(helper, CodexManager.INSTANCE.entries().values().iterator().next().age() == 1, "Age I entries should come first");
        helper.succeed();
    }

    private static void expectBlock(GameTestHelper helper, Block block, Element element) {
        ElementSignature signature = Signatures.of(block.defaultBlockState());
        check(helper, signature.get(element) > 0, block + " should carry " + element.getSerializedName() + ", got " + signature);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, message);
    }
}
