package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.compat.ResonanceCodex;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.platform.Services;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/**
 * The mod's own creative tabs. Nothing is added to vanilla tabs, so every Elemental Resonance item is in one place
 * and grouped by what it is for.
 */
public final class ModCreativeTabs {
    /** The tabs, in the order they appear. */
    public enum Tab {
        /** Tools, the Codex (a Patchouli book) and devices such as the Attunement Bench. */
        TOOLS("tools", () -> new ItemStack(ModItems.TUNING_FORK)),
        /** Resonite, shards and creature drops: things you craft with. */
        MATERIALS("materials", () -> new ItemStack(ModItems.shard(Element.EMBER))),
        /** Ores, natural blocks, shrines and spawn eggs. */
        WORLD("world", () -> new ItemStack(ModItems.RESONITE_ORE));

        private final String name;
        private final Supplier<ItemStack> icon;

        Tab(String name, Supplier<ItemStack> icon) {
            this.name = name;
            this.icon = icon;
        }

        public String id() {
            return name;
        }

        public String translationKey() {
            return "itemGroup.elemental_resonance." + name;
        }
    }

    private ModCreativeTabs() {
    }

    public static void register(Registrar<CreativeModeTab> registrar) {
        for (Tab tab : Tab.values()) {
            CreativeModeTab creativeTab = Services.PLATFORM.creativeTabBuilder()
                    .title(Component.translatable(tab.translationKey()))
                    .icon(tab.icon)
                    .displayItems((parameters, output) -> {
                        if (tab == Tab.TOOLS) {
                            output.accept(ResonanceCodex.stack());
                        }
                        ModItems.inTab(tab).forEach(output::accept);
                    })
                    .build();
            registrar.register(ElementalResonance.id(tab.id()), creativeTab);
        }
    }
}
