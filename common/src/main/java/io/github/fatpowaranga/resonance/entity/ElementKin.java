package io.github.fatpowaranga.resonance.entity;

import io.github.fatpowaranga.resonance.attunement.PlayerAttunement;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.village.KinPricing;
import io.github.fatpowaranga.resonance.village.KinTrades;
import io.github.fatpowaranga.resonance.village.Kinship;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The people of an element land: Emberkin in the Cinder Steppes, Rimekin in the Rimeglass Fields. They don't take
 * emeralds. They take <i>offerings</i> (shards and the goods of their land) and what they ask depends on who you
 * are: attuned to their element, they treat you as kindred; attuned to its opposite, they turn you away until you
 * have earned some Kinship at their Bounty Board. Kinship also opens up rarer wares. See {@link KinPricing}.
 */
public class ElementKin extends AbstractVillager {
    private static final long RESTOCK_TICKS = 24000L;

    private final Element element;
    /** Each player's own stock, so one player emptying a stall doesn't empty it for everyone. Not saved: restocks on reload. */
    private final Map<UUID, MerchantOffers> stalls = new HashMap<>();
    private long lastRestock;
    @Nullable
    private BlockPos home;

    public ElementKin(EntityType<? extends ElementKin> type, Level level, Element element) {
        super(type, level);
        this.element = element;
    }

    public Element element() {
        return element;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zombie.class, 8.0F, 0.5, 0.6));
        goalSelector.addGoal(1, new PanicGoal(this, 0.6));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.4));
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35));
        goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0F, 1.0F));
        goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    /** Keeps the villager within a stroll of where it was placed. */
    public void setHome(BlockPos pos) {
        home = pos.immutable();
        restrictTo(home, 16);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isTrading() || isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (level().isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        Kinship kinship = Kinship.get(serverPlayer.server);
        int tier = kinship.tier(player.getUUID(), element);
        KinPricing.Stance stance = KinPricing.stance(element, PlayerAttunement.attunements(serverPlayer));
        if (KinPricing.refuses(stance, tier)) {
            playSound(SoundEvents.VILLAGER_NO, getSoundVolume(), getVoicePitch());
            if (serverPlayer.connection != null) {
                player.displayClientMessage(Component.translatable("entity.elemental_resonance.kin.refuses",
                        element.opposite() == null ? Component.empty() : element.opposite().displayName()).withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.CONSUME;
        }
        MerchantOffers offers = stall(serverPlayer, stance, tier);
        if (offers.isEmpty()) {
            playSound(SoundEvents.VILLAGER_NO, getSoundVolume(), getVoicePitch());
            return InteractionResult.CONSUME;
        }
        this.offers = offers;
        setTradingPlayer(player);
        Component title = Component.translatable("entity.elemental_resonance.kin.stall", getDisplayName(),
                Component.translatable("entity.elemental_resonance.kin.tier." + tier),
                Component.translatable("entity.elemental_resonance.kin.stance." + stance.name().toLowerCase(java.util.Locale.ROOT)));
        openTradingScreen(player, title, 0);
        return InteractionResult.CONSUME;
    }

    /** The player's offers: what their Kinship tier unlocks, priced by their stance. Remembered until the next restock. */
    MerchantOffers stall(ServerPlayer player, KinPricing.Stance stance, int tier) {
        long now = level().getGameTime();
        if (now - lastRestock >= RESTOCK_TICKS) {
            stalls.clear();
            lastRestock = now;
        }
        MerchantOffers existing = stalls.get(player.getUUID());
        if (existing != null && existing.size() == countUnlocked(tier)) {
            return existing;
        }
        MerchantOffers offers = buildOffers(element, stance, tier);
        stalls.put(player.getUUID(), offers);
        return offers;
    }

    private int countUnlocked(int tier) {
        return (int) KinTrades.INSTANCE.table(element).offerings().stream().filter(o -> o.kinship() <= tier).count();
    }

    public static MerchantOffers buildOffers(Element element, KinPricing.Stance stance, int tier) {
        MerchantOffers offers = new MerchantOffers();
        for (KinTrades.Offering offering : KinTrades.INSTANCE.table(element).offerings()) {
            if (offering.kinship() > tier) {
                continue;
            }
            List<KinTrades.Stack> wants = offering.wants();
            if (wants.isEmpty()) {
                continue;
            }
            ItemStack first = wants.get(0).toStack(KinPricing.price(wants.get(0).count(), stance, tier));
            ItemStack second = wants.size() > 1 ? wants.get(1).toStack(KinPricing.price(wants.get(1).count(), stance, tier)) : ItemStack.EMPTY;
            ItemStack result = offering.gives().toStack(offering.gives().count());
            offers.add(new MerchantOffer(first, second, result, 0, offering.stock(), 0, 0.0F, 0));
        }
        return offers;
    }

    @Override
    protected void updateTrades() {
        // Offers are built per player when they open the stall, see mobInteract.
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
        if (offer.shouldRewardExp()) {
            level().addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(level(), getX(), getY() + 0.5, getZ(), 1 + random.nextInt(3)));
        }
    }

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        super.setTradingPlayer(player);
        if (player == null) {
            // Leave the shared offers field empty so nothing leaks between players.
            this.offers = new MerchantOffers();
        }
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return isTrading() ? SoundEvents.VILLAGER_TRADE : SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean accepted) {
        return accepted ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (home != null) {
            tag.put("Home", NbtUtils.writeBlockPos(home));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Home")) {
            setHome(NbtUtils.readBlockPos(tag.getCompound("Home")));
        }
    }

    /** For tests and tools: the stance and offers a player would see. */
    public static Set<Element> attunementsOf(ServerPlayer player) {
        return PlayerAttunement.attunements(player);
    }
}
