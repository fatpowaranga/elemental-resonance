package io.github.fatpowaranga.resonance.world.dungeon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;

/**
 * An element dungeon: a sprawling complex of rooms dug in under an element land, grown fresh for each one the way
 * a nether fortress or stronghold is. The entrance is a ruined gatehouse on the surface over a shaft down; the
 * deepest room is the Heart, with the best chest and its keeper.
 * <ul>
 *     <li>Ember: the <b>Cinder Foundry</b>, blackstone halls of forges, lava crucibles and storerooms.</li>
 *     <li>Frost: the <b>Frozen Archive</b>, ice and calcite halls of bookshelves and powder-snow traps.</li>
 * </ul>
 * <pre>{@code
 * { "type": "elemental_resonance:element_dungeon", "element": "ember", "biomes": "...", "step": "underground_structures" }
 * }</pre>
 */
public class ElementDungeonStructure extends Structure {
    public static final Codec<ElementDungeonStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            settingsCodec(instance),
            Element.CODEC.fieldOf("element").forGetter(structure -> structure.element)
    ).apply(instance, ElementDungeonStructure::new));

    /** How far below the surface the dungeon's floor lies. */
    public static final int DEPTH = 22;
    private static final int GRID_RADIUS = 3;

    private final Element element;

    public ElementDungeonStructure(StructureSettings settings, Element element) {
        super(settings);
        this.element = element;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        int surface = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        int floorY = Math.max(surface - DEPTH, context.heightAccessor().getMinBuildHeight() + 12);
        if (surface - floorY < DungeonRoomPiece.HEIGHT + 2) {
            return Optional.empty();
        }
        // The biome is checked here at the surface, where the element land is, not down in the caves.
        return Optional.of(new GenerationStub(new BlockPos(x, surface, z),
                builder -> addPieces(builder, element, context.random(), x, floorY, z, surface - 1)));
    }

    /** Lays out the dungeon with its entrance cell centred on (x, z). Public so tests can build one directly. */
    public static void addPieces(StructurePiecesBuilder builder, Element element, RandomSource random, int x, int floorY, int z, int surfaceY) {
        DungeonLayout layout = DungeonLayout.generate(random, GRID_RADIUS, 10 + random.nextInt(7));
        int originX = x - DungeonRoomPiece.SIZE / 2;
        int originZ = z - DungeonRoomPiece.SIZE / 2;
        for (DungeonLayout.Cell cell : layout.cells()) {
            builder.addPiece(new DungeonRoomPiece(element, cell.kind, cell.doors,
                    originX + cell.x * DungeonRoomPiece.SIZE, floorY, originZ + cell.z * DungeonRoomPiece.SIZE, surfaceY, random.nextLong()));
        }
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.ELEMENT_DUNGEON;
    }
}
