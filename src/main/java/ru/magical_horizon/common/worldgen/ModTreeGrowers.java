package ru.magical_horizon.common.worldgen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.registry.ModWorldgen;

public final class ModTreeGrowers {
    public static final AbstractTreeGrower GREATWOOD = new AbstractTreeGrower() {
        @Nullable
        @Override
        protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
            return ModWorldgen.GREATWOOD_SAPLING;
        }
    };

    public static final AbstractTreeGrower SILVERWOOD = new AbstractTreeGrower() {
        @Nullable
        @Override
        protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean flowers) {
            return ModWorldgen.SILVERWOOD_SAPLING;
        }
    };

    private ModTreeGrowers() {
    }
}
