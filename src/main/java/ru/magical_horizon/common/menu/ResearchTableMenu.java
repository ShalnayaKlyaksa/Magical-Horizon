package ru.magical_horizon.common.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import ru.magical_horizon.common.block.entity.ResearchTableBlockEntity;
import ru.magical_horizon.common.item.ResearchNotesItem;
import ru.magical_horizon.common.item.ScribingToolsItem;
import ru.magical_horizon.common.registry.ModMenus;

public final class ResearchTableMenu extends AbstractContainerMenu {
    private final ResearchTableBlockEntity table;
    private final BlockPos blockPos;

    public ResearchTableMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, requireTable(inventory, buffer.readBlockPos()));
    }

    public ResearchTableMenu(int id, Inventory inventory, ResearchTableBlockEntity table) {
        super(ModMenus.RESEARCH_TABLE.get(), id);
        this.table = table;
        this.blockPos = table.getBlockPos();
        addSlot(new Slot(table, 0, 14, 10) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof ScribingToolsItem; }
        });
        addSlot(new Slot(table, 1, 70, 10) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.getItem() instanceof ResearchNotesItem; }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 48 + column * 18, 175 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) addSlot(new Slot(inventory, column, 48 + column * 18, 233));
    }

    private static ResearchTableBlockEntity requireTable(Inventory inventory, BlockPos pos) {
        if (inventory.player.level().getBlockEntity(pos) instanceof ResearchTableBlockEntity table) return table;
        throw new IllegalStateException("Missing research table at " + pos);
    }

    public BlockPos blockPos() { return blockPos; }
    public ResearchTableBlockEntity table() { return table; }

    @Override public boolean stillValid(Player player) { return table.stillValid(player); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < 2) {
            if (!moveItemStackTo(source, 2, slots.size(), true)) return ItemStack.EMPTY;
        } else if (source.getItem() instanceof ScribingToolsItem) {
            if (!moveItemStackTo(source, 0, 1, false)) return ItemStack.EMPTY;
        } else if (source.getItem() instanceof ResearchNotesItem) {
            if (!moveItemStackTo(source, 1, 2, false)) return ItemStack.EMPTY;
        } else return ItemStack.EMPTY;
        if (source.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }
}
