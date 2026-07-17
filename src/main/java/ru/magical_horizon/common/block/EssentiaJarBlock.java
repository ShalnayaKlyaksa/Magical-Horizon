package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.entity.EssentiaJarBlockEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.ItemStack;
import ru.magical_horizon.common.item.EssentiaLabelItem;
import ru.magical_horizon.common.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import java.util.List;

public final class EssentiaJarBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE=box(3,0,3,13,14,13);
    public EssentiaJarBlock(Properties properties){super(properties);}
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new EssentiaJarBlockEntity(pos,state);}
    @Override public RenderShape getRenderShape(BlockState state){return RenderShape.INVISIBLE;}
    @Override public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context){return SHAPE;}
    @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level level,BlockState state,net.minecraft.world.level.block.entity.BlockEntityType<T> type){return level.isClientSide?null:createTickerHelper(type,ru.magical_horizon.common.registry.ModBlockEntities.ESSENTIA_JAR.get(),EssentiaJarBlockEntity::serverTick);}
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(!(level.getBlockEntity(pos) instanceof EssentiaJarBlockEntity jar))return InteractionResult.PASS;ItemStack held=player.getItemInHand(hand);
        if(held.is(ModItems.ESSENTIA_LABEL.get())){var selected=EssentiaLabelItem.aspect(held);if(selected==null)selected=jar.aspect();if(selected==null)return InteractionResult.PASS;if(!level.isClientSide){jar.setFilter(selected);if(!player.getAbilities().instabuild)held.shrink(1);}return InteractionResult.sidedSuccess(level.isClientSide);}
        if(player.isShiftKeyDown()&&held.isEmpty()&&jar.filter()!=null){if(!level.isClientSide){ItemStack label=EssentiaLabelItem.forAspect(jar.filter());jar.setFilter(null);if(!player.getInventory().add(label))player.drop(label,false);}return InteractionResult.sidedSuccess(level.isClientSide);}
        return InteractionResult.PASS;
    }
    @Override public List<ItemStack> getDrops(BlockState state,LootParams.Builder builder){
        ItemStack stack=new ItemStack(ModItems.ESSENTIA_JAR.get());
        if(builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof EssentiaJarBlockEntity jar){
            CompoundTag tag=jar.getUpdateTag();
            BlockItem.setBlockEntityData(stack,ru.magical_horizon.common.registry.ModBlockEntities.ESSENTIA_JAR.get(),tag);
        }
        return List.of(stack);
    }
}
