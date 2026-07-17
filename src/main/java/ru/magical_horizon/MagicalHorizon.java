package ru.magical_horizon;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import ru.magical_horizon.common.network.ModNetwork;
import ru.magical_horizon.common.registry.ModBlockEntities;
import ru.magical_horizon.common.registry.ModBlocks;
import ru.magical_horizon.common.registry.ModCreativeTabs;
import ru.magical_horizon.common.registry.ModItems;
import ru.magical_horizon.common.registry.ModMenus;
import ru.magical_horizon.common.registry.ModSounds;
import ru.magical_horizon.common.registry.ModRecipeSerializers;
import ru.magical_horizon.common.registry.ModMobEffects;
import ru.magical_horizon.common.registry.ModFeatures;
import ru.magical_horizon.common.registry.ModBiomes;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(MagicalHorizon.MOD_ID)
public final class MagicalHorizon {
    public static final String MOD_ID = "magical_horizon";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MagicalHorizon() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModBlockEntities.register(modBus);
        ModMenus.register(modBus);
        ModCreativeTabs.register(modBus);
        ModSounds.register(modBus);
        ModRecipeSerializers.register(modBus);
        ModMobEffects.register(modBus);
        ModFeatures.register(modBus);
        modBus.addListener(this::commonSetup);
        ModNetwork.register();
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModBiomes::registerOverworldPlacement);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
