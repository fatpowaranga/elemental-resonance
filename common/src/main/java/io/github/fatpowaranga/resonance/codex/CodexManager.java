package io.github.fatpowaranga.resonance.codex;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.github.fatpowaranga.resonance.ElementalResonance;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.Reader;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads Codex entries from server data and decides which ones a player can read.
 * <p>
 * Gates are plain advancements, so a modpack can move an Age onto another mod's milestone with a data pack.
 */
public final class CodexManager extends SimplePreparableReloadListener<Map<Identifier, CodexEntry>> {
    public static final CodexManager INSTANCE = new CodexManager();
    public static final String DIRECTORY = ElementalResonance.MOD_ID + "/codex";
    private static final FileToIdConverter FILES = FileToIdConverter.json(DIRECTORY);

    private volatile Map<Identifier, CodexEntry> entries = Map.of();

    private CodexManager() {
    }

    /** Every loaded entry, sorted by Age, then order, then id. */
    public Map<Identifier, CodexEntry> entries() {
        return entries;
    }

    public List<CodexEntry> unlocked(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        return entries.values().stream()
                .filter(entry -> entry.requires().map(id -> {
                    AdvancementHolder advancement = server.getAdvancements().get(id);
                    return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
                }).orElse(true))
                .toList();
    }

    @Override
    protected Map<Identifier, CodexEntry> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Map<Identifier, CodexEntry> loaded = new LinkedHashMap<>();
        for (Map.Entry<Identifier, Resource> file : FILES.listMatchingResources(manager).entrySet()) {
            Identifier id = FILES.fileToId(file.getKey());
            try (Reader reader = file.getValue().openAsReader()) {
                CodexEntry entry = CodexEntry.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
                loaded.put(id, entry);
            } catch (Exception e) {
                ElementalResonance.LOG.error("Couldn't read Codex entry {}", file.getKey(), e);
            }
        }
        Map<Identifier, CodexEntry> sorted = new LinkedHashMap<>();
        loaded.entrySet().stream()
                .sorted(Comparator.<Map.Entry<Identifier, CodexEntry>>comparingInt(e -> e.getValue().age())
                        .thenComparingInt(e -> e.getValue().order())
                        .thenComparing(e -> e.getKey().toString()))
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    @Override
    protected void apply(Map<Identifier, CodexEntry> loaded, ResourceManager manager, ProfilerFiller profiler) {
        entries = Collections.unmodifiableMap(loaded);
        ElementalResonance.LOG.info("Loaded {} Codex entries", loaded.size());
    }
}
