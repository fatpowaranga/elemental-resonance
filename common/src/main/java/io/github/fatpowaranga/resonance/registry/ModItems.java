package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.item.ResonanceCodexItem;
import io.github.fatpowaranga.resonance.item.TuningForkItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Every item in the mod. Items are created inside the loader's registration window, which is why the fields are
 * filled by {@link #register(Registrar)} rather than at class load.
 */
public final class ModItems {
    public static Item TUNING_FORK;
    public static Item RESONANCE_CODEX;

    private static final List<Item> ALL = new ArrayList<>();

    private ModItems() {
    }

    /** Hands each item to the loader's registry. */
    @FunctionalInterface
    public interface Registrar {
        void register(Identifier id, Item item);
    }

    public static void register(Registrar registrar) {
        TUNING_FORK = create(registrar, "tuning_fork", TuningForkItem::new, new Item.Properties().stacksTo(1));
        RESONANCE_CODEX = create(registrar, "resonance_codex", ResonanceCodexItem::new,
                new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    /** Items in creative tab order. */
    public static List<Item> all() {
        return Collections.unmodifiableList(ALL);
    }

    private static Item create(Registrar registrar, String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        Identifier id = ElementalResonance.id(name);
        Item item = factory.apply(properties.setId(ResourceKey.create(Registries.ITEM, id)));
        registrar.register(id, item);
        ALL.add(item);
        return item;
    }
}
