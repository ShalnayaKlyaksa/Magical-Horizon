package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ru.magical_horizon.common.registry.ModBlockEntities;
import ru.magical_horizon.common.registry.ModBlocks;

public final class ArcaneLampBlockEntity extends BlockEntity {
    public ArcaneLampBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.ARCANE_LAMP.get(), pos, state); }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ArcaneLampBlockEntity lamp) {
        int x = pos.getX() + level.random.nextInt(16) - level.random.nextInt(16);
        int y = pos.getY() + level.random.nextInt(16) - level.random.nextInt(16);
        int z = pos.getZ() + level.random.nextInt(16) - level.random.nextInt(16);
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        y = Math.max(level.getMinBuildHeight() + 5, Math.min(y, surface + 4));
        BlockPos target = new BlockPos(x, y, z);
        if (level.getBlockState(target).isAir() && level.getBrightness(LightLayer.BLOCK, target) < 9)
            level.setBlock(target, ModBlocks.ARCANE_LAMP_LIGHT.get().defaultBlockState(), 3);
    }
}
