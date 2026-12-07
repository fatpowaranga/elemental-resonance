package io.github.fatpowaranga.resonance.block;

import io.github.fatpowaranga.resonance.attunement.AttunementRecipe;
import io.github.fatpowaranga.resonance.attunement.AttunementRecipes;
import io.github.fatpowaranga.resonance.attunement.BenchAttunement;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.resonance.Instability;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Optional;

/**
 * The Attunement Bench: hand-powered attunement. Use Raw Resonite (or any other Attunement recipe input) on it and it
 * comes back as shards of the element that rules the field around the bench. Use it with an empty hand to hear what
 * it would make right now.
 */
public class AttunementBenchBlock extends Block {
    private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 12.0);

    public AttunementBenchBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        Optional<AttunementRecipe> recipe = AttunementRecipes.INSTANCE.find(stack);
        if (recipe.isEmpty()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        BenchAttunement.Result result = BenchAttunement.attune(serverLevel, pos, recipe.get(), serverPlayer);
        if (!result.succeeded()) {
            serverPlayer.sendOverlayMessage(Component.translatable("block.elemental_resonance.attunement_bench.silent")
                    .withStyle(ChatFormatting.GRAY));
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.BLOCKS, 0.8F, 0.5F);
            return InteractionResult.FAIL;
        }
        stack.consume(1, player);
        Block.popResourceFromFace(serverLevel, pos, Direction.UP, result.output());
        effects(serverLevel, pos, result);
        serverPlayer.sendOverlayMessage(describe(result, true));
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        BenchAttunement.Result preview = BenchAttunement.preview(serverLevel, pos, new AttunementRecipe("", 2), serverPlayer);
        serverPlayer.sendOverlayMessage(preview.succeeded() ? describe(preview, false)
                : Component.translatable("block.elemental_resonance.attunement_bench.silent").withStyle(ChatFormatting.GRAY));
        serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.0F);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** "Ember ×3 · harmony +1 · clash +1 · Instability 45" in the action bar. */
    private static Component describe(BenchAttunement.Result result, boolean made) {
        Element element = result.element();
        MutableComponent text = Component.translatable(made ? "block.elemental_resonance.attunement_bench.made"
                : "block.elemental_resonance.attunement_bench.listening", element.displayName(), result.shards());
        if (result.harmony() > 0) {
            text.append(" · ").append(Component.translatable("block.elemental_resonance.attunement_bench.harmony")
                    .withStyle(ChatFormatting.GREEN));
        }
        if (result.clash() > 0) {
            text.append(" · ").append(Component.translatable("block.elemental_resonance.attunement_bench.clash")
                    .withStyle(ChatFormatting.RED));
        }
        if (result.attuned()) {
            text.append(" · ").append(Component.translatable("block.elemental_resonance.attunement_bench.attuned")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (result.instability() > 0) {
            ChatFormatting colour = result.instability() >= Instability.WARNING_THRESHOLD ? ChatFormatting.RED : ChatFormatting.GOLD;
            text.append(" · ").append(Component.translatable("block.elemental_resonance.attunement_bench.instability",
                    result.instability(), Instability.BACKLASH_THRESHOLD).withStyle(colour));
        }
        return text;
    }

    private static void effects(ServerLevel level, BlockPos pos, BenchAttunement.Result result) {
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0;
        double z = pos.getZ() + 0.5;
        level.sendParticles(new DustParticleOptions(result.element().color(), 1.2F), x, y, z, 16, 0.3, 0.2, 0.3, 0.0);
        float pitch = result.clash() > 0 ? 0.6F : result.harmony() > 0 ? 1.6F : 1.1F;
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, pitch);
        if (result.clash() > 0) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 10, 0.4, 0.3, 0.4, 0.1);
            if (result.instability() >= Instability.WARNING_THRESHOLD) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 6, 0.3, 0.2, 0.3, 0.02);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 1.0F, 0.5F);
            }
        } else if (result.harmony() > 0) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 6, 0.3, 0.2, 0.3, 0.0);
        }
    }
}
