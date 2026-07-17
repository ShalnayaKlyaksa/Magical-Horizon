package ru.magical_horizon.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.aspect.AspectRegistrySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record ClientboundAspectRegistryPacket(int revision, List<AspectDefinition> definitions) {
    private static final int MAX_ASPECTS = 4096;

    public ClientboundAspectRegistryPacket {
        definitions = List.copyOf(definitions);
        if (revision < 0) {
            throw new IllegalArgumentException("Aspect registry revision cannot be negative");
        }
        if (definitions.size() > MAX_ASPECTS) {
            throw new IllegalArgumentException("Too many aspects: " + definitions.size());
        }
    }

    static void encode(ClientboundAspectRegistryPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.revision);
        buffer.writeVarInt(message.definitions.size());
        message.definitions.forEach(definition -> {
            buffer.writeResourceLocation(definition.id());
            buffer.writeInt(definition.color());
            buffer.writeResourceLocation(definition.icon());
            buffer.writeVarInt(definition.components().size());
            definition.components().forEach(buffer::writeResourceLocation);
        });
    }

    static ClientboundAspectRegistryPacket decode(FriendlyByteBuf buffer) {
        int revision = buffer.readVarInt();
        int size = buffer.readVarInt();
        if (size < 0 || size > MAX_ASPECTS) {
            throw new IllegalArgumentException("Invalid aspect count in network packet: " + size);
        }

        List<AspectDefinition> definitions = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            ResourceLocation id = buffer.readResourceLocation();
            int color = buffer.readInt();
            ResourceLocation icon = buffer.readResourceLocation();
            int componentCount = buffer.readVarInt();
            if (componentCount != 0 && componentCount != 2) {
                throw new IllegalArgumentException(
                        "Invalid component count for network aspect " + id + ": " + componentCount
                );
            }

            List<ResourceLocation> components = new ArrayList<>(componentCount);
            for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
                components.add(buffer.readResourceLocation());
            }
            definitions.add(new AspectDefinition(id, color, icon, components));
        }
        return new ClientboundAspectRegistryPacket(revision, definitions);
    }

    static void handle(ClientboundAspectRegistryPacket message, Supplier<NetworkEvent.Context> context) {
        AspectRegistryManager.installClient(
                AspectRegistrySnapshot.create(message.revision, message.definitions)
        );
    }
}
