package ru.magical_horizon.common.essentia;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;


public interface EssentiaTransport {
    boolean isConnectable(Direction face);
    boolean canInputFrom(Direction face);
    boolean canOutputTo(Direction face);
    void setSuction(@Nullable ResourceLocation aspect, int amount);
    @Nullable ResourceLocation getSuctionType(Direction face);
    int getSuctionAmount(Direction face);
    @Nullable ResourceLocation getEssentiaType(Direction face);
    int getEssentiaAmount(Direction face);
    int takeEssentia(ResourceLocation aspect, int amount, Direction face);
    int addEssentia(ResourceLocation aspect, int amount, Direction face);
    int getMinimumSuction();
}
