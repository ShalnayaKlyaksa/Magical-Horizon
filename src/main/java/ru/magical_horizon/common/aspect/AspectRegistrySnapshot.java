package ru.magical_horizon.common.aspect;

import net.minecraft.resources.ResourceLocation;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.api.aspect.AspectRegistry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

public final class AspectRegistrySnapshot implements AspectRegistry {
    private static final AspectRegistrySnapshot EMPTY = new AspectRegistrySnapshot(0, Map.of());

    private final int revision;
    private final Map<ResourceLocation, AspectDefinition> definitions;

    private AspectRegistrySnapshot(int revision, Map<ResourceLocation, AspectDefinition> definitions) {
        this.revision = revision;
        this.definitions = definitions;
    }

    public static AspectRegistrySnapshot empty() {
        return EMPTY;
    }

    public static AspectRegistrySnapshot create(int revision, Collection<AspectDefinition> definitions) {
        if (revision < 0) {
            throw new IllegalArgumentException("Aspect registry revision cannot be negative");
        }

        Map<ResourceLocation, AspectDefinition> byId = new HashMap<>();
        for (AspectDefinition definition : definitions) {
            Objects.requireNonNull(definition, "definition");
            AspectDefinition previous = byId.putIfAbsent(definition.id(), definition);
            if (previous != null) {
                throw new IllegalArgumentException("Duplicate aspect id: " + definition.id());
            }
        }

        validateReferences(byId);
        validateAcyclic(byId);

        Map<String, AspectDefinition> sorted = new TreeMap<>();
        byId.forEach((id, definition) -> sorted.put(id.toString(), definition));
        Map<ResourceLocation, AspectDefinition> stableOrder = new LinkedHashMap<>();
        sorted.values().forEach(definition -> stableOrder.put(definition.id(), definition));

        return new AspectRegistrySnapshot(revision, Collections.unmodifiableMap(stableOrder));
    }

    private static void validateReferences(Map<ResourceLocation, AspectDefinition> definitions) {
        List<String> missing = new ArrayList<>();
        definitions.values().forEach(definition -> definition.components().forEach(component -> {
            if (!definitions.containsKey(component)) {
                missing.add(definition.id() + " -> " + component);
            }
        }));
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Missing aspect component references: " + String.join(", ", missing));
        }
    }

    private static void validateAcyclic(Map<ResourceLocation, AspectDefinition> definitions) {
        Set<ResourceLocation> complete = new java.util.HashSet<>();
        Set<ResourceLocation> visiting = new java.util.HashSet<>();
        for (ResourceLocation id : definitions.keySet()) {
            visit(id, definitions, complete, visiting, new ArrayList<>());
        }
    }

    private static void visit(
            ResourceLocation id,
            Map<ResourceLocation, AspectDefinition> definitions,
            Set<ResourceLocation> complete,
            Set<ResourceLocation> visiting,
            List<ResourceLocation> path
    ) {
        if (complete.contains(id)) {
            return;
        }
        if (!visiting.add(id)) {
            path.add(id);
            throw new IllegalArgumentException("Cyclic aspect components: " + path);
        }

        path.add(id);
        for (ResourceLocation component : definitions.get(id).components()) {
            visit(component, definitions, complete, visiting, path);
        }
        path.remove(path.size() - 1);
        visiting.remove(id);
        complete.add(id);
    }

    @Override
    public Optional<AspectDefinition> get(ResourceLocation id) {
        return Optional.ofNullable(definitions.get(id));
    }

    @Override
    public Collection<AspectDefinition> values() {
        return definitions.values();
    }

    @Override
    public int revision() {
        return revision;
    }
}
