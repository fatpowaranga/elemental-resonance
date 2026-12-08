package io.github.fatpowaranga.resonance.platform.services;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/**
 * Loader information and the few loader hooks that common code needs.
 */
public interface IPlatformHelper {
    /** "Fabric" or "Forge". */
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    /** A creative tab builder that the loader knows how to page alongside vanilla and other mods' tabs. */
    CreativeModeTab.Builder creativeTabBuilder();

    /**
     * A spawn egg. Forge registers items before entity types, so its eggs look the type up lazily; Fabric registers
     * entity types first and can use vanilla's egg.
     */
    Item spawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int background, int highlight, Item.Properties properties);
}
