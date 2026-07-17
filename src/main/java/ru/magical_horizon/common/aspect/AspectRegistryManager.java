package ru.magical_horizon.common.aspect;

import ru.magical_horizon.api.aspect.AspectRegistry;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class AspectRegistryManager {
    private static final AtomicReference<AspectRegistrySnapshot> SERVER =
            new AtomicReference<>(AspectRegistrySnapshot.empty());
    private static final AtomicReference<AspectRegistrySnapshot> CLIENT =
            new AtomicReference<>(AspectRegistrySnapshot.empty());
    private static final AtomicInteger NEXT_SERVER_REVISION = new AtomicInteger();

    private AspectRegistryManager() {
    }

    public static AspectRegistry server() {
        return SERVER.get();
    }

    public static AspectRegistry client() {
        return CLIENT.get();
    }

    static int nextServerRevision() {
        return NEXT_SERVER_REVISION.incrementAndGet();
    }

    static void installServer(AspectRegistrySnapshot snapshot) {
        SERVER.set(snapshot);
    }

    public static void installClient(AspectRegistrySnapshot snapshot) {
        CLIENT.set(snapshot);
    }
}
