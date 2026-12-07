package io.github.fatpowaranga.resonance.fabric;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.signature.Signatures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTabs;

public class ElementalResonanceFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ElementalResonance.init();

        ModItems.register((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));

        ResourceLoader serverData = ResourceLoader.get(PackType.SERVER_DATA);
        ElementalResonance.serverReloadListeners().forEach(serverData::registerReloadListener);
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> Signatures.clearCaches());

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> ModItems.all().forEach(output::accept));
    }
}
