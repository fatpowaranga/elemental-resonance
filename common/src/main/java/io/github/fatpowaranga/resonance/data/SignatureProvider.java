package io.github.fatpowaranga.resonance.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.element.ElementSignature;
import io.github.fatpowaranga.resonance.signature.SignatureFile;
import io.github.fatpowaranga.resonance.signature.SignatureMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static io.github.fatpowaranga.resonance.element.Element.AETHER;
import static io.github.fatpowaranga.resonance.element.Element.EMBER;
import static io.github.fatpowaranga.resonance.element.Element.FROST;
import static io.github.fatpowaranga.resonance.element.Element.GALE;
import static io.github.fatpowaranga.resonance.element.Element.TERRA;
import static io.github.fatpowaranga.resonance.element.Element.TIDE;
import static io.github.fatpowaranga.resonance.element.Element.VOLT;

/**
 * Generates the element signatures the mod ships for vanilla content, one {@code vanilla.json} per registry.
 * Keys are plain ids or {@code #tags}; convention tags ({@code c:}) let other mods' content join in for free.
 */
public final class SignatureProvider implements DataProvider {
    private final PackOutput output;

    public SignatureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> writes = new ArrayList<>();
        writes.add(write(cache, Registries.BLOCK, blocks()));
        writes.add(write(cache, Registries.ITEM, items()));
        writes.add(write(cache, Registries.ENTITY_TYPE, entityTypes()));
        writes.add(write(cache, Registries.BIOME, biomes()));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Element signatures";
    }

    private CompletableFuture<?> write(CachedOutput cache, ResourceKey<? extends Registry<?>> registry, Builder builder) {
        JsonElement json = SignatureFile.CODEC.encodeStart(JsonOps.INSTANCE, new SignatureFile(false, builder.values)).getOrThrow();
        PackOutput.PathProvider paths = output.createPathProvider(PackOutput.Target.DATA_PACK, SignatureMap.directory(registry));
        return DataProvider.saveStable(cache, json, paths.json(ElementalResonance.id("vanilla")));
    }

    static Builder blocks() {
        return new Builder()
                // Ember: heat and fire
                .add("minecraft:lava", EMBER, 3)
                .add("minecraft:magma_block", EMBER, 2, TERRA, 1)
                .add("minecraft:fire", EMBER, 2)
                .add("minecraft:soul_fire", EMBER, 2, AETHER, 1)
                .add("#minecraft:campfires", EMBER, 2)
                .add("minecraft:furnace", EMBER, 1)
                .add("minecraft:blast_furnace", EMBER, 2)
                .add("minecraft:smoker", EMBER, 1)
                .add("minecraft:netherrack", EMBER, 1)
                .add("minecraft:glowstone", EMBER, 1, VOLT, 1)
                // Terra: stone, soil and growth
                .add("#minecraft:base_stone_overworld", TERRA, 1)
                .add("#minecraft:dirt", TERRA, 1)
                .add("#minecraft:logs", TERRA, 1)
                .add("#minecraft:leaves", TERRA, 1, GALE, 1)
                .add("#minecraft:crops", TERRA, 2)
                .add("minecraft:farmland", TERRA, 1, TIDE, 1)
                .add("minecraft:gravel", TERRA, 1)
                .add("#c:ores", TERRA, 2)
                .add("#c:ores/iron", TERRA, 3)
                .add("#c:ores/copper", TERRA, 2, VOLT, 1)
                .add("#c:ores/redstone", TERRA, 1, VOLT, 2)
                .add("#c:ores/coal", TERRA, 1, EMBER, 1)
                .add("minecraft:amethyst_block", TERRA, 1, AETHER, 1)
                .add("minecraft:budding_amethyst", TERRA, 2, AETHER, 1)
                // Tide: water and the sea
                .add("minecraft:water", TIDE, 3)
                .add("minecraft:kelp", TIDE, 1)
                .add("minecraft:kelp_plant", TIDE, 1)
                .add("minecraft:seagrass", TIDE, 1)
                .add("minecraft:prismarine", TIDE, 2)
                .add("minecraft:prismarine_bricks", TIDE, 2)
                .add("minecraft:dark_prismarine", TIDE, 2)
                .add("minecraft:sea_lantern", TIDE, 2, VOLT, 1)
                .add("minecraft:wet_sponge", TIDE, 2)
                .add("minecraft:conduit", TIDE, 4)
                .add("minecraft:mud", TIDE, 1, TERRA, 1)
                // Frost: ice and snow
                .add("minecraft:ice", FROST, 2)
                .add("minecraft:packed_ice", FROST, 3)
                .add("minecraft:blue_ice", FROST, 4)
                .add("minecraft:snow", FROST, 1)
                .add("minecraft:snow_block", FROST, 1)
                .add("minecraft:powder_snow", FROST, 2)
                // Gale: wind and heights
                .add("minecraft:heavy_core", GALE, 3)
                .add("minecraft:scaffolding", GALE, 1)
                .add("#minecraft:wool", GALE, 1)
                // Volt: lightning, copper and redstone
                .add("minecraft:lightning_rod", VOLT, 3)
                .add("#minecraft:lightning_rods", VOLT, 3)
                .add("minecraft:redstone_block", VOLT, 2)
                .add("minecraft:redstone_wire", VOLT, 1)
                .add("minecraft:redstone_torch", VOLT, 1)
                .add("minecraft:repeater", VOLT, 1)
                .add("minecraft:comparator", VOLT, 1)
                .add("minecraft:observer", VOLT, 1)
                .add("minecraft:copper_block", VOLT, 2)
                .add("minecraft:copper_bulb", VOLT, 2)
                // Aether: the End
                .add("minecraft:end_stone", AETHER, 1)
                .add("minecraft:chorus_plant", AETHER, 1)
                .add("minecraft:chorus_flower", AETHER, 2)
                .add("minecraft:end_rod", AETHER, 1)
                .add("minecraft:purpur_block", AETHER, 1)
                .add("minecraft:end_portal_frame", AETHER, 3)
                .add("minecraft:dragon_egg", AETHER, 8)
                // Elemental Resonance
                .add("elemental_resonance:resonite_ore", TERRA, 1, AETHER, 1)
                .add("elemental_resonance:deepslate_resonite_ore", TERRA, 2, AETHER, 1)
                .add("elemental_resonance:rimewool", FROST, 2)
                .add("elemental_resonance:ember_shrine", EMBER, 4)
                .add("elemental_resonance:frost_shrine", FROST, 4);
    }

    static Builder items() {
        // Block items fall back to their block's signature, so only true items are listed here.
        return new Builder()
                .add("minecraft:lava_bucket", EMBER, 3)
                .add("minecraft:blaze_rod", EMBER, 3)
                .add("minecraft:blaze_powder", EMBER, 2)
                .add("minecraft:fire_charge", EMBER, 2, GALE, 1)
                .add("minecraft:magma_cream", EMBER, 2, TIDE, 1)
                .add("#c:ingots/iron", TERRA, 1)
                .add("minecraft:bone_meal", TERRA, 1)
                .add("minecraft:water_bucket", TIDE, 3)
                .add("minecraft:prismarine_shard", TIDE, 2)
                .add("minecraft:prismarine_crystals", TIDE, 1, VOLT, 1)
                .add("minecraft:heart_of_the_sea", TIDE, 4)
                .add("minecraft:nautilus_shell", TIDE, 2)
                .add("minecraft:snowball", FROST, 1)
                .add("minecraft:powder_snow_bucket", FROST, 2)
                .add("minecraft:wind_charge", GALE, 3)
                .add("minecraft:breeze_rod", GALE, 3)
                .add("minecraft:feather", GALE, 1)
                .add("minecraft:phantom_membrane", GALE, 2)
                .add("#c:ingots/copper", VOLT, 1)
                .add("#c:dusts/redstone", VOLT, 1)
                .add("minecraft:echo_shard", AETHER, 2)
                .add("minecraft:ender_pearl", AETHER, 1)
                .add("minecraft:ender_eye", AETHER, 2, EMBER, 1)
                .add("minecraft:chorus_fruit", AETHER, 1)
                .add("minecraft:nether_star", AETHER, 6)
                // Elemental Resonance
                .add("elemental_resonance:raw_resonite", AETHER, 1)
                .add("elemental_resonance:ember_shard", EMBER, 2)
                .add("elemental_resonance:terra_shard", TERRA, 2)
                .add("elemental_resonance:tide_shard", TIDE, 2)
                .add("elemental_resonance:frost_shard", FROST, 2)
                .add("elemental_resonance:gale_shard", GALE, 2)
                .add("elemental_resonance:volt_shard", VOLT, 2)
                .add("elemental_resonance:cinder_scale", EMBER, 2, TERRA, 1)
                .add("elemental_resonance:slag_core", EMBER, 3, TERRA, 1)
                .add("elemental_resonance:rime_fang", FROST, 2);
    }

    static Builder entityTypes() {
        return new Builder()
                .add("minecraft:blaze", EMBER, 3)
                .add("minecraft:magma_cube", EMBER, 2)
                .add("minecraft:strider", EMBER, 1)
                .add("minecraft:iron_golem", TERRA, 3)
                .add("minecraft:armadillo", TERRA, 1)
                .add("minecraft:drowned", TIDE, 2)
                .add("minecraft:guardian", TIDE, 3)
                .add("minecraft:elder_guardian", TIDE, 5)
                .add("minecraft:stray", FROST, 2)
                .add("minecraft:snow_golem", FROST, 2)
                .add("minecraft:polar_bear", FROST, 1)
                .add("minecraft:breeze", GALE, 3)
                .add("minecraft:phantom", GALE, 2)
                .add("minecraft:creeper", VOLT, 1)
                .add("minecraft:enderman", AETHER, 1)
                .add("minecraft:shulker", AETHER, 2)
                .add("minecraft:ender_dragon", AETHER, 8)
                // Elemental Resonance
                .add("elemental_resonance:kilnback_tortoise", EMBER, 3, TERRA, 1)
                .add("elemental_resonance:frostfleece", FROST, 2)
                .add("elemental_resonance:slag_crawler", EMBER, 3)
                .add("elemental_resonance:rime_stalker", FROST, 3, GALE, 1);
    }

    static Builder biomes() {
        return new Builder()
                .add("#minecraft:is_nether", EMBER, 2)
                .add("minecraft:desert", EMBER, 1, TERRA, 1)
                .add("#minecraft:is_badlands", EMBER, 1, TERRA, 2)
                .add("minecraft:plains", TERRA, 1)
                .add("#minecraft:is_forest", TERRA, 2)
                .add("minecraft:lush_caves", TERRA, 2, TIDE, 1)
                .add("#minecraft:is_ocean", TIDE, 2)
                .add("#minecraft:is_river", TIDE, 1)
                .add("minecraft:swamp", TIDE, 1, TERRA, 1)
                .add("minecraft:mangrove_swamp", TIDE, 1, TERRA, 1)
                .add("minecraft:snowy_plains", FROST, 2)
                .add("minecraft:ice_spikes", FROST, 3)
                .add("minecraft:frozen_peaks", FROST, 2, GALE, 2)
                .add("#minecraft:is_mountain", GALE, 2, TERRA, 1)
                .add("minecraft:windswept_hills", GALE, 2)
                .add("minecraft:deep_dark", AETHER, 1)
                .add("#minecraft:is_end", AETHER, 2)
                // Elemental Resonance
                .add("elemental_resonance:cinder_steppes", EMBER, 3, TERRA, 1)
                .add("elemental_resonance:rimeglass_fields", FROST, 3, GALE, 1);
    }

    static final class Builder {
        final Map<String, ElementSignature> values = new LinkedHashMap<>();

        Builder add(String target, Element element, int strength) {
            values.put(target, ElementSignature.of(element, strength));
            return this;
        }

        Builder add(String target, Element first, int firstStrength, Element second, int secondStrength) {
            values.put(target, ElementSignature.of(first, firstStrength, second, secondStrength));
            return this;
        }
    }
}
