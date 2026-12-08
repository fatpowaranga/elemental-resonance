package io.github.fatpowaranga.resonance.compat;

import io.github.fatpowaranga.resonance.ElementalResonance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The Resonance Codex is a Patchouli book ({@code data/elemental_resonance/patchouli_books/resonance_codex}). Patchouli
 * owns the item; this builds a stack of it so the mod's own creative tab can show it next to the Tuning Fork.
 */
public final class ResonanceCodex {
    public static final ResourceLocation BOOK = ElementalResonance.id("resonance_codex");
    private static final ResourceLocation GUIDE_BOOK = new ResourceLocation("patchouli", "guide_book");

    private ResonanceCodex() {
    }

    /** A Resonance Codex, or an empty stack if Patchouli is somehow missing. */
    public static ItemStack stack() {
        Item book = BuiltInRegistries.ITEM.get(GUIDE_BOOK);
        if (book == Items.AIR) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(book);
        stack.getOrCreateTag().putString("patchouli:book", BOOK.toString());
        return stack;
    }

    public static boolean is(ItemStack stack) {
        return stack.hasTag() && BOOK.toString().equals(stack.getTag().getString("patchouli:book"));
    }
}
