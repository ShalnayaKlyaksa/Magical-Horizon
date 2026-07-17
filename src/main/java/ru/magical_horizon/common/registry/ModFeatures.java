package ru.magical_horizon.common.registry;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.worldgen.Tc4OreFeature;
import ru.magical_horizon.common.worldgen.Tc4TreeConfiguration;
import ru.magical_horizon.common.worldgen.BigMagicTreeFeature;
import ru.magical_horizon.common.worldgen.GreatwoodTreeFeature;
import ru.magical_horizon.common.worldgen.SilverwoodTreeFeature;

public final class ModFeatures {
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, MagicalHorizon.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TC4_ORES = FEATURES.register(
            "tc4_ores", () -> new Tc4OreFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<Tc4TreeConfiguration>> GREATWOOD_TREE = FEATURES.register(
            "greatwood_tree", () -> new GreatwoodTreeFeature(Tc4TreeConfiguration.CODEC));
    public static final RegistryObject<Feature<Tc4TreeConfiguration>> BIG_MAGIC_TREE = FEATURES.register(
            "big_magic_tree", () -> new BigMagicTreeFeature(Tc4TreeConfiguration.CODEC));
    public static final RegistryObject<Feature<Tc4TreeConfiguration>> SILVERWOOD_TREE = FEATURES.register(
            "silverwood_tree", () -> new SilverwoodTreeFeature(Tc4TreeConfiguration.CODEC));

    private ModFeatures() {
    }

    public static void register(IEventBus modBus) {
        FEATURES.register(modBus);
    }
}
