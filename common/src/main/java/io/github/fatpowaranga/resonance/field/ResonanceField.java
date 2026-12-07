package io.github.fatpowaranga.resonance.field;

import io.github.fatpowaranga.resonance.element.ElementSignature;
import io.github.fatpowaranga.resonance.signature.Signatures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The resonance field: the sum of the signatures of resonant blocks around a point.
 * <p>
 * Phase 0 scans the blocks on demand, which is fine for a hand tool. Phase 2 replaces this with a per-chunk-section
 * cache that machines read every tick.
 */
public final class ResonanceField {
    /** Default reach of a resonant block's field, in blocks. Becomes a server config value later. */
    public static final int DEFAULT_RADIUS = 8;

    private ResonanceField() {
    }

    public static Reading sample(Level level, BlockPos center, int radius) {
        ElementSignature total = ElementSignature.EMPTY;
        int sources = 0;
        int radiusSquared = radius * radius;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radiusSquared) {
                        continue;
                    }
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.isLoaded(pos)) {
                        continue;
                    }
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) {
                        continue;
                    }
                    ElementSignature signature = Signatures.of(state);
                    if (!signature.isEmpty()) {
                        total = total.plus(signature);
                        sources++;
                    }
                }
            }
        }
        return new Reading(total, sources, radius);
    }

    /**
     * @param total   summed signature of every resonant block in range
     * @param sources number of resonant blocks in range
     * @param radius  radius that was sampled
     */
    public record Reading(ElementSignature total, int sources, int radius) {
    }
}
