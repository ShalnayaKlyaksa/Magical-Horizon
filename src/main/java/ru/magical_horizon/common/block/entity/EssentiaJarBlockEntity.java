package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.essentia.EssentiaHelper;
import ru.magical_horizon.common.essentia.EssentiaTransport;
import ru.magical_horizon.common.registry.ModBlockEntities;

public final class EssentiaJarBlockEntity extends BlockEntity implements EssentiaTransport {
    public static final int CAPACITY = 64;
    @Nullable private ResourceLocation aspect;
    @Nullable private ResourceLocation filter;
    private int amount;
    private int ticks;

    public EssentiaJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESSENTIA_JAR.get(), pos, state);
    }

    @Nullable public ResourceLocation aspect() { return aspect; }
    @Nullable public ResourceLocation filter() { return filter; }
    public int amount() { return amount; }

    public boolean containsDirect(ResourceLocation requested, int requestedAmount) {
        return requestedAmount > 0 && aspect != null && aspect.equals(requested) && amount >= requestedAmount;
    }

    public int takeDirect(ResourceLocation requested, int requestedAmount) {
        if (requestedAmount <= 0 || aspect == null || !aspect.equals(requested) || amount <= 0) return 0;
        int taken = Math.min(amount, requestedAmount);
        amount -= taken;
        if (amount == 0) aspect = null;
        sync();
        return taken;
    }

    public void setFilter(@Nullable ResourceLocation filter) {
        this.filter = filter;
        sync();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EssentiaJarBlockEntity jar) {
        if (level.isClientSide || ++jar.ticks % 5 != 0 || jar.amount >= CAPACITY) return;
        EssentiaTransport source = EssentiaHelper.transportAt(level, pos, Direction.UP);
        if (source == null || !source.canOutputTo(Direction.DOWN)) return;
        ResourceLocation wanted = jar.filter != null ? jar.filter : jar.aspect;
        if (wanted == null && source.getEssentiaAmount(Direction.DOWN) > 0
                && source.getSuctionAmount(Direction.DOWN) < jar.getSuctionAmount(Direction.UP)
                && jar.getSuctionAmount(Direction.UP) >= source.getMinimumSuction()) {
            wanted = source.getEssentiaType(Direction.DOWN);
        }
        if (wanted != null && source.getSuctionAmount(Direction.DOWN) < jar.getSuctionAmount(Direction.UP)) {
            int taken = source.takeEssentia(wanted, 1, Direction.DOWN);
            if (taken > 0) jar.addEssentia(wanted, taken, Direction.UP);
        }
    }

    @Override public boolean isConnectable(Direction face) { return face == Direction.UP; }
    @Override public boolean canInputFrom(Direction face) { return face == Direction.UP; }
    @Override public boolean canOutputTo(Direction face) { return face == Direction.UP; }
    @Override public void setSuction(@Nullable ResourceLocation aspect, int amount) {}
    @Override public @Nullable ResourceLocation getSuctionType(Direction face) { return filter != null ? filter : aspect; }
    @Override public int getSuctionAmount(Direction face) { return amount < CAPACITY ? (filter != null ? 64 : 32) : 0; }
    @Override public @Nullable ResourceLocation getEssentiaType(Direction face) { return aspect; }
    @Override public int getEssentiaAmount(Direction face) { return amount; }
    @Override public int getMinimumSuction() { return filter != null ? 64 : 32; }

    @Override public int takeEssentia(ResourceLocation requested, int requestedAmount, Direction face) {
        if (!canOutputTo(face) || aspect == null || !aspect.equals(requested) || amount <= 0 || requestedAmount <= 0) return 0;
        int taken = Math.min(requestedAmount, amount);
        amount -= taken;
        if (amount == 0) aspect = null;
        sync();
        return taken;
    }

    @Override public int addEssentia(ResourceLocation incoming, int incomingAmount, Direction face) {
        if (!canInputFrom(face) || incomingAmount <= 0 || filter != null && !filter.equals(incoming)
                || aspect != null && !aspect.equals(incoming)) return 0;
        int accepted = Math.min(incomingAmount, CAPACITY - amount);
        if (accepted > 0) {
            aspect = incoming;
            amount += accepted;
            sync();
        }
        return accepted;
    }

    private void sync() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (aspect != null) tag.putString("Aspect", aspect.toString());
        if (filter != null) tag.putString("AspectFilter", filter.toString());
        tag.putInt("Amount", amount);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        aspect = tag.contains("Aspect") ? ResourceLocation.tryParse(tag.getString("Aspect")) : null;
        filter = tag.contains("AspectFilter") ? ResourceLocation.tryParse(tag.getString("AspectFilter")) : null;
        amount = Math.max(0, Math.min(CAPACITY, tag.getInt("Amount")));
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag tag = new CompoundTag(); saveAdditional(tag); return tag; }
    @Nullable @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) { if (packet.getTag() != null) load(packet.getTag()); }
}
