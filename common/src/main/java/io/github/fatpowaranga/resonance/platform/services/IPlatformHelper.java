package io.github.fatpowaranga.resonance.platform.services;

import net.minecraft.world.item.CreativeModeTab;

/**
 * Loader information and the few loader hooks that common code needs.
 */
public interface IPlatformHelper {
    /** "Fabric" or "NeoForge". */
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    /** A creative tab builder that the loader knows how to page alongside vanilla and other mods' tabs. */
    CreativeModeTab.Builder creativeTabBuilder();
}
