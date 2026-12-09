package io.github.fatpowaranga.resonance.village;

import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.element.Relation;

import java.util.Set;

/**
 * How a village prices its offerings for one player. Harmony with the village's element makes things cheaper,
 * clash makes them dearer, and a village won't deal with a clashing stranger at all until they have earned some
 * Kinship. Kinship itself takes a little more off at each tier.
 */
public final class KinPricing {
    private KinPricing() {
    }

    public enum Stance {
        /** Attuned to the village's own element. */
        KINDRED(0.6),
        /** Attuned to a neighbour of the village's element. */
        HARMONIOUS(0.8),
        NEUTRAL(1.0),
        /** Attuned to the opposite element, and not to the village's own. */
        CLASHING(1.5);

        public final double multiplier;

        Stance(double multiplier) {
            this.multiplier = multiplier;
        }
    }

    public static Stance stance(Element village, Set<Element> attunements) {
        if (attunements.contains(village)) {
            return Stance.KINDRED;
        }
        boolean harmony = false;
        boolean clash = false;
        for (Element element : attunements) {
            Relation relation = village.relationTo(element);
            harmony |= relation == Relation.HARMONY;
            clash |= relation == Relation.CLASH;
        }
        return clash ? Stance.CLASHING : harmony ? Stance.HARMONIOUS : Stance.NEUTRAL;
    }

    /** A clashing stranger is turned away; once Known, they may trade (at a price). */
    public static boolean refuses(Stance stance, int kinshipTier) {
        return stance == Stance.CLASHING && kinshipTier == 0;
    }

    public static int price(int base, Stance stance, int kinshipTier) {
        double scaled = base * stance.multiplier * (1.0 - 0.05 * kinshipTier);
        return Math.max(1, (int) Math.ceil(scaled - 1e-9));
    }
}
