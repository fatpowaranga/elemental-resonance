package io.github.fatpowaranga.resonance.neoforge;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.gametest.ResonanceGameTests;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/**
 * Registers the shared game tests on NeoForge. Fabric registers the same tests through its own annotation.
 */
final class NeoForgeGameTests {
    private static final int MAX_TICKS = 100;

    private NeoForgeGameTests() {
    }

    static void register(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(ElementalResonance.id("default"));
        ResonanceGameTests.TESTS.keySet().forEach(name -> event.registerTest(
                ElementalResonance.id(name),
                new FunctionGameTestInstance(
                        ResourceKey.create(Registries.TEST_FUNCTION, ElementalResonance.id(name)),
                        new TestData<>(environment, Level.OVERWORLD, ElementalResonance.id("gametest/empty"),
                                MAX_TICKS, 0, true, Rotation.NONE, false, 1, 1, false, 1))));
    }
}
