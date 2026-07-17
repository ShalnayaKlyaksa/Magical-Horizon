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

public final class EssentiaTubeBlockEntity extends BlockEntity implements EssentiaTransport {
    @Nullable private ResourceLocation essentiaType;
    private int essentiaAmount;
    @Nullable private ResourceLocation suctionType;
    private int suction;
    private int ticks;
    private int venting;

    public EssentiaTubeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESSENTIA_TUBE.get(), pos, state);
    }

    @Nullable public ResourceLocation carriedAspect() { return essentiaType; }
    public int venting() { return venting; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EssentiaTubeBlockEntity tube) {
        if (level.isClientSide) return;
        if (tube.venting > 0) tube.venting--;
        tube.ticks++;
        if (tube.venting > 0) return;
        if (tube.ticks % 2 == 0) {
            tube.calculateSuction(level, pos);
            tube.checkVenting(level, pos);
            if (tube.essentiaAmount == 0) tube.essentiaType = null;
        }
        if (tube.ticks % 5 == 0 && tube.suction > 0) tube.pullOne(level, pos);
    }

    private void calculateSuction(Level level, BlockPos pos) {
        ResourceLocation oldType = suctionType;
        int oldSuction = suction;
        suction = 0;
        suctionType = null;
        for (Direction direction : Direction.values()) {
            EssentiaTransport neighbour = EssentiaHelper.transportAt(level, pos, direction);
            if (neighbour == null) continue;
            Direction face = direction.getOpposite();
            ResourceLocation neighbourSuction = neighbour.getSuctionType(face);
            if (essentiaAmount > 0 && neighbourSuction != null && !neighbourSuction.equals(essentiaType)) continue;
            int strength = neighbour.getSuctionAmount(face);
            if (strength > suction + 1) {
                suction = strength - 1;
                suctionType = neighbourSuction;
            }
        }
        if (oldSuction != suction || !java.util.Objects.equals(oldType, suctionType)) sync();
    }

    private void checkVenting(Level level, BlockPos pos) {
        if (suction <= 0) return;
        for (Direction direction : Direction.values()) {
            EssentiaTransport neighbour = EssentiaHelper.transportAt(level, pos, direction);
            if (neighbour == null) continue;
            int other = neighbour.getSuctionAmount(direction.getOpposite());
            if ((other == suction || other == suction - 1)
                    && !java.util.Objects.equals(suctionType, neighbour.getSuctionType(direction.getOpposite()))) {
                venting = 40;
                sync();
                return;
            }
        }
    }

    private void pullOne(Level level, BlockPos pos) {
        if (essentiaAmount > 0) return;
        for (Direction direction : Direction.values()) {
            EssentiaTransport neighbour = EssentiaHelper.transportAt(level, pos, direction);
            if (neighbour == null) continue;
            Direction face = direction.getOpposite();
            ResourceLocation available = neighbour.getEssentiaType(face);
            if (!neighbour.canOutputTo(face) || available == null) continue;
            if (suctionType != null && !suctionType.equals(available)) continue;
            if (suction <= neighbour.getSuctionAmount(face) || suction < neighbour.getMinimumSuction()) continue;
            ResourceLocation wanted = suctionType != null ? suctionType : available;
            if (neighbour.takeEssentia(wanted, 1, face) > 0) {
                addEssentia(wanted, 1, direction);
                return;
            }
        }
    }

    @Override public boolean isConnectable(Direction face) { return true; }
    @Override public boolean canInputFrom(Direction face) { return true; }
    @Override public boolean canOutputTo(Direction face) { return true; }
    @Override public void setSuction(@Nullable ResourceLocation aspect, int amount) { suctionType = aspect; suction = Math.max(0, amount); }
    @Override public @Nullable ResourceLocation getSuctionType(Direction face) { return suctionType; }
    @Override public int getSuctionAmount(Direction face) { return suction; }
    @Override public @Nullable ResourceLocation getEssentiaType(Direction face) { return essentiaType; }
    @Override public int getEssentiaAmount(Direction face) { return essentiaAmount; }
    @Override public int getMinimumSuction() { return 0; }

    @Override public int takeEssentia(ResourceLocation aspect, int amount, Direction face) {
        if (amount <= 0 || essentiaAmount <= 0 || essentiaType == null || !essentiaType.equals(aspect)) return 0;
        essentiaAmount = 0;
        essentiaType = null;
        sync();
        return 1;
    }
    @Override public int addEssentia(ResourceLocation aspect, int amount, Direction face) {
        if (amount <= 0 || essentiaAmount > 0) return 0;
        essentiaType = aspect;
        essentiaAmount = 1;
        sync();
        return 1;
    }

    private void sync() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (essentiaType != null) tag.putString("type", essentiaType.toString());
        if (suctionType != null) tag.putString("stype", suctionType.toString());
        tag.putInt("amount", essentiaAmount); tag.putInt("samount", suction); tag.putInt("venting", venting);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        essentiaType = tag.contains("type") ? ResourceLocation.tryParse(tag.getString("type")) : null;
        suctionType = tag.contains("stype") ? ResourceLocation.tryParse(tag.getString("stype")) : null;
        essentiaAmount = Math.max(0, Math.min(1, tag.getInt("amount")));
        suction = Math.max(0, tag.getInt("samount")); venting = Math.max(0, tag.getInt("venting"));
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag tag = new CompoundTag(); saveAdditional(tag); return tag; }
    @Nullable @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) { if (packet.getTag() != null) load(packet.getTag()); }
}
