package io.github.fatpowaranga.resonance.attunement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;

/**
 * One Attunement Bench recipe, loaded from {@code data/<namespace>/elemental_resonance/attunement/<name>.json}.
 * The bench turns the input into shards of whatever element dominates the field around it, so the same recipe makes
 * Ember shards beside a lava pool and Frost shards beside packed ice.
 *
 * <pre>{@code
 * { "input": "elemental_resonance:raw_resonite", "yield": 2 }
 * }</pre>
 *
 * @param input item id, or a tag when it starts with {@code #}
 * @param yield shards made from one input before harmony, clash and attunement bonuses
 */
public record AttunementRecipe(String input, int yield) {
    public static final Codec<AttunementRecipe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("input").forGetter(AttunementRecipe::input),
            Codec.intRange(1, 16).optionalFieldOf("yield", 1).forGetter(AttunementRecipe::yield)
    ).apply(instance, AttunementRecipe::new));

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (input.startsWith("#")) {
            return stack.is(TagKey.create(Registries.ITEM, new ResourceLocation(input.substring(1))));
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(new ResourceLocation(input));
    }
}
