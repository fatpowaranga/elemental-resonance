package io.github.fatpowaranga.resonance.attunement;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.github.fatpowaranga.resonance.ElementalResonance;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

import java.io.Reader;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Loads the Attunement Bench recipes from server data.
 */
public final class AttunementRecipes extends SimplePreparableReloadListener<Map<ResourceLocation, AttunementRecipe>> {
    public static final AttunementRecipes INSTANCE = new AttunementRecipes();
    public static final String DIRECTORY = ElementalResonance.MOD_ID + "/attunement";
    private static final FileToIdConverter FILES = FileToIdConverter.json(DIRECTORY);

    private volatile Map<ResourceLocation, AttunementRecipe> recipes = Map.of();

    private AttunementRecipes() {
    }

    public Map<ResourceLocation, AttunementRecipe> recipes() {
        return recipes;
    }

    public Optional<AttunementRecipe> find(ItemStack stack) {
        return recipes.values().stream().filter(recipe -> recipe.matches(stack)).findFirst();
    }

    @Override
    protected Map<ResourceLocation, AttunementRecipe> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, AttunementRecipe> loaded = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, Resource> file : FILES.listMatchingResources(manager).entrySet()) {
            try (Reader reader = file.getValue().openAsReader()) {
                loaded.put(FILES.fileToId(file.getKey()),
                        AttunementRecipe.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow(false, error -> { }));
            } catch (Exception e) {
                ElementalResonance.LOG.error("Couldn't read Attunement recipe {}", file.getKey(), e);
            }
        }
        return loaded;
    }

    @Override
    protected void apply(Map<ResourceLocation, AttunementRecipe> loaded, ResourceManager manager, ProfilerFiller profiler) {
        recipes = Collections.unmodifiableMap(loaded);
        ElementalResonance.LOG.info("Loaded {} Attunement recipes", loaded.size());
    }
}
