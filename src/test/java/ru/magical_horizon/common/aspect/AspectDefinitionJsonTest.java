package ru.magical_horizon.common.aspect;

import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectDefinition;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AspectDefinitionJsonTest {
    @Test
    void parsesHexColorAndDefaultIcon() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("magical_horizon", "aer");

        AspectDefinition definition = AspectDefinitionJson.parse(
                id,
                JsonParser.parseString("{\"color\":\"#FFFF7E\"}")
        );

        assertEquals(0xFFFF7E, definition.color());
        assertEquals(
                ResourceLocation.fromNamespaceAndPath("magical_horizon", "textures/aspect/aer.png"),
                definition.icon()
        );
        assertTrue(definition.isPrimal());
    }

    @Test
    void parsesCompoundComponents() {
        AspectDefinition definition = AspectDefinitionJson.parse(
                ResourceLocation.fromNamespaceAndPath("magical_horizon", "lux"),
                JsonParser.parseString("""
                        {
                          "color": 16777215,
                          "components": ["magical_horizon:aer", "magical_horizon:ignis"]
                        }
                        """)
        );

        assertEquals(
                List.of(
                        ResourceLocation.fromNamespaceAndPath("magical_horizon", "aer"),
                        ResourceLocation.fromNamespaceAndPath("magical_horizon", "ignis")
                ),
                definition.components()
        );
    }
}
