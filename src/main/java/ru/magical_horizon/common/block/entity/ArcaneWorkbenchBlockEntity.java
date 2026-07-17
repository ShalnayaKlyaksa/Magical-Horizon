package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.menu.ArcaneWorkbenchMenu;
import ru.magical_horizon.common.registry.ModBlockEntities;

public final class ArcaneWorkbenchBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int CRAFTING_SLOTS = 9;
    public static final int WAND_SLOT = 9;
    private final NonNullList<ItemStack> contents = NonNullList.withSize(10, ItemStack.EMPTY);

    public ArcaneWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_WORKBENCH.get(), pos, state);
    }

    @Override public Component getDisplayName() {
        return Component.translatable("container.magical_horizon.arcane_workbench");
    }

    @Nullable @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ArcaneWorkbenchMenu(id, inventory, this);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, contents);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        contents.clear();
        ContainerHelper.loadAllItems(tag, contents);
    }

    @Override public int getContainerSize() { return contents.size(); }
    @Override public boolean isEmpty() { return contents.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return contents.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(contents, slot, amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(contents, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        contents.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5) <= 64.0;
    }
    @Override public void clearContent() { contents.clear(); setChanged(); }
}
