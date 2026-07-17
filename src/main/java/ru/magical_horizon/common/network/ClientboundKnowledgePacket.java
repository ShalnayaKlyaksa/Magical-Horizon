package ru.magical_horizon.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import ru.magical_horizon.common.research.ClientKnowledge;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public record ClientboundKnowledgePacket(
        Map<ResourceLocation, Integer> aspectPools,
        Set<String> completedResearch,
        Set<String> scannedObjects,
        Set<String> scannedEntities,
        Set<String> scannedPhenomena
) {
    private static final int MAX_ENTRIES = 4096;

    public ClientboundKnowledgePacket {
        aspectPools = Map.copyOf(aspectPools);
        completedResearch = Set.copyOf(completedResearch);
        scannedObjects = Set.copyOf(scannedObjects);
        scannedEntities = Set.copyOf(scannedEntities);
        scannedPhenomena = Set.copyOf(scannedPhenomena);
    }

    static void encode(ClientboundKnowledgePacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.aspectPools.size());
        message.aspectPools.forEach((aspect, amount) -> {
            buffer.writeResourceLocation(aspect);
            buffer.writeVarInt(amount);
        });
        buffer.writeVarInt(message.completedResearch.size());
        message.completedResearch.forEach(buffer::writeUtf);
        writeStrings(buffer, message.scannedObjects);
        writeStrings(buffer, message.scannedEntities);
        writeStrings(buffer, message.scannedPhenomena);
    }

    static ClientboundKnowledgePacket decode(FriendlyByteBuf buffer) {
        int aspectCount = checkedSize(buffer.readVarInt());
        Map<ResourceLocation, Integer> pools = new HashMap<>();
        for (int index = 0; index < aspectCount; index++) {
            pools.put(buffer.readResourceLocation(), buffer.readVarInt());
        }
        int researchCount = checkedSize(buffer.readVarInt());
        Set<String> research = new HashSet<>();
        for (int index = 0; index < researchCount; index++) {
            research.add(buffer.readUtf(256));
        }
        return new ClientboundKnowledgePacket(
                pools, research, readStrings(buffer), readStrings(buffer), readStrings(buffer)
        );
    }

    private static void writeStrings(FriendlyByteBuf buffer, Set<String> values) {
        buffer.writeVarInt(values.size());
        values.forEach(buffer::writeUtf);
    }

    private static Set<String> readStrings(FriendlyByteBuf buffer) {
        int count = checkedSize(buffer.readVarInt());
        Set<String> values = new HashSet<>();
        for (int index = 0; index < count; index++) values.add(buffer.readUtf(512));
        return values;
    }

    private static int checkedSize(int size) {
        if (size < 0 || size > MAX_ENTRIES) {
            throw new IllegalArgumentException("Invalid knowledge entry count: " + size);
        }
        return size;
    }

    static void handle(ClientboundKnowledgePacket message, Supplier<NetworkEvent.Context> context) {
        ClientKnowledge.install(
                message.aspectPools, message.completedResearch, message.scannedObjects,
                message.scannedEntities, message.scannedPhenomena
        );
    }
}
