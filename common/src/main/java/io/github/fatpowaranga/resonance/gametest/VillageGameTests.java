package io.github.fatpowaranga.resonance.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.world.phys.Vec3;
import io.github.fatpowaranga.resonance.block.BountyBoardBlock;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.entity.ElementKin;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModFeatures;
import io.github.fatpowaranga.resonance.village.KinPricing;
import io.github.fatpowaranga.resonance.village.KinTrades;
import io.github.fatpowaranga.resonance.village.Kinship;
import io.github.fatpowaranga.resonance.world.WaystoneFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Element villages: pricing by attunement, Kinship tiers, bounties, and a village built for real. */
final class VillageGameTests {
    private static final int HIGH_ABOVE = 260;

    private VillageGameTests() {
    }

    static void register(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("kin_prices_follow_harmony_and_clash", VillageGameTests::pricesFollowHarmonyAndClash);
        tests.put("kin_trades_unlock_by_kinship", VillageGameTests::tradesUnlockByKinship);
        tests.put("bounty_board_earns_kinship", VillageGameTests::bountyBoardEarnsKinship);
        tests.put("emberkin_village_generates", VillageGameTests::villageGenerates);
    }

    public static void pricesFollowHarmonyAndClash(GameTestHelper helper) {
        check(helper, KinPricing.stance(Element.EMBER, Set.of(Element.EMBER)) == KinPricing.Stance.KINDRED, "Same element is kindred");
        check(helper, KinPricing.stance(Element.EMBER, Set.of(Element.VOLT)) == KinPricing.Stance.HARMONIOUS, "A neighbour harmonizes");
        check(helper, KinPricing.stance(Element.EMBER, Set.of(Element.FROST)) == KinPricing.Stance.CLASHING, "The opposite clashes");
        check(helper, KinPricing.stance(Element.EMBER, Set.of(Element.FROST, Element.EMBER)) == KinPricing.Stance.KINDRED,
                "Being attuned to their own element outweighs a clash");
        check(helper, KinPricing.stance(Element.EMBER, EnumSet.noneOf(Element.class)) == KinPricing.Stance.NEUTRAL, "No attunement is neutral");
        check(helper, KinPricing.price(10, KinPricing.Stance.KINDRED, 0) < KinPricing.price(10, KinPricing.Stance.NEUTRAL, 0), "Kindred pay less");
        check(helper, KinPricing.price(10, KinPricing.Stance.CLASHING, 1) > KinPricing.price(10, KinPricing.Stance.NEUTRAL, 1), "Clashing pay more");
        check(helper, KinPricing.price(10, KinPricing.Stance.NEUTRAL, 3) < KinPricing.price(10, KinPricing.Stance.NEUTRAL, 0), "Kinship lowers prices");
        check(helper, KinPricing.price(1, KinPricing.Stance.KINDRED, 3) == 1, "Nothing is free");
        check(helper, KinPricing.refuses(KinPricing.Stance.CLASHING, 0) && !KinPricing.refuses(KinPricing.Stance.CLASHING, 1),
                "A clashing stranger is refused until Known");
        helper.succeed();
    }

    public static void tradesUnlockByKinship(GameTestHelper helper) {
        for (Element element : List.of(Element.EMBER, Element.FROST)) {
            KinTrades.Table table = KinTrades.INSTANCE.table(element);
            check(helper, !table.offerings().isEmpty(), element + " villages should have offerings");
            check(helper, !table.bounties().isEmpty(), element + " villages should have bounties");
            MerchantOffers stranger = ElementKin.buildOffers(element, KinPricing.Stance.NEUTRAL, 0);
            MerchantOffers kin = ElementKin.buildOffers(element, KinPricing.Stance.NEUTRAL, Kinship.MAX_TIER);
            check(helper, !stranger.isEmpty() && kin.size() > stranger.size(), element + ": Kinship should unlock more wares");
            check(helper, stranger.stream().noneMatch(offer -> offer.getBaseCostA().is(net.minecraft.world.item.Items.EMERALD)),
                    element + ": no emeralds");
        }
        check(helper, Kinship.tierFor(0) == 0 && Kinship.tierFor(10) == 1 && Kinship.tierFor(30) == 2 && Kinship.tierFor(999) == 3,
                "Kinship tiers at 10, 30 and 60");
        helper.succeed();
    }

    public static void bountyBoardEarnsKinship(GameTestHelper helper) {
        // A bare player that never joins the player list: Forge's mock player trips over its channel-less connection.
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "bounty-tester"));
        player.moveTo(helper.absoluteVec(new Vec3(1.5, 2.0, 1.5)));
        {
            Kinship kinship = Kinship.get(player.server);
            check(helper, BountyBoardBlock.use(player, Element.FROST, ItemStack.EMPTY) == BountyBoardBlock.Result.TAKEN, "Should take a bounty");
            int index = kinship.activeBounty(player.getUUID(), Element.FROST);
            KinTrades.Bounty bounty = KinTrades.INSTANCE.bounty(Element.FROST, index).orElseThrow();
            check(helper, BountyBoardBlock.use(player, Element.FROST, ItemStack.EMPTY) == BountyBoardBlock.Result.REMINDED,
                    "Using it empty-handed should remind");
            ItemStack delivery = new ItemStack(bounty.wants().item(), bounty.wants().count());
            check(helper, BountyBoardBlock.use(player, Element.FROST, delivery) == BountyBoardBlock.Result.DONE, "Should hand in the bounty");
            check(helper, delivery.isEmpty(), "The delivery should be taken");
            check(helper, kinship.points(player.getUUID(), Element.FROST) == bounty.kinship(), "Kinship should be earned");
            check(helper, kinship.activeBounty(player.getUUID(), Element.FROST) < 0, "The bounty should be cleared");
            check(helper, player.getInventory().contains(bounty.reward().toStack(1)), "The reward should be given");
        }
        helper.succeed();
    }

    public static void villageGenerates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos origin = helper.absolutePos(new BlockPos(0, 2, 0)).above(HIGH_ABOVE);
        int cx = (origin.getX() & ~15) + 8;
        int cz = (origin.getZ() & ~15) + 8;
        BlockPos center = new BlockPos(cx, origin.getY(), cz);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-22, -3, -22), center.offset(22, -1, 22))) {
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }
        boolean placed = ModFeatures.KIN_VILLAGE.place(new WaystoneFeature.Config(Element.EMBER), level,
                level.getChunkSource().getGenerator(), RandomSource.create(21L), origin);
        check(helper, placed, "The village should place on flat stone");
        boolean board = false;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -2, -2), center.offset(2, 2, 2))) {
            board |= level.getBlockState(pos).is(ModBlocks.EMBER_BOUNTY_BOARD);
        }
        check(helper, board, "The plaza should have a Bounty Board");
        List<ElementKin> kin = level.getEntitiesOfClass(ElementKin.class, new AABB(center).inflate(24),
                entity -> entity.getType() == ModEntities.EMBERKIN);
        check(helper, kin.size() >= 2, "Emberkin should live there, found " + kin.size());
        kin.forEach(ElementKin::discard);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, message);
    }
}
