package ru.magical_horizon.common.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectDefinition;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientboundAspectRegistryPacketTest {
    @Test
    void roundTripsAspectDefinitions() {
        AspectDefinition aer = new AspectDefinition(
                id("aer"),
                0xFFFF7E,
                id("textures/aspect/aer.png"),
                List.of()
        );
        AspectDefinition lux = new AspectDefinition(
                id("lux"),
                0xFFFFC0,
                id("textures/aspect/lux.png"),
                List.of(aer.id(), id("ignis"))
        );
        ClientboundAspectRegistryPacket original =
                new ClientboundAspectRegistryPacket(9, List.of(aer, lux));
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());

        ClientboundAspectRegistryPacket.encode(original, buffer);
        ClientboundAspectRegistryPacket decoded = ClientboundAspectRegistryPacket.decode(buffer);

        assertEquals(original, decoded);
        buffer.release();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("magical_horizon", path);
    }
}
