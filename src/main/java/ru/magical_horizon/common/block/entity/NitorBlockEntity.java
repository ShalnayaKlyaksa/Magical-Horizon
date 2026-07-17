package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import ru.magical_horizon.common.registry.ModBlockEntities;

public final class NitorBlockEntity extends BlockEntity {
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.72F, 0.12F), 1.15F);
    private static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(1.0F, 0.18F, 0.04F), 0.65F);

    public NitorBlockEntity(BlockPos pos, BlockState state) { super(ModBlockEntities.NITOR.get(), pos, state); }

    public static void clientTick(Level level, BlockPos pos, BlockState state, NitorBlockEntity nitor) {
        if (level.random.nextInt(7) == 0) {
            level.addParticle(GOLD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    (level.random.nextDouble() - 0.5) * 0.025, -0.025,
                    (level.random.nextDouble() - 0.5) * 0.025);
        }
        if (level.random.nextInt(11) == 0) {
            level.addParticle(RED, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    (level.random.nextDouble() - 0.5) * 0.012, -0.02,
                    (level.random.nextDouble() - 0.5) * 0.012);
        }
    }
}
