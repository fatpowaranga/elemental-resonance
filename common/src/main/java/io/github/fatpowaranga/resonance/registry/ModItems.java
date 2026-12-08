package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.item.TuningForkItem;
import io.github.fatpowaranga.resonance.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import io.github.fatpowaranga.resonance.item.LodestarItem;
import io.github.fatpowaranga.resonance.world.ModBiomes;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Every item in the mod. Items are created inside the loader's registration window, which is why the fields are
 * filled by {@link #register(Registrar)} rather than at class load. Each item names the creative tab it belongs to.
 * The Resonance Codex is a Patchouli book, so it is not registered here.
 */
public final class ModItems {
    public static Item TUNING_FORK;
    public static Item ATTUNEMENT_BENCH;

    public static Item RAW_RESONITE;
    /** One shard per primal element. */
    public static final Map<Element, Item> SHARDS = new EnumMap<>(Element.class);
    public static Item CINDER_SCALE;
    public static Item SLAG_CORE;
    public static Item RIME_FANG;
    public static Item EMBER_HEARTSTONE;
    public static Item FROST_HEARTSTONE;
    public static Item EMBER_LODESTAR;
    public static Item FROST_LODESTAR;

    public static Item RESONITE_ORE;
    public static Item DEEPSLATE_RESONITE_ORE;
    public static Item RIMEWOOL;
    public static Item CINDER_ASH;
    public static Item SMOULDERING_VENT;
    public static Item EMBERBLOOM;
    public static Item RIMEGLASS;
    public static Item RIMEGLASS_CLUSTER;
    public static Item FROSTBELL;
    public static Item EMBER_SHRINE;
    public static Item FROST_SHRINE;

    public static Item KILNBACK_TORTOISE_SPAWN_EGG;
    public static Item FROSTFLEECE_SPAWN_EGG;
    public static Item SLAG_CRAWLER_SPAWN_EGG;
    public static Item RIME_STALKER_SPAWN_EGG;
    public static Item EMBERKIN_SPAWN_EGG;
    public static Item RIMEKIN_SPAWN_EGG;
    public static Item EMBER_BOUNTY_BOARD;
    public static Item FROST_BOUNTY_BOARD;

    private static final Map<ModCreativeTabs.Tab, List<Item>> BY_TAB = new EnumMap<>(ModCreativeTabs.Tab.class);
    private static final List<Item> ALL = new ArrayList<>();

    private ModItems() {
    }

    /** Runs after blocks are registered, so block items can point at them. */
    public static void register(Registrar<Item> registrar) {
        // Tools and devices
        TUNING_FORK = create(registrar, ModCreativeTabs.Tab.TOOLS, "tuning_fork", new TuningForkItem(new Item.Properties().stacksTo(1)));
        EMBER_LODESTAR = create(registrar, ModCreativeTabs.Tab.TOOLS, "ember_lodestar", new LodestarItem(ModBiomes.CINDER_STEPPES, Element.EMBER,
                new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
        FROST_LODESTAR = create(registrar, ModCreativeTabs.Tab.TOOLS, "frost_lodestar", new LodestarItem(ModBiomes.RIMEGLASS_FIELDS, Element.FROST,
                new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
        ATTUNEMENT_BENCH = block(registrar, ModCreativeTabs.Tab.TOOLS, ModBlocks.ATTUNEMENT_BENCH, new Item.Properties());

        // Materials
        RAW_RESONITE = create(registrar, ModCreativeTabs.Tab.MATERIALS, "raw_resonite", new Item(new Item.Properties()));
        for (Element element : Element.values()) {
            if (element.isPrimal()) {
                SHARDS.put(element, create(registrar, ModCreativeTabs.Tab.MATERIALS, element.getSerializedName() + "_shard",
                        new Item(new Item.Properties())));
            }
        }
        CINDER_SCALE = create(registrar, ModCreativeTabs.Tab.MATERIALS, "cinder_scale", new Item(new Item.Properties().fireResistant()));
        SLAG_CORE = create(registrar, ModCreativeTabs.Tab.MATERIALS, "slag_core", new Item(new Item.Properties().fireResistant()));
        RIME_FANG = create(registrar, ModCreativeTabs.Tab.MATERIALS, "rime_fang", new Item(new Item.Properties()));
        // Found only in waystone and ruin chests: the rare part of a Lodestar.
        EMBER_HEARTSTONE = create(registrar, ModCreativeTabs.Tab.MATERIALS, "ember_heartstone",
                new Item(new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant()));
        FROST_HEARTSTONE = create(registrar, ModCreativeTabs.Tab.MATERIALS, "frost_heartstone",
                new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // World: natural blocks, shrines and creatures
        RESONITE_ORE = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.RESONITE_ORE, new Item.Properties());
        DEEPSLATE_RESONITE_ORE = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.DEEPSLATE_RESONITE_ORE, new Item.Properties());
        CINDER_ASH = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.CINDER_ASH, new Item.Properties());
        SMOULDERING_VENT = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.SMOULDERING_VENT, new Item.Properties());
        EMBERBLOOM = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.EMBERBLOOM, new Item.Properties());
        RIMEGLASS = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.RIMEGLASS, new Item.Properties());
        RIMEGLASS_CLUSTER = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.RIMEGLASS_CLUSTER, new Item.Properties());
        FROSTBELL = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.FROSTBELL, new Item.Properties());
        RIMEWOOL = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.RIMEWOOL, new Item.Properties());
        EMBER_SHRINE = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.EMBER_SHRINE, new Item.Properties().rarity(Rarity.RARE));
        FROST_SHRINE = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.FROST_SHRINE, new Item.Properties().rarity(Rarity.RARE));
        KILNBACK_TORTOISE_SPAWN_EGG = spawnEgg(registrar, "kilnback_tortoise_spawn_egg", () -> ModEntities.KILNBACK_TORTOISE, 0x3B2A22, 0xFF6A1A);
        FROSTFLEECE_SPAWN_EGG = spawnEgg(registrar, "frostfleece_spawn_egg", () -> ModEntities.FROSTFLEECE, 0xE8F6FF, 0x7FC8E8);
        SLAG_CRAWLER_SPAWN_EGG = spawnEgg(registrar, "slag_crawler_spawn_egg", () -> ModEntities.SLAG_CRAWLER, 0x2B2B2B, 0xFF8C1A);
        RIME_STALKER_SPAWN_EGG = spawnEgg(registrar, "rime_stalker_spawn_egg", () -> ModEntities.RIME_STALKER, 0x9FE3FF, 0x2E5C7A);
        EMBERKIN_SPAWN_EGG = spawnEgg(registrar, "emberkin_spawn_egg", () -> ModEntities.EMBERKIN, 0x5A2E1E, 0xFFB050);
        RIMEKIN_SPAWN_EGG = spawnEgg(registrar, "rimekin_spawn_egg", () -> ModEntities.RIMEKIN, 0xDDEEF6, 0x3D7FA8);
        EMBER_BOUNTY_BOARD = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.EMBER_BOUNTY_BOARD, new Item.Properties());
        FROST_BOUNTY_BOARD = block(registrar, ModCreativeTabs.Tab.WORLD, ModBlocks.FROST_BOUNTY_BOARD, new Item.Properties());
    }

    public static Item shard(Element element) {
        return SHARDS.get(element);
    }

    /** The shard's element, or null if the item is not a shard. */
    public static Element shardElement(Item item) {
        for (Map.Entry<Element, Item> entry : SHARDS.entrySet()) {
            if (entry.getValue() == item) {
                return entry.getKey();
            }
        }
        return null;
    }

    /** Every item, in registration order. */
    public static List<Item> all() {
        return Collections.unmodifiableList(ALL);
    }

    /** The items of one creative tab, in display order. */
    public static List<Item> inTab(ModCreativeTabs.Tab tab) {
        return Collections.unmodifiableList(BY_TAB.getOrDefault(tab, List.of()));
    }

    private static Item block(Registrar<Item> registrar, ModCreativeTabs.Tab tab, Block block, Item.Properties properties) {
        return create(registrar, tab, BuiltInRegistries.BLOCK.getKey(block).getPath(), new BlockItem(block, properties));
    }

    private static Item spawnEgg(Registrar<Item> registrar, String name, Supplier<? extends EntityType<? extends Mob>> type,
                                 int background, int highlight) {
        return create(registrar, ModCreativeTabs.Tab.WORLD, name,
                Services.PLATFORM.spawnEgg(type, background, highlight, new Item.Properties()));
    }

    private static Item create(Registrar<Item> registrar, ModCreativeTabs.Tab tab, String name, Item item) {
        registrar.register(ElementalResonance.id(name), item);
        ALL.add(item);
        BY_TAB.computeIfAbsent(tab, t -> new ArrayList<>()).add(item);
        return item;
    }
}
