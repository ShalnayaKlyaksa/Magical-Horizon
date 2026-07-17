package ru.magical_horizon.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public final class EssentiaJarBlockItem extends BlockItem {
    public EssentiaJarBlockItem(Block block,Properties properties){super(block,properties);}
    @Override public void appendHoverText(ItemStack stack,@Nullable Level level,List<Component> tooltip,TooltipFlag flag){
        CompoundTag tag=BlockItem.getBlockEntityData(stack);
        if(tag!=null&&tag.contains("Aspect")&&tag.getInt("Amount")>0)tooltip.add(Component.literal(tag.getString("Aspect")+" x "+tag.getInt("Amount")).withStyle(ChatFormatting.GRAY));
        if(tag!=null&&tag.contains("AspectFilter"))tooltip.add(Component.translatable("tooltip.magical_horizon.essentia_filter",tag.getString("AspectFilter")).withStyle(ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack,level,tooltip,flag);
    }
}
