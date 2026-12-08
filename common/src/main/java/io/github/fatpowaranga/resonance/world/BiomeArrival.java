package io.github.fatpowaranga.resonance.world;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.biome.Biome;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Makes walking into one of the element lands an event: the biome's name fades in as a title, with a sound to match.
 * It shows when a player crosses in from outside, at most once every ten minutes per player and biome, so walking
 * along a border doesn't keep repeating it. The state lives in memory only.
 */
public final class BiomeArrival {
    private static final int CHECK_EVERY_TICKS = 20;
    private static final long QUIET_TICKS = 20L * 60 * 10;
    private static final Map<UUID, ResourceKey<Biome>> CURRENT = new HashMap<>();
    private static final Map<UUID, Map<ResourceKey<Biome>, Long>> LAST_SHOWN = new HashMap<>();

    private BiomeArrival() {
    }

    /** Call at the end of every server tick. */
    public static void tick(MinecraftServer server) {
        long now = server.getTickCount();
        if (now % CHECK_EVERY_TICKS != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Holder<Biome> holder = player.serverLevel().getBiome(player.blockPosition());
            ResourceKey<Biome> biome = holder.unwrapKey().orElse(null);
            ResourceKey<Biome> previous = CURRENT.put(player.getUUID(), biome);
            if (biome == null || biome.equals(previous) || !isElementLand(biome)) {
                continue;
            }
            Map<ResourceKey<Biome>, Long> shown = LAST_SHOWN.computeIfAbsent(player.getUUID(), id -> new HashMap<>());
            Long last = shown.get(biome);
            if (last != null && now - last < QUIET_TICKS) {
                continue;
            }
            shown.put(biome, now);
            announce(player, biome);
        }
    }

    public static boolean isElementLand(ResourceKey<Biome> biome) {
        return biome.equals(ModBiomes.CINDER_STEPPES) || biome.equals(ModBiomes.RIMEGLASS_FIELDS);
    }

    private static void announce(ServerPlayer player, ResourceKey<Biome> biome) {
        if (player.connection == null) {
            return;
        }
        String id = biome.location().getPath();
        player.connection.send(new ClientboundSetTitlesAnimationPacket(20, 70, 30));
        player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("biome.elemental_resonance." + id)
                .withStyle(biome.equals(ModBiomes.CINDER_STEPPES) ? net.minecraft.ChatFormatting.GOLD : net.minecraft.ChatFormatting.AQUA)));
        player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("biome.elemental_resonance." + id + ".arrival")));
        player.playNotifySound(biome.equals(ModBiomes.CINDER_STEPPES) ? SoundEvents.BLAZE_SHOOT : SoundEvents.AMETHYST_BLOCK_RESONATE,
                SoundSource.AMBIENT, 0.8F, 0.7F);
    }
}
