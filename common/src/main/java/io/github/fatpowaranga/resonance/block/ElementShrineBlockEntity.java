package io.github.fatpowaranga.resonance.block;

import io.github.fatpowaranga.resonance.attunement.PlayerAttunement;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.registry.ModBlockEntities;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Runs an Element Shrine's trial: spawns the guardians, watches them, and attunes the players who defeat them.
 */
public class ElementShrineBlockEntity extends BlockEntity {
    /** Players within this many blocks when the last guardian falls are attuned. */
    public static final int TRIAL_RADIUS = 24;
    /** A trial nobody finishes ends after three minutes. */
    public static final int TRIAL_TICKS = 20 * 180;
    public static final int BASE_GUARDIANS = 3;

    private final List<UUID> guardians = new ArrayList<>();
    private int trialTicks;

    public ElementShrineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELEMENT_SHRINE, pos, state);
    }

    public Element element() {
        return ((ElementShrineBlock) getBlockState().getBlock()).element();
    }

    public List<UUID> guardians() {
        return guardians;
    }

    /** The guardian type for each shrine element. */
    public static EntityType<? extends Mob> guardianType(Element element) {
        return element == Element.FROST ? ModEntities.RIME_STALKER : ModEntities.SLAG_CRAWLER;
    }

    public boolean startTrial(ServerLevel level, Player challenger) {
        BlockPos pos = getBlockPos();
        int players = level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(TRIAL_RADIUS), p -> !p.isSpectator()).size();
        int count = BASE_GUARDIANS + Math.max(0, players - 1);
        guardians.clear();
        EntityType<? extends Mob> type = guardianType(element());
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2 * i) / count;
            int x = pos.getX() + (int) Math.round(Math.cos(angle) * 4);
            int z = pos.getZ() + (int) Math.round(Math.sin(angle) * 4);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos spawn = new BlockPos(x, Math.abs(y - pos.getY()) > 6 ? pos.getY() + 1 : y, z);
            Mob guardian = type.spawn(level, spawn, MobSpawnType.EVENT);
            if (guardian != null) {
                guardian.setPersistenceRequired();
                guardian.setTarget(challenger);
                guardians.add(guardian.getUUID());
                level.sendParticles(ParticleTypes.POOF, guardian.getX(), guardian.getY() + 0.5, guardian.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
            }
        }
        if (guardians.isEmpty()) {
            return false;
        }
        trialTicks = TRIAL_TICKS;
        setPhase(level, ShrinePhase.TRIAL);
        level.playSound(null, pos, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.BLOCKS, 1.2F, 0.8F);
        tell(challenger, Component.translatable("block.elemental_resonance.shrine.trial_started",
                element().displayName(), guardians.size()).withStyle(ChatFormatting.GOLD));
        setChanged();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ElementShrineBlockEntity shrine) {
        if (!(level instanceof ServerLevel serverLevel) || state.getValue(ElementShrineBlock.PHASE) != ShrinePhase.TRIAL) {
            return;
        }
        shrine.trialTicks--;
        if (level.getGameTime() % 10 != 0 && shrine.trialTicks > 0) {
            return;
        }
        shrine.guardians.removeIf(id -> {
            Entity guardian = serverLevel.getEntity(id);
            return guardian == null || !guardian.isAlive();
        });
        if (shrine.guardians.isEmpty()) {
            shrine.complete(serverLevel);
        } else if (shrine.trialTicks <= 0) {
            shrine.fail(serverLevel);
        }
        shrine.setChanged();
    }

    /** Every guardian is down: attune the players nearby and hand out the reward. */
    public void complete(ServerLevel level) {
        BlockPos pos = getBlockPos();
        Element element = element();
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(TRIAL_RADIUS), p -> !p.isSpectator())) {
            if (PlayerAttunement.attune(player, element)) {
                tell(player, Component.translatable("block.elemental_resonance.shrine.attuned", element.displayName())
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }
        Block.popResourceFromFace(level, pos, Direction.UP, new ItemStack(ModItems.shard(element), 4));
        Block.popResourceFromFace(level, pos, Direction.UP, new ItemStack(ModItems.RAW_RESONITE, 2));
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.2F);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, 1.4F);
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 30, 0.5, 0.8, 0.5, 0.05);
        guardians.clear();
        setPhase(level, ShrinePhase.CLEARED);
    }

    /** Time ran out: the remaining guardians crumble and the shrine goes back to sleep. */
    public void fail(ServerLevel level) {
        for (UUID id : guardians) {
            Entity guardian = level.getEntity(id);
            if (guardian != null) {
                level.sendParticles(ParticleTypes.POOF, guardian.getX(), guardian.getY() + 0.5, guardian.getZ(), 10, 0.3, 0.3, 0.3, 0.02);
                guardian.discard();
            }
        }
        guardians.clear();
        level.playSound(null, getBlockPos(), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 0.8F);
        setPhase(level, ShrinePhase.DORMANT);
    }

    private void setPhase(ServerLevel level, ShrinePhase phase) {
        level.setBlockAndUpdate(getBlockPos(), getBlockState().setValue(ElementShrineBlock.PHASE, phase));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (UUID id : guardians) {
            list.add(NbtUtils.createUUID(id));
        }
        tag.put("guardians", list);
        tag.putInt("trial_ticks", trialTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        guardians.clear();
        for (Tag entry : tag.getList("guardians", Tag.TAG_INT_ARRAY)) {
            guardians.add(NbtUtils.loadUUID(entry));
        }
        trialTicks = tag.getInt("trial_ticks");
    }

    /** Chat to a player, skipping players with no connection (fake players from other mods, game test players). */
    private static void tell(Player player, Component message) {
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.connection != null) {
            serverPlayer.sendSystemMessage(message);
        }
    }
}
