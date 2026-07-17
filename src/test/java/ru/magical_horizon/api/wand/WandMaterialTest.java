package ru.magical_horizon.api.wand;

import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.common.crafting.WandAssemblyRecipe;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WandMaterialTest {
    @Test
    void tc4RodCapacitiesArePreserved() {
        assertEquals(25, WandRodMaterial.WOOD.capacity());
        assertEquals(50, WandRodMaterial.GREATWOOD.capacity());
        assertEquals(75, WandRodMaterial.OBSIDIAN.capacity());
        assertEquals(75, WandRodMaterial.BLAZE.capacity());
        assertEquals(75, WandRodMaterial.ICE.capacity());
        assertEquals(75, WandRodMaterial.QUARTZ.capacity());
        assertEquals(75, WandRodMaterial.BONE.capacity());
        assertEquals(75, WandRodMaterial.REED.capacity());
        assertEquals(100, WandRodMaterial.SILVERWOOD.capacity());
    }

    @Test
    void tc4CapModifiersArePreserved() {
        assertEquals(1.1F, WandCapMaterial.IRON.costModifier(BuiltInAspects.AER));
        assertEquals(1.0F, WandCapMaterial.GOLD.costModifier(BuiltInAspects.AER));
        assertEquals(1.0F, WandCapMaterial.COPPER.costModifier(BuiltInAspects.ORDO));
        assertEquals(1.1F, WandCapMaterial.COPPER.costModifier(BuiltInAspects.AER));
        assertEquals(0.95F, WandCapMaterial.SILVER.costModifier(BuiltInAspects.IGNIS));
        assertEquals(1.0F, WandCapMaterial.SILVER.costModifier(BuiltInAspects.ORDO));
        assertEquals(0.9F, WandCapMaterial.THAUMIUM.costModifier(BuiltInAspects.AER));
        assertEquals(0.8F, WandCapMaterial.VOID.costModifier(BuiltInAspects.AER));
    }

    @Test
    void assemblyCostUsesOriginalProductFormula() {
        assertEquals(1, WandAssemblyRecipe.assemblyVisCost(WandCapMaterial.IRON, WandRodMaterial.WOOD));
        assertEquals(18, WandAssemblyRecipe.assemblyVisCost(WandCapMaterial.THAUMIUM, WandRodMaterial.GREATWOOD));
        assertEquals(81, WandAssemblyRecipe.assemblyVisCost(WandCapMaterial.VOID, WandRodMaterial.SILVERWOOD));
    }
}
