package ru.magical_horizon.common.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.magical_horizon.api.WarpingGear;


public final class VoidArmorItem extends ArmorItem implements WarpingGear {
    public VoidArmorItem(Type type, Properties properties) {
        super(Tc4ArmorMaterials.VOID, type, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide && stack.isDamaged() && entity.tickCount % 20 == 0) repairOne(stack);
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (!level.isClientSide && stack.isDamaged() && player.tickCount % 20 == 0) repairOne(stack);
    }

    private static void repairOne(ItemStack stack) {
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
    }

    @Override public int getWarp(ItemStack stack, Player wearer) { return 1; }
}
