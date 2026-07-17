package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.entity.InfusionMatrixBlockEntity;
import ru.magical_horizon.common.registry.ModBlockEntities;

public final class RunicMatrixBlock extends BaseEntityBlock {
    public RunicMatrixBlock(Properties properties) { super(properties); }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new InfusionMatrixBlockEntity(pos, state); }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.INFUSION_MATRIX.get(), InfusionMatrixBlockEntity::serverTick);
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!level.isClientSide && !state.is(replacement.getBlock())
                && level.getBlockEntity(pos) instanceof InfusionMatrixBlockEntity matrix && matrix.crafting()) {
            level.explode(null, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 2.0F, Level.ExplosionInteraction.BLOCK);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
