package ru.magical_horizon.api.aspect;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AspectListTest {
    @Test
    void mergesAmountsAndPreservesStableOrder() {
        AspectList first = AspectList.builder()
                .add(id("terra"), 3)
                .add(id("aer"), 2)
                .build();
        AspectList second = AspectList.builder()
                .add(id("aer"), 5)
                .add(id("ignis"), 1)
                .build();

        AspectList result = first.plus(second);

        assertEquals(7, result.get(id("aer")));
        assertEquals(1, result.get(id("ignis")));
        assertEquals(3, result.get(id("terra")));
        assertEquals(11, result.totalAmount());
        assertEquals(
                java.util.List.of(id("aer"), id("ignis"), id("terra")),
                java.util.List.copyOf(result.asMap().keySet())
        );
    }

    @Test
    void scalesWithoutMutatingOriginal() {
        AspectList original = AspectList.of(id("aer"), 4);

        AspectList scaled = original.scaled(3);

        assertEquals(4, original.get(id("aer")));
        assertEquals(12, scaled.get(id("aer")));
        assertSame(original, original.scaled(1));
    }

    @Test
    void rejectsNonPositiveAmountsAndOverflow() {
        assertThrows(IllegalArgumentException.class, () -> AspectList.of(id("aer"), 0));
        assertThrows(
                ArithmeticException.class,
                () -> AspectList.builder()
                        .add(id("aer"), Integer.MAX_VALUE)
                        .add(id("aer"), 1)
            );
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("magical_horizon", path);
    }
}
