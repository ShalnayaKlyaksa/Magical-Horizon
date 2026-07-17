package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.common.alchemy.CrucibleRecipes;
import ru.magical_horizon.common.aspect.AspectListNbt;
import ru.magical_horizon.common.essentia.EssentiaHelper;
import ru.magical_horizon.common.essentia.EssentiaTransport;
import ru.magical_horizon.common.registry.ModBlockEntities;
import ru.magical_horizon.common.registry.ModBlocks;

public final class ThaumatoriumBlockEntity extends BlockEntity implements WorldlyContainer, EssentiaTransport {
    private final NonNullList<ItemStack> items=NonNullList.withSize(1,ItemStack.EMPTY);
    private AspectList essentia=AspectList.empty();
    @Nullable private ResourceLocation currentSuction;
    private int ticks;
    public ThaumatoriumBlockEntity(BlockPos pos,BlockState state){super(ModBlockEntities.THAUMATORIUM.get(),pos,state);}

    public static void serverTick(Level level,BlockPos pos,BlockState state,ThaumatoriumBlockEntity machine){
        if(level.isClientSide||++machine.ticks%5!=0||level.hasNeighborSignal(pos)||!machine.heated())return;
        ItemStack catalyst=machine.items.get(0); if(catalyst.isEmpty()){machine.currentSuction=null;return;}
        CrucibleRecipes.Recipe recipe=CrucibleRecipes.findMachine(catalyst); if(recipe==null){machine.currentSuction=null;return;}
        machine.currentSuction=recipe.aspects().asMap().keySet().stream().filter(id->machine.essentia.get(id)<recipe.aspects().get(id)).findFirst().orElse(null);
        if(machine.currentSuction!=null){machine.fillOne();return;}
        if(CrucibleRecipes.contains(machine.essentia,recipe.aspects()))machine.complete(recipe);
    }
    private boolean heated(){if(level==null)return false;BlockState heat=level.getBlockState(worldPosition.below(2));return heat.is(Blocks.FIRE)||heat.is(Blocks.SOUL_FIRE)||heat.is(ModBlocks.NITOR.get())||!heat.getFluidState().isEmpty();}
    private void fillOne(){if(level==null||currentSuction==null)return;for(Direction direction:Direction.values()){
        if(direction==front()||direction==Direction.DOWN)continue;EssentiaTransport source=EssentiaHelper.transportAt(level,worldPosition,direction);if(source==null)continue;Direction face=direction.getOpposite();
        if(source.getEssentiaAmount(face)>0&&source.getSuctionAmount(face)<128&&128>=source.getMinimumSuction()&&source.takeEssentia(currentSuction,1,face)>0){essentia=essentia.plus(AspectList.of(currentSuction,1));sync();return;}
    }}
    private void complete(CrucibleRecipes.Recipe recipe){if(level==null)return;items.get(0).shrink(1);essentia=AspectList.empty();Direction out=front();ItemEntity item=new ItemEntity(level,worldPosition.getX()+.5+out.getStepX()*.66,worldPosition.getY()+.33,worldPosition.getZ()+.5+out.getStepZ()*.66,recipe.result().copy());item.setDeltaMovement(out.getStepX()*.075,.025,out.getStepZ()*.075);level.addFreshEntity(item);currentSuction=null;sync();}
    private Direction front(){BlockState state=getBlockState();return state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)?state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING):Direction.NORTH;}
    public AspectList stored(){return essentia;}

    @Override public boolean isConnectable(Direction face){return face!=front();}@Override public boolean canInputFrom(Direction face){return face!=front();}@Override public boolean canOutputTo(Direction face){return false;}
    @Override public void setSuction(@Nullable ResourceLocation aspect,int amount){currentSuction=aspect;}@Override public @Nullable ResourceLocation getSuctionType(Direction face){return currentSuction;}@Override public int getSuctionAmount(Direction face){return currentSuction==null?0:128;}
    @Override public @Nullable ResourceLocation getEssentiaType(Direction face){return null;}@Override public int getEssentiaAmount(Direction face){return 0;}@Override public int getMinimumSuction(){return 0;}@Override public int takeEssentia(ResourceLocation a,int n,Direction f){return 0;}
    @Override public int addEssentia(ResourceLocation aspect,int amount,Direction face){if(!canInputFrom(face)||currentSuction==null||!currentSuction.equals(aspect)||amount<=0)return 0;essentia=essentia.plus(AspectList.of(aspect,1));sync();return 1;}

    private void sync(){setChanged();if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
    @Override public int getContainerSize(){return 1;}@Override public boolean isEmpty(){return items.get(0).isEmpty();}@Override public ItemStack getItem(int i){return items.get(0);}@Override public ItemStack removeItem(int i,int n){ItemStack r=ContainerHelper.removeItem(items,0,n);sync();return r;}@Override public ItemStack removeItemNoUpdate(int i){return ContainerHelper.takeItem(items,0);}@Override public void setItem(int i,ItemStack s){items.set(0,s);if(s.getCount()>64)s.setCount(64);sync();}@Override public boolean stillValid(Player p){return level!=null&&level.getBlockEntity(worldPosition)==this&&p.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64;}@Override public void clearContent(){items.clear();}
    @Override public int[] getSlotsForFace(Direction side){return new int[]{0};}@Override public boolean canPlaceItemThroughFace(int s,ItemStack st,@Nullable Direction d){return true;}@Override public boolean canTakeItemThroughFace(int s,ItemStack st,Direction d){return true;}
    @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);ContainerHelper.saveAllItems(tag,items);tag.put("Essentia",AspectListNbt.writeTc4(essentia));if(currentSuction!=null)tag.putString("Suction",currentSuction.toString());}
    @Override public void load(CompoundTag tag){super.load(tag);ContainerHelper.loadAllItems(tag,items);essentia=AspectListNbt.readTc4(tag,"Essentia");currentSuction=tag.contains("Suction")?ResourceLocation.tryParse(tag.getString("Suction")):null;}
}
