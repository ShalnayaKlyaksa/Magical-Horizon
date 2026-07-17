package ru.magical_horizon.common.aspect;

import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.network.ModNetwork;

@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AspectEvents {
    private AspectEvents() {
    }

    @SubscribeEvent
    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(new AspectReloadListener());
    }

    @SubscribeEvent
    public static void synchronizeDataPack(OnDatapackSyncEvent event) {
        event.getPlayers().forEach(player -> {
            ModNetwork.sendAspectRegistry(player);
            ModNetwork.sendKnowledge(player);
        });
    }
}
