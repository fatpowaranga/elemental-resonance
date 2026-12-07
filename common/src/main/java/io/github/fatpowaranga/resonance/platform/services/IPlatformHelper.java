package io.github.fatpowaranga.resonance.platform.services;

/**
 * Loader information that common code may need.
 */
public interface IPlatformHelper {
    /** "Fabric" or "NeoForge". */
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();
}
