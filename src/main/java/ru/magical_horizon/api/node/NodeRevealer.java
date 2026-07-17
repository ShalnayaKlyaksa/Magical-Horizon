package ru.magical_horizon.api.node;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface NodeRevealer {
    boolean revealsNodes(ItemStack stack, LivingEntity wearer);
}
