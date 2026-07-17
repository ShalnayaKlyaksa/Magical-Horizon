package ru.magical_horizon.common.research;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.common.aspect.AspectRegistrySnapshot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResearchHexGridTest {
    @Test
    void radiusTwoContainsNineteenHexesAndTwelveOnOuterRing() {
        assertEquals(19, ResearchHexGrid.emptyGrid(2).size());
        assertEquals(12, ResearchHexGrid.ring(2).size());
        assertEquals(2, ResearchHexGrid.distance(new ResearchHexGrid.Hex(0, 0), new ResearchHexGrid.Hex(2, -1)));
    }

    @Test
    void completesOnlyThroughDirectAspectComponentsAndPrunesUnusedCells() {
        ResourceLocation aer = id("aer");
        ResourceLocation ignis = id("ignis");
        ResourceLocation lux = id("lux");
        AspectRegistrySnapshot registry = AspectRegistrySnapshot.create(1, List.of(
                definition(aer, List.of()), definition(ignis, List.of()), definition(lux, List.of(aer, ignis))
        ));
        Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> grid = new LinkedHashMap<>();
        grid.put(new ResearchHexGrid.Hex(0, 0), new ResearchHexGrid.HexEntry(aer, 1));
        grid.put(new ResearchHexGrid.Hex(1, 0), new ResearchHexGrid.HexEntry(lux, 2));
        grid.put(new ResearchHexGrid.Hex(2, 0), new ResearchHexGrid.HexEntry(ignis, 1));
        grid.put(new ResearchHexGrid.Hex(0, 1), ResearchHexGrid.HexEntry.empty());

        ResearchHexGrid.CompletionResult result = ResearchHexGrid.checkCompletion(grid, registry, ignored -> true);

        assertTrue(result.complete());
        assertEquals(3, result.retained().size());
        assertFalse(result.retained().containsKey(new ResearchHexGrid.Hex(0, 1)));
    }

    @Test
    void undiscoveredAspectBreaksConnection() {
        ResourceLocation aer = id("aer");
        ResourceLocation ignis = id("ignis");
        ResourceLocation lux = id("lux");
        AspectRegistrySnapshot registry = AspectRegistrySnapshot.create(1, List.of(
                definition(aer, List.of()), definition(ignis, List.of()), definition(lux, List.of(aer, ignis))
        ));
        Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> grid = Map.of(
                new ResearchHexGrid.Hex(0, 0), new ResearchHexGrid.HexEntry(aer, 1),
                new ResearchHexGrid.Hex(1, 0), new ResearchHexGrid.HexEntry(lux, 2),
                new ResearchHexGrid.Hex(2, 0), new ResearchHexGrid.HexEntry(ignis, 1)
        );

        assertFalse(ResearchHexGrid.checkCompletion(grid, registry, aspect -> !aspect.equals(lux)).complete());
    }

    private static AspectDefinition definition(ResourceLocation id, List<ResourceLocation> components) {
        return new AspectDefinition(id, 0, id("textures/aspect/" + id.getPath() + ".png"), components);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("magical_horizon", path);
    }
}
