package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;


public final class Tc4SaplingBlock extends SaplingBlock {
    private final int growthChance;

    public Tc4SaplingBlock(AbstractTreeGrower grower, int growthChance, Properties properties) {
        super(grower, properties);
        this.growthChance = growthChance;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(growthChance) == 0) {
            advanceTree(level, pos, state, random);
        }
    }
}
