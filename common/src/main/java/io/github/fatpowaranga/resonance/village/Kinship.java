package io.github.fatpowaranga.resonance.village;

import io.github.fatpowaranga.resonance.element.Element;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Each player's standing with each element's villages, and the bounty they are working on for them. Kinship is
 * earned by finishing bounties and unlocks tiers: Stranger, Known, Trusted, Kin. Saved with the world.
 */
public final class Kinship extends SavedData {
    public static final int MAX_TIER = 3;
    private static final int[] THRESHOLDS = {0, 10, 30, 60};
    private static final String NAME = "elemental_resonance_kinship";

    private final Map<UUID, Map<Element, Integer>> points = new HashMap<>();
    private final Map<UUID, Map<Element, Integer>> bounties = new HashMap<>();

    public static Kinship get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Kinship::load, Kinship::new, NAME);
    }

    public static int tierFor(int points) {
        int tier = 0;
        for (int i = 0; i < THRESHOLDS.length; i++) {
            if (points >= THRESHOLDS[i]) {
                tier = i;
            }
        }
        return tier;
    }

    /** Points needed for the next tier, or -1 at the top. */
    public static int nextThreshold(int points) {
        int tier = tierFor(points);
        return tier >= MAX_TIER ? -1 : THRESHOLDS[tier + 1];
    }

    public int points(UUID player, Element element) {
        return points.getOrDefault(player, Map.of()).getOrDefault(element, 0);
    }

    public int tier(UUID player, Element element) {
        return tierFor(points(player, element));
    }

    /** @return the new tier if this raised it, or -1 */
    public int add(UUID player, Element element, int amount) {
        int before = tier(player, element);
        points.computeIfAbsent(player, id -> new EnumMap<>(Element.class)).merge(element, amount, Integer::sum);
        setDirty();
        int after = tier(player, element);
        return after > before ? after : -1;
    }

    /** The index of the player's active bounty for this element, or -1. */
    public int activeBounty(UUID player, Element element) {
        return bounties.getOrDefault(player, Map.of()).getOrDefault(element, -1);
    }

    public void setBounty(UUID player, Element element, int index) {
        Map<Element, Integer> map = bounties.computeIfAbsent(player, id -> new EnumMap<>(Element.class));
        if (index < 0) {
            map.remove(element);
        } else {
            map.put(element, index);
        }
        setDirty();
    }

    private static Kinship load(CompoundTag tag) {
        Kinship kinship = new Kinship();
        ListTag players = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < players.size(); i++) {
            CompoundTag entry = players.getCompound(i);
            UUID id = entry.getUUID("Id");
            CompoundTag pts = entry.getCompound("Points");
            CompoundTag active = entry.getCompound("Bounties");
            for (Element element : Element.values()) {
                String key = element.getSerializedName();
                if (pts.contains(key)) {
                    kinship.points.computeIfAbsent(id, x -> new EnumMap<>(Element.class)).put(element, pts.getInt(key));
                }
                if (active.contains(key)) {
                    kinship.bounties.computeIfAbsent(id, x -> new EnumMap<>(Element.class)).put(element, active.getInt(key));
                }
            }
        }
        return kinship;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag players = new ListTag();
        java.util.Set<UUID> ids = new java.util.HashSet<>(points.keySet());
        ids.addAll(bounties.keySet());
        for (UUID id : ids) {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Id", id);
            CompoundTag pts = new CompoundTag();
            points.getOrDefault(id, Map.of()).forEach((element, value) -> pts.putInt(element.getSerializedName(), value));
            CompoundTag active = new CompoundTag();
            bounties.getOrDefault(id, Map.of()).forEach((element, value) -> active.putInt(element.getSerializedName(), value));
            entry.put("Points", pts);
            entry.put("Bounties", active);
            players.add(entry);
        }
        tag.put("Players", players);
        return tag;
    }
}
