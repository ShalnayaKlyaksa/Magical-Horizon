package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.essentia.EssentiaTransport;
import ru.magical_horizon.common.registry.ModBlockEntities;

public final class AlembicBlockEntity extends BlockEntity implements EssentiaTransport {
    public static final int CAPACITY = 32;
    @Nullable private ResourceLocation aspect;
    @Nullable private ResourceLocation filter;
    private int amount;
    private Direction spout = Direction.NORTH;

    public AlembicBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.ALEMBIC.get(), pos, state); }
    @Nullable public ResourceLocation aspect() { return aspect; }
    public int amount() { return amount; }
    public Direction spout() { return spout; }
    public void setSpout(Direction direction) { if (direction.getAxis().isHorizontal()) { spout = direction; sync(); } }
    public void setFilter(@Nullable ResourceLocation filter) { this.filter = filter; sync(); }
    @Nullable public ResourceLocation filter() { return filter; }

    public int insertFromFurnace(ResourceLocation incoming, int count) {
        if (filter != null && !filter.equals(incoming) || aspect != null && !aspect.equals(incoming)) return 0;
        int inserted = Math.min(count, CAPACITY - amount);
        if (inserted > 0) { aspect = incoming; amount += inserted; sync(); }
        return inserted;
    }

    @Override public boolean isConnectable(Direction face) { return face != spout && face != Direction.DOWN; }
    @Override public boolean canInputFrom(Direction face) { return false; }
    @Override public boolean canOutputTo(Direction face) { return face != spout && face != Direction.DOWN; }
    @Override public void setSuction(@Nullable ResourceLocation aspect, int amount) {}
    @Override public @Nullable ResourceLocation getSuctionType(Direction face) { return null; }
    @Override public int getSuctionAmount(Direction face) { return 0; }
    @Override public @Nullable ResourceLocation getEssentiaType(Direction face) { return aspect; }
    @Override public int getEssentiaAmount(Direction face) { return amount; }
    @Override public int getMinimumSuction() { return 0; }
    @Override public int takeEssentia(ResourceLocation requested, int requestedAmount, Direction face) {
        if (!canOutputTo(face) || aspect == null || !aspect.equals(requested) || amount <= 0 || requestedAmount <= 0) return 0;
        int taken = Math.min(requestedAmount, amount); amount -= taken; if (amount == 0) aspect = null; sync(); return taken;
    }
    @Override public int addEssentia(ResourceLocation aspect, int amount, Direction face) { return 0; }

    private void sync() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag); if (aspect != null) tag.putString("aspect", aspect.toString());
        if (filter != null) tag.putString("AspectFilter", filter.toString());
        tag.putInt("amount", amount); tag.putString("spout", spout.getName());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag); aspect = tag.contains("aspect") ? ResourceLocation.tryParse(tag.getString("aspect")) : null;
        filter = tag.contains("AspectFilter") ? ResourceLocation.tryParse(tag.getString("AspectFilter")) : null;
        amount = Math.max(0, Math.min(CAPACITY, tag.getInt("amount")));
        Direction read = Direction.byName(tag.getString("spout")); if (read != null && read.getAxis().isHorizontal()) spout = read;
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag tag = new CompoundTag(); saveAdditional(tag); return tag; }
    @Nullable @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) { if (packet.getTag() != null) load(packet.getTag()); }
}
