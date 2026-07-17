package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public final class MagicalLeavesBlock extends LeavesBlock {
    private final boolean sparkles;

    public MagicalLeavesBlock(boolean sparkles, Properties properties) {
        super(properties);
        this.sparkles = sparkles;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (sparkles && random.nextInt(500) == 0) {
            level.addParticle(new DustParticleOptions(new Vector3f(0.6F, 0.85F, 1.0F), 0.65F),
                    pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(),
                    pos.getZ() + random.nextDouble(), 0.0, 0.002, 0.0);
        }
    }
}
