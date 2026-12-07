package io.github.fatpowaranga.resonance.signature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.fatpowaranga.resonance.element.ElementSignature;

import java.util.Map;

/**
 * One signature data file, for example {@code data/elemental_resonance/elemental_resonance/signatures/block/vanilla.json}:
 * <pre>{@code
 * {
 *   "replace": false,
 *   "values": {
 *     "minecraft:magma_block": { "ember": 2, "terra": 1 },
 *     "#minecraft:logs": { "terra": 1 }
 *   }
 * }
 * }</pre>
 * Keys are registry ids, or tags when they start with {@code #}. With {@code replace} set, the file discards what
 * lower-priority data packs put in a file of the same name.
 */
public record SignatureFile(boolean replace, Map<String, ElementSignature> values) {
    public static final Codec<SignatureFile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("replace", false).forGetter(SignatureFile::replace),
            Codec.unboundedMap(Codec.STRING, ElementSignature.CODEC).fieldOf("values").forGetter(SignatureFile::values)
    ).apply(instance, SignatureFile::new));
}
