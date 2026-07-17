package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;


public final class ShimmerleafBlock extends BushBlock {
    public ShimmerleafBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) == 0) {
            level.addParticle(new DustParticleOptions(new Vector3f(0.5F, 0.95F, 1.0F), 0.4F),
                    pos.getX() + 0.5 + (random.nextDouble() - random.nextDouble()) * 0.1,
                    pos.getY() + 0.5 + (random.nextDouble() - random.nextDouble()) * 0.15,
                    pos.getZ() + 0.5 + (random.nextDouble() - random.nextDouble()) * 0.1,
                    0.0, 0.0, 0.0);
        }
    }
}
