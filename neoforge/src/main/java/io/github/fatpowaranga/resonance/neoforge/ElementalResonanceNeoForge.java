package io.github.fatpowaranga.resonance.neoforge;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.data.CodexProvider;
import io.github.fatpowaranga.resonance.data.SignatureProvider;
import io.github.fatpowaranga.resonance.gametest.ResonanceGameTests;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.signature.Signatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(ElementalResonance.MOD_ID)
public class ElementalResonanceNeoForge {
    public ElementalResonanceNeoForge(IEventBus modBus) {
        ElementalResonance.init();

        modBus.addListener(ElementalResonanceNeoForge::register);
        modBus.addListener(ElementalResonanceNeoForge::buildCreativeTabs);
        modBus.addListener(ElementalResonanceNeoForge::gatherData);
        modBus.addListener(RegisterGameTestsEvent.class, NeoForgeGameTests::register);

        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class,
                event -> ElementalResonance.serverReloadListeners().forEach(event::addListener));
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, event -> Signatures.clearCaches());
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> ModItems.register(helper::register));
        event.register(Registries.TEST_FUNCTION, helper ->
                ResonanceGameTests.TESTS.forEach((name, test) -> helper.register(ElementalResonance.id(name), test)));
    }

    private static void buildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            ModItems.all().forEach(event::accept);
        }
    }

    private static void gatherData(GatherDataEvent.Server event) {
        event.createProvider(SignatureProvider::new);
        event.createProvider(CodexProvider::new);
    }
}
