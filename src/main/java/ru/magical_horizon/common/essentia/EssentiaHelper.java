package ru.magical_horizon.common.essentia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class EssentiaHelper {
    private EssentiaHelper() {}

    @Nullable
    public static EssentiaTransport transportAt(Level level, BlockPos origin, Direction direction) {
        var entity = level.getBlockEntity(origin.relative(direction));
        if (!(entity instanceof EssentiaTransport transport)) return null;
        Direction neighbourFace = direction.getOpposite();
        return transport.isConnectable(neighbourFace) ? transport : null;
    }
}
