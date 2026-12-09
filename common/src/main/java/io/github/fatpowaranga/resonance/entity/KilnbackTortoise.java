package io.github.fatpowaranga.resonance.entity;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * Ember, passive. A slow, armoured tortoise from the Cinder Steppes. Feed it coal and it sheds a Cinder Scale; its
 * Ember signature also feeds the resonance field around it, so a tortoise pen warms a base.
 */
public class KilnbackTortoise extends Animal {
    /** Ticks between two scale sheds: five minutes. */
    public static final int SHED_COOLDOWN = 6000;
    /** Ground a tortoise spawns on: grass, but also ash, sand and coarse dirt. */
    public static final TagKey<Block> SPAWNABLE_ON = TagKey.create(Registries.BLOCK, ElementalResonance.id("kilnback_tortoise_spawnable_on"));

    private int shedCooldown;

    public KilnbackTortoise(EntityType<? extends KilnbackTortoise> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ARMOR, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.13)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    public static boolean checkTortoiseSpawnRules(EntityType<? extends Animal> type, LevelAccessor level, MobSpawnType reason,
                                                  BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(SPAWNABLE_ON) && isBrightEnoughToSpawn(level, pos);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        goalSelector.addGoal(3, new TemptGoal(this, 1.2, Ingredient.of(ItemTags.COALS), false));
        goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.COALS);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean canShed = isFood(stack) && canShed();
        InteractionResult result = super.mobInteract(player, hand);
        if (canShed && level() instanceof ServerLevel serverLevel) {
            // Breeding may refuse the coal (already in love); a stoked shell still sheds, so take it here if needed.
            if (!result.consumesAction()) {
                usePlayerItem(player, hand, stack);
            }
            shed(serverLevel);
            return InteractionResult.SUCCESS;
        }
        return result;
    }

    /** Drops a Cinder Scale and starts the cooldown. */
    public void shed(ServerLevel level) {
        spawnAtLocation(new ItemStack(ModItems.CINDER_SCALE));
        level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.6, getZ(), 12, 0.4, 0.3, 0.4, 0.02);
        playSound(SoundEvents.FIRECHARGE_USE, 0.6F, 0.8F + random.nextFloat() * 0.2F);
        shedCooldown = SHED_COOLDOWN;
    }

    public boolean canShed() {
        return shedCooldown <= 0 && !isBaby();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (shedCooldown > 0) {
            shedCooldown--;
        }
        if (level().isClientSide() && random.nextInt(40) == 0) {
            level().addParticle(ParticleTypes.SMOKE, getRandomX(0.5), getY() + 0.8, getRandomZ(0.5), 0.0, 0.03, 0.0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ShedCooldown", shedCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        shedCooldown = tag.getInt("ShedCooldown");
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntities.KILNBACK_TORTOISE.create(level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.TURTLE_AMBIENT_LAND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }
}
