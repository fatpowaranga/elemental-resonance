package io.github.fatpowaranga.resonance.platform;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.platform.services.IPlatformHelper;

import java.util.ServiceLoader;

/**
 * Finds the loader-specific implementation of each platform service with Java's {@link ServiceLoader}. Each loader
 * project lists its implementations under {@code META-INF/services}.
 */
public final class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    private Services() {
    }

    public static <T> T load(Class<T> clazz) {
        T service = ServiceLoader.load(clazz, Services.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No platform service found for " + clazz.getName()));
        ElementalResonance.LOG.debug("Loaded {} for service {}", service, clazz);
        return service;
    }
}
