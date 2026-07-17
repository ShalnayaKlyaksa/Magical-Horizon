package ru.magical_horizon.common.research;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

public final class ClientKnowledge {
    private static final AtomicReference<Snapshot> CURRENT =
            new AtomicReference<>(new Snapshot(Map.of(), Set.of(), Set.of(), Set.of(), Set.of()));

    private ClientKnowledge() {
    }

    public static Snapshot get() {
        return CURRENT.get();
    }

    public static void install(
            Map<ResourceLocation, Integer> aspectPools,
            Set<String> research,
            Set<String> scannedObjects,
            Set<String> scannedEntities,
            Set<String> scannedPhenomena
    ) {
        CURRENT.set(new Snapshot(
                Map.copyOf(aspectPools), Set.copyOf(research), Set.copyOf(scannedObjects),
                Set.copyOf(scannedEntities), Set.copyOf(scannedPhenomena)
        ));
    }

    public record Snapshot(
            Map<ResourceLocation, Integer> aspectPools,
            Set<String> completedResearch,
            Set<String> scannedObjects,
            Set<String> scannedEntities,
            Set<String> scannedPhenomena
    ) {
        public boolean hasDiscovered(ResourceLocation aspect) {
            return aspectPools.containsKey(aspect);
        }

        public boolean isScanned(ScanTarget.Kind kind, String key) {
            return switch (kind) {
                case BLOCK -> scannedObjects.contains(key);
                case ENTITY -> scannedEntities.contains(key);
                case PHENOMENA -> scannedPhenomena.contains(key);
            };
        }
    }
}
