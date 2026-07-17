package ru.magical_horizon.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.node.NodeRevealer;
import ru.magical_horizon.api.wand.VisDiscountGear;

import java.util.List;


public final class GogglesOfRevealingItem extends ArmorItem implements NodeRevealer, VisDiscountGear {
    public GogglesOfRevealingItem(Properties properties) {
        super(Tc4ArmorMaterials.SPECIAL, Type.HELMET, properties.durability(350));
    }

    @Override public boolean revealsNodes(ItemStack stack, LivingEntity wearer) { return true; }
    @Override public int getVisDiscount(ItemStack stack, LivingEntity wearer, ResourceLocation aspect) { return 5; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.visdiscount", 5).withStyle(ChatFormatting.DARK_PURPLE));
    }
}
