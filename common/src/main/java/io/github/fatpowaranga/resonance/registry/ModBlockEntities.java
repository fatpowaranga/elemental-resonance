package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.block.ElementShrineBlockEntity;
import io.github.fatpowaranga.resonance.platform.Services;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Block entity types.
 */
public final class ModBlockEntities {
    public static BlockEntityType<ElementShrineBlockEntity> ELEMENT_SHRINE;

    private ModBlockEntities() {
    }

    public static void register(Registrar<BlockEntityType<?>> registrar) {
        ELEMENT_SHRINE = Services.PLATFORM.blockEntityType(ElementShrineBlockEntity::new, ModBlocks.EMBER_SHRINE, ModBlocks.FROST_SHRINE);
        registrar.register(ElementalResonance.id("element_shrine"), ELEMENT_SHRINE);
    }
}
