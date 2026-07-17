package ru.magical_horizon.common.aspect;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectDefinition;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AspectCompositionTest {
    @Test
    void directComponentsConnectInEitherDirection() {
        ResourceLocation aer = id("aer");
        ResourceLocation ignis = id("ignis");
        ResourceLocation lux = id("lux");
        AspectRegistrySnapshot registry = registry(aer, ignis, lux);

        assertTrue(AspectComposition.connects(aer, lux, registry, ignored -> true));
        assertTrue(AspectComposition.connects(lux, ignis, registry, ignored -> true));
        assertFalse(AspectComposition.connects(aer, ignis, registry, ignored -> true));
    }

    @Test
    void combinationFindsCompoundRegardlessOfComponentOrder() {
        ResourceLocation aer = id("aer");
        ResourceLocation ignis = id("ignis");
        ResourceLocation lux = id("lux");
        AspectRegistrySnapshot registry = registry(aer, ignis, lux);

        assertEquals(lux, AspectComposition.combinationResult(aer, ignis, registry).orElseThrow().id());
        assertEquals(lux, AspectComposition.combinationResult(ignis, aer, registry).orElseThrow().id());
        assertTrue(AspectComposition.combinationResult(aer, aer, registry).isEmpty());
    }

    private static AspectRegistrySnapshot registry(ResourceLocation aer, ResourceLocation ignis,
                                                   ResourceLocation lux) {
        return AspectRegistrySnapshot.create(1, List.of(
                definition(aer, List.of()),
                definition(ignis, List.of()),
                definition(lux, List.of(aer, ignis))
        ));
    }

    private static AspectDefinition definition(ResourceLocation id, List<ResourceLocation> components) {
        return new AspectDefinition(id, 0xFFFFFF, id("textures/aspect/" + id.getPath() + ".png"), components);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("magical_horizon", path);
    }
}
