package ru.magical_horizon.common.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import ru.magical_horizon.common.block.entity.AlchemyFurnaceBlockEntity;
import ru.magical_horizon.common.registry.ModMenus;

public final class AlchemyFurnaceMenu extends AbstractContainerMenu {
    private final AlchemyFurnaceBlockEntity furnace;
    private final ContainerData data;
    public AlchemyFurnaceMenu(int id, Inventory inventory, FriendlyByteBuf buffer) { this(id,inventory,require(inventory,buffer.readBlockPos()),new SimpleContainerData(5)); }
    public AlchemyFurnaceMenu(int id, Inventory inventory, AlchemyFurnaceBlockEntity furnace, ContainerData data) {
        super(ModMenus.ALCHEMY_FURNACE.get(),id); this.furnace=furnace; this.data=data;
        addSlot(new Slot(furnace,0,56,17)); addSlot(new Slot(furnace,1,56,53));
        for(int row=0;row<3;row++) for(int col=0;col<9;col++) addSlot(new Slot(inventory,col+row*9+9,8+col*18,84+row*18));
        for(int col=0;col<9;col++) addSlot(new Slot(inventory,col,8+col*18,142)); addDataSlots(data);
    }
    private static AlchemyFurnaceBlockEntity require(Inventory inv, BlockPos pos) { if(inv.player.level().getBlockEntity(pos) instanceof AlchemyFurnaceBlockEntity be)return be; throw new IllegalStateException("Missing alchemy furnace"); }
    public int burn(){return data.get(0);} public int burnMax(){return data.get(1);} public int cook(){return data.get(2);} public int cookMax(){return data.get(3);} public int stored(){return data.get(4);}
    @Override public boolean stillValid(Player player){return furnace.stillValid(player);}
    @Override public ItemStack quickMoveStack(Player player,int index){Slot slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;ItemStack source=slot.getItem(),copy=source.copy();if(index<2){if(!moveItemStackTo(source,2,slots.size(),true))return ItemStack.EMPTY;}else if(!moveItemStackTo(source,0,2,false))return ItemStack.EMPTY;if(source.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();return copy;}
}
