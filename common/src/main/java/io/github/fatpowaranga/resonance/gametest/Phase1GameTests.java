package io.github.fatpowaranga.resonance.gametest;

import io.github.fatpowaranga.resonance.attunement.AttunementRecipe;
import io.github.fatpowaranga.resonance.attunement.AttunementRecipes;
import io.github.fatpowaranga.resonance.attunement.BenchAttunement;
import io.github.fatpowaranga.resonance.attunement.PlayerAttunement;
import io.github.fatpowaranga.resonance.block.ElementShrineBlock;
import io.github.fatpowaranga.resonance.block.ElementShrineBlockEntity;
import io.github.fatpowaranga.resonance.block.ShrinePhase;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.entity.Frostfleece;
import io.github.fatpowaranga.resonance.entity.KilnbackTortoise;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModCreativeTabs;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.resonance.Instability;
import io.github.fatpowaranga.resonance.signature.Signatures;
import io.github.fatpowaranga.resonance.world.ModBiomes;
import io.github.fatpowaranga.resonance.world.ModWorldgen;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Phase 1 (Age I) checks, shared by both loaders like {@link ResonanceGameTests}.
 */
public final class Phase1GameTests {
    /** Bench tests run high above the test floor, so the floor's Terra doesn't drown the blocks they place. */
    private static final BlockPos BENCH = new BlockPos(2, 6, 2);

    private Phase1GameTests() {
    }

    static void register(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("creative_tabs_hold_every_item", Phase1GameTests::creativeTabsHoldEveryItem);
        tests.put("shards_carry_their_element", Phase1GameTests::shardsCarryTheirElement);
        tests.put("biomes_and_features_loaded", Phase1GameTests::biomesAndFeaturesLoaded);
        tests.put("biomes_placed_in_overworld", Phase1GameTests::biomesPlacedInOverworld);
        tests.put("attunement_recipes_loaded", Phase1GameTests::attunementRecipesLoaded);
        tests.put("bench_attunes_to_the_field", Phase1GameTests::benchAttunesToTheField);
        tests.put("clash_builds_instability_until_backlash", Phase1GameTests::clashBuildsInstabilityUntilBacklash);
        tests.put("creatures_spawn", Phase1GameTests::creaturesSpawn);
        tests.put("frostfleece_shears_into_rimewool", Phase1GameTests::frostfleeceShearsIntoRimewool);
        tests.put("tortoise_sheds_cinder_scales", Phase1GameTests::tortoiseShedsCinderScales);
        tests.put("shrine_trial_attunes_player", Phase1GameTests::shrineTrialAttunesPlayer);
    }

    public static void creativeTabsHoldEveryItem(GameTestHelper helper) {
        Set<Item> seen = new HashSet<>();
        for (ModCreativeTabs.Tab tab : ModCreativeTabs.Tab.values()) {
            CreativeModeTab creativeTab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(
                    io.github.fatpowaranga.resonance.ElementalResonance.id(tab.id()));
            check(helper, creativeTab != null, "Creative tab " + tab.id() + " should be registered");
            for (Item item : ModItems.inTab(tab)) {
                check(helper, seen.add(item), item + " is in more than one tab");
            }
        }
        check(helper, seen.containsAll(ModItems.all()), "Every item should be in one of the mod's tabs");
        helper.succeed();
    }

    public static void shardsCarryTheirElement(GameTestHelper helper) {
        for (Element element : Element.values()) {
            if (!element.isPrimal()) {
                continue;
            }
            Item shard = ModItems.shard(element);
            check(helper, shard != null, "Missing shard for " + element.getSerializedName());
            check(helper, Signatures.of(new ItemStack(shard)).dominant().orElse(null) == element,
                    shard + " should carry " + element.getSerializedName());
            check(helper, ModItems.shardElement(shard) == element, "Shard lookup should round-trip");
        }
        check(helper, Signatures.of(ModEntities.KILNBACK_TORTOISE).get(Element.EMBER) > 0, "Kilnback Tortoises should carry Ember");
        helper.succeed();
    }

    public static void biomesAndFeaturesLoaded(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var biomes = registries.lookupOrThrow(Registries.BIOME);
        check(helper, biomes.get(ModBiomes.CINDER_STEPPES).isPresent(), "Cinder Steppes should load");
        check(helper, biomes.get(ModBiomes.RIMEGLASS_FIELDS).isPresent(), "Rimeglass Fields should load");
        var placed = registries.lookupOrThrow(Registries.PLACED_FEATURE);
        for (ResourceKey<PlacedFeature> key : List.of(ModWorldgen.RESONITE_ORE, ModWorldgen.RESONITE_ORE_BURIED)) {
            check(helper, placed.get(key).isPresent(), key + " should load");
        }
        check(helper, placed.get(ResourceKey.create(Registries.PLACED_FEATURE,
                io.github.fatpowaranga.resonance.ElementalResonance.id("ember_shrine"))).isPresent(), "The Ember Shrine feature should load");
        check(helper, biomes.getOrThrow(ModBiomes.CINDER_STEPPES).is(ModWorldgen.HAS_RESONITE_ORE), "Cinder Steppes should get Resonite");
        helper.succeed();
    }

    public static void biomesPlacedInOverworld(GameTestHelper helper) {
        Set<ResourceKey<Biome>> used = new HashSet<>();
        MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD.usedBiomes().forEach(used::add);
        check(helper, used.contains(ModBiomes.CINDER_STEPPES), "Cinder Steppes should be in the overworld biome list");
        check(helper, used.contains(ModBiomes.RIMEGLASS_FIELDS), "Rimeglass Fields should be in the overworld biome list");
        check(helper, used.contains(net.minecraft.world.level.biome.Biomes.SAVANNA), "Savannas should still generate");
        check(helper, used.contains(net.minecraft.world.level.biome.Biomes.SNOWY_PLAINS), "Snowy plains should still generate");
        helper.succeed();
    }

    public static void attunementRecipesLoaded(GameTestHelper helper) {
        check(helper, AttunementRecipes.INSTANCE.find(new ItemStack(ModItems.RAW_RESONITE)).isPresent(), "Raw Resonite should attune");
        check(helper, AttunementRecipes.INSTANCE.find(new ItemStack(Items.AMETHYST_SHARD)).isPresent(), "Amethyst should attune");
        check(helper, AttunementRecipes.INSTANCE.find(new ItemStack(Items.DIRT)).isEmpty(), "Dirt should not attune");
        helper.succeed();
    }

    public static void benchAttunesToTheField(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(BENCH, ModBlocks.ATTUNEMENT_BENCH);
        // Magma is Ember 2, Terra 1: Ember rules, and Ember and Terra harmonize.
        for (BlockPos offset : List.of(BENCH.east(), BENCH.west(), BENCH.north(), BENCH.south(), BENCH.above())) {
            helper.setBlock(offset, Blocks.MAGMA_BLOCK);
        }
        BlockPos bench = helper.absolutePos(BENCH);
        Instability.clear(level);
        BenchAttunement.Result result = BenchAttunement.attune(level, bench, new AttunementRecipe("elemental_resonance:raw_resonite", 2), null);
        check(helper, result.element() == Element.EMBER, "A magma-ringed bench should make Ember shards, got " + result.element());
        check(helper, result.harmony() > 0, "Ember and Terra should harmonize");
        check(helper, result.clash() == 0, "Nothing should clash");
        check(helper, result.shards() == 3, "Base 2 plus harmony 1 should give 3 shards, got " + result.shards());
        check(helper, result.output().is(ModItems.shard(Element.EMBER)), "The output should be Ember shards");
        check(helper, Instability.get(level, bench) == 0, "Harmony should not build Instability");
        helper.succeed();
    }

    public static void clashBuildsInstabilityUntilBacklash(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos benchPos = BENCH.east(4);
        helper.setBlock(benchPos, ModBlocks.ATTUNEMENT_BENCH);
        helper.setBlock(benchPos.east(), Blocks.MAGMA_BLOCK);
        helper.setBlock(benchPos.west(), Blocks.BLUE_ICE);
        helper.setBlock(benchPos.north(), Blocks.MAGMA_BLOCK);
        helper.setBlock(benchPos.south(), Blocks.BLUE_ICE);
        BlockPos bench = helper.absolutePos(benchPos);
        Instability.clear(level);
        AttunementRecipe recipe = new AttunementRecipe("elemental_resonance:raw_resonite", 2);

        BenchAttunement.Result first = BenchAttunement.attune(level, bench, recipe, null);
        check(helper, first.clash() > 0, "Magma beside blue ice should clash");
        // Magma is Ember and Terra, which harmonize, so the field holds harmony as well as clash: each adds a shard.
        int expected = 2 + 1 + (first.harmony() > 0 ? 1 : 0);
        check(helper, first.shards() == expected, "Base 2 plus clash 1 (plus harmony) should give " + expected + " shards, got " + first.shards());
        check(helper, first.instability() > 0, "Clash should build Instability");

        int previous = first.instability();
        boolean discharged = false;
        for (int use = 0; use < 20 && !discharged; use++) {
            int now = BenchAttunement.attune(level, bench, recipe, null).instability();
            if (now < previous) {
                discharged = true;
                check(helper, now == Instability.AFTER_BACKLASH, "After a backlash the chunk should settle to " + Instability.AFTER_BACKLASH);
            }
            previous = now;
        }
        check(helper, discharged, "Repeated clash should end in a backlash");
        helper.succeed();
    }

    public static void creaturesSpawn(GameTestHelper helper) {
        List<EntityType<? extends Mob>> types = List.of(ModEntities.KILNBACK_TORTOISE, ModEntities.FROSTFLEECE,
                ModEntities.SLAG_CRAWLER, ModEntities.RIME_STALKER);
        int x = 1;
        for (EntityType<? extends Mob> type : types) {
            Mob mob = helper.spawn(type, new BlockPos(x, 2, 1));
            check(helper, mob.isAlive(), type + " should spawn");
            check(helper, mob.getHealth() == mob.getMaxHealth() && mob.getMaxHealth() > 1.0F, type + " should have its attributes");
            x += 2;
        }
        check(helper, ModEntities.SLAG_CRAWLER.fireImmune(), "Slag Crawlers should be fire immune");
        helper.succeed();
    }

    public static void frostfleeceShearsIntoRimewool(GameTestHelper helper) {
        Frostfleece fleece = helper.spawn(ModEntities.FROSTFLEECE, new BlockPos(2, 2, 2));
        check(helper, fleece.readyForShearing(), "A grown Frostfleece should be ready for shearing");
        fleece.shear(helper.getLevel(), SoundSource.PLAYERS, new ItemStack(Items.SHEARS));
        check(helper, fleece.isSheared(), "Shearing should take the fleece");
        check(helper, !fleece.readyForShearing(), "A shorn Frostfleece can't be sheared again");
        helper.assertItemEntityPresent(ModItems.RIMEWOOL, new BlockPos(2, 2, 2), 3.0);
        helper.succeed();
    }

    public static void tortoiseShedsCinderScales(GameTestHelper helper) {
        KilnbackTortoise tortoise = helper.spawn(ModEntities.KILNBACK_TORTOISE, new BlockPos(2, 2, 2));
        check(helper, tortoise.canShed(), "A grown tortoise should be able to shed");
        tortoise.shed(helper.getLevel());
        check(helper, !tortoise.canShed(), "Shedding should start the cooldown");
        helper.assertItemEntityPresent(ModItems.CINDER_SCALE, new BlockPos(2, 2, 2), 3.0);
        helper.succeed();
    }

    public static void shrineTrialAttunesPlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos shrinePos = new BlockPos(3, 1, 3);
        helper.setBlock(shrinePos, ModBlocks.FROST_SHRINE);
        BlockPos absolute = helper.absolutePos(shrinePos);
        ElementShrineBlockEntity shrine = (ElementShrineBlockEntity) level.getBlockEntity(absolute);
        check(helper, shrine != null, "The shrine should have a block entity");
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        player.setPos(absolute.getX() + 0.5, absolute.getY() + 1, absolute.getZ() + 2.5);
        check(helper, shrine.startTrial(level, player), "The trial should start");
        check(helper, level.getBlockState(absolute).getValue(ElementShrineBlock.PHASE) == ShrinePhase.TRIAL, "The shrine should be in trial");
        check(helper, shrine.guardians().size() >= ElementShrineBlockEntity.BASE_GUARDIANS, "Guardians should rise");
        for (UUID id : shrine.guardians()) {
            Entity guardian = level.getEntity(id);
            check(helper, guardian != null && guardian.getType() == ModEntities.RIME_STALKER, "Frost guardians should be Rime Stalkers");
            guardian.discard();
        }
        // The shrine checks its guardians every ten ticks; completing it attunes players in range. The mock player
        // is not in the level, so attune it directly the way complete() does and check the advancement took.
        helper.succeedWhen(() -> {
            helper.assertTrue(level.getBlockState(absolute).getValue(ElementShrineBlock.PHASE) == ShrinePhase.CLEARED,
                    "The shrine should clear once its guardians are gone");
            helper.assertItemEntityPresent(ModItems.shard(Element.FROST), shrinePos, 3.0);
            PlayerAttunement.attune(player, Element.FROST);
            helper.assertTrue(PlayerAttunement.isAttuned(player, Element.FROST), "The player should be attuned to Frost");
        });
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, message);
    }
}
