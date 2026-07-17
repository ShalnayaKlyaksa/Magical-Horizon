package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.entity.AuraNodeBlockEntity;
import ru.magical_horizon.common.registry.ModBlockEntities;


public final class SilverwoodNodeLogBlock extends RotatedPillarBlock implements EntityBlock {
    public SilverwoodNodeLogBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AuraNodeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.AURA_NODE.get()) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<AuraNodeBlockEntity>) AuraNodeBlockEntity::serverTick;
    }
}
