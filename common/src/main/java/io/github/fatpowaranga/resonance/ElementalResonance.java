package io.github.fatpowaranga.resonance;

import io.github.fatpowaranga.resonance.attunement.AttunementRecipes;
import io.github.fatpowaranga.resonance.codex.CodexManager;
import io.github.fatpowaranga.resonance.platform.Services;
import io.github.fatpowaranga.resonance.signature.SignatureReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Entry point for the loader-independent part of the mod. Each loader calls {@link #init()} once and registers
 * the objects this class exposes through its own APIs.
 */
public final class ElementalResonance {
    public static final String MOD_ID = "elemental_resonance";
    public static final String MOD_NAME = "Elemental Resonance";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    private ElementalResonance() {
    }

    public static void init() {
        LOG.info("{} starting on {}", MOD_NAME, Services.PLATFORM.getPlatformName());
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    /**
     * Server data reload listeners, keyed by id. Both loaders register every entry.
     */
    public static Map<Identifier, PreparableReloadListener> serverReloadListeners() {
        return Map.of(
                id("signatures"), SignatureReloadListener.INSTANCE,
                id("codex"), CodexManager.INSTANCE,
                id("attunement_recipes"), AttunementRecipes.INSTANCE
        );
    }
}
