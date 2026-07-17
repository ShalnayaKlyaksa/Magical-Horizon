package ru.magical_horizon.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ru.magical_horizon.common.research.ResearchManager;

import java.util.function.Supplier;


public record ServerboundResearchRequestPacket(String key) {
    public static void encode(ServerboundResearchRequestPacket message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.key, 128);
    }

    public static ServerboundResearchRequestPacket decode(FriendlyByteBuf buffer) {
        return new ServerboundResearchRequestPacket(buffer.readUtf(128));
    }

    public static void handle(ServerboundResearchRequestPacket message,
                              Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player != null && !ResearchManager.createNoteForPlayer(player, message.key)) {
            player.displayClientMessage(Component.translatable("tc.research.shortprim"), true);
        }
        supplier.get().setPacketHandled(true);
    }
}
