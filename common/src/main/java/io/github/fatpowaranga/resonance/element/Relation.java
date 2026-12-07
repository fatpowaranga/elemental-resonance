package io.github.fatpowaranga.resonance.element;

/**
 * How two elements behave together.
 */
public enum Relation {
    /** The same element. Stacks without bonus or penalty. */
    SAME,
    /** Neighbours on the wheel, or anything with Aether. Efficient and stable. */
    HARMONY,
    /** Two steps apart on the wheel. Nothing special. */
    NEUTRAL,
    /** Opposites on the wheel. Faster and stronger, but builds Instability. */
    CLASH
}
