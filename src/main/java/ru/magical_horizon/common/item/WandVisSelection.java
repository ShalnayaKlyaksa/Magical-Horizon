package ru.magical_horizon.common.item;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;

import java.util.List;
import java.util.function.ToIntFunction;


public final class WandVisSelection {
    private WandVisSelection() {
    }

    



    @Nullable
    public static ResourceLocation select(
            AspectList nodeVis,
            List<ResourceLocation> primalOrder,
            ToIntFunction<ResourceLocation> storedVis,
            int maximumVis,
            boolean preserveLastPoint
    ) {
        ResourceLocation selected = null;
        int largest = Integer.MIN_VALUE;
        for (ResourceLocation aspect : primalOrder) {
            int available = nodeVis.get(aspect);
            if (available <= (preserveLastPoint ? 1 : 0) || storedVis.applyAsInt(aspect) >= maximumVis) {
                continue;
            }
            if (available > largest) {
                largest = available;
                selected = aspect;
            }
        }
        return selected;
    }
}
