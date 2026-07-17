package ru.magical_horizon.common.aspect;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.api.aspect.AspectRegistry;

import java.util.Optional;
import java.util.function.Predicate;

public final class AspectComposition {
    private AspectComposition() {
    }

    public static boolean connects(
            @Nullable ResourceLocation first,
            @Nullable ResourceLocation second,
            AspectRegistry registry,
            Predicate<ResourceLocation> discovered
    ) {
        if (first == null || second == null || !discovered.test(first) || !discovered.test(second)) {
            return false;
        }
        return isDirectComponent(first, second, registry) || isDirectComponent(second, first, registry);
    }

    public static Optional<AspectDefinition> combinationResult(
            ResourceLocation first,
            ResourceLocation second,
            AspectRegistry registry
    ) {
        return registry.values().stream()
                .filter(definition -> !definition.isPrimal())
                .filter(definition -> {
                    ResourceLocation component0 = definition.components().get(0);
                    ResourceLocation component1 = definition.components().get(1);
                    return component0.equals(first) && component1.equals(second)
                            || component0.equals(second) && component1.equals(first);
                })
                .findFirst();
    }

    private static boolean isDirectComponent(
            ResourceLocation compound,
            ResourceLocation component,
            AspectRegistry registry
    ) {
        AspectDefinition definition = registry.get(compound).orElse(null);
        return definition != null && !definition.isPrimal() && definition.components().contains(component);
    }
}
