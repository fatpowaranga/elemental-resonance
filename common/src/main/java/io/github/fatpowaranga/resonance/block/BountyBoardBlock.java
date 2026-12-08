package io.github.fatpowaranga.resonance.block;

import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.village.KinTrades;
import io.github.fatpowaranga.resonance.village.Kinship;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * The heart of an element village: where its people post the jobs they need doing. Use it to take a bounty, use it
 * again holding what it asks for to hand it in. A finished bounty earns Kinship with the village's element (which
 * unlocks better wares and kinder prices) and a reward.
 */
public class BountyBoardBlock extends HorizontalDirectionalBlock {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);
    private final Element element;

    public BountyBoardBlock(Element element, Properties properties) {
        super(properties);
        this.element = element;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public Element element() {
        return element;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        use(serverPlayer, element, player.getItemInHand(hand));
        return InteractionResult.CONSUME;
    }

    /** Takes, shows or hands in the player's bounty for this element. Public so tests can drive it. */
    public static Result use(ServerPlayer player, Element element, ItemStack held) {
        Kinship kinship = Kinship.get(player.server);
        List<KinTrades.Bounty> bounties = KinTrades.INSTANCE.table(element).bounties();
        if (bounties.isEmpty()) {
            return Result.NONE;
        }
        int active = kinship.activeBounty(player.getUUID(), element);
        if (active < 0 || active >= bounties.size()) {
            int index = player.getRandom().nextInt(bounties.size());
            kinship.setBounty(player.getUUID(), element, index);
            KinTrades.Bounty bounty = bounties.get(index);
            tell(player, Component.translatable("block.elemental_resonance.bounty_board.taken",
                    bounty.wants().count(), bounty.wants().item().getDescription(), bounty.kinship()).withStyle(ChatFormatting.GOLD), false);
            player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, 1.0F);
            return Result.TAKEN;
        }
        KinTrades.Bounty bounty = bounties.get(active);
        if (!held.is(bounty.wants().item()) || held.getCount() < bounty.wants().count()) {
            int points = kinship.points(player.getUUID(), element);
            int next = Kinship.nextThreshold(points);
            tell(player, Component.translatable("block.elemental_resonance.bounty_board.reminder",
                    bounty.wants().count(), bounty.wants().item().getDescription(),
                    Component.translatable("entity.elemental_resonance.kin.tier." + Kinship.tierFor(points)),
                    next < 0 ? Component.literal(String.valueOf(points)) : Component.literal(points + "/" + next)), true);
            return Result.REMINDED;
        }
        held.shrink(bounty.wants().count());
        kinship.setBounty(player.getUUID(), element, -1);
        int newTier = kinship.add(player.getUUID(), element, bounty.kinship());
        ItemStack reward = bounty.reward().toStack(bounty.reward().count());
        if (!player.getInventory().add(reward)) {
            player.drop(reward, false);
        }
        tell(player, Component.translatable("block.elemental_resonance.bounty_board.done", bounty.kinship())
                .withStyle(style -> style.withColor(element.color())), false);
        if (newTier > 0) {
            tell(player, Component.translatable("block.elemental_resonance.bounty_board.tier_up",
                    Component.translatable("entity.elemental_resonance.kin.tier." + newTier), element.displayName())
                    .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), false);
            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
        } else {
            player.level().playSound(null, player.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return Result.DONE;
    }

    /** Game-test players have no live connection (none on Fabric, one without a channel on Forge), so only real players are told anything. */
    private static void tell(ServerPlayer player, Component message, boolean actionBar) {
        if (player.connection == null) {
            return;
        }
        try {
            player.displayClientMessage(message, actionBar);
        } catch (NullPointerException ignored) {
            // A game-test player on Forge has a connection with no channel behind it.
        }
    }

    public enum Result {
        NONE, TAKEN, REMINDED, DONE
    }
}
