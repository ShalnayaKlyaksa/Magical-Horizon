package ru.magical_horizon.common.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.api.aspect.AspectRegistry;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.research.PlayerKnowledgeSavedData;

import java.util.List;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "4";
    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(MagicalHorizon.id("main"))
            .networkProtocolVersion(() -> PROTOCOL_VERSION)
            .clientAcceptedVersions(PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(PROTOCOL_VERSION::equals)
            .simpleChannel();

    private static int nextMessageId;
    private static boolean registered;

    private ModNetwork() {
    }

    public static synchronized void register() {
        if (registered) {
            throw new IllegalStateException("Network messages already registered");
        }

        CHANNEL.messageBuilder(
                        ClientboundAspectRegistryPacket.class,
                        nextMessageId++,
                        NetworkDirection.PLAY_TO_CLIENT
                )
                .encoder(ClientboundAspectRegistryPacket::encode)
                .decoder(ClientboundAspectRegistryPacket::decode)
                .consumerMainThread(ClientboundAspectRegistryPacket::handle)
                .add();
        CHANNEL.messageBuilder(
                        ClientboundKnowledgePacket.class,
                        nextMessageId++,
                        NetworkDirection.PLAY_TO_CLIENT
                )
                .encoder(ClientboundKnowledgePacket::encode)
                .decoder(ClientboundKnowledgePacket::decode)
                .consumerMainThread(ClientboundKnowledgePacket::handle)
                .add();
        CHANNEL.messageBuilder(
                        ClientboundAspectGainPacket.class,
                        nextMessageId++,
                        NetworkDirection.PLAY_TO_CLIENT
                )
                .encoder(ClientboundAspectGainPacket::encode)
                .decoder(ClientboundAspectGainPacket::decode)
                .consumerMainThread(ClientboundAspectGainPacket::handle)
                .add();
        CHANNEL.messageBuilder(ServerboundResearchPlacePacket.class, nextMessageId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ServerboundResearchPlacePacket::encode)
                .decoder(ServerboundResearchPlacePacket::decode)
                .consumerMainThread(ServerboundResearchPlacePacket::handle)
                .add();
        CHANNEL.messageBuilder(ServerboundAspectCombinationPacket.class, nextMessageId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ServerboundAspectCombinationPacket::encode)
                .decoder(ServerboundAspectCombinationPacket::decode)
                .consumerMainThread(ServerboundAspectCombinationPacket::handle)
                .add();
        CHANNEL.messageBuilder(ServerboundResearchRequestPacket.class, nextMessageId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ServerboundResearchRequestPacket::encode)
                .decoder(ServerboundResearchRequestPacket::decode)
                .consumerMainThread(ServerboundResearchRequestPacket::handle)
                .add();
        CHANNEL.messageBuilder(ClientboundScanNotificationPacket.class, nextMessageId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ClientboundScanNotificationPacket::encode)
                .decoder(ClientboundScanNotificationPacket::decode)
                .consumerMainThread(ClientboundScanNotificationPacket::handle)
                .add();
        registered = true;
    }

    public static void sendAspectRegistry(ServerPlayer player) {
        AspectRegistry registry = AspectRegistryManager.server();
        List<AspectDefinition> definitions = List.copyOf(registry.values());
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new ClientboundAspectRegistryPacket(registry.revision(), definitions)
        );
    }

    public static void sendKnowledge(ServerPlayer player) {
        var knowledge = PlayerKnowledgeSavedData.get(player).knowledge(player);
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new ClientboundKnowledgePacket(
                        knowledge.aspectPools(), knowledge.completedResearch(),
                        knowledge.scanned(ru.magical_horizon.common.research.ScanTarget.Kind.BLOCK),
                        knowledge.scanned(ru.magical_horizon.common.research.ScanTarget.Kind.ENTITY),
                        knowledge.scanned(ru.magical_horizon.common.research.ScanTarget.Kind.PHENOMENA)
                )
        );
    }

    public static void sendAspectGain(ServerPlayer player, net.minecraft.resources.ResourceLocation aspect, int amount) {
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new ClientboundAspectGainPacket(aspect, amount)
        );
    }

    public static void sendScanNotification(ServerPlayer player, net.minecraft.network.chat.Component message) {
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new ClientboundScanNotificationPacket(message)
        );
    }

    public static void sendResearchPlace(ServerboundResearchPlacePacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendAspectCombination(ServerboundAspectCombinationPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendResearchRequest(String key) {
        CHANNEL.sendToServer(new ServerboundResearchRequestPacket(key));
    }
}
