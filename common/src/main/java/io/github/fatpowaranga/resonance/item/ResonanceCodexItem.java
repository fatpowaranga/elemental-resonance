package io.github.fatpowaranga.resonance.item;

import io.github.fatpowaranga.resonance.codex.CodexEntry;
import io.github.fatpowaranga.resonance.codex.CodexManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The in-game guide. Phase 0 skeleton: lists the entries the player has unlocked in chat. The book screen comes in
 * Phase 1; the data format and the Age gating are already final.
 */
public class ResonanceCodexItem extends Item {
    public ResonanceCodexItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            List<CodexEntry> unlocked = CodexManager.INSTANCE.unlocked(serverPlayer);
            int locked = CodexManager.INSTANCE.entries().size() - unlocked.size();
            serverPlayer.sendSystemMessage(Component.translatable("item.elemental_resonance.resonance_codex.header")
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
            for (CodexEntry entry : unlocked) {
                serverPlayer.sendSystemMessage(Component.translatable("item.elemental_resonance.resonance_codex.entry",
                        entry.age(), entry.title().copy().withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GRAY));
                entry.pages().stream().findFirst().ifPresent(page ->
                        serverPlayer.sendSystemMessage(page.copy().withStyle(ChatFormatting.DARK_GRAY)));
            }
            if (locked > 0) {
                serverPlayer.sendSystemMessage(Component.translatable("item.elemental_resonance.resonance_codex.locked", locked)
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
