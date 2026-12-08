package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.block.ElementShrineBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Block entity types.
 */
public final class ModBlockEntities {
    public static BlockEntityType<ElementShrineBlockEntity> ELEMENT_SHRINE;

    private ModBlockEntities() {
    }

    @SuppressWarnings("DataFlowIssue")
    public static void register(Registrar<BlockEntityType<?>> registrar) {
        ELEMENT_SHRINE = BlockEntityType.Builder.of(ElementShrineBlockEntity::new, ModBlocks.EMBER_SHRINE, ModBlocks.FROST_SHRINE)
                .build(null);
        registrar.register(ElementalResonance.id("element_shrine"), ELEMENT_SHRINE);
    }
}
