package ru.magical_horizon.common.item;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectList;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WandVisSelectionTest {
    private static final ResourceLocation AER = id("aer");
    private static final ResourceLocation TERRA = id("terra");
    private static final ResourceLocation IGNIS = id("ignis");
    private static final List<ResourceLocation> ORDER = List.of(AER, TERRA, IGNIS);

    @Test
    void drainsLargestAvailableReservoirAndSkipsFullChannels() {
        AspectList node = AspectList.builder().add(AER, 8).add(TERRA, 20).add(IGNIS, 14).build();
        Map<ResourceLocation, Integer> wand = Map.of(AER, 0, TERRA, 2_500, IGNIS, 0);

        assertEquals(IGNIS, WandVisSelection.select(node, ORDER,
                aspect -> wand.getOrDefault(aspect, 0), 2_500, false));
    }

    @Test
    void stopsWhenEveryPresentChannelIsFull() {
        AspectList node = AspectList.builder().add(AER, 8).add(TERRA, 20).build();

        assertNull(WandVisSelection.select(node, ORDER, ignored -> 2_500, 2_500, false));
    }

    @Test
    void preservationSkipsTheLastPoint() {
        AspectList node = AspectList.builder().add(AER, 1).add(TERRA, 7).build();

        assertEquals(TERRA, WandVisSelection.select(node, ORDER, ignored -> 0, 2_500, true));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("magical_horizon", path);
    }
}
