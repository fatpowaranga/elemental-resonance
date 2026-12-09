package io.github.fatpowaranga.resonance.forge;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.gametest.ResonanceTestFunctions;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.Collection;

/** The shared game tests, marked for Forge's game test loader. */
@GameTestHolder(ElementalResonance.MOD_ID)
public class ForgeGameTests {
    public ForgeGameTests() {
    }

    @GameTestGenerator
    public Collection<TestFunction> generate() {
        return new ResonanceTestFunctions().generate();
    }
}
