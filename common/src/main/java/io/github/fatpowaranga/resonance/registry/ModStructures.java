package io.github.fatpowaranga.resonance.registry;

import io.github.fatpowaranga.resonance.world.FeatureStructure;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.world.dungeon.DungeonRoomPiece;
import io.github.fatpowaranga.resonance.world.dungeon.ElementDungeonStructure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * Structure types and their piece types. The structures themselves, where they go and how far apart, are data
 * ({@code worldgen/structure} and {@code worldgen/structure_set}).
 */
public final class ModStructures {
    public static final StructureType<ElementDungeonStructure> ELEMENT_DUNGEON = () -> ElementDungeonStructure.CODEC;
    public static final StructurePieceType DUNGEON_ROOM = (context, tag) -> new DungeonRoomPiece(tag);
    public static final StructureType<FeatureStructure> FEATURE_STRUCTURE = () -> FeatureStructure.CODEC;
    public static final StructurePieceType FEATURE_PIECE = (context, tag) -> new FeatureStructure.Piece(tag);

    private ModStructures() {
    }

    public static void registerTypes(Registrar<StructureType<?>> registrar) {
        registrar.register(ElementalResonance.id("element_dungeon"), ELEMENT_DUNGEON);
        registrar.register(ElementalResonance.id("feature_structure"), FEATURE_STRUCTURE);
    }

    public static void registerPieces(Registrar<StructurePieceType> registrar) {
        registrar.register(ElementalResonance.id("dungeon_room"), DUNGEON_ROOM);
        registrar.register(ElementalResonance.id("feature_piece"), FEATURE_PIECE);
    }
}
