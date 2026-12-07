package io.github.fatpowaranga.resonance.fabric.gametest;

import io.github.fatpowaranga.resonance.gametest.ResonanceGameTests;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Runs the shared game tests on Fabric. Each method delegates to {@link ResonanceGameTests}, which NeoForge runs too.
 */
public class FabricResonanceGameTests {
    @GameTest
    public void wheelRelations(GameTestHelper helper) {
        ResonanceGameTests.wheelRelations(helper);
    }

    @GameTest
    public void vanillaBlockSignatures(GameTestHelper helper) {
        ResonanceGameTests.vanillaBlockSignatures(helper);
    }

    @GameTest
    public void tagSignatures(GameTestHelper helper) {
        ResonanceGameTests.tagSignatures(helper);
    }

    @GameTest
    public void itemAndEntitySignatures(GameTestHelper helper) {
        ResonanceGameTests.itemAndEntitySignatures(helper);
    }

    @GameTest
    public void tuningForkReadsVanillaBlocks(GameTestHelper helper) {
        ResonanceGameTests.tuningForkReadsVanillaBlocks(helper);
    }

    @GameTest
    public void codexEntriesLoaded(GameTestHelper helper) {
        ResonanceGameTests.codexEntriesLoaded(helper);
    }
}
