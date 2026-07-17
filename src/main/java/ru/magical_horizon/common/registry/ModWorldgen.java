package ru.magical_horizon.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import ru.magical_horizon.MagicalHorizon;

public final class ModWorldgen {
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREATWOOD_SAPLING = configured("greatwood_sapling");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERWOOD_SAPLING = configured("silverwood_sapling");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_MAGIC_TREE = configured("big_magic_tree");

    private ModWorldgen() {
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configured(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, MagicalHorizon.id(name));
    }
}
