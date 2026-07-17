package ru.magical_horizon.common.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.entity.ResearchTableBlockEntity;

import java.util.function.Supplier;

public record ServerboundResearchPlacePacket(BlockPos pos, int q, int r, @Nullable ResourceLocation aspect) {
    public static void encode(ServerboundResearchPlacePacket message, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeByte(message.q);
        buffer.writeByte(message.r);
        buffer.writeBoolean(message.aspect != null);
        if (message.aspect != null) buffer.writeResourceLocation(message.aspect);
    }

    public static ServerboundResearchPlacePacket decode(FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        int q = buffer.readByte();
        int r = buffer.readByte();
        ResourceLocation aspect = buffer.readBoolean() ? buffer.readResourceLocation() : null;
        return new ServerboundResearchPlacePacket(pos, q, r, aspect);
    }

    public static void handle(ServerboundResearchPlacePacket message, Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player != null && player.level().getBlockEntity(message.pos) instanceof ResearchTableBlockEntity table) {
            table.placeAspect(player, message.q, message.r, message.aspect);
        }
        supplier.get().setPacketHandled(true);
    }
}
