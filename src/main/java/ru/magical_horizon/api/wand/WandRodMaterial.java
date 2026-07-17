package ru.magical_horizon.api.wand;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.BuiltInAspects;

public enum WandRodMaterial {
    WOOD("wood", 25, 1, null),
    GREATWOOD("greatwood", 50, 3, null),
    OBSIDIAN("obsidian", 75, 6, BuiltInAspects.TERRA),
    BLAZE("blaze", 75, 6, BuiltInAspects.IGNIS),
    ICE("ice", 75, 6, BuiltInAspects.AQUA),
    QUARTZ("quartz", 75, 6, BuiltInAspects.ORDO),
    BONE("bone", 75, 6, BuiltInAspects.PERDITIO),
    REED("reed", 75, 6, BuiltInAspects.AER),
    SILVERWOOD("silverwood", 100, 9, null);

    private final String tag;
    private final int capacity;
    private final int craftCost;
    @Nullable
    private final ResourceLocation regenerationAspect;

    WandRodMaterial(String tag, int capacity, int craftCost, @Nullable ResourceLocation regenerationAspect) {
        this.tag = tag;
        this.capacity = capacity;
        this.craftCost = craftCost;
        this.regenerationAspect = regenerationAspect;
    }

    public String tag() {
        return tag;
    }

    public int capacity() {
        return capacity;
    }

    public int craftCost() {
        return craftCost;
    }

    @Nullable
    public ResourceLocation regenerationAspect() {
        return regenerationAspect;
    }

    public ResourceLocation modelTexture() {
        return MagicalHorizon.id("textures/model/wand_rod_" + tag + ".png");
    }

    public static WandRodMaterial byTag(String tag) {
        for (WandRodMaterial value : values()) {
            if (value.tag.equals(tag)) return value;
        }
        return WOOD;
    }
}
