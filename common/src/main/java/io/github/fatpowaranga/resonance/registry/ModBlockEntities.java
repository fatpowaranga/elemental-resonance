package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.block.ElementShrineBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

/**
 * Block entity types.
 */
public final class ModBlockEntities {
    public static BlockEntityType<ElementShrineBlockEntity> ELEMENT_SHRINE;

    private ModBlockEntities() {
    }

    public static void register(Registrar<BlockEntityType<?>> registrar) {
        ELEMENT_SHRINE = new BlockEntityType<>(ElementShrineBlockEntity::new, Set.of(ModBlocks.EMBER_SHRINE, ModBlocks.FROST_SHRINE));
        registrar.register(ElementalResonance.id("element_shrine"), ELEMENT_SHRINE);
    }
}
