package ru.magical_horizon.common.crafting;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import ru.magical_horizon.api.wand.WandCapMaterial;
import ru.magical_horizon.api.wand.WandRodMaterial;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.common.item.WandCapItem;
import ru.magical_horizon.common.item.WandRodItem;
import ru.magical_horizon.common.registry.ModRecipeSerializers;


public final class WandAssemblyRecipe extends CustomRecipe {
    public WandAssemblyRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        if (container.getWidth() != 3 || container.getHeight() != 3) return false;
        ItemStack topCap = container.getItem(2);
        ItemStack rod = container.getItem(4);
        ItemStack bottomCap = container.getItem(6);
        if (!(topCap.getItem() instanceof WandCapItem first)
                || !(bottomCap.getItem() instanceof WandCapItem second)
                || first.material() != second.material()
                || first.material() != WandCapMaterial.IRON
                || rodMaterial(rod) != WandRodMaterial.WOOD) return false;
        for (int slot : new int[]{0, 1, 3, 5, 7, 8}) {
            if (!container.getItem(slot).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registries) {
        if (!(container.getItem(2).getItem() instanceof WandCapItem cap)) return ItemStack.EMPTY;
        WandRodMaterial rod = rodMaterial(container.getItem(4));
        return rod != WandRodMaterial.WOOD || cap.material() != WandCapMaterial.IRON
                ? ItemStack.EMPTY
                : CastingWandItem.create(rod, cap.material());
    }

    
    public static int assemblyVisCost(WandCapMaterial cap, WandRodMaterial rod) {
        return cap.craftCost() * rod.craftCost();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.WAND_ASSEMBLY.get();
    }

    private static WandRodMaterial rodMaterial(ItemStack stack) {
        if (stack.is(Items.STICK)) return WandRodMaterial.WOOD;
        return stack.getItem() instanceof WandRodItem rod ? rod.material() : null;
    }
}
