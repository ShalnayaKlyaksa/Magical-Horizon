package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.common.aspect.AspectListNbt;
import ru.magical_horizon.common.menu.AlchemyFurnaceMenu;
import ru.magical_horizon.common.registry.ModBlockEntities;
import ru.magical_horizon.common.research.Tc4ObjectAspectTags;

import java.util.ArrayList;
import java.util.List;

public final class AlchemyFurnaceBlockEntity extends BlockEntity implements WorldlyContainer, net.minecraft.world.MenuProvider {
    public static final int CAPACITY = 50;
    private static final int[] INPUT = {0};
    private static final int[] FUEL = {1};
    private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private AspectList aspects = AspectList.empty();
    private int burnTime;
    private int currentBurnTime;
    private int cookTime;
    private int smeltTime = 100;
    private int ticks;
    private final ContainerData data = new ContainerData() {
        @Override public int get(int index) { return switch (index) { case 0 -> burnTime; case 1 -> currentBurnTime; case 2 -> cookTime; case 3 -> smeltTime; case 4 -> aspects.totalAmount(); default -> 0; }; }
        @Override public void set(int index, int value) { switch (index) { case 0 -> burnTime=value; case 1 -> currentBurnTime=value; case 2 -> cookTime=value; case 3 -> smeltTime=value; } }
        @Override public int getCount() { return 5; }
    };

    public AlchemyFurnaceBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.ALCHEMY_FURNACE.get(), pos, state); }
    public AspectList aspects() { return aspects; }
    public boolean isBurning() { return burnTime > 0; }
    public ContainerData data() { return data; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AlchemyFurnaceBlockEntity furnace) {
        if (level.isClientSide) return;
        boolean wasBurning = furnace.isBurning();
        if (furnace.burnTime > 0) furnace.burnTime--;
        furnace.ticks++;
        if (furnace.ticks % 40 == 0 && !furnace.aspects.isEmpty()) furnace.distributeToAlembics(level, pos);

        if (furnace.burnTime == 0 && furnace.canSmelt()) {
            furnace.currentBurnTime = furnace.burnTime = ForgeHooks.getBurnTime(furnace.items.get(1), RecipeType.SMELTING);
            if (furnace.burnTime > 0) {
                ItemStack fuel = furnace.items.get(1);
                ItemStack remainder = fuel.getCraftingRemainingItem();
                fuel.shrink(1);
                if (fuel.isEmpty()) furnace.items.set(1, remainder);
            }
        }
        if (furnace.isBurning() && furnace.canSmelt()) {
            furnace.cookTime++;
            if (furnace.cookTime >= furnace.smeltTime) { furnace.cookTime = 0; furnace.smeltItem(); }
        } else furnace.cookTime = 0;

        if (wasBurning != furnace.isBurning() || furnace.ticks % 20 == 0) furnace.sync();
    }

    private boolean canSmelt() {
        ItemStack input = items.get(0);
        if (input.isEmpty()) return false;
        AspectList tags = Tc4ObjectAspectTags.forItem(input);
        if (tags.isEmpty() || tags.totalAmount() > CAPACITY - aspects.totalAmount()) return false;
        smeltTime = Math.max(1, tags.totalAmount() * 10);
        return true;
    }
    private void smeltItem() {
        if (!canSmelt()) return;
        aspects = aspects.plus(Tc4ObjectAspectTags.forItem(items.get(0)));
        items.get(0).shrink(1);
        sync();
    }

    private void distributeToAlembics(Level level, BlockPos pos) {
        List<ResourceLocation> excluded = new ArrayList<>();
        for (int depth=1; depth<=5; depth++) {
            if (!(level.getBlockEntity(pos.above(depth)) instanceof AlembicBlockEntity alembic)) break;
            ResourceLocation held = alembic.aspect();
            if (held != null && alembic.amount() < AlembicBlockEntity.CAPACITY && aspects.get(held) > 0) {
                aspects = aspects.withAmount(held, aspects.get(held)-1);
                alembic.insertFromFurnace(held, 1);
                excluded.add(held);
            }
        }
        for (int depth=1; depth<=5; depth++) {
            if (!(level.getBlockEntity(pos.above(depth)) instanceof AlembicBlockEntity alembic)) break;
            if (alembic.amount() != 0) continue;
            ResourceLocation chosen = alembic.filter();
            if (chosen == null) chosen = aspects.asMap().keySet().stream().filter(id -> !excluded.contains(id)).findFirst().orElse(null);
            if (chosen != null && aspects.get(chosen) > 0) {
                aspects = aspects.withAmount(chosen, aspects.get(chosen)-1);
                alembic.insertFromFurnace(chosen, 1);
                break;
            }
        }
        sync();
    }

    private void sync() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override public Component getDisplayName() { return Component.translatable("container.magical_horizon.alchemy_furnace"); }
    @Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return new AlchemyFurnaceMenu(id, inventory, this, data); }

    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { ItemStack out=ContainerHelper.removeItem(items,slot,amount); if(!out.isEmpty()) setChanged(); return out; }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items,slot); }
    @Override public void setItem(int slot, ItemStack stack) { items.set(slot,stack); if(stack.getCount()>getMaxStackSize()) stack.setCount(getMaxStackSize()); setChanged(); }
    @Override public boolean stillValid(Player player) { return level != null && level.getBlockEntity(worldPosition)==this && player.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64; }
    @Override public void clearContent() { items.clear(); }
    @Override public int[] getSlotsForFace(Direction side) { return side == Direction.DOWN ? FUEL : side == Direction.UP ? new int[0] : INPUT; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) { return slot==0; }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot==1; }

    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); ContainerHelper.saveAllItems(tag,items); tag.put("Aspects",AspectListNbt.writeTc4(aspects)); tag.putInt("BurnTime",burnTime); tag.putInt("CurrentBurnTime",currentBurnTime); tag.putInt("CookTime",cookTime); tag.putInt("SmeltTime",smeltTime); }
    @Override public void load(CompoundTag tag) { super.load(tag); ContainerHelper.loadAllItems(tag,items); aspects=AspectListNbt.readTc4(tag,"Aspects"); burnTime=tag.getInt("BurnTime"); currentBurnTime=tag.getInt("CurrentBurnTime"); cookTime=tag.getInt("CookTime"); smeltTime=Math.max(1,tag.getInt("SmeltTime")); }
}
