package io.github.fatpowaranga.resonance.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.codex.CodexEntry;
import io.github.fatpowaranga.resonance.codex.CodexManager;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the Codex entries. Text is translatable, so the words live in the language files.
 */
public final class CodexProvider implements DataProvider {
    private final PackOutput output;

    public CodexProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> writes = new ArrayList<>();
        writes.add(entry(cache, "welcome", 1, 0, 2, Optional.empty()));
        writes.add(entry(cache, "the_wheel", 1, 1, 3, Optional.empty()));
        writes.add(entry(cache, "tuning_fork", 1, 2, 2, Optional.empty()));
        writes.add(entry(cache, "resonite", 1, 3, 2, Optional.empty()));
        writes.add(entry(cache, "attunement_bench", 1, 4, 2, Optional.empty()));
        writes.add(entry(cache, "harmony_and_clash", 1, 5, 3, Optional.empty()));
        writes.add(entry(cache, "shrines", 1, 6, 2, Optional.empty()));
        writes.add(entry(cache, "cinder_steppes", 1, 7, 2, Optional.empty()));
        writes.add(entry(cache, "rimeglass_fields", 1, 8, 2, Optional.empty()));
        // Placeholder for the next Age, locked behind the Age II Seal advancement that Phase 1 adds.
        writes.add(entry(cache, "age_of_attunement", 2, 0, 1, Optional.of(ElementalResonance.id("seals/age_2"))));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Codex entries";
    }

    private CompletableFuture<?> entry(CachedOutput cache, String name, int age, int order, int pageCount, Optional<Identifier> requires) {
        String key = "codex.elemental_resonance." + name;
        List<Component> pages = new ArrayList<>();
        for (int page = 1; page <= pageCount; page++) {
            pages.add(Component.translatable(key + ".page" + page));
        }
        CodexEntry entry = new CodexEntry(age, order, Component.translatable(key + ".title"), pages, requires);
        JsonElement json = CodexEntry.CODEC.encodeStart(JsonOps.INSTANCE, entry).getOrThrow();
        PackOutput.PathProvider paths = output.createPathProvider(PackOutput.Target.DATA_PACK, CodexManager.DIRECTORY);
        return DataProvider.saveStable(cache, json, paths.json(ElementalResonance.id(name)));
    }
}
