package ru.magical_horizon.common.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraftforge.common.IPlantable;

import java.util.ArrayList;
import java.util.List;


public final class BigMagicTreeFeature extends Feature<Tc4TreeConfiguration> {
    private static final int[] OTHER_COORD_PAIRS = {2, 0, 0, 1, 2, 1};
    private WorldGenLevel level;
    private RandomSource random;
    private int[] base;
    private int heightLimit;
    private int height;
    private List<int[]> leafNodes;

    public BigMagicTreeFeature(Codec<Tc4TreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Tc4TreeConfiguration> context) {
        level = context.level();
        random = RandomSource.create(context.random().nextLong());
        base = new int[]{context.origin().getX(), context.origin().getY(), context.origin().getZ()};
        heightLimit = context.config().minHeight() + random.nextInt(context.config().randomHeight());
        if (!validTreeLocation()) return false;
        generateLeafNodeList();
        generateLeaves();
        generateTrunk();
        generateLeafNodeBases();
        return true;
    }

    private void generateLeafNodeList() {
        height = (int) (heightLimit * 0.6618D);
        if (height >= heightLimit) height = heightLimit - 1;
        int nodesPerLayer = Math.max(1, (int) (1.382D + Math.pow((double) heightLimit / 13.0D, 2.0D)));
        List<int[]> nodes = new ArrayList<>();
        int y = base[1] + heightLimit - 3;
        int trunkTop = base[1] + height;
        nodes.add(new int[]{base[0], y--, base[2], trunkTop});

        for (int layer = y - base[1]; layer >= 0; --layer, --y) {
            float radius = layerSize(layer);
            if (radius < 0.0F) continue;
            for (int n = 0; n < nodesPerLayer; ++n) {
                double distance = radius * (random.nextFloat() + 0.328D);
                double angle = random.nextFloat() * Math.PI * 2.0D;
                int x = Mth.floor(distance * Math.sin(angle) + base[0] + 0.5D);
                int z = Mth.floor(distance * Math.cos(angle) + base[2] + 0.5D);
                int[] leaf = {x, y, z};
                if (checkBlockLine(leaf, new int[]{x, y + 3, z}) != -1) continue;
                double horizontal = Math.sqrt(Math.pow(Math.abs(base[0] - x), 2.0D)
                        + Math.pow(Math.abs(base[2] - z), 2.0D));
                int branchY = (int) (y - horizontal * 0.381D);
                if (branchY > trunkTop) branchY = trunkTop;
                int[] branchBase = {base[0], branchY, base[2]};
                if (checkBlockLine(branchBase, leaf) == -1) nodes.add(new int[]{x, y, z, branchY});
            }
        }
        leafNodes = nodes;
    }

    private float layerSize(int layer) {
        if (layer < heightLimit * 0.3D) return -1.618F;
        float half = heightLimit / 2.0F;
        float offset = half - layer;
        float circle = offset == 0.0F ? half : Math.abs(offset) >= half ? 0.0F
                : (float) Math.sqrt(half * half - Math.abs(offset) * Math.abs(offset));
        return circle * 0.5F;
    }

    private void generateLeaves() {
        for (int[] node : leafNodes) {
            for (int layer = 0; layer < 3; ++layer) {
                generateTreeLayer(node[0], node[1] + layer, node[2], layer == 0 || layer == 2 ? 2.0F : 3.0F);
            }
        }
    }

    private void generateTreeLayer(int x, int y, int z, float radius) {
        int extent = (int) (radius + 0.618D);
        for (int dx = -extent; dx <= extent; ++dx) {
            for (int dz = -extent; dz <= extent; ++dz) {
                double distance = Math.pow(Math.abs(dx) + 0.5D, 2.0D) + Math.pow(Math.abs(dz) + 0.5D, 2.0D);
                if (distance > radius * radius) continue;
                BlockPos pos = new BlockPos(x + dx, y, z + dz);
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || state.is(Blocks.OAK_LEAVES)) set(pos, Blocks.OAK_LEAVES.defaultBlockState());
            }
        }
    }

    private void generateTrunk() {
        placeBlockLine(base, new int[]{base[0], base[1] + height, base[2]});
    }

    private void generateLeafNodeBases() {
        for (int[] node : leafNodes) {
            if (node[3] - base[1] >= heightLimit * 0.2D) {
                placeBlockLine(new int[]{base[0], node[3], base[2]}, new int[]{node[0], node[1], node[2]});
            }
        }
    }

    private void placeBlockLine(int[] start, int[] end) {
        int[] delta = {end[0] - start[0], end[1] - start[1], end[2] - start[2]};
        int dominant = dominantAxis(delta);
        if (delta[dominant] == 0) return;
        int a = OTHER_COORD_PAIRS[dominant];
        int b = OTHER_COORD_PAIRS[dominant + 3];
        int step = delta[dominant] > 0 ? 1 : -1;
        double slopeA = (double) delta[a] / delta[dominant];
        double slopeB = (double) delta[b] / delta[dominant];
        for (int i = 0, limit = delta[dominant] + step; i != limit; i += step) {
            int[] point = new int[3];
            point[dominant] = Mth.floor(start[dominant] + i + 0.5D);
            point[a] = Mth.floor(start[a] + i * slopeA + 0.5D);
            point[b] = Mth.floor(start[b] + i * slopeB + 0.5D);
            int dx = Math.abs(point[0] - start[0]);
            int dz = Math.abs(point[2] - start[2]);
            Direction.Axis axis = dx == 0 && dz == 0 ? Direction.Axis.Y : dx >= dz ? Direction.Axis.X : Direction.Axis.Z;
            set(new BlockPos(point[0], point[1], point[2]),
                    Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis));
        }
    }

    private int checkBlockLine(int[] start, int[] end) {
        int[] delta = {end[0] - start[0], end[1] - start[1], end[2] - start[2]};
        int dominant = dominantAxis(delta);
        if (delta[dominant] == 0) return -1;
        int a = OTHER_COORD_PAIRS[dominant];
        int b = OTHER_COORD_PAIRS[dominant + 3];
        int step = delta[dominant] > 0 ? 1 : -1;
        double slopeA = (double) delta[a] / delta[dominant];
        double slopeB = (double) delta[b] / delta[dominant];
        int i;
        int limit = delta[dominant] + step;
        for (i = 0; i != limit; i += step) {
            int[] point = new int[3];
            point[dominant] = start[dominant] + i;
            point[a] = Mth.floor(start[a] + i * slopeA);
            point[b] = Mth.floor(start[b] + i * slopeB);
            BlockState state = level.getBlockState(new BlockPos(point[0], point[1], point[2]));
            if (!state.isAir() && !state.is(Blocks.OAK_LEAVES)) break;
        }
        return i == limit ? -1 : Math.abs(i);
    }

    private int dominantAxis(int[] delta) {
        int dominant = 0;
        for (int axis = 1; axis < 3; ++axis) if (Math.abs(delta[axis]) > Math.abs(delta[dominant])) dominant = axis;
        return dominant;
    }

    private boolean validTreeLocation() {
        BlockPos soil = new BlockPos(base[0], base[1] - 1, base[2]);
        if (!level.getBlockState(soil).canSustainPlant(level, soil, Direction.UP, (IPlantable) Blocks.OAK_SAPLING)) return false;
        int obstruction = checkBlockLine(base, new int[]{base[0], base[1] + heightLimit - 1, base[2]});
        if (obstruction == -1) return true;
        if (obstruction < 6) return false;
        heightLimit = obstruction;
        return true;
    }

    private void set(BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 19);
    }
}
