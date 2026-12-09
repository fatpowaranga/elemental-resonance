package io.github.fatpowaranga.resonance.gametest;

import io.github.fatpowaranga.resonance.world.ElementLandsBiomeSource;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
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
import io.github.fatpowaranga.resonance.world.WaystoneFeature;
import io.github.fatpowaranga.resonance.world.ElementRuinFeature;
import io.github.fatpowaranga.resonance.item.LodestarItem;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Registry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.registry.ModFeatures;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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

    /** How far above the test grid the big landmark tests build, so they don't spill into neighbouring tests. */
    private static final int HIGH_ABOVE = 64;

    private Phase1GameTests() {
    }

    static void register(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("creative_tabs_hold_every_item", Phase1GameTests::creativeTabsHoldEveryItem);
        tests.put("shards_carry_their_element", Phase1GameTests::shardsCarryTheirElement);
        tests.put("biomes_and_features_loaded", Phase1GameTests::biomesAndFeaturesLoaded);
        tests.put("element_lands_are_rare_and_huge", Phase1GameTests::elementLandsAreRareAndHuge);
        tests.put("rimeglass_spire_generates", Phase1GameTests::rimeglassSpireGenerates);
        tests.put("lava_fissure_generates", Phase1GameTests::lavaFissureGenerates);
        tests.put("great_rimeglass_spire_generates", Phase1GameTests::greatRimeglassSpireGenerates);
        tests.put("cinder_caldera_generates", Phase1GameTests::cinderCalderaGenerates);
        tests.put("ember_waystone_generates", helper -> structureGenerates(helper, ModFeatures.WAYSTONE, Element.EMBER, 11L));
        tests.put("frost_waystone_generates", helper -> structureGenerates(helper, ModFeatures.WAYSTONE, Element.FROST, 12L));
        tests.put("ashen_kiln_generates", helper -> structureGenerates(helper, ModFeatures.ELEMENT_RUIN, Element.EMBER, 13L));
        tests.put("frozen_watchtower_generates", helper -> structureGenerates(helper, ModFeatures.ELEMENT_RUIN, Element.FROST, 14L));
        tests.put("structure_chests_always_hold_a_heartstone", Phase1GameTests::structureChestsHoldHeartstones);
        tests.put("lodestars_are_craftable_and_read_directions", Phase1GameTests::lodestarsCraftableAndReadDirections);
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
            CreativeModeTab creativeTab = BuiltInRegistries.CREATIVE_MODE_TAB.get(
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
        Registry<Biome> biomes = registries.registryOrThrow(Registries.BIOME);
        check(helper, biomes.containsKey(ModBiomes.CINDER_STEPPES), "Cinder Steppes should load");
        check(helper, biomes.containsKey(ModBiomes.RIMEGLASS_FIELDS), "Rimeglass Fields should load");
        Registry<PlacedFeature> placed = registries.registryOrThrow(Registries.PLACED_FEATURE);
        for (String name : List.of("ore_resonite", "ore_resonite_buried", "ember_shrine", "frost_shrine", "rimeglass_spire",
                "lava_fissure", "patch_emberbloom", "patch_frostbell", "smouldering_vent", "basalt_spire", "rimeglass_cluster_patch"
        )) {
            check(helper, placed.containsKey(ElementalResonance.id(name)), name + " should load");
        }
        check(helper, biomes.getHolderOrThrow(ModBiomes.CINDER_STEPPES).is(ModWorldgen.HAS_RESONITE_ORE), "Cinder Steppes should get Resonite");
        helper.succeed();
    }

    public static void elementLandsAreRareAndHuge(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        long seed = 12345L;
        RandomState random = RandomState.create(registries.registryOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD),
                registries.lookupOrThrow(Registries.NOISE), seed);
        Climate.Sampler sampler = random.sampler();
        Registry<Biome> biomes = registries.registryOrThrow(Registries.BIOME);
        Holder<Biome> ember = biomes.getHolderOrThrow(ModBiomes.CINDER_STEPPES);
        Holder<Biome> frost = biomes.getHolderOrThrow(ModBiomes.RIMEGLASS_FIELDS);
        MultiNoiseBiomeSource vanilla = MultiNoiseBiomeSource.createFromPreset(registries.registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)
                .getHolderOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD));
        ElementLandsBiomeSource source = new ElementLandsBiomeSource(vanilla, ember, frost, 2560, 720, 0.85F);
        source.setSeed(seed);
        check(helper, source.possibleBiomes().contains(ember) && source.possibleBiomes().contains(frost), "The lands' biomes should be possible");

        int emberLands = 0;
        int frostLands = 0;
        ElementLandsBiomeSource.Land first = null;
        for (int cellX = -8; cellX <= 8; cellX++) {
            for (int cellZ = -8; cellZ <= 8; cellZ++) {
                ElementLandsBiomeSource.Land land = source.land(cellX, cellZ, sampler);
                if (land == null) {
                    continue;
                }
                if (land.biome() == ember) {
                    emberLands++;
                } else {
                    frostLands++;
                }
                if (first == null) {
                    first = land;
                }
            }
        }
        // 289 cells of 2560 blocks: rare, but a world that size should still hold a fair few of each.
        check(helper, emberLands >= 3 && frostLands >= 3, "Expected some lands of each element, found " + emberLands + " ember and " + frostLands + " frost");
        check(helper, emberLands + frostLands <= 200, "Lands should be rare, found " + (emberLands + frostLands) + " in 289 cells");
        check(helper, first.radius() >= 600, "A land should be at least 1200 blocks across, radius was " + first.radius());
        check(helper, source.getNoiseBiome(first.x() >> 2, 16, first.z() >> 2, sampler) == first.biome(), "A land's centre should be its biome");
        for (int i = 0; i < 16; i++) {
            double angle = Math.PI * 2 * i / 16;
            int x = first.x() + (int) (Math.cos(angle) * first.radius() * 0.6);
            int z = first.z() + (int) (Math.sin(angle) * first.radius() * 0.6);
            check(helper, source.landAt(x, z, sampler) == first, "The land should reach well out from its centre");
        }
        check(helper, source.landAt(first.x() + (int) (first.radius() * 1.4), first.z(), sampler) != first, "The land should end somewhere");

        // The small builds go through structure sets, spaced like vanilla's temples, not per-chunk dice rolls.
        Registry<StructureSet> sets = registries.registryOrThrow(Registries.STRUCTURE_SET);
        for (String name : List.of("ember_waystone", "frost_waystone", "ashen_kiln", "frozen_watchtower", "emberkin_village", "rimekin_village",
                "cinder_caldera", "great_rimeglass_spire", "cinder_foundry", "frozen_archive")) {
            StructureSet set = sets.get(ElementalResonance.id(name));
            check(helper, set != null, name + " should have a structure set");
            check(helper, set.placement() instanceof RandomSpreadStructurePlacement spread && spread.spacing() >= 20,
                    name + " should be spread at least 20 chunks apart");
        }
        check(helper, ModBiomes.surfaceRules() != null, "The biomes should have their own ground");
        helper.succeed();
    }

    public static void rimeglassSpireGenerates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.SNOW_BLOCK);
            }
        }
        BlockPos origin = helper.absolutePos(new BlockPos(4, 2, 4));
        boolean placed = ModFeatures.RIMEGLASS_SPIRE.place(NoneFeatureConfiguration.INSTANCE, level,
                level.getChunkSource().getGenerator(), RandomSource.create(42L), origin);
        check(helper, placed, "The spire should place on snow");
        check(helper, level.getBlockState(origin).is(ModBlocks.RIMEGLASS), "The spire's core should be Rimeglass");
        check(helper, level.getBlockState(origin.above(5)).is(ModBlocks.RIMEGLASS) || level.getBlockState(origin.above(5)).is(Blocks.PACKED_ICE),
                "The spire should be at least six blocks tall");
        helper.succeed();
    }

    public static void lavaFissureGenerates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (int x = 0; x < 11; x++) {
            for (int z = 0; z < 11; z++) {
                for (int y = 0; y <= 2; y++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
                }
            }
        }
        BlockPos origin = helper.absolutePos(new BlockPos(5, 3, 5));
        boolean placed = ModFeatures.LAVA_FISSURE.place(NoneFeatureConfiguration.INSTANCE, level,
                level.getChunkSource().getGenerator(), RandomSource.create(7L), origin);
        check(helper, placed, "The fissure should crack the stone");
        int lava = 0;
        for (BlockPos pos : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 1, 0)), helper.absolutePos(new BlockPos(10, 1, 10)))) {
            if (level.getBlockState(pos).is(Blocks.LAVA)) {
                lava++;
            }
        }
        check(helper, lava > 0, "The fissure should hold lava");
        helper.succeed();
    }

    public static void greatRimeglassSpireGenerates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // High above the test grid: the ring of shards reaches past this test's own box.
        BlockPos origin = helper.absolutePos(new BlockPos(8, 2, 8)).above(HIGH_ABOVE);
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-16, -1, -16), origin.offset(16, -1, 16))) {
            level.setBlock(pos, Blocks.SNOW_BLOCK.defaultBlockState(), 2);
        }
        boolean placed = ModFeatures.GREAT_RIMEGLASS_SPIRE.place(NoneFeatureConfiguration.INSTANCE, level,
                level.getChunkSource().getGenerator(), RandomSource.create(42L), origin);
        check(helper, placed, "The great spire should place on snow; below was " + level.getBlockState(origin.below())
                + ", at origin " + level.getBlockState(origin) + " at " + origin);
        int tall = 0;
        for (int y = 0; y < 60; y++) {
            BlockPos column = origin.above(y);
            boolean ice = false;
            for (BlockPos pos : BlockPos.betweenClosed(column.offset(-6, 0, -6), column.offset(6, 0, 6))) {
                BlockState state = level.getBlockState(pos);
                if (state.is(ModBlocks.RIMEGLASS) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.BLUE_ICE)) {
                    ice = true;
                    break;
                }
            }
            if (ice) {
                tall = y + 1;
            }
        }
        check(helper, tall >= 26, "The great spire should be at least 26 blocks tall, was " + tall);
        helper.succeed();
    }

    public static void cinderCalderaGenerates(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // A slab of stone well beyond the caldera's rim.
        // High above the test grid: the caldera is wider than this test's own box.
        BlockPos center = helper.absolutePos(new BlockPos(8, 8, 8)).above(HIGH_ABOVE + 64);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-16, -8, -16), center.offset(16, -1, 16))) {
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }
        boolean placed = ModFeatures.CINDER_CALDERA.place(NoneFeatureConfiguration.INSTANCE, level,
                level.getChunkSource().getGenerator(), RandomSource.create(5L), center);
        check(helper, placed, "The caldera should place on stone");
        int lava = 0;
        int magma = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -8, -8), center.offset(8, 0, 8))) {
            BlockState state = level.getBlockState(pos);
            lava += state.is(Blocks.LAVA) ? 1 : 0;
            magma += state.is(Blocks.MAGMA_BLOCK) ? 1 : 0;
        }
        check(helper, lava >= 9, "The caldera should hold a lava lake, found " + lava);
        check(helper, magma >= 9, "The caldera floor should be magma, found " + magma);
        check(helper, level.getBlockState(center.offset(0, -6, 0)).is(Blocks.LAVA) || level.getBlockState(center.offset(0, -5, 0)).is(Blocks.LAVA),
                "The middle of the caldera should be lava");
        // The rim stands above the old ground somewhere around the edge.
        boolean rim = false;
        for (int dx = -15; dx <= 15 && !rim; dx++) {
            BlockState state = level.getBlockState(center.offset(dx, 0, 0));
            rim = state.is(Blocks.BASALT) || state.is(Blocks.BLACKSTONE) || state.is(ModBlocks.CINDER_ASH);
        }
        check(helper, rim, "The caldera should have a raised rim");
        helper.succeed();
    }

    public static void structureGenerates(GameTestHelper helper, net.minecraft.world.level.levelgen.feature.Feature<WaystoneFeature.Config> feature,
                                          Element element, long seed) {
        ServerLevel level = helper.getLevel();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
                helper.setBlock(new BlockPos(x, 1, z), element == Element.FROST ? Blocks.SNOW_BLOCK : Blocks.SAND);
            }
        }
        BlockPos origin = helper.absolutePos(new BlockPos(8, 2, 8));
        boolean placed = feature.place(new WaystoneFeature.Config(element), level, level.getChunkSource().getGenerator(),
                RandomSource.create(seed), origin);
        check(helper, placed, "The structure should place on flat ground");
        boolean chest = false;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-6, -1, -6), origin.offset(6, 12, 6))) {
            if (level.getBlockState(pos).is(Blocks.CHEST)) {
                chest = true;
                break;
            }
        }
        check(helper, chest, "The structure should have a loot chest");
        helper.succeed();
    }

    public static void structureChestsHoldHeartstones(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Map<net.minecraft.resources.ResourceLocation, net.minecraft.world.item.Item> tables = Map.of(
                WaystoneFeature.lootTable(Element.EMBER), ModItems.EMBER_HEARTSTONE,
                WaystoneFeature.lootTable(Element.FROST), ModItems.FROST_HEARTSTONE,
                ElementRuinFeature.lootTable(Element.EMBER), ModItems.EMBER_HEARTSTONE,
                ElementRuinFeature.lootTable(Element.FROST), ModItems.FROST_HEARTSTONE);
        tables.forEach((id, heartstone) -> {
            var table = level.getServer().getLootData().getLootTable(id);
            check(helper, table != net.minecraft.world.level.storage.loot.LootTable.EMPTY, id + " should load");
            for (int roll = 0; roll < 5; roll++) {
                var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, helper.absoluteVec(net.minecraft.world.phys.Vec3.ZERO))
                        .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
                boolean found = table.getRandomItems(params).stream().anyMatch(stack -> stack.is(heartstone));
                check(helper, found, id + " should always hold a Heartstone");
            }
        });
        helper.succeed();
    }

    public static void lodestarsCraftableAndReadDirections(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        check(helper, recipes.byKey(ElementalResonance.id("ember_lodestar")).isPresent(), "The Ember Lodestar should be craftable");
        check(helper, recipes.byKey(ElementalResonance.id("frost_lodestar")).isPresent(), "The Frost Lodestar should be craftable");
        check(helper, LodestarItem.direction(0, -100).equals("north"), "Negative Z is north");
        check(helper, LodestarItem.direction(100, 0).equals("east"), "Positive X is east");
        check(helper, LodestarItem.direction(-70, 70).equals("south_west"), "Down and left is south-west");
        check(helper, ((LodestarItem) ModItems.EMBER_LODESTAR).biome().equals(ModBiomes.CINDER_STEPPES), "The Ember Lodestar seeks the Cinder Steppes");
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
        fleece.shear(SoundSource.PLAYERS);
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
        Player player = helper.makeMockPlayer();
        player.setPos(absolute.getX() + 0.5, absolute.getY() + 1, absolute.getZ() + 2.5);
        check(helper, shrine.startTrial(level, player), "The trial should start");
        check(helper, level.getBlockState(absolute).getValue(ElementShrineBlock.PHASE) == ShrinePhase.TRIAL, "The shrine should be in trial");
        check(helper, shrine.guardians().size() >= ElementShrineBlockEntity.BASE_GUARDIANS, "Guardians should rise");
        for (UUID id : List.copyOf(shrine.guardians())) {
            Entity guardian = level.getEntity(id);
            check(helper, guardian != null && guardian.getType() == ModEntities.RIME_STALKER, "Frost guardians should be Rime Stalkers");
            guardian.discard();
        }
        check(helper, level.getServer().getAdvancements().getAdvancement(PlayerAttunement.advancementId(Element.FROST)) != null,
                "The Frost attunement advancement should load");
        // The shrine checks its guardians every ten ticks and clears once they are all gone.
        helper.succeedWhen(() -> {
            helper.assertTrue(level.getBlockState(absolute).getValue(ElementShrineBlock.PHASE) == ShrinePhase.CLEARED,
                    "The shrine should clear once its guardians are gone");
            helper.assertItemEntityPresent(ModItems.shard(Element.FROST), shrinePos, 3.0);
        });
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, message);
    }
}
