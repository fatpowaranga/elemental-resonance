package io.github.fatpowaranga.resonance.attunement;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import java.util.EnumSet;
import java.util.Set;

/**
 * A player's attunement to the elements. Attunement is stored as plain advancements
 * ({@code elemental_resonance:attunement/<element>}), so it is saved with the player, shows up in the advancement
 * screen, and a data pack can grant or require it like any other advancement.
 */
public final class PlayerAttunement {
    private PlayerAttunement() {
    }

    public static Identifier advancementId(Element element) {
        return ElementalResonance.id("attunement/" + element.getSerializedName());
    }

    public static boolean isAttuned(ServerPlayer player, Element element) {
        AdvancementHolder advancement = advancement(player, element);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    public static Set<Element> attunements(ServerPlayer player) {
        Set<Element> result = EnumSet.noneOf(Element.class);
        for (Element element : Element.values()) {
            if (isAttuned(player, element)) {
                result.add(element);
            }
        }
        return result;
    }

    /**
     * Attunes the player to an element by completing its advancement.
     *
     * @return true if the player was not attuned before
     */
    public static boolean attune(ServerPlayer player, Element element) {
        AdvancementHolder advancement = advancement(player, element);
        if (advancement == null) {
            ElementalResonance.LOG.warn("No attunement advancement for {}", element.getSerializedName());
            return false;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
        if (progress.isDone()) {
            return false;
        }
        for (String criterion : progress.getRemainingCriteria()) {
            player.getAdvancements().award(advancement, criterion);
        }
        return true;
    }

    private static AdvancementHolder advancement(ServerPlayer player, Element element) {
        return player.level().getServer().getAdvancements().get(advancementId(element));
    }
}
