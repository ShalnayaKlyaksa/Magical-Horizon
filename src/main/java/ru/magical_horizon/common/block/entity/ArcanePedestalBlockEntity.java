package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.registry.ModBlockEntities;

public final class ArcanePedestalBlockEntity extends BlockEntity {
    private ItemStack item = ItemStack.EMPTY;
    public ArcanePedestalBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.ARCANE_PEDESTAL.get(), pos, state); }
    public ItemStack item() { return item; }
    public void setItem(ItemStack stack) { item = stack.copyWithCount(1); sync(); }
    public ItemStack removeItem() { ItemStack old = item; item = ItemStack.EMPTY; sync(); return old; }
    public void consumeOne() {
        if (!item.isEmpty()) { item.shrink(1); if (item.isEmpty()) item = ItemStack.EMPTY; sync(); }
    }
    private void sync() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); if (!item.isEmpty()) tag.put("Item", item.save(new CompoundTag())); }
    @Override public void load(CompoundTag tag) { super.load(tag); item = tag.contains("Item") ? ItemStack.of(tag.getCompound("Item")) : ItemStack.EMPTY; }
    @Override public CompoundTag getUpdateTag() { CompoundTag tag = new CompoundTag(); saveAdditional(tag); return tag; }
    @Nullable @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) { if (packet.getTag() != null) load(packet.getTag()); }
}
