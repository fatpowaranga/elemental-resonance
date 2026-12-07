package io.github.fatpowaranga.resonance.resonance;

import io.github.fatpowaranga.resonance.element.ElementSignature;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Instability: what clash leaves behind. It builds up per chunk when clashing elements are worked together, drains
 * away on its own over a few minutes, and past {@link #BACKLASH_THRESHOLD} it discharges as a {@link Backlash}.
 * <p>
 * Phase 1 keeps the values in memory (they drain within minutes anyway). Phase 2 moves them into the per-section
 * field cache, which is saved with the chunk.
 */
public final class Instability {
    /** Above this a chunk feels uneasy: the Tuning Fork warns and sparks fly. */
    public static final int WARNING_THRESHOLD = 50;
    /** At this a chunk discharges. */
    public static final int BACKLASH_THRESHOLD = 100;
    /** What is left in a chunk after it discharges. */
    public static final int AFTER_BACKLASH = 20;
    /** Points lost per second while nothing adds to it. */
    public static final float DECAY_PER_SECOND = 0.5F;

    private static final Map<Level, Long2ObjectMap<Entry>> LEVELS = new WeakHashMap<>();

    private Instability() {
    }

    /** Current Instability of the chunk containing {@code pos}. */
    public static int get(ServerLevel level, BlockPos pos) {
        Entry entry = chunks(level).get(ChunkPos.containing(pos).pack());
        return entry == null ? 0 : Math.round(entry.current(level.getGameTime()));
    }

    /**
     * Adds Instability to the chunk containing {@code pos}. If that pushes it to the threshold, the chunk discharges
     * at {@code pos} with the given field, and the new value is what is left after the backlash.
     *
     * @return the chunk's Instability after the change
     */
    public static int add(ServerLevel level, BlockPos pos, int amount, ElementSignature field) {
        long now = level.getGameTime();
        Long2ObjectMap<Entry> chunks = chunks(level);
        long key = ChunkPos.containing(pos).pack();
        Entry entry = chunks.computeIfAbsent(key, k -> new Entry());
        float value = Math.max(0.0F, entry.current(now) + amount);
        if (value >= BACKLASH_THRESHOLD) {
            entry.set(AFTER_BACKLASH, now);
            Backlash.discharge(level, pos, field, Math.round(value));
            return AFTER_BACKLASH;
        }
        entry.set(value, now);
        if (value <= 0.0F) {
            chunks.remove(key);
        }
        return Math.round(value);
    }

    /** Removes Instability, for example when harmony settles a chunk. */
    public static int relieve(ServerLevel level, BlockPos pos, int amount) {
        return add(level, pos, -amount, ElementSignature.EMPTY);
    }

    /** Clears every chunk of a level. Used by game tests. */
    public static void clear(ServerLevel level) {
        chunks(level).clear();
    }

    private static Long2ObjectMap<Entry> chunks(Level level) {
        synchronized (LEVELS) {
            return LEVELS.computeIfAbsent(level, l -> new Long2ObjectOpenHashMap<>());
        }
    }

    private static final class Entry {
        private float value;
        private long time;

        float current(long now) {
            float seconds = Math.max(0L, now - time) / 20.0F;
            return Math.max(0.0F, value - seconds * DECAY_PER_SECOND);
        }

        void set(float value, long now) {
            this.value = value;
            this.time = now;
        }
    }
}
