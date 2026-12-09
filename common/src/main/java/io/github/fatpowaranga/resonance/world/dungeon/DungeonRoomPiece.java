package io.github.fatpowaranga.resonance.world.dungeon;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.registry.ModBlocks;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.ChunkPos;

/**
 * One cell of an element dungeon: an 11 x 11 room, 8 blocks tall, with doorways to its neighbours. Cells are drawn
 * one chunk at a time, so every random choice comes from the piece's own seed and the whole cell is walked in the
 * same order each time; only the blocks inside the chunk being generated are written.
 */
public class DungeonRoomPiece extends StructurePiece {
    public static final int SIZE = 11;
    public static final int HEIGHT = 8;
    private static final int MID = SIZE / 2;

    private final Element element;
    private final DungeonLayout.Kind kind;
    private final int doors;
    private final int floorY;
    private final int surfaceY;
    private final long seed;

    public DungeonRoomPiece(Element element, DungeonLayout.Kind kind, int doors, int minX, int floorY, int minZ, int surfaceY, long seed) {
        super(ModStructures.DUNGEON_ROOM, 0, box(kind, minX, floorY, minZ, surfaceY));
        this.element = element;
        this.kind = kind;
        this.doors = doors;
        this.floorY = floorY;
        this.surfaceY = surfaceY;
        this.seed = seed;
    }

    public DungeonRoomPiece(CompoundTag tag) {
        super(ModStructures.DUNGEON_ROOM, tag);
        this.element = Element.valueOf(tag.getString("Element"));
        this.kind = DungeonLayout.Kind.valueOf(tag.getString("Kind"));
        this.doors = tag.getInt("Doors");
        this.floorY = tag.getInt("FloorY");
        this.surfaceY = tag.getInt("SurfaceY");
        this.seed = tag.getLong("Seed");
    }

    private static BoundingBox box(DungeonLayout.Kind kind, int minX, int floorY, int minZ, int surfaceY) {
        int top = kind == DungeonLayout.Kind.ENTRANCE ? Math.max(floorY + HEIGHT - 1, surfaceY + 6) : floorY + HEIGHT - 1;
        return new BoundingBox(minX, floorY, minZ, minX + SIZE - 1, top, minZ + SIZE - 1);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("Element", element.name());
        tag.putString("Kind", kind.name());
        tag.putInt("Doors", doors);
        tag.putInt("FloorY", floorY);
        tag.putInt("SurfaceY", surfaceY);
        tag.putLong("Seed", seed);
    }

    public DungeonLayout.Kind kind() {
        return kind;
    }

    public static ResourceLocation lootTable(Element element, boolean heart) {
        String name = element == Element.FROST ? "frozen_archive" : "cinder_foundry";
        return ElementalResonance.id("chests/" + name + (heart ? "_heart" : ""));
    }

    // ------------------------------------------------------------------ palette

    private boolean frost() {
        return element == Element.FROST;
    }

    private BlockState wall(RandomSource r) {
        int roll = r.nextInt(10);
        if (frost()) {
            return roll < 5 ? Blocks.PACKED_ICE.defaultBlockState() : roll < 8 ? Blocks.CALCITE.defaultBlockState() : Blocks.POLISHED_DIORITE.defaultBlockState();
        }
        return roll < 6 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
                : roll < 8 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.BRICKS.defaultBlockState();
    }

    private BlockState floor(RandomSource r) {
        int roll = r.nextInt(10);
        if (frost()) {
            return roll < 6 ? Blocks.POLISHED_DIORITE.defaultBlockState() : roll < 9 ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.BLUE_ICE.defaultBlockState();
        }
        return roll < 5 ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : roll < 9 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.MAGMA_BLOCK.defaultBlockState();
    }

    private BlockState ceiling() {
        return frost() ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
    }

    private BlockState pillar() {
        return frost() ? Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                : Blocks.POLISHED_BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
    }

    private BlockState accent() {
        return frost() ? ModBlocks.RIMEGLASS.defaultBlockState() : Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource chunkRandom,
                            BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
        RandomSource r = RandomSource.create(seed);
        int x0 = boundingBox.minX();
        int z0 = boundingBox.minZ();
        int ceilingY = floorY + HEIGHT - 1;
        // Shell: floor, walls, ceiling; air inside.
        for (int lx = 0; lx < SIZE; lx++) {
            for (int lz = 0; lz < SIZE; lz++) {
                boolean edge = lx == 0 || lz == 0 || lx == SIZE - 1 || lz == SIZE - 1;
                for (int y = floorY; y <= ceilingY; y++) {
                    BlockState state;
                    if (y == floorY) {
                        state = floor(r);
                    } else if (y == ceilingY) {
                        state = ceiling();
                    } else if (edge || kind == DungeonLayout.Kind.CORRIDOR) {
                        state = wall(r);
                    } else {
                        state = Blocks.AIR.defaultBlockState();
                    }
                    set(level, chunkBox, x0 + lx, y, z0 + lz, state);
                }
            }
        }
        // Doorways, and for corridors the passages from the middle to each of them.
        for (int[] side : new int[][]{{DungeonLayout.N, 0, -1}, {DungeonLayout.E, 1, 0}, {DungeonLayout.S, 0, 1}, {DungeonLayout.W, -1, 0}}) {
            boolean open = (doors & side[0]) != 0;
            if (!open && kind != DungeonLayout.Kind.CORRIDOR) {
                continue;
            }
            int reach = open ? MID : 1;
            for (int along = -1; along <= reach; along++) {
                for (int across = -1; across <= 1; across++) {
                    int lx = MID + side[1] * along + (side[1] == 0 ? across : 0);
                    int lz = MID + side[2] * along + (side[2] == 0 ? across : 0);
                    if (!open && along > 1) {
                        continue;
                    }
                    boolean carve = kind == DungeonLayout.Kind.CORRIDOR || along >= MID;
                    if (!carve) {
                        continue;
                    }
                    for (int y = floorY + 1; y <= floorY + 4; y++) {
                        set(level, chunkBox, x0 + lx, y, z0 + lz, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        if (kind != DungeonLayout.Kind.CORRIDOR) {
            lights(level, chunkBox, x0, z0, ceilingY);
        }
        switch (kind) {
            case HALL -> hall(level, chunkBox, r, x0, z0);
            case CRUCIBLE -> crucible(level, chunkBox, r, x0, z0);
            case STORE -> store(level, chunkBox, r, x0, z0);
            case SPAWNER -> spawner(level, chunkBox, r, x0 + MID, floorY + 1, z0 + MID, 0);
            case HEART -> heart(level, chunkBox, r, x0, z0, ceilingY);
            case ENTRANCE -> entrance(level, chunkBox, r, x0, z0, ceilingY);
            default -> {
            }
        }
    }

    private void lights(WorldGenLevel level, BoundingBox box, int x0, int z0, int ceilingY) {
        BlockState lantern = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        for (int[] spot : new int[][]{{2, 2}, {2, 8}, {8, 2}, {8, 8}}) {
            set(level, box, x0 + spot[0], ceilingY - 1, z0 + spot[1], Blocks.CHAIN.defaultBlockState());
            set(level, box, x0 + spot[0], ceilingY - 2, z0 + spot[1], lantern);
        }
    }

    private void hall(WorldGenLevel level, BoundingBox box, RandomSource r, int x0, int z0) {
        for (int[] spot : new int[][]{{3, 3}, {3, 7}, {7, 3}, {7, 7}}) {
            for (int y = floorY + 1; y < floorY + HEIGHT - 1; y++) {
                set(level, box, x0 + spot[0], y, z0 + spot[1], y == floorY + 1 ? accent() : pillar());
            }
        }
        // Along the walls: shelves in the archive, workstations in the foundry. Doorway columns stay clear.
        for (int i = 1; i < SIZE - 1; i++) {
            if (Math.abs(i - MID) <= 1) {
                continue;
            }
            for (int[] at : new int[][]{{i, 1}, {i, SIZE - 2}, {1, i}, {SIZE - 2, i}}) {
                if (r.nextInt(3) == 0) {
                    continue;
                }
                if (frost()) {
                    int height = 1 + r.nextInt(3);
                    for (int y = 1; y <= height; y++) {
                        set(level, box, x0 + at[0], floorY + y, z0 + at[1], Blocks.BOOKSHELF.defaultBlockState());
                    }
                } else {
                    BlockState station = switch (r.nextInt(4)) {
                        case 0 -> Blocks.BLAST_FURNACE.defaultBlockState();
                        case 1 -> Blocks.ANVIL.defaultBlockState();
                        case 2 -> Blocks.SMITHING_TABLE.defaultBlockState();
                        default -> Blocks.MAGMA_BLOCK.defaultBlockState();
                    };
                    set(level, box, x0 + at[0], floorY + 1, z0 + at[1], station);
                }
            }
        }
    }

    private void crucible(WorldGenLevel level, BoundingBox box, RandomSource r, int x0, int z0) {
        for (int lx = MID - 3; lx <= MID + 3; lx++) {
            for (int lz = MID - 3; lz <= MID + 3; lz++) {
                boolean rim = Math.abs(lx - MID) == 3 || Math.abs(lz - MID) == 3;
                if (frost()) {
                    if (rim) {
                        set(level, box, x0 + lx, floorY, z0 + lz, Blocks.BLUE_ICE.defaultBlockState());
                        if (r.nextInt(3) == 0) {
                            set(level, box, x0 + lx, floorY + 1, z0 + lz,
                                    ModBlocks.RIMEGLASS_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP));
                        }
                    } else {
                        // A trap: what looks like a snowy floor is powder snow over a drop.
                        set(level, box, x0 + lx, floorY, z0 + lz, Blocks.POWDER_SNOW.defaultBlockState());
                        set(level, box, x0 + lx, floorY - 1, z0 + lz, Blocks.POWDER_SNOW.defaultBlockState());
                    }
                } else {
                    if (rim) {
                        set(level, box, x0 + lx, floorY + 1, z0 + lz, Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
                    } else {
                        set(level, box, x0 + lx, floorY, z0 + lz, Blocks.LAVA.defaultBlockState());
                        set(level, box, x0 + lx, floorY - 1, z0 + lz, Blocks.MAGMA_BLOCK.defaultBlockState());
                    }
                }
            }
        }
    }

    private void store(WorldGenLevel level, BoundingBox box, RandomSource r, int x0, int z0) {
        // Chests against a wall without a door.
        int[][] walls = {{DungeonLayout.N, MID - 2, 1, MID + 2, 1}, {DungeonLayout.S, MID - 2, SIZE - 2, MID + 2, SIZE - 2},
                {DungeonLayout.W, 1, MID - 2, 1, MID + 2}, {DungeonLayout.E, SIZE - 2, MID - 2, SIZE - 2, MID + 2}};
        int placed = 0;
        for (int[] wall : walls) {
            if ((doors & wall[0]) != 0 || placed >= 2) {
                continue;
            }
            Direction facing = wall[0] == DungeonLayout.N ? Direction.SOUTH : wall[0] == DungeonLayout.S ? Direction.NORTH
                    : wall[0] == DungeonLayout.W ? Direction.EAST : Direction.WEST;
            chest(level, box, r, x0 + wall[1], z0 + wall[2], facing, false);
            chest(level, box, r, x0 + wall[3], z0 + wall[4], facing, false);
            placed += 2;
        }
        for (int i = 0; i < 4; i++) {
            set(level, box, x0 + 2 + r.nextInt(SIZE - 4), floorY + 1, z0 + 2 + r.nextInt(SIZE - 4), Blocks.BARREL.defaultBlockState());
        }
    }

    private void chest(WorldGenLevel level, BoundingBox box, RandomSource r, int x, int z, Direction facing, boolean heart) {
        BlockPos pos = new BlockPos(x, floorY + 1, z);
        // Its own random, so drawing the chest in one chunk doesn't shift the rest of the room in another.
        createChest(level, box, RandomSource.create(seed ^ pos.asLong()), pos, lootTable(element, heart), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
    }

    private void spawner(WorldGenLevel level, BoundingBox box, RandomSource r, int x, int y, int z, int salt) {
        set(level, box, x, y, z, accent());
        BlockPos pos = new BlockPos(x, y + 1, z);
        if (!box.isInside(pos)) {
            return;
        }
        level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof SpawnerBlockEntity spawner) {
            EntityType<?> type = frost() ? ModEntities.RIME_STALKER : ModEntities.SLAG_CRAWLER;
            spawner.setEntityId(type, RandomSource.create(seed + salt));
        }
    }

    private void heart(WorldGenLevel level, BoundingBox box, RandomSource r, int x0, int z0, int ceilingY) {
        // The core: a column from floor to ceiling, glowing.
        for (int y = floorY + 1; y < ceilingY; y++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    boolean middle = dx == 0 && dz == 0;
                    BlockState state = frost() ? (middle ? ModBlocks.RIMEGLASS.defaultBlockState() : Blocks.BLUE_ICE.defaultBlockState())
                            : (middle ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.POLISHED_BASALT.defaultBlockState());
                    if (!middle && (y - floorY) % 3 == 0) {
                        state = accent();
                    }
                    set(level, box, x0 + MID + dx, y, z0 + MID + dz, state);
                }
            }
        }
        // The prize, in front of the core, facing whichever door is open.
        Direction facing = (doors & DungeonLayout.S) != 0 ? Direction.SOUTH : (doors & DungeonLayout.N) != 0 ? Direction.NORTH
                : (doors & DungeonLayout.E) != 0 ? Direction.EAST : Direction.WEST;
        chest(level, box, r, x0 + MID + facing.getStepX() * 2, z0 + MID + facing.getStepZ() * 2, facing, true);
        spawner(level, box, r, x0 + 2, floorY + 1, z0 + 2, 1);
        spawner(level, box, r, x0 + SIZE - 3, floorY + 1, z0 + SIZE - 3, 2);
        guardian(level, box, x0 + MID + facing.getStepX() * 3, z0 + MID + facing.getStepZ() * 3);
    }

    /** The Heart's keeper: a named, much tougher version of the biome's hunter that stays put. */
    private void guardian(WorldGenLevel level, BoundingBox box, int x, int z) {
        BlockPos pos = new BlockPos(x, floorY + 1, z);
        if (!box.isInside(pos)) {
            return;
        }
        EntityType<? extends Mob> type = frost() ? ModEntities.RIME_STALKER : ModEntities.SLAG_CRAWLER;
        Mob mob = type.create(level.getLevel());
        if (mob == null) {
            return;
        }
        mob.moveTo(x + 0.5, pos.getY(), z + 0.5, 0.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null, null);
        mob.setCustomName(Component.translatable("entity.elemental_resonance." + (frost() ? "archive_keeper" : "forgemaster")));
        mob.setPersistenceRequired();
        AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(health.getBaseValue() * 4.0);
            mob.setHealth(mob.getMaxHealth());
        }
        AttributeInstance damage = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            damage.setBaseValue(damage.getBaseValue() * 1.5);
        }
        level.addFreshEntityWithPassengers(mob);
    }

    private void entrance(WorldGenLevel level, BoundingBox box, RandomSource r, int x0, int z0, int ceilingY) {
        int cx = x0 + MID;
        int cz = z0 + MID;
        // A pillar for the ladder to cling to inside the room.
        for (int y = floorY + 1; y < ceilingY; y++) {
            set(level, box, cx, y, cz - 2, pillar());
        }
        // The shaft: a 3x3 hole up through the rock, walled, with a ladder on its north face.
        for (int y = ceilingY; y <= surfaceY + 3; y++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    boolean ring = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    set(level, box, cx + dx, y, cz + dz, ring && y <= surfaceY ? wall(r) : Blocks.AIR.defaultBlockState());
                }
            }
        }
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
        for (int y = floorY + 1; y <= surfaceY; y++) {
            set(level, box, cx, y, cz - 1, ladder);
        }
        // At the surface: a ruined gatehouse, so the way down can be spotted from a distance.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean ring = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
                if (!ring) {
                    continue;
                }
                int height = corner ? 5 : (dz == 3 && Math.abs(dx) <= 1) ? 0 : 1 + r.nextInt(3);
                for (int y = 1; y <= height; y++) {
                    BlockState state = corner ? pillar() : wall(r);
                    if (corner && y == height) {
                        state = frost() ? ModBlocks.RIMEGLASS.defaultBlockState() : ModBlocks.SMOULDERING_VENT.defaultBlockState();
                    }
                    set(level, box, cx + dx, surfaceY + y, cz + dz, state);
                }
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    set(level, box, cx + dx, surfaceY, cz + dz, floor(r));
                }
            }
        }
    }

    private void set(WorldGenLevel level, BoundingBox box, int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!box.isInside(pos)) {
            return;
        }
        BlockState existing = level.getBlockState(pos);
        if (existing.is(Blocks.BEDROCK)) {
            return;
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }
}
