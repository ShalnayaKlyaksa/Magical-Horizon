package ru.magical_horizon.common.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class EssentiaLabelItem extends Item {
    public EssentiaLabelItem(Properties properties){super(properties);}
    @Nullable public static ResourceLocation aspect(ItemStack stack){return stack.hasTag()&&stack.getTag().contains("Aspect")?ResourceLocation.tryParse(stack.getTag().getString("Aspect")):null;}
    public static ItemStack forAspect(ResourceLocation aspect){ItemStack stack=new ItemStack(ru.magical_horizon.common.registry.ModItems.ESSENTIA_LABEL.get());stack.getOrCreateTag().putString("Aspect",aspect.toString());return stack;}
}
