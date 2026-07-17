package ru.magical_horizon.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.wand.WandCapMaterial;

import java.util.List;

public final class WandCapItem extends Item {
    private final WandCapMaterial material;

    public WandCapItem(WandCapMaterial material, Properties properties) {
        super(properties);
        this.material = material;
    }

    public WandCapMaterial material() {
        return material;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.magical_horizon.wand_cap.vis_cost",
                Math.round(material.baseCostModifier() * 100.0F)).withStyle(ChatFormatting.DARK_PURPLE));
    }
}
