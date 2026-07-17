package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.entity.EssentiaTubeBlockEntity;
import ru.magical_horizon.common.essentia.EssentiaTransport;

public final class EssentiaTubeBlock extends BaseEntityBlock {
    private static final VoxelShape CORE=box(5.5,5.5,5.5,10.5,10.5,10.5);
    public EssentiaTubeBlock(Properties properties){super(properties);}
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new EssentiaTubeBlockEntity(pos,state);}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){
        VoxelShape shape=CORE;
        for(Direction d:Direction.values()) if(level.getBlockEntity(pos.relative(d)) instanceof EssentiaTransport transport && transport.isConnectable(d.getOpposite())) shape=Shapes.or(shape,arm(d));
        return shape;
    }
    private static VoxelShape arm(Direction d){return switch(d){case DOWN->box(6.75,0,6.75,9.25,8,9.25);case UP->box(6.75,8,6.75,9.25,16,9.25);case NORTH->box(6.75,6.75,0,9.25,9.25,8);case SOUTH->box(6.75,6.75,8,9.25,9.25,16);case WEST->box(0,6.75,6.75,8,9.25,9.25);case EAST->box(8,6.75,6.75,16,9.25,9.25);};}
    @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level,BlockState state,net.minecraft.world.level.block.entity.BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,ru.magical_horizon.common.registry.ModBlockEntities.ESSENTIA_TUBE.get(),EssentiaTubeBlockEntity::serverTick);}
}
