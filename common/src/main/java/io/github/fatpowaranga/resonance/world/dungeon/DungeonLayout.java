package io.github.fatpowaranga.resonance.world.dungeon;

import net.minecraft.util.RandomSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lays out a dungeon on a grid of cells, the way a fortress or stronghold grows: start at the entrance, keep
 * branching off rooms that already exist, sometimes join two neighbours to make a loop, then give each cell a
 * purpose. The cell farthest from the entrance becomes the Heart. Pure logic, so it can be tested without a world.
 */
public final class DungeonLayout {
    public static final int N = 1;
    public static final int E = 2;
    public static final int S = 4;
    public static final int W = 8;
    private static final int[][] STEPS = {{0, -1, N, S}, {1, 0, E, W}, {0, 1, S, N}, {-1, 0, W, E}};

    public enum Kind {
        ENTRANCE, CORRIDOR, HALL, CRUCIBLE, STORE, SPAWNER, HEART
    }

    public static final class Cell {
        public final int x;
        public final int z;
        public int doors;
        public Kind kind = Kind.CORRIDOR;
        int depth;

        Cell(int x, int z) {
            this.x = x;
            this.z = z;
        }

        public boolean door(int side) {
            return (doors & side) != 0;
        }
    }

    private final Map<Long, Cell> cells = new HashMap<>();
    private final List<Cell> order = new ArrayList<>();

    private DungeonLayout() {
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    public List<Cell> cells() {
        return order;
    }

    public Cell at(int x, int z) {
        return cells.get(key(x, z));
    }

    private Cell add(int x, int z) {
        Cell cell = new Cell(x, z);
        cells.put(key(x, z), cell);
        order.add(cell);
        return cell;
    }

    /**
     * @param radius cells may sit up to this many steps from the entrance on each axis
     * @param size   how many cells to aim for
     */
    public static DungeonLayout generate(RandomSource random, int radius, int size) {
        DungeonLayout layout = new DungeonLayout();
        layout.add(0, 0);
        int attempts = 0;
        while (layout.order.size() < size && attempts++ < size * 40) {
            // Favour growing from recent cells, so the dungeon reaches out in long arms rather than a blob.
            int index = layout.order.size() - 1 - Math.min(layout.order.size() - 1, random.nextInt(4) == 0 ? random.nextInt(layout.order.size()) : random.nextInt(3));
            Cell from = layout.order.get(index);
            int[] step = STEPS[random.nextInt(4)];
            int nx = from.x + step[0];
            int nz = from.z + step[1];
            if (Math.abs(nx) > radius || Math.abs(nz) > radius) {
                continue;
            }
            Cell existing = layout.at(nx, nz);
            if (existing == null) {
                Cell next = layout.add(nx, nz);
                from.doors |= step[2];
                next.doors |= step[3];
            } else if (random.nextInt(6) == 0) {
                // A loop: the odd extra door between two rooms that are already there.
                from.doors |= step[2];
                existing.doors |= step[3];
            }
        }
        layout.assignKinds(random);
        return layout;
    }

    private void assignKinds(RandomSource random) {
        // Distance from the entrance through doors.
        Deque<Cell> queue = new ArrayDeque<>();
        Map<Cell, Boolean> seen = new HashMap<>();
        Cell start = order.get(0);
        queue.add(start);
        seen.put(start, true);
        Cell farthest = start;
        while (!queue.isEmpty()) {
            Cell cell = queue.poll();
            if (cell.depth > farthest.depth) {
                farthest = cell;
            }
            for (int[] step : STEPS) {
                if (!cell.door(step[2])) {
                    continue;
                }
                Cell next = at(cell.x + step[0], cell.z + step[1]);
                if (next != null && seen.putIfAbsent(next, true) == null) {
                    next.depth = cell.depth + 1;
                    queue.add(next);
                }
            }
        }
        Map<Kind, Integer> weights = new EnumMap<>(Kind.class);
        weights.put(Kind.CORRIDOR, 35);
        weights.put(Kind.HALL, 20);
        weights.put(Kind.CRUCIBLE, 15);
        weights.put(Kind.STORE, 15);
        weights.put(Kind.SPAWNER, 15);
        List<Cell> middle = new ArrayList<>();
        for (Cell cell : order) {
            if (cell == start || cell == farthest) {
                continue;
            }
            middle.add(cell);
            int roll = random.nextInt(100);
            for (Map.Entry<Kind, Integer> entry : weights.entrySet()) {
                roll -= entry.getValue();
                if (roll < 0) {
                    cell.kind = entry.getKey();
                    break;
                }
            }
        }
        // Every dungeon has at least one storeroom and one spawner room on the way in.
        if (middle.size() >= 2) {
            if (middle.stream().noneMatch(cell -> cell.kind == Kind.STORE)) {
                middle.get(random.nextInt(middle.size())).kind = Kind.STORE;
            }
            if (middle.stream().noneMatch(cell -> cell.kind == Kind.SPAWNER)) {
                for (Cell cell : middle) {
                    if (cell.kind != Kind.STORE) {
                        cell.kind = Kind.SPAWNER;
                        break;
                    }
                }
            }
        }
        start.kind = Kind.ENTRANCE;
        if (farthest != start) {
            farthest.kind = Kind.HEART;
        }
    }
}
