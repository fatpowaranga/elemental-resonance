package io.github.fatpowaranga.resonance.fabric;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Registers spawn placements on Fabric. Vanilla's {@code SpawnPlacements.register} is private; the mod's access
 * widener opens it for Fabric, and NeoForge uses its own event instead.
 */
final class FabricSpawnPlacements {
    private FabricSpawnPlacements() {
    }

    static <T extends Mob> void register(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap,
                                         SpawnPlacements.SpawnPredicate<T> predicate) {
        SpawnPlacements.register(type, placement, heightmap, predicate);
    }
}
