package ru.magical_horizon.api.aspect;

import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Objects;


public record AspectDefinition(
        ResourceLocation id,
        int color,
        ResourceLocation icon,
        List<ResourceLocation> components
) {
    public AspectDefinition {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(icon, "icon");
        components = List.copyOf(Objects.requireNonNull(components, "components"));

        if ((color & 0xFF000000) != 0) {
            throw new IllegalArgumentException("Aspect color must be a 24-bit RGB value: " + id);
        }
        if (components.size() != 0 && components.size() != 2) {
            throw new IllegalArgumentException("Aspect must have either zero or two components: " + id);
        }
        if (components.stream().anyMatch(id::equals)) {
            throw new IllegalArgumentException("Aspect cannot contain itself directly: " + id);
        }
    }

    public boolean isPrimal() {
        return components.isEmpty();
    }
}
