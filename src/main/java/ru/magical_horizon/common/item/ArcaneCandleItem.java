package ru.magical_horizon.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.ArcaneCandleBlock;

public final class ArcaneCandleItem extends BlockItem {
    private static final String TAG_COLOR = "mh_candle_color";

    public ArcaneCandleItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack forColor(Item item, int color) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTag().putInt(TAG_COLOR, Math.max(0, Math.min(15, color)));
        return stack;
    }

    public static int color(ItemStack stack) {
        return stack.hasTag() ? Math.max(0, Math.min(15, stack.getTag().getInt(TAG_COLOR))) : 0;
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        return state == null ? null : state.setValue(ArcaneCandleBlock.COLOR, color(context.getItemInHand()));
    }
}
