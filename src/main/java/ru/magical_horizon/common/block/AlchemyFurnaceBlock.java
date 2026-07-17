package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.entity.AlchemyFurnaceBlockEntity;

public final class AlchemyFurnaceBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING; public static final BooleanProperty LIT=BlockStateProperties.LIT;
    public AlchemyFurnaceBlock(Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,net.minecraft.core.Direction.NORTH).setValue(LIT,false));}
    @Nullable @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new AlchemyFurnaceBlockEntity(p,s);}
    @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
    @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l,BlockState s,net.minecraft.world.level.block.entity.BlockEntityType<T> t){return l.isClientSide?null:createTickerHelper(t,ru.magical_horizon.common.registry.ModBlockEntities.ALCHEMY_FURNACE.get(),(level,pos,state,be)->{boolean before=be.isBurning();AlchemyFurnaceBlockEntity.serverTick(level,pos,state,be);if(before!=be.isBurning())level.setBlock(pos,state.setValue(LIT,be.isBurning()),3);});}
    @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand h,BlockHitResult hit){if(!l.isClientSide&&player instanceof ServerPlayer sp&&l.getBlockEntity(p) instanceof MenuProvider provider)NetworkHooks.openScreen(sp,provider,p);return InteractionResult.sidedSuccess(l.isClientSide);}
    @Override public void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){if(!old.is(next.getBlock())&&level.getBlockEntity(pos) instanceof AlchemyFurnaceBlockEntity be)Containers.dropContents(level,pos,be);super.onRemove(old,level,pos,next,moving);}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block,BlockState> b){b.add(FACING,LIT);}
}
