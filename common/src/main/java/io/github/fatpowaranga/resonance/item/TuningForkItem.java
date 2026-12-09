package io.github.fatpowaranga.resonance.item;

import io.github.fatpowaranga.resonance.element.ElementSignature;
import io.github.fatpowaranga.resonance.field.ResonanceField;
import io.github.fatpowaranga.resonance.signature.Signatures;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The first tool. Use it on a block to read the block's element signature and the field around it; use it in the
 * air to read the biome you are standing in.
 */
public class TuningForkItem extends Item {
    public TuningForkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = context.getClickedPos();
        TuningForkReading reading = TuningForkReading.ofBlock(level, pos);
        send(context.getPlayer(), reading.lines());
        chime(level, pos, reading.signature());
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        BlockPos pos = player.blockPosition();
        ElementSignature biome = Signatures.BIOMES.get(level.getBiome(pos));
        Component biomeName = level.getBiome(pos).unwrapKey()
                .<Component>map(key -> Component.translatable(Util.makeDescriptionId("biome", key.location())))
                .orElse(Component.literal("?"));
        TuningForkReading reading = new TuningForkReading(biomeName, biome,
                ResonanceField.sample(level, pos, ResonanceField.DEFAULT_RADIUS), TuningForkReading.instabilityAt(level, pos));
        send(player, reading.lines());
        chime(level, pos, biome);
        return InteractionResultHolder.success(stack);
    }

    private static void send(Player player, List<Component> lines) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(Component.literal("⟡").withStyle(ChatFormatting.LIGHT_PURPLE));
            lines.forEach(serverPlayer::sendSystemMessage);
        }
    }

    private static void chime(Level level, BlockPos pos, ElementSignature signature) {
        // Resonant things ring higher; silent ones give a dull note.
        float pitch = signature.isEmpty() ? 0.5F : 0.8F + Math.min(signature.total(), 8) * 0.1F;
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, pitch);
    }
}
