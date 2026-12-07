package io.github.fatpowaranga.resonance.codex;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

/**
 * One Codex entry, loaded from {@code data/<namespace>/elemental_resonance/codex/<name>.json}.
 *
 * @param age      the Age this entry belongs to, 1 to 6
 * @param order    sort order inside its Age
 * @param title    entry title
 * @param pages    entry text, one component per page
 * @param requires advancement that unlocks the entry (normally an Age Seal); empty means always unlocked
 */
public record CodexEntry(int age, int order, Component title, List<Component> pages, Optional<Identifier> requires) {
    public static final int MAX_AGE = 6;

    public static final Codec<CodexEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, MAX_AGE).fieldOf("age").forGetter(CodexEntry::age),
            Codec.INT.optionalFieldOf("order", 0).forGetter(CodexEntry::order),
            ComponentSerialization.CODEC.fieldOf("title").forGetter(CodexEntry::title),
            ComponentSerialization.CODEC.listOf().fieldOf("pages").forGetter(CodexEntry::pages),
            Identifier.CODEC.optionalFieldOf("requires").forGetter(CodexEntry::requires)
    ).apply(instance, CodexEntry::new));
}
