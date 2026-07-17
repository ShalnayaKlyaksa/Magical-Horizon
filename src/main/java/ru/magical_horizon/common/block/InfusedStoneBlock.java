package ru.magical_horizon.common.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import ru.magical_horizon.MagicalHorizon;

import java.util.List;

public final class InfusedStoneBlock extends DropExperienceBlock {
    private final int color;
    private final String shardId;

    public InfusedStoneBlock(Properties properties, int color, String shardId) {
        super(properties, UniformInt.of(0, 3));
        this.color = color;
        this.shardId = shardId;
    }

    public int color() {
        return color;
    }

    @Override
    public List<ItemStack> getDrops(net.minecraft.world.level.block.state.BlockState state, LootParams.Builder builder) {
        ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
        if (tool == null || !tool.isCorrectToolForDrops(state)) return List.of();
        if (tool != null && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0) {
            return List.of(new ItemStack(this));
        }
        int fortune = tool == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);
        int amount = 1 + builder.getLevel().random.nextInt(2 + fortune);
        return List.of(new ItemStack(BuiltInRegistries.ITEM.get(MagicalHorizon.id(shardId)), amount));
    }
}
