package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.entity.Frostfleece;
import io.github.fatpowaranga.resonance.entity.KilnbackTortoise;
import io.github.fatpowaranga.resonance.entity.RimeStalker;
import io.github.fatpowaranga.resonance.entity.SlagCrawler;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.function.BiConsumer;

/**
 * The Age I creatures. Each one belongs to an element and has a job: passive mobs are resources, hostile ones punish
 * the wrong element in the wrong place.
 */
public final class ModEntities {
    public static EntityType<KilnbackTortoise> KILNBACK_TORTOISE;
    public static EntityType<Frostfleece> FROSTFLEECE;
    public static EntityType<SlagCrawler> SLAG_CRAWLER;
    public static EntityType<RimeStalker> RIME_STALKER;

    private ModEntities() {
    }

    public static void register(Registrar<EntityType<?>> registrar) {
        KILNBACK_TORTOISE = create(registrar, "kilnback_tortoise",
                EntityType.Builder.of(KilnbackTortoise::new, MobCategory.CREATURE).sized(1.0F, 0.8F).eyeHeight(0.5F).fireImmune()
                        .clientTrackingRange(10));
        FROSTFLEECE = create(registrar, "frostfleece",
                EntityType.Builder.of(Frostfleece::new, MobCategory.CREATURE).sized(0.9F, 1.3F).eyeHeight(1.1F)
                        .clientTrackingRange(10));
        SLAG_CRAWLER = create(registrar, "slag_crawler",
                EntityType.Builder.of(SlagCrawler::new, MobCategory.MONSTER).sized(0.9F, 0.5F).eyeHeight(0.3F).fireImmune()
                        .clientTrackingRange(8));
        RIME_STALKER = create(registrar, "rime_stalker",
                EntityType.Builder.of(RimeStalker::new, MobCategory.MONSTER).sized(0.8F, 1.2F).eyeHeight(1.0F)
                        .immuneTo(net.minecraft.tags.BlockTags.SNOW).clientTrackingRange(8));
    }

    /** Default attributes, which each loader registers through its own API. */
    public static void registerAttributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> consumer) {
        consumer.accept(KILNBACK_TORTOISE, KilnbackTortoise.createAttributes().build());
        consumer.accept(FROSTFLEECE, Frostfleece.createAttributes().build());
        consumer.accept(SLAG_CRAWLER, SlagCrawler.createAttributes().build());
        consumer.accept(RIME_STALKER, RimeStalker.createAttributes().build());
    }

    /** Where each creature may spawn naturally. */
    public interface SpawnPlacementRegistrar {
        <T extends Mob> void register(EntityType<T> type, net.minecraft.world.entity.SpawnPlacementType placement,
                                      Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate);
    }

    public static void registerSpawnPlacements(SpawnPlacementRegistrar registrar) {
        registrar.register(KILNBACK_TORTOISE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules);
        registrar.register(FROSTFLEECE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules);
        registrar.register(SLAG_CRAWLER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules);
        registrar.register(RIME_STALKER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules);
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> create(Registrar<EntityType<?>> registrar, String name,
                                                                                      EntityType.Builder<T> builder) {
        Identifier id = ElementalResonance.id(name);
        EntityType<T> type = builder.build(ResourceKey.create(Registries.ENTITY_TYPE, id));
        registrar.register(id, type);
        return type;
    }
}
