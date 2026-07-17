package ru.magical_horizon.common.infusion;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import ru.magical_horizon.api.aspect.AspectList;

import java.util.List;

public record InfusionRecipe(String research, ItemStack output, int instability,
                             AspectList essentia, Ingredient central, List<Ingredient> components) {
    public InfusionRecipe {
        output = output.copy();
        components = List.copyOf(components);
    }
}
