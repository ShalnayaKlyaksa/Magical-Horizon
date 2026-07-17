package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;import net.minecraft.core.Direction;import net.minecraft.world.item.context.BlockPlaceContext;import net.minecraft.world.level.Level;import net.minecraft.world.level.block.BaseEntityBlock;import net.minecraft.world.level.block.RenderShape;import net.minecraft.world.level.block.entity.BlockEntity;import net.minecraft.world.level.block.state.BlockState;import net.minecraft.world.level.block.state.StateDefinition;import net.minecraft.world.level.block.state.properties.BlockStateProperties;import org.jetbrains.annotations.Nullable;import ru.magical_horizon.common.block.entity.ThaumatoriumBlockEntity;

public final class ThaumatoriumBlock extends BaseEntityBlock{
 public ThaumatoriumBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));}
 @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,c.getHorizontalDirection().getOpposite());}
 @Nullable @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new ThaumatoriumBlockEntity(p,s);}@Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l,BlockState s,net.minecraft.world.level.block.entity.BlockEntityType<T> t){return l.isClientSide?null:createTickerHelper(t,ru.magical_horizon.common.registry.ModBlockEntities.THAUMATORIUM.get(),ThaumatoriumBlockEntity::serverTick);}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block,BlockState>b){b.add(BlockStateProperties.HORIZONTAL_FACING);}
}
