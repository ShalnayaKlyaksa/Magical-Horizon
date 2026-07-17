package ru.magical_horizon.common.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ru.magical_horizon.common.block.entity.ResearchTableBlockEntity;

import java.util.function.Supplier;

public record ServerboundAspectCombinationPacket(BlockPos pos, ResourceLocation first, ResourceLocation second) {
    public static void encode(ServerboundAspectCombinationPacket message, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeResourceLocation(message.first);
        buffer.writeResourceLocation(message.second);
    }

    public static ServerboundAspectCombinationPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundAspectCombinationPacket(
                buffer.readBlockPos(), buffer.readResourceLocation(), buffer.readResourceLocation()
        );
    }

    public static void handle(ServerboundAspectCombinationPacket message, Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player != null && player.level().getBlockEntity(message.pos) instanceof ResearchTableBlockEntity table) {
            table.combineAspects(player, message.first, message.second);
        }
        supplier.get().setPacketHandled(true);
    }
}
