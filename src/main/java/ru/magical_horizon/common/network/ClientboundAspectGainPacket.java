package ru.magical_horizon.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import ru.magical_horizon.client.renderer.AspectGainRenderer;

import java.util.function.Supplier;


public record ClientboundAspectGainPacket(ResourceLocation aspect, int amount) {
    static void encode(ClientboundAspectGainPacket message, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(message.aspect);
        buffer.writeVarInt(message.amount);
    }

    static ClientboundAspectGainPacket decode(FriendlyByteBuf buffer) {
        return new ClientboundAspectGainPacket(buffer.readResourceLocation(), buffer.readVarInt());
    }

    static void handle(ClientboundAspectGainPacket message, Supplier<NetworkEvent.Context> context) {
        if (message.amount > 0) AspectGainRenderer.add(message.aspect, message.amount);
    }
}
