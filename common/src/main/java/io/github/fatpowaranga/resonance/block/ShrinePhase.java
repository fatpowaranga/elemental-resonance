package io.github.fatpowaranga.resonance.block;

import net.minecraft.util.StringRepresentable;

/** Where an Element Shrine is in its trial. */
public enum ShrinePhase implements StringRepresentable {
    /** Waiting for an offering. */
    DORMANT("dormant"),
    /** Guardians are out; defeat them all. */
    TRIAL("trial"),
    /** Someone passed the trial here. Players who are not attuned yet can still take it. */
    CLEARED("cleared");

    private final String name;

    ShrinePhase(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
