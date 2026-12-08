package io.github.fatpowaranga.resonance.signature;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.ElementSignature;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Element signatures for one registry (blocks, items, entity types or biomes), loaded from data packs.
 * <p>
 * Files live in {@code data/<namespace>/elemental_resonance/signatures/<registry path>/}, so blocks are under
 * {@code signatures/block/} and biomes under {@code signatures/worldgen/biome/}. An exact id always wins over tags;
 * when several tags match, their signatures are merged by taking the strongest value of each element.
 */
public final class SignatureMap<T> {
    private final ResourceKey<? extends Registry<T>> registry;
    private final FileToIdConverter files;
    private final Map<T, ElementSignature> cache = new ConcurrentHashMap<>();

    private volatile Map<ResourceLocation, ElementSignature> byId = Map.of();
    private volatile Map<TagKey<T>, ElementSignature> byTag = Map.of();

    public SignatureMap(ResourceKey<? extends Registry<T>> registry) {
        this.registry = registry;
        this.files = FileToIdConverter.json(directory(registry));
    }

    public static String directory(ResourceKey<? extends Registry<?>> registry) {
        return ElementalResonance.MOD_ID + "/signatures/" + registry.location().getPath();
    }

    public ResourceKey<? extends Registry<T>> registry() {
        return registry;
    }

    /** The signature of a registry entry, or {@link ElementSignature#EMPTY}. */
    public ElementSignature get(Holder<T> holder) {
        return cache.computeIfAbsent(holder.value(), value -> compute(holder));
    }

    private ElementSignature compute(Holder<T> holder) {
        Optional<ResourceKey<T>> key = holder.unwrapKey();
        if (key.isPresent()) {
            ElementSignature exact = byId.get(key.get().location());
            if (exact != null) {
                return exact;
            }
        }
        ElementSignature merged = ElementSignature.EMPTY;
        for (Map.Entry<TagKey<T>, ElementSignature> entry : byTag.entrySet()) {
            if (holder.is(entry.getKey())) {
                merged = merged.max(entry.getValue());
            }
        }
        return merged;
    }

    /** Forget cached lookups. Called after data packs or tags change. */
    public void clearCache() {
        cache.clear();
    }

    public int size() {
        return byId.size() + byTag.size();
    }

    /**
     * Reads every signature file on a worker thread and returns the step that installs the result, which runs on
     * the server thread.
     */
    Runnable prepare(ResourceManager manager) {
        Map<ResourceLocation, ElementSignature> ids = new HashMap<>();
        Map<TagKey<T>, ElementSignature> tags = new LinkedHashMap<>();

        for (Map.Entry<ResourceLocation, List<Resource>> file : files.listMatchingResourceStacks(manager).entrySet()) {
            Map<String, ElementSignature> layered = new LinkedHashMap<>();
            for (Resource resource : file.getValue()) {
                try (Reader reader = resource.openAsReader()) {
                    JsonElement json = JsonParser.parseReader(reader);
                    SignatureFile parsed = SignatureFile.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(false, error -> { });
                    if (parsed.replace()) {
                        layered.clear();
                    }
                    layered.putAll(parsed.values());
                } catch (Exception e) {
                    ElementalResonance.LOG.error("Couldn't read element signatures {} from pack {}", file.getKey(), resource.sourcePackId(), e);
                }
            }
            layered.forEach((target, signature) -> add(file.getKey(), target, signature, ids, tags));
        }

        List<TagKey<T>> order = new ArrayList<>(tags.keySet());
        order.sort((a, b) -> a.location().toString().compareTo(b.location().toString()));
        Map<TagKey<T>, ElementSignature> sortedTags = new LinkedHashMap<>();
        order.forEach(tag -> sortedTags.put(tag, tags.get(tag)));

        Map<ResourceLocation, ElementSignature> finalIds = Map.copyOf(ids);
        return () -> {
            byId = finalIds;
            byTag = sortedTags;
            clearCache();
            ElementalResonance.LOG.info("Loaded {} element signatures for {} ({} by id, {} by tag)",
                    finalIds.size() + sortedTags.size(), registry.location(), finalIds.size(), sortedTags.size());
        };
    }

    private void add(ResourceLocation file, String target, ElementSignature signature,
                     Map<ResourceLocation, ElementSignature> ids, Map<TagKey<T>, ElementSignature> tags) {
        boolean isTag = target.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(isTag ? target.substring(1) : target);
        if (id == null) {
            ElementalResonance.LOG.warn("Ignoring invalid {} '{}' in element signatures {}", isTag ? "tag" : "id", target, file);
            return;
        }
        if (isTag) {
            tags.merge(TagKey.create(registry, id), signature, ElementSignature::max);
        } else {
            ids.merge(id, signature, ElementSignature::max);
        }
    }
}
