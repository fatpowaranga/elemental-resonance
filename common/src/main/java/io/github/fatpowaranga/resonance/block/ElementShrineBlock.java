package io.github.fatpowaranga.resonance.block;

import io.github.fatpowaranga.resonance.attunement.PlayerAttunement;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.registry.ModBlockEntities;
import io.github.fatpowaranga.resonance.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * The heart of an Element Shrine. Offer it a shard of its element to begin the trial: guardians of that element rise
 * around it. Defeat them all and everyone who fought nearby is attuned to the element.
 */
public class ElementShrineBlock extends BaseEntityBlock {
    public static final EnumProperty<ShrinePhase> PHASE = EnumProperty.create("phase", ShrinePhase.class);

    private final Element element;

    public ElementShrineBlock(Element element, Properties properties) {
        super(properties);
        this.element = element;
        registerDefaultState(stateDefinition.any().setValue(PHASE, ShrinePhase.DORMANT));
    }

    public Element element() {
        return element;
    }

    public static int lightLevel(BlockState state) {
        return switch (state.getValue(PHASE)) {
            case DORMANT -> 4;
            case TRIAL -> 12;
            case CLEARED -> 9;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PHASE);
    }

    @Override
    @SuppressWarnings("deprecation")
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ElementShrineBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlockEntities.ELEMENT_SHRINE, ElementShrineBlockEntity::serverTick);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        if (stack.getItem() != ModItems.shard(element)) {
            String key = switch (state.getValue(PHASE)) {
                case DORMANT -> "block.elemental_resonance.shrine.dormant";
                case TRIAL -> "block.elemental_resonance.shrine.in_trial";
                case CLEARED -> "block.elemental_resonance.shrine.cleared";
            };
            serverPlayer.displayClientMessage(Component.translatable(key, element.displayName(),
                    new ItemStack(ModItems.shard(element)).getHoverName()).withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.CONSUME;
        }
        if (!(level.getBlockEntity(pos) instanceof ElementShrineBlockEntity shrine)) {
            return InteractionResult.PASS;
        }
        if (state.getValue(PHASE) == ShrinePhase.TRIAL) {
            serverPlayer.displayClientMessage(Component.translatable("block.elemental_resonance.shrine.in_trial")
                    .withStyle(ChatFormatting.GOLD), true);
            return InteractionResult.FAIL;
        }
        if (PlayerAttunement.isAttuned(serverPlayer, element)) {
            serverPlayer.displayClientMessage(Component.translatable("block.elemental_resonance.shrine.already_attuned",
                    element.displayName()).withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        if (shrine.startTrial(serverLevel, serverPlayer)) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int count = state.getValue(PHASE) == ShrinePhase.TRIAL ? 4 : 1;
        for (int i = 0; i < count; i++) {
            if (random.nextInt(3) == 0 || count > 1) {
                level.addParticle(element.dust(1.0F), pos.getX() + random.nextDouble(),
                        pos.getY() + 1.0 + random.nextDouble() * 0.6, pos.getZ() + random.nextDouble(), 0.0, 0.02, 0.0);
            }
        }
    }
}
