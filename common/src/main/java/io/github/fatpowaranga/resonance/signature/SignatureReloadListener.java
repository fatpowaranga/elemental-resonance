package io.github.fatpowaranga.resonance.signature;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.List;

/**
 * Loads every {@link SignatureMap} from server data.
 */
public final class SignatureReloadListener extends SimplePreparableReloadListener<List<Runnable>> {
    public static final SignatureReloadListener INSTANCE = new SignatureReloadListener();

    private SignatureReloadListener() {
    }

    @Override
    protected List<Runnable> prepare(ResourceManager manager, ProfilerFiller profiler) {
        List<Runnable> appliers = new ArrayList<>();
        for (SignatureMap<?> map : Signatures.all()) {
            appliers.add(map.prepare(manager));
        }
        return appliers;
    }

    @Override
    protected void apply(List<Runnable> appliers, ResourceManager manager, ProfilerFiller profiler) {
        appliers.forEach(Runnable::run);
    }
}
