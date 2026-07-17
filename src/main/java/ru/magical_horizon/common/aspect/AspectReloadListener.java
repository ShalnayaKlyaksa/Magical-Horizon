package ru.magical_horizon.common.aspect;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class AspectReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public AspectReloadListener() {
        super(GSON, "aspects");
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> resources,
            ResourceManager resourceManager,
            ProfilerFiller profiler
    ) {
        List<AspectDefinition> definitions = new ArrayList<>(resources.size());
        resources.forEach((id, json) -> definitions.add(AspectDefinitionJson.parse(id, json)));

        try {
            AspectRegistrySnapshot snapshot = AspectRegistrySnapshot.create(
                    AspectRegistryManager.nextServerRevision(),
                    definitions
            );
            AspectRegistryManager.installServer(snapshot);
            MagicalHorizon.LOGGER.info(
                    "Loaded {} aspects (revision {})",
                    snapshot.values().size(),
                    snapshot.revision()
            );
        } catch (IllegalArgumentException exception) {
            throw new JsonParseException("Aspect registry validation failed: " + exception.getMessage(), exception);
        }
    }
}
