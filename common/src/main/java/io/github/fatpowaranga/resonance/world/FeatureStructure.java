package io.github.fatpowaranga.resonance.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.fatpowaranga.resonance.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.Optional;

/**
 * A structure that builds one of the mod's code-built features (a Waystone, a ruin, a landmark, a village).
 * <p>
 * Placed as a feature, a build like this can only be made rare with a per-chunk chance, which still leaves clumps of
 * them wherever the dice fall well, and a big biome full of them. As a structure it goes through a structure set
 * instead, like vanilla's temples and YUNG's structures: one at most per grid cell of {@code spacing} chunks, never
 * closer than {@code separation}. It also gets {@code /locate structure} and the usual structure tags for free.
 * <pre>{@code
 * { "type": "elemental_resonance:feature_structure", "feature": "elemental_resonance:ember_waystone", "size": 16,
 *   "biomes": "#elemental_resonance:has_structure/ember_waystone", "step": "surface_structures", ... }
 * }</pre>
 */
public class FeatureStructure extends Structure {
    public static final Codec<FeatureStructure> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            settingsCodec(instance),
            ConfiguredFeature.CODEC.fieldOf("feature").forGetter(structure -> structure.feature),
            Codec.intRange(1, 30).optionalFieldOf("size", 16).forGetter(structure -> structure.size)
    ).apply(instance, FeatureStructure::new));

    private final Holder<ConfiguredFeature<?, ?>> feature;
    private final int size;

    public FeatureStructure(StructureSettings settings, Holder<ConfiguredFeature<?, ?>> feature, int size) {
        super(settings);
        this.feature = feature;
        this.size = size;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Optional<ResourceLocation> id = feature.unwrapKey().map(key -> key.location());
        if (id.isEmpty()) {
            return Optional.empty();
        }
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        int surface = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(), context.randomState());
        BlockPos pos = new BlockPos(x, surface, z);
        return Optional.of(new GenerationStub(pos, builder -> builder.addPiece(new Piece(id.get(), pos, size))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.FEATURE_STRUCTURE;
    }

    /** The one piece: builds the feature when the chunk holding its centre is decorated. */
    public static class Piece extends StructurePiece {
        private final ResourceLocation feature;
        private final int centreX;
        private final int centreZ;

        Piece(ResourceLocation feature, BlockPos centre, int size) {
            super(ModStructures.FEATURE_PIECE, 0, new BoundingBox(centre.getX() - size, centre.getY() - 16, centre.getZ() - size,
                    centre.getX() + size, centre.getY() + 40, centre.getZ() + size));
            this.feature = feature;
            this.centreX = centre.getX();
            this.centreZ = centre.getZ();
        }

        public Piece(CompoundTag tag) {
            super(ModStructures.FEATURE_PIECE, tag);
            this.feature = new ResourceLocation(tag.getString("Feature"));
            this.centreX = tag.getInt("CX");
            this.centreZ = tag.getInt("CZ");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            tag.putString("Feature", feature.toString());
            tag.putInt("CX", centreX);
            tag.putInt("CZ", centreZ);
        }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                                BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
            // Like a feature, the build may reach into the neighbouring chunks, so it runs once, from its own chunk.
            if (chunkPos.x != (centreX >> 4) || chunkPos.z != (centreZ >> 4)) {
                return;
            }
            ConfiguredFeature<?, ?> configured = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(feature);
            if (configured == null) {
                return;
            }
            BlockPos origin = new BlockPos(centreX, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, centreX, centreZ), centreZ);
            configured.place(level, generator, RandomSource.create(level.getSeed() ^ origin.asLong() * 31L), origin);
        }
    }
}
