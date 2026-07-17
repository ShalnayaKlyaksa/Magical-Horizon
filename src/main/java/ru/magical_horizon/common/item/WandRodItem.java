package ru.magical_horizon.common.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.wand.WandRodMaterial;

import java.util.List;

public final class WandRodItem extends Item {
    private final WandRodMaterial material;

    public WandRodItem(WandRodMaterial material, Properties properties) {
        super(properties);
        this.material = material;
    }

    public WandRodMaterial material() {
        return material;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.capacity.text")
                .append(": " + material.capacity()));
    }
}
