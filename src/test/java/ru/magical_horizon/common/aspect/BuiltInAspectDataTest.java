package ru.magical_horizon.common.aspect;

import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectDefinition;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuiltInAspectDataTest {
    private static final List<String> BUILT_IN_ASPECTS =
            List.of(
                    "aer", "terra", "ignis", "aqua", "ordo", "perditio",
                    "vacuos", "lux", "tempestas", "motus", "gelum", "vitreus",
                    "victus", "venenum", "potentia", "permutatio", "metallum", "mortuus",
                    "volatus", "tenebrae", "spiritus", "sano", "iter", "alienis",
                    "praecantatio", "auram", "vitium", "limus", "herba", "arbor",
                    "bestia", "corpus", "exanimis", "cognitio", "sensus", "humanus",
                    "messis", "perfodio", "instrumentum", "meto", "telum", "tutamen",
                    "fames", "lucrum", "fabrico", "pannus", "machina", "vinculum"
            );

    @Test
    void exactTc4AspectGraphParsesAsOneValidRegistry() throws IOException {
        List<AspectDefinition> definitions = new ArrayList<>();

        for (String name : BUILT_IN_ASPECTS) {
            String path = "/data/magical_horizon/aspects/" + name + ".json";
            var stream = getClass().getResourceAsStream(path);
            assertNotNull(stream, "Missing built-in aspect data: " + path);
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                definitions.add(AspectDefinitionJson.parse(
                        ResourceLocation.fromNamespaceAndPath("magical_horizon", name),
                        JsonParser.parseReader(reader)
                ));
            }
        }

        AspectRegistrySnapshot snapshot = AspectRegistrySnapshot.create(1, definitions);
        assertEquals(48, snapshot.values().size());
        assertEquals(
                6,
                snapshot.values().stream().filter(AspectDefinition::isPrimal).count()
        );
        assertTrue(snapshot.require(ResourceLocation.fromNamespaceAndPath("magical_horizon", "lux"))
                .components().contains(ResourceLocation.fromNamespaceAndPath("magical_horizon", "ignis")));
    }
}
