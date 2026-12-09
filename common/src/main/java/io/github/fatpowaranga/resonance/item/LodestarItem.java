package io.github.fatpowaranga.resonance.item;

import com.mojang.datafixers.util.Pair;
import io.github.fatpowaranga.resonance.element.Element;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A compass tuned to one element land. Use it and it listens for the nearest such biome (up to {@value #SEARCH_RADIUS}
 * blocks away), then its needle points there and it says roughly how far. Crafted from a compass, element shards
 * and two Heartstones found in waystones near the land it seeks.
 */
public class LodestarItem extends Item {
    public static final int SEARCH_RADIUS = 6400;
    private static final String TARGET = "LodestarTarget";
    private static final int COOLDOWN_TICKS = 60;

    private final ResourceKey<Biome> biome;
    private final Element element;

    public LodestarItem(ResourceKey<Biome> biome, Element element, Properties properties) {
        super(properties);
        this.biome = biome;
        this.element = element;
    }

    public ResourceKey<Biome> biome() {
        return biome;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) {
            return InteractionResultHolder.success(stack);
        }
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        Component name = Component.translatable("biome." + biome.location().getNamespace() + "." + biome.location().getPath());
        if (level.dimension() != Level.OVERWORLD) {
            player.displayClientMessage(Component.translatable("item.elemental_resonance.lodestar.wrong_dimension", name)
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        BlockPos from = player.blockPosition();
        if (server.getBiome(from).is(biome)) {
            player.displayClientMessage(Component.translatable("item.elemental_resonance.lodestar.here", name)
                    .withStyle(style -> style.withColor(element.color())), true);
            return InteractionResultHolder.success(stack);
        }
        BlockPos found = locate(server, from, biome);
        if (found == null) {
            player.displayClientMessage(Component.translatable("item.elemental_resonance.lodestar.silent", name, SEARCH_RADIUS)
                    .withStyle(ChatFormatting.GRAY), true);
            stack.removeTagKey(TARGET);
            return InteractionResultHolder.fail(stack);
        }
        CompoundTag target = new CompoundTag();
        target.putString("Dimension", level.dimension().location().toString());
        target.putInt("X", found.getX());
        target.putInt("Z", found.getZ());
        stack.getOrCreateTag().put(TARGET, target);
        int dx = found.getX() - from.getX();
        int dz = found.getZ() - from.getZ();
        int distance = (int) Math.sqrt((double) dx * dx + (double) dz * dz);
        player.displayClientMessage(Component.translatable("item.elemental_resonance.lodestar.pulls",
                Component.translatable("item.elemental_resonance.lodestar.direction." + direction(dx, dz)),
                roundDistance(distance), name).withStyle(style -> style.withColor(element.color())), true);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 0.8F);
        return InteractionResultHolder.success(stack);
    }

    /** The nearest block of the biome, searched the way {@code /locate biome} does, or null. */
    @Nullable
    public static BlockPos locate(ServerLevel level, BlockPos from, ResourceKey<Biome> biome) {
        Pair<BlockPos, Holder<Biome>> result = level.findClosestBiome3d(holder -> holder.is(biome), from, SEARCH_RADIUS, 32, 64);
        return result == null ? null : result.getFirst();
    }

    /** Where the needle points, for the item model: the stored target, if it is in this dimension. */
    @Nullable
    public static GlobalPos target(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TARGET)) {
            return null;
        }
        CompoundTag target = tag.getCompound(TARGET);
        ResourceLocation dimension = ResourceLocation.tryParse(target.getString("Dimension"));
        if (dimension == null) {
            return null;
        }
        return GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimension), new BlockPos(target.getInt("X"), 64, target.getInt("Z")));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return target(stack) != null;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Component name = Component.translatable("biome." + biome.location().getNamespace() + "." + biome.location().getPath());
        tooltip.add(Component.translatable("item.elemental_resonance.lodestar.tooltip", name).withStyle(ChatFormatting.GRAY));
    }

    /** One of eight compass points, north being negative Z. */
    public static String direction(int dx, int dz) {
        double angle = Math.toDegrees(Math.atan2(dx, -dz));
        int index = (int) Math.round(((angle + 360.0) % 360.0) / 45.0) % 8;
        return new String[]{"north", "north_east", "east", "south_east", "south", "south_west", "west", "north_west"}[index];
    }

    /** A rough distance: the Lodestar hums, it doesn't measure. */
    static int roundDistance(int distance) {
        if (distance < 200) {
            return Math.max(10, Math.round(distance / 10.0F) * 10);
        }
        return Math.round(distance / 100.0F) * 100;
    }
}
