package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.entity.ArcanePedestalBlockEntity;

public final class ArcanePedestalBlock extends BaseEntityBlock {
    public ArcanePedestalBlock(Properties properties) { super(properties); }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ArcanePedestalBlockEntity(pos, state); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                            InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ArcanePedestalBlockEntity pedestal)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!pedestal.item().isEmpty()) {
            ItemStack taken = pedestal.removeItem();
            if (!player.getInventory().add(taken)) player.drop(taken, false);
        } else if (!held.isEmpty()) {
            pedestal.setItem(held.copyWithCount(1));
            if (!player.getAbilities().instabuild) held.shrink(1);
        } else return InteractionResult.PASS;
        return InteractionResult.CONSUME;
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && level.getBlockEntity(pos) instanceof ArcanePedestalBlockEntity pedestal
                && !pedestal.item().isEmpty()) net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), pedestal.item());
        super.onRemove(state, level, pos, replacement, moving);
    }
}
