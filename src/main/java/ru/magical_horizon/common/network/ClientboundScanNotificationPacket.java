package ru.magical_horizon.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.NetworkEvent;
import ru.magical_horizon.client.renderer.AspectGainRenderer;

import java.util.function.Supplier;


public record ClientboundScanNotificationPacket(Component message) {
    static void encode(ClientboundScanNotificationPacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(Component.Serializer.toJson(packet.message), 32767);
    }

    static ClientboundScanNotificationPacket decode(FriendlyByteBuf buffer) {
        Component component = Component.Serializer.fromJson(buffer.readUtf(32767));
        return new ClientboundScanNotificationPacket(component == null ? Component.empty() : component);
    }

    static void handle(ClientboundScanNotificationPacket packet,
                       Supplier<NetworkEvent.Context> context) {
        AspectGainRenderer.addScanFailure(packet.message);
    }
}
