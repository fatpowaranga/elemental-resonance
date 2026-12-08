package io.github.fatpowaranga.resonance.element;

import com.mojang.serialization.Codec;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.StringRepresentable;
import org.joml.Vector3f;

/**
 * The element registry. Six primal elements sit on a wheel in this order, and Aether sits outside it.
 * <ul>
 *     <li>Neighbours on the wheel harmonize (Ember and Terra).</li>
 *     <li>Elements two steps apart are neutral (Ember and Tide).</li>
 *     <li>Opposites clash (Ember and Frost, Terra and Gale, Tide and Volt).</li>
 *     <li>Aether harmonizes with everything.</li>
 * </ul>
 * The set is fixed in code because the wheel geometry is the core rule of the mod; what carries an element is data.
 */
public enum Element implements StringRepresentable {
    EMBER("ember", 0, 0xFF6A1A),
    TERRA("terra", 1, 0x9C7A3C),
    TIDE("tide", 2, 0x2E86DE),
    FROST("frost", 3, 0x9FE3FF),
    GALE("gale", 4, 0xC8F7D8),
    VOLT("volt", 5, 0xF7E03C),
    AETHER("aether", -1, 0xC59BFF);

    public static final int WHEEL_SIZE = 6;
    public static final Codec<Element> CODEC = StringRepresentable.fromEnum(Element::values);

    private final String name;
    private final int wheelPosition;
    private final int color;

    Element(String name, int wheelPosition, int color) {
        this.name = name;
        this.wheelPosition = wheelPosition;
        this.color = color;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** Position on the wheel, 0 to 5, or -1 for Aether. */
    public int wheelPosition() {
        return wheelPosition;
    }

    public boolean isPrimal() {
        return wheelPosition >= 0;
    }

    /** RGB colour used for text and, later, particles and glass tint. */
    public int color() {
        return color;
    }

    /** Coloured dust particles in this element's colour. */
    public DustParticleOptions dust(float scale) {
        return new DustParticleOptions(new Vector3f(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F,
                (color & 0xFF) / 255.0F), scale);
    }

    public String translationKey() {
        return "element.elemental_resonance." + name;
    }

    public MutableComponent displayName() {
        return Component.translatable(translationKey()).withStyle(style -> style.withColor(TextColor.fromRgb(color)));
    }

    /** How this element and another behave when they meet. */
    public Relation relationTo(Element other) {
        if (this == other) {
            return Relation.SAME;
        }
        if (this == AETHER || other == AETHER) {
            return Relation.HARMONY;
        }
        int distance = Math.abs(wheelPosition - other.wheelPosition);
        distance = Math.min(distance, WHEEL_SIZE - distance);
        return switch (distance) {
            case 1 -> Relation.HARMONY;
            case 3 -> Relation.CLASH;
            default -> Relation.NEUTRAL;
        };
    }

    /** The element directly across the wheel, or null for Aether. */
    public Element opposite() {
        if (!isPrimal()) {
            return null;
        }
        int target = (wheelPosition + WHEEL_SIZE / 2) % WHEEL_SIZE;
        for (Element element : values()) {
            if (element.wheelPosition == target) {
                return element;
            }
        }
        throw new IllegalStateException("Wheel has no element at " + target);
    }
}
