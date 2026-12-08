package io.github.fatpowaranga.resonance.village;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.fatpowaranga.resonance.ElementalResonance;
import io.github.fatpowaranga.resonance.element.Element;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What each element village trades and asks for, from server data under {@code data/<ns>/elemental_resonance/kin/}.
 * One file per element (several files for the same element add up):
 * <pre>{@code
 * {
 *   "element": "ember",
 *   "offerings": [ { "wants": [{ "item": "elemental_resonance:ember_shard", "count": 4 }],
 *                    "gives": { "item": "minecraft:blaze_rod", "count": 1 }, "kinship": 0, "stock": 6 } ],
 *   "bounties":  [ { "wants": { "item": "elemental_resonance:slag_core", "count": 3 }, "kinship": 4,
 *                    "reward": { "item": "elemental_resonance:ember_heartstone", "count": 1 } } ]
 * }
 * }</pre>
 * {@code kinship} on an offering is the Kinship tier needed to see it (0 to 3); on a bounty it is the Kinship it earns.
 */
public final class KinTrades extends SimplePreparableReloadListener<Map<Element, KinTrades.Table>> {
    public static final KinTrades INSTANCE = new KinTrades();
    private static final FileToIdConverter FILES = FileToIdConverter.json(ElementalResonance.MOD_ID + "/kin");

    public record Stack(Item item, int count) {
        public static final Codec<Stack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Stack::item),
                Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(Stack::count)
        ).apply(instance, Stack::new));

        public ItemStack toStack(int count) {
            return new ItemStack(item, Math.max(1, Math.min(count, item.getMaxStackSize())));
        }
    }

    public record Offering(List<Stack> wants, Stack gives, int kinship, int stock) {
        public static final Codec<Offering> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Stack.CODEC.listOf().fieldOf("wants").forGetter(Offering::wants),
                Stack.CODEC.fieldOf("gives").forGetter(Offering::gives),
                Codec.intRange(0, Kinship.MAX_TIER).optionalFieldOf("kinship", 0).forGetter(Offering::kinship),
                Codec.intRange(1, 64).optionalFieldOf("stock", 8).forGetter(Offering::stock)
        ).apply(instance, Offering::new));
    }

    public record Bounty(Stack wants, int kinship, Stack reward) {
        public static final Codec<Bounty> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Stack.CODEC.fieldOf("wants").forGetter(Bounty::wants),
                Codec.intRange(1, 100).fieldOf("kinship").forGetter(Bounty::kinship),
                Stack.CODEC.fieldOf("reward").forGetter(Bounty::reward)
        ).apply(instance, Bounty::new));
    }

    public record Table(List<Offering> offerings, List<Bounty> bounties) {
    }

    private record File(Element element, List<Offering> offerings, List<Bounty> bounties) {
        static final Codec<File> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Element.CODEC.fieldOf("element").forGetter(File::element),
                Offering.CODEC.listOf().optionalFieldOf("offerings", List.of()).forGetter(File::offerings),
                Bounty.CODEC.listOf().optionalFieldOf("bounties", List.of()).forGetter(File::bounties)
        ).apply(instance, File::new));
    }

    private volatile Map<Element, Table> tables = Map.of();

    private KinTrades() {
    }

    public Table table(Element element) {
        return tables.getOrDefault(element, new Table(List.of(), List.of()));
    }

    public Optional<Bounty> bounty(Element element, int index) {
        List<Bounty> bounties = table(element).bounties();
        return index >= 0 && index < bounties.size() ? Optional.of(bounties.get(index)) : Optional.empty();
    }

    @Override
    protected Map<Element, Table> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Map<Element, List<Offering>> offerings = new EnumMap<>(Element.class);
        Map<Element, List<Bounty>> bounties = new EnumMap<>(Element.class);
        for (Map.Entry<ResourceLocation, Resource> file : FILES.listMatchingResources(manager).entrySet()) {
            try (Reader reader = file.getValue().openAsReader()) {
                File parsed = File.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow(false, error -> { });
                offerings.computeIfAbsent(parsed.element(), e -> new ArrayList<>()).addAll(parsed.offerings());
                bounties.computeIfAbsent(parsed.element(), e -> new ArrayList<>()).addAll(parsed.bounties());
            } catch (Exception e) {
                ElementalResonance.LOG.error("Couldn't read village trades {}", file.getKey(), e);
            }
        }
        Map<Element, Table> loaded = new EnumMap<>(Element.class);
        for (Element element : Element.values()) {
            if (offerings.containsKey(element) || bounties.containsKey(element)) {
                loaded.put(element, new Table(List.copyOf(offerings.getOrDefault(element, List.of())),
                        List.copyOf(bounties.getOrDefault(element, List.of()))));
            }
        }
        return loaded;
    }

    @Override
    protected void apply(Map<Element, Table> loaded, ResourceManager manager, ProfilerFiller profiler) {
        tables = Collections.unmodifiableMap(loaded);
        ElementalResonance.LOG.info("Loaded village trades for {} elements", loaded.size());
    }
}
