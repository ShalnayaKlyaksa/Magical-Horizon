package ru.magical_horizon.api.wand;

import net.minecraft.resources.ResourceLocation;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.BuiltInAspects;

import java.util.Set;

public enum WandCapMaterial {
    IRON("iron", 1.1F, Set.of(), 1.1F, 1),
    GOLD("gold", 1.0F, Set.of(), 1.0F, 3),
    COPPER("copper", 1.1F, Set.of(BuiltInAspects.ORDO, BuiltInAspects.PERDITIO), 1.0F, 2),
    SILVER("silver", 1.0F, Set.of(BuiltInAspects.AER, BuiltInAspects.TERRA,
            BuiltInAspects.IGNIS, BuiltInAspects.AQUA), 0.95F, 4),
    THAUMIUM("thaumium", 0.9F, Set.of(), 0.9F, 6),
    VOID("void", 0.8F, Set.of(), 0.8F, 9);

    private final String tag;
    private final float baseCostModifier;
    private final Set<ResourceLocation> specialAspects;
    private final float specialCostModifier;
    private final int craftCost;

    WandCapMaterial(String tag, float baseCostModifier, Set<ResourceLocation> specialAspects,
                    float specialCostModifier, int craftCost) {
        this.tag = tag;
        this.baseCostModifier = baseCostModifier;
        this.specialAspects = specialAspects;
        this.specialCostModifier = specialCostModifier;
        this.craftCost = craftCost;
    }

    public String tag() {
        return tag;
    }

    public float costModifier(ResourceLocation aspect) {
        return specialAspects.contains(aspect) ? specialCostModifier : baseCostModifier;
    }

    public float baseCostModifier() {
        return baseCostModifier;
    }

    public int craftCost() {
        return craftCost;
    }

    public ResourceLocation modelTexture() {
        return MagicalHorizon.id("textures/model/wand_cap_" + tag + ".png");
    }

    public static WandCapMaterial byTag(String tag) {
        for (WandCapMaterial value : values()) {
            if (value.tag.equals(tag)) return value;
        }
        return IRON;
    }
}
