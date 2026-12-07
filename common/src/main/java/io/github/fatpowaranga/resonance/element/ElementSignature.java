package io.github.fatpowaranga.resonance.element;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * A small set of element strengths carried by a block, item, entity type or biome, such as Ember 3, Terra 1.
 * In JSON it is a map from element name to strength: {@code {"ember": 3, "terra": 1}}.
 */
public final class ElementSignature {
    public static final int MAX_STRENGTH = 64;
    public static final ElementSignature EMPTY = new ElementSignature(new EnumMap<>(Element.class));
    public static final Codec<ElementSignature> CODEC = Codec.unboundedMap(Element.CODEC, Codec.intRange(1, MAX_STRENGTH))
            .xmap(ElementSignature::of, ElementSignature::strengths);

    private final Map<Element, Integer> strengths;

    private ElementSignature(EnumMap<Element, Integer> strengths) {
        this.strengths = Collections.unmodifiableMap(strengths);
    }

    public static ElementSignature of(Map<Element, Integer> strengths) {
        EnumMap<Element, Integer> copy = new EnumMap<>(Element.class);
        strengths.forEach((element, strength) -> {
            if (strength > 0) {
                copy.put(element, strength);
            }
        });
        return copy.isEmpty() ? EMPTY : new ElementSignature(copy);
    }

    public static ElementSignature of(Element element, int strength) {
        return of(Map.of(element, strength));
    }

    public static ElementSignature of(Element first, int firstStrength, Element second, int secondStrength) {
        return of(Map.of(first, firstStrength, second, secondStrength));
    }

    public Map<Element, Integer> strengths() {
        return strengths;
    }

    public int get(Element element) {
        return strengths.getOrDefault(element, 0);
    }

    public boolean isEmpty() {
        return strengths.isEmpty();
    }

    public int total() {
        int total = 0;
        for (int strength : strengths.values()) {
            total += strength;
        }
        return total;
    }

    /** Sum of both signatures, element by element. */
    public ElementSignature plus(ElementSignature other) {
        if (other.isEmpty()) {
            return this;
        }
        if (isEmpty()) {
            return other;
        }
        EnumMap<Element, Integer> sum = new EnumMap<>(strengths);
        other.strengths.forEach((element, strength) -> sum.merge(element, strength, Integer::sum));
        return new ElementSignature(sum);
    }

    /** The strongest of both signatures, element by element. Used to merge several matching tags. */
    public ElementSignature max(ElementSignature other) {
        if (other.isEmpty()) {
            return this;
        }
        if (isEmpty()) {
            return other;
        }
        EnumMap<Element, Integer> result = new EnumMap<>(strengths);
        other.strengths.forEach((element, strength) -> result.merge(element, strength, Math::max));
        return new ElementSignature(result);
    }

    /** The strongest element; ties go to the element that comes first on the wheel. */
    public Optional<Element> dominant() {
        Element best = null;
        int bestStrength = 0;
        for (Map.Entry<Element, Integer> entry : strengths.entrySet()) {
            if (entry.getValue() > bestStrength) {
                best = entry.getKey();
                bestStrength = entry.getValue();
            }
        }
        return Optional.ofNullable(best);
    }

    /**
     * Harmony score: for every pair of harmonizing elements, the weaker of the two strengths.
     */
    public int harmony() {
        return pairScore(Relation.HARMONY);
    }

    /**
     * Clash score: for every pair of clashing elements, the weaker of the two strengths. This is what will feed
     * Instability in Phase 2.
     */
    public int clash() {
        return pairScore(Relation.CLASH);
    }

    private int pairScore(Relation relation) {
        Element[] elements = strengths.keySet().toArray(new Element[0]);
        int score = 0;
        for (int i = 0; i < elements.length; i++) {
            for (int j = i + 1; j < elements.length; j++) {
                if (elements[i].relationTo(elements[j]) == relation) {
                    score += Math.min(strengths.get(elements[i]), strengths.get(elements[j]));
                }
            }
        }
        return score;
    }

    /** "Ember 3 · Terra 1" with each element in its colour, or "none". */
    public MutableComponent describe() {
        if (isEmpty()) {
            return Component.translatable("signature.elemental_resonance.none");
        }
        MutableComponent text = Component.empty();
        boolean first = true;
        for (Map.Entry<Element, Integer> entry : strengths.entrySet()) {
            if (!first) {
                text.append(Component.literal(" · "));
            }
            text.append(entry.getKey().displayName().append(" " + entry.getValue()));
            first = false;
        }
        return text;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ElementSignature other && strengths.equals(other.strengths);
    }

    @Override
    public int hashCode() {
        return strengths.hashCode();
    }

    @Override
    public String toString() {
        return "ElementSignature" + strengths;
    }
}
