package ru.magical_horizon.common.infusion;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


public interface InfusionStabilizer {
    default boolean canStabilizeInfusion(Level level, BlockPos pos) {
        return true;
    }
}
