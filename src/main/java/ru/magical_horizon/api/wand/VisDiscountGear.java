package ru.magical_horizon.api.wand;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface VisDiscountGear {
    int getVisDiscount(ItemStack stack, LivingEntity wearer, ResourceLocation aspect);
}
