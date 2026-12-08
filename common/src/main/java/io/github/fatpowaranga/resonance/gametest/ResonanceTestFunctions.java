package io.github.fatpowaranga.resonance.gametest;

import io.github.fatpowaranga.resonance.ElementalResonance;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Turns {@link ResonanceGameTests#TESTS} into vanilla test functions. Fabric points its {@code fabric-gametest}
 * entrypoint at this class; Forge registers a subclass that carries Forge's {@code @GameTestHolder}.
 * <p>
 * Every test runs in {@code data/elemental_resonance/structures/gametest/empty.nbt}, an empty 16x16x16 box.
 */
public class ResonanceTestFunctions {
    public static final String BATCH = ElementalResonance.MOD_ID;
    public static final String STRUCTURE = ElementalResonance.MOD_ID + ":gametest/empty";
    public static final int MAX_TICKS = 100;

    public ResonanceTestFunctions() {
    }

    @GameTestGenerator
    public Collection<TestFunction> generate() {
        List<TestFunction> functions = new ArrayList<>();
        ResonanceGameTests.TESTS.forEach((name, test) ->
                functions.add(new TestFunction(BATCH, ElementalResonance.MOD_ID + "." + name, STRUCTURE, MAX_TICKS, 0L, true, test)));
        return functions;
    }
}
