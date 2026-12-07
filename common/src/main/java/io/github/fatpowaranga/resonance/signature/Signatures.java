package io.github.fatpowaranga.resonance.signature;

import io.github.fatpowaranga.resonance.element.ElementSignature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Where to look up the element signature of anything in the world.
 */
public final class Signatures {
    public static final SignatureMap<Block> BLOCKS = new SignatureMap<>(Registries.BLOCK);
    public static final SignatureMap<Item> ITEMS = new SignatureMap<>(Registries.ITEM);
    public static final SignatureMap<EntityType<?>> ENTITY_TYPES = new SignatureMap<>(Registries.ENTITY_TYPE);
    public static final SignatureMap<Biome> BIOMES = new SignatureMap<>(Registries.BIOME);

    private Signatures() {
    }

    public static List<SignatureMap<?>> all() {
        return List.of(BLOCKS, ITEMS, ENTITY_TYPES, BIOMES);
    }

    /** Called when tags are rebound, so tag-based signatures are worked out again. */
    public static void clearCaches() {
        all().forEach(SignatureMap::clearCache);
    }

    @SuppressWarnings("deprecation")
    public static ElementSignature of(BlockState state) {
        return BLOCKS.get(state.getBlock().builtInRegistryHolder());
    }

    /** An item's own signature, or else the signature of the block it places. */
    @SuppressWarnings("deprecation")
    public static ElementSignature of(ItemStack stack) {
        ElementSignature own = ITEMS.get(stack.getItem().builtInRegistryHolder());
        if (own.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
            return of(blockItem.getBlock().defaultBlockState());
        }
        return own;
    }

    @SuppressWarnings("deprecation")
    public static ElementSignature of(EntityType<?> type) {
        return ENTITY_TYPES.get(type.builtInRegistryHolder());
    }
}
