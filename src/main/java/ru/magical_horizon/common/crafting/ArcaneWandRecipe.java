package ru.magical_horizon.common.crafting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.api.wand.WandCapMaterial;
import ru.magical_horizon.api.wand.WandRodMaterial;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.common.item.WandCapItem;
import ru.magical_horizon.common.item.WandRodItem;
import ru.magical_horizon.common.registry.ModItems;


public final class ArcaneWandRecipe {
    private ArcaneWandRecipe() {}

    @Nullable
    public static Match find(Container grid) {
        Match stone = arcaneStone(grid);
        if (stone != null) return stone;
        Match lamp = arcaneLamp(grid);
        if (lamp != null) return lamp;
        Match matrix = infusionMatrix(grid);
        if (matrix != null) return matrix;
        Match goggles = revealingGoggles(grid);
        if (goggles != null) return goggles;

        ItemStack firstStack = grid.getItem(2);
        ItemStack secondStack = grid.getItem(6);
        if (!(firstStack.getItem() instanceof WandCapItem first)
                || !(secondStack.getItem() instanceof WandCapItem second)
                || first.material() != second.material()) return null;
        WandRodMaterial rod = rodMaterial(grid.getItem(4));
        if (rod == null) return null;
        for (int slot : new int[]{0, 1, 3, 5, 7, 8}) if (!grid.getItem(slot).isEmpty()) return null;

        
        
        if (first.material() == WandCapMaterial.IRON && rod == WandRodMaterial.WOOD) return null;
        int amount = WandAssemblyRecipe.assemblyVisCost(first.material(), rod);
        AspectList.Builder costs = AspectList.builder();
        for (ResourceLocation primal : CastingWandItem.PRIMALS) costs.add(primal, amount);
        return new Match(CastingWandItem.create(rod, first.material()), costs.build());
    }

    @Nullable
    private static Match arcaneStone(Container grid) {
        if (!(grid.getItem(4).getItem() instanceof ru.magical_horizon.common.item.AspectShardItem)) return null;
        for (int slot : new int[]{0, 1, 2, 3, 5, 6, 7, 8}) if (!grid.getItem(slot).is(Items.STONE)) return null;
        return new Match(new ItemStack(ModItems.ARCANE_STONE.get(), 9), AspectList.builder()
                .add(BuiltInAspects.TERRA, 1).add(BuiltInAspects.IGNIS, 1).build());
    }

    @Nullable
    private static Match arcaneLamp(Container grid) {
        if (!grid.getItem(0).isEmpty() || !grid.getItem(1).is(Items.DAYLIGHT_DETECTOR) || !grid.getItem(2).isEmpty()
                || !grid.getItem(3).is(Items.IRON_INGOT) || !grid.getItem(4).is(ModItems.ARCANE_STONE.get())
                || !grid.getItem(5).is(Items.IRON_INGOT) || !grid.getItem(6).isEmpty()
                || !grid.getItem(7).is(ModItems.NITOR.get()) || !grid.getItem(8).isEmpty()) return null;
        return new Match(new ItemStack(ModItems.ARCANE_LAMP.get()), AspectList.builder()
                .add(BuiltInAspects.IGNIS, 8).add(BuiltInAspects.AER, 8)
                .add(BuiltInAspects.AQUA, 4).add(BuiltInAspects.PERDITIO, 4).build());
    }

    
    @Nullable
    private static Match infusionMatrix(Container grid) {
        for (int slot : new int[]{0, 2, 6, 8}) if (!grid.getItem(slot).is(ModItems.ARCANE_STONE.get())) return null;
        for (int slot : new int[]{1, 3, 5, 7}) {
            if (!(grid.getItem(slot).getItem() instanceof ru.magical_horizon.common.item.AspectShardItem)) return null;
        }
        if (!grid.getItem(4).is(Items.ENDER_PEARL)) return null;
        return new Match(new ItemStack(ModItems.INFUSION_MATRIX.get()), AspectList.builder()
                .add(BuiltInAspects.ORDO, 40).build());
    }

    @Nullable
    private static Match revealingGoggles(Container grid) {
        if (!grid.getItem(0).is(Items.LEATHER)
                || !grid.getItem(1).is(Items.GOLD_INGOT)
                || !grid.getItem(2).is(Items.LEATHER)
                || !grid.getItem(3).is(Items.LEATHER)
                || !grid.getItem(4).isEmpty()
                || !grid.getItem(5).is(Items.LEATHER)
                || !grid.getItem(6).is(ModItems.THAUMOMETER.get())
                || !grid.getItem(7).is(Items.GOLD_INGOT)
                || !grid.getItem(8).is(ModItems.THAUMOMETER.get())) return null;
        return new Match(new ItemStack(ModItems.GOGGLES_OF_REVEALING.get()), AspectList.builder()
                .add(BuiltInAspects.AER, 5)
                .add(BuiltInAspects.IGNIS, 5)
                .add(BuiltInAspects.AQUA, 5)
                .add(BuiltInAspects.TERRA, 5)
                .add(BuiltInAspects.PERDITIO, 3)
                .add(BuiltInAspects.ORDO, 3)
                .build());
    }

    @Nullable
    private static WandRodMaterial rodMaterial(ItemStack stack) {
        if (stack.is(Items.STICK)) return WandRodMaterial.WOOD;
        return stack.getItem() instanceof WandRodItem rod ? rod.material() : null;
    }

    public record Match(ItemStack result, AspectList costs) {}
}
