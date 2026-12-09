package io.github.fatpowaranga.resonance.gametest;

import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.registry.ModEntities;
import io.github.fatpowaranga.resonance.world.dungeon.DungeonLayout;
import io.github.fatpowaranga.resonance.world.dungeon.DungeonRoomPiece;
import io.github.fatpowaranga.resonance.world.dungeon.ElementDungeonStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** The element dungeons: their layouts, and one built for real. */
final class DungeonGameTests {
    /** Built far above the test grid: a dungeon is much wider than one test's box. */
    private static final int HIGH_ABOVE = 200;

    private DungeonGameTests() {
    }

    static void register(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("dungeon_layouts_are_connected", DungeonGameTests::layoutsAreConnected);
        tests.put("dungeon_structures_load", DungeonGameTests::structuresLoad);
        tests.put("cinder_foundry_builds", DungeonGameTests::cinderFoundryBuilds);
    }

    public static void layoutsAreConnected(GameTestHelper helper) {
        for (long seed = 0; seed < 200; seed++) {
            DungeonLayout layout = DungeonLayout.generate(RandomSource.create(seed), 3, 10 + (int) (seed % 7));
            List<DungeonLayout.Cell> cells = layout.cells();
            check(helper, cells.size() >= 6, "Seed " + seed + " made only " + cells.size() + " rooms");
            check(helper, cells.stream().filter(c -> c.kind == DungeonLayout.Kind.ENTRANCE).count() == 1, "Seed " + seed + ": one entrance");
            check(helper, cells.stream().filter(c -> c.kind == DungeonLayout.Kind.HEART).count() == 1, "Seed " + seed + ": one Heart");
            check(helper, cells.stream().anyMatch(c -> c.kind == DungeonLayout.Kind.STORE), "Seed " + seed + ": a storeroom");
            // Every room reachable from the entrance, and every door matched by a door on the other side.
            Set<DungeonLayout.Cell> seen = new HashSet<>();
            Deque<DungeonLayout.Cell> queue = new ArrayDeque<>(List.of(cells.get(0)));
            seen.add(cells.get(0));
            int[][] sides = {{DungeonLayout.N, 0, -1, DungeonLayout.S}, {DungeonLayout.E, 1, 0, DungeonLayout.W},
                    {DungeonLayout.S, 0, 1, DungeonLayout.N}, {DungeonLayout.W, -1, 0, DungeonLayout.E}};
            while (!queue.isEmpty()) {
                DungeonLayout.Cell cell = queue.poll();
                for (int[] side : sides) {
                    if (!cell.door(side[0])) {
                        continue;
                    }
                    DungeonLayout.Cell next = layout.at(cell.x + side[1], cell.z + side[2]);
                    check(helper, next != null && next.door(side[3]), "Seed " + seed + ": a door leads nowhere");
                    if (seen.add(next)) {
                        queue.add(next);
                    }
                }
            }
            check(helper, seen.size() == cells.size(), "Seed " + seed + ": some rooms can't be reached");
        }
        helper.succeed();
    }

    public static void structuresLoad(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        check(helper, registry.containsKey(ElementalResonance.id("cinder_foundry")), "The Cinder Foundry should load");
        check(helper, registry.containsKey(ElementalResonance.id("frozen_archive")), "The Frozen Archive should load");
        var sets = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        check(helper, sets.containsKey(ElementalResonance.id("cinder_foundry")), "The Cinder Foundry should have a placement");
        helper.succeed();
    }

    public static void cinderFoundryBuilds(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos center = helper.absolutePos(new BlockPos(8, 2, 8)).above(HIGH_ABOVE);
        StructurePiecesBuilder builder = new StructurePiecesBuilder();
        ElementDungeonStructure.addPieces(builder, Element.EMBER, RandomSource.create(3L), center.getX(), center.getY(),
                center.getZ(), center.getY() + ElementDungeonStructure.DEPTH);
        List<StructurePiece> pieces = builder.build().pieces();
        check(helper, pieces.size() >= 6, "The dungeon should have several rooms, had " + pieces.size());
        for (StructurePiece piece : pieces) {
            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), RandomSource.create(1L),
                    BoundingBox.infinite(), new ChunkPos(piece.getBoundingBox().getCenter()), piece.getBoundingBox().getCenter());
        }
        int chests = 0;
        int spawners = 0;
        int ladders = 0;
        BoundingBox all = BoundingBox.encapsulatingBoxes(pieces.stream().map(StructurePiece::getBoundingBox).toList()).orElseThrow();
        for (BlockPos pos : BlockPos.betweenClosed(all.minX(), all.minY(), all.minZ(), all.maxX(), all.maxY(), all.maxZ())) {
            var state = level.getBlockState(pos);
            chests += state.is(Blocks.CHEST) ? 1 : 0;
            spawners += state.is(Blocks.SPAWNER) ? 1 : 0;
            ladders += state.is(Blocks.LADDER) ? 1 : 0;
        }
        check(helper, chests >= 3, "The dungeon should have storeroom and Heart chests, found " + chests);
        check(helper, spawners >= 2, "The dungeon should have spawners, found " + spawners);
        check(helper, ladders >= ElementDungeonStructure.DEPTH - 2, "The entrance should have a ladder up the shaft, found " + ladders);
        List<Mob> keepers = level.getEntitiesOfClass(Mob.class, AABB.of(all),
                mob -> mob.getType() == ModEntities.SLAG_CRAWLER && mob.hasCustomName());
        check(helper, keepers.size() == 1, "The Heart should have its Forgemaster, found " + keepers.size());
        keepers.forEach(Mob::discard);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        helper.assertTrue(condition, message);
    }
}
