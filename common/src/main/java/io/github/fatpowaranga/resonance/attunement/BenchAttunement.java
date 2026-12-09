package io.github.fatpowaranga.resonance.attunement;

import io.github.fatpowaranga.resonance.element.Element;
import io.github.fatpowaranga.resonance.element.ElementSignature;
import io.github.fatpowaranga.resonance.field.ResonanceField;
import io.github.fatpowaranga.resonance.registry.ModItems;
import io.github.fatpowaranga.resonance.resonance.Instability;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * The rule the Attunement Bench follows. This is where players first meet harmony and clash:
 * <ul>
 *     <li>The input becomes shards of the strongest primal element in the field around the bench.</li>
 *     <li>A harmonious field adds a shard and calms the chunk's Instability.</li>
 *     <li>A clashing field adds a shard too, but builds Instability, and enough of it discharges as a backlash.</li>
 *     <li>A player attuned to the element gets one more shard.</li>
 * </ul>
 */
public final class BenchAttunement {
    /** How far the bench listens. Smaller than the Tuning Fork's reach, so the bench's surroundings matter. */
    public static final int RADIUS = 5;
    /** Instability added per use in a clashing field, before the clash score is added. */
    public static final int CLASH_INSTABILITY = 15;
    /** Instability relieved per use in a harmonious field. */
    public static final int HARMONY_RELIEF = 10;

    private BenchAttunement() {
    }

    /**
     * @param element     element of the shards made, or null if the field had no primal element
     * @param shards      shards made
     * @param harmony     the field's harmony score
     * @param clash       the field's clash score
     * @param attuned     whether the attunement bonus applied
     * @param instability the chunk's Instability afterwards
     */
    public record Result(@Nullable Element element, int shards, int harmony, int clash, boolean attuned, int instability) {
        public boolean succeeded() {
            return element != null && shards > 0;
        }

        public ItemStack output() {
            return element == null ? ItemStack.EMPTY : new ItemStack(ModItems.shard(element), shards);
        }
    }

    /** Reads the field without changing anything, to show the player what the bench would do. */
    public static Result preview(ServerLevel level, BlockPos bench, AttunementRecipe recipe, @Nullable ServerPlayer player) {
        return compute(level, bench, recipe, player, false);
    }

    /** Works one input. The caller consumes the input and hands out {@link Result#output()}. */
    public static Result attune(ServerLevel level, BlockPos bench, AttunementRecipe recipe, @Nullable ServerPlayer player) {
        return compute(level, bench, recipe, player, true);
    }

    private static Result compute(ServerLevel level, BlockPos bench, AttunementRecipe recipe, @Nullable ServerPlayer player, boolean apply) {
        ElementSignature field = ResonanceField.sample(level, bench, RADIUS).total();
        Element element = dominantPrimal(field);
        int harmony = field.harmony();
        int clash = field.clash();
        if (element == null) {
            return new Result(null, 0, harmony, clash, false, Instability.get(level, bench));
        }
        int shards = recipe.yield();
        if (harmony > 0) {
            shards++;
        }
        if (clash > 0) {
            shards++;
        }
        boolean attuned = player != null && PlayerAttunement.isAttuned(player, element);
        if (attuned) {
            shards++;
        }
        int instability = Instability.get(level, bench);
        if (apply) {
            if (clash > 0) {
                instability = Instability.add(level, bench, CLASH_INSTABILITY + Math.min(clash, 10), field);
            } else if (harmony > 0) {
                instability = Instability.relieve(level, bench, HARMONY_RELIEF);
            }
        }
        return new Result(element, shards, harmony, clash, attuned, instability);
    }

    /** The strongest of the six primal elements in the field, or null. Aether can't be made into a shard yet. */
    public static @Nullable Element dominantPrimal(ElementSignature field) {
        Element best = null;
        int bestStrength = 0;
        for (Map.Entry<Element, Integer> entry : field.strengths().entrySet()) {
            if (entry.getKey().isPrimal() && entry.getValue() > bestStrength) {
                best = entry.getKey();
                bestStrength = entry.getValue();
            }
        }
        return best;
    }
}
