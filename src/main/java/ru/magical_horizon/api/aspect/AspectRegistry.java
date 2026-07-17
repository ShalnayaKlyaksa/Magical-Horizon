package ru.magical_horizon.api.aspect;

import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Optional;

public interface AspectRegistry {
    Optional<AspectDefinition> get(ResourceLocation id);

    Collection<AspectDefinition> values();

    int revision();

    default AspectDefinition require(ResourceLocation id) {
        return get(id).orElseThrow(() -> new IllegalArgumentException("Unknown aspect: " + id));
    }
}
