package io.github.fatpowaranga.resonance.fabric.gametest;

import io.github.fatpowaranga.resonance.gametest.Phase1GameTests;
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

    @GameTest
    public void creativeTabsHoldEveryItem(GameTestHelper helper) {
        Phase1GameTests.creativeTabsHoldEveryItem(helper);
    }

    @GameTest
    public void shardsCarryTheirElement(GameTestHelper helper) {
        Phase1GameTests.shardsCarryTheirElement(helper);
    }

    @GameTest
    public void biomesAndFeaturesLoaded(GameTestHelper helper) {
        Phase1GameTests.biomesAndFeaturesLoaded(helper);
    }

    @GameTest
    public void biomesPlacedInOverworld(GameTestHelper helper) {
        Phase1GameTests.biomesPlacedInOverworld(helper);
    }

    @GameTest
    public void attunementRecipesLoaded(GameTestHelper helper) {
        Phase1GameTests.attunementRecipesLoaded(helper);
    }

    @GameTest
    public void benchAttunesToTheField(GameTestHelper helper) {
        Phase1GameTests.benchAttunesToTheField(helper);
    }

    @GameTest
    public void clashBuildsInstabilityUntilBacklash(GameTestHelper helper) {
        Phase1GameTests.clashBuildsInstabilityUntilBacklash(helper);
    }

    @GameTest
    public void creaturesSpawn(GameTestHelper helper) {
        Phase1GameTests.creaturesSpawn(helper);
    }

    @GameTest
    public void frostfleeceShearsIntoRimewool(GameTestHelper helper) {
        Phase1GameTests.frostfleeceShearsIntoRimewool(helper);
    }

    @GameTest
    public void tortoiseShedsCinderScales(GameTestHelper helper) {
        Phase1GameTests.tortoiseShedsCinderScales(helper);
    }

    @GameTest(maxTicks = 100)
    public void shrineTrialAttunesPlayer(GameTestHelper helper) {
        Phase1GameTests.shrineTrialAttunesPlayer(helper);
    }
}
