package io.github.fatpowaranga.resonance.registry;

import net.minecraft.resources.Identifier;

/**
 * Hands one object to the loader's registry. Each loader passes its own implementation, so the content classes can
 * stay in common code.
 */
@FunctionalInterface
public interface Registrar<T> {
    void register(Identifier id, T value);
}
