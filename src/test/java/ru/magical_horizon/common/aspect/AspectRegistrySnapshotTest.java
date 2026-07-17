package ru.magical_horizon.common.aspect;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectDefinition;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AspectRegistrySnapshotTest {
    @Test
    void acceptsPrimalAndCompoundAspects() {
        AspectDefinition aer = primal("aer");
        AspectDefinition ignis = primal("ignis");
        AspectDefinition lux = compound("lux", aer.id(), ignis.id());

        AspectRegistrySnapshot snapshot = AspectRegistrySnapshot.create(7, List.of(lux, ignis, aer));

        assertEquals(7, snapshot.revision());
        assertEquals(List.of(aer, ignis, lux), List.copyOf(snapshot.values()));
        assertTrue(snapshot.require(lux.id()).components().contains(aer.id()));
    }

    @Test
    void rejectsMissingComponentReferences() {
        AspectDefinition aer = primal("aer");
        AspectDefinition lux = compound("lux", aer.id(), id("ignis"));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> AspectRegistrySnapshot.create(1, List.of(aer, lux))
        );

        assertTrue(error.getMessage().contains("ignis"));
    }

    @Test
    void rejectsIndirectComponentCycles() {
        AspectDefinition first = compound("first", id("second"), id("terra"));
        AspectDefinition second = compound("second", id("first"), id("aer"));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> AspectRegistrySnapshot.create(
                        1,
                        List.of(first, second, primal("terra"), primal("aer"))
                )
        );

        assertTrue(error.getMessage().contains("Cyclic"));
    }

    @Test
    void rejectsDuplicateIdentifiers() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> AspectRegistrySnapshot.create(1, List.of(primal("aer"), primal("aer")))
        );

        assertTrue(error.getMessage().contains("Duplicate"));
    }

    private static AspectDefinition primal(String path) {
        ResourceLocation id = id(path);
        return new AspectDefinition(id, 0xABCDEF, icon(path), List.of());
    }

    private static AspectDefinition compound(
            String path,
            ResourceLocation first,
            ResourceLocation second
    ) {
        return new AspectDefinition(id(path), 0x123456, icon(path), List.of(first, second));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("magical_horizon", path);
    }

    private static ResourceLocation icon(String path) {
        return ResourceLocation.fromNamespaceAndPath(
                "magical_horizon",
                "textures/aspect/" + path + ".png"
        );
    }
}
