package io.github.fatpowaranga.resonance.item;

import io.github.fatpowaranga.resonance.element.ElementSignature;
import io.github.fatpowaranga.resonance.field.ResonanceField;
import io.github.fatpowaranga.resonance.resonance.Instability;
import io.github.fatpowaranga.resonance.signature.Signatures;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * What the Tuning Fork reports: the signature of the thing it touched and the field around it.
 *
 * @param subject   name of the block or biome that was read
 * @param signature its own signature
 * @param field     the field around it
 */
public record TuningForkReading(Component subject, ElementSignature signature, ResonanceField.Reading field, int instability) {

    public TuningForkReading(Component subject, ElementSignature signature, ResonanceField.Reading field) {
        this(subject, signature, field, 0);
    }

    public static TuningForkReading ofBlock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return new TuningForkReading(state.getBlock().getName(), Signatures.of(state),
                ResonanceField.sample(level, pos, ResonanceField.DEFAULT_RADIUS), instabilityAt(level, pos));
    }

    public static int instabilityAt(Level level, BlockPos pos) {
        return level instanceof ServerLevel serverLevel ? Instability.get(serverLevel, pos) : 0;
    }

    public List<Component> lines() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("item.elemental_resonance.tuning_fork.reading",
                subject.copy().withStyle(ChatFormatting.WHITE), signature.describe()).withStyle(ChatFormatting.GRAY));

        ElementSignature total = field.total();
        if (total.isEmpty()) {
            lines.add(Component.translatable("item.elemental_resonance.tuning_fork.field_silent", field.radius())
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            lines.add(Component.translatable("item.elemental_resonance.tuning_fork.field",
                    field.radius(), field.sources(), total.describe()).withStyle(ChatFormatting.GRAY));
            Component dominant = total.dominant().map(element -> (Component) element.displayName()).orElse(Component.empty());
            lines.add(Component.translatable("item.elemental_resonance.tuning_fork.balance",
                    dominant, total.harmony(), total.clash()).withStyle(ChatFormatting.GRAY));
        }
        if (instability > 0) {
            ChatFormatting colour = instability >= Instability.WARNING_THRESHOLD ? ChatFormatting.RED : ChatFormatting.GOLD;
            lines.add(Component.translatable(instability >= Instability.WARNING_THRESHOLD
                            ? "item.elemental_resonance.tuning_fork.instability_warning" : "item.elemental_resonance.tuning_fork.instability",
                    instability, Instability.BACKLASH_THRESHOLD).withStyle(colour));
        }
        return lines;
    }
}
