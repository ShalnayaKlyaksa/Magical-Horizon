package ru.magical_horizon.common.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import ru.magical_horizon.common.block.entity.AuraNodeBlockEntity;
import ru.magical_horizon.common.registry.ModBlocks;
import net.minecraftforge.common.IPlantable;


public final class SilverwoodTreeFeature extends Feature<Tc4TreeConfiguration> {
    public SilverwoodTreeFeature(Codec<Tc4TreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Tc4TreeConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos base = context.origin();
        Tc4TreeConfiguration config = context.config();
        int height = random.nextInt(config.randomHeight()) + config.minHeight();
        if (!hasSpace(level, base, height)) return false;
        BlockPos soilPos = base.below();
        if (!level.getBlockState(soilPos).canSustainPlant(level, soilPos, Direction.UP,
                (IPlantable) ModBlocks.SILVERWOOD_SAPLING.get())) {
            return false;
        }

        generateLeaves(level, random, base, height);
        generateTrunk(level, random, base, height);
        generateButtresses(level, random, base, height);
        if (config.worldgen()) generateShimmerleaf(level, random, base);
        return true;
    }

    private static boolean hasSpace(WorldGenLevel level, BlockPos base, int height) {
        for (int y = 0; y <= height + 1; y++) {
            int spread = y == 0 ? 0 : y >= height - 1 ? 3 : 1;
            for (int x = -spread; x <= spread; x++) {
                for (int z = -spread; z <= spread; z++) {
                    BlockPos pos = base.offset(x, y, z);
                    if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) return false;
                    BlockState state = level.getBlockState(pos);
                    if (y > 0 && !state.isAir() && !state.is(BlockTags.LEAVES) && !state.canBeReplaced()) return false;
                }
            }
        }
        return true;
    }

    private static void generateLeaves(WorldGenLevel level, RandomSource random, BlockPos base, int height) {
        int start = height - 5;
        int end = height + 3 + random.nextInt(3);
        for (int y = start; y <= end; y++) {
            int centerY = Mth.clamp(y, height - 3, height);
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    double distance = x * x + (y - centerY) * (y - centerY) + z * z;
                    BlockPos pos = base.offset(x, y, z);
                    if (distance < 10 + random.nextInt(8) && replaceableByLeaves(level, pos)) {
                        set(level, pos, ModBlocks.SILVERWOOD_LEAVES.get().defaultBlockState());
                    }
                }
            }
        }
    }

    private static void generateTrunk(WorldGenLevel level, RandomSource random, BlockPos base, int height) {
        int chance = (int) (height * 1.5D);
        boolean previousWasNode = false;
        for (int y = 0; y < height; y++) {
            BlockPos center = base.above(y);
            BlockState current = level.getBlockState(center);
            if (!current.isAir() && !current.is(BlockTags.LEAVES) && !current.canBeReplaced()) continue;
            if (y > 0 && !previousWasNode && random.nextInt(chance) == 0) {
                set(level, center, ModBlocks.SILVERWOOD_NODE_LOG.get().defaultBlockState());
                BlockEntity blockEntity = level.getBlockEntity(center);
                if (blockEntity instanceof AuraNodeBlockEntity node) node.initializeSilverwoodNode(random);
                chance += height;
                previousWasNode = true;
            } else {
                set(level, center, verticalLog());
                previousWasNode = false;
            }
            set(level, center.west(), verticalLog());
            set(level, center.east(), verticalLog());
            set(level, center.north(), verticalLog());
            set(level, center.south(), verticalLog());
        }
        set(level, base.above(height), verticalLog());
    }

    private static void generateButtresses(WorldGenLevel level, RandomSource random, BlockPos base, int height) {
        set(level, base.north().west(), verticalLog());
        set(level, base.south().east(), verticalLog());
        set(level, base.south().west(), verticalLog());
        set(level, base.north().east(), verticalLog());
        for (Direction first : new Direction[]{Direction.NORTH, Direction.SOUTH}) {
            for (Direction second : new Direction[]{Direction.WEST, Direction.EAST}) {
                if (random.nextInt(3) != 0) set(level, base.relative(first).relative(second).above(), verticalLog());
            }
        }
        root(level, base, Direction.WEST);
        root(level, base, Direction.EAST);
        root(level, base, Direction.NORTH);
        root(level, base, Direction.SOUTH);

        BlockPos crown = base.above(height - 4);
        set(level, crown.north().west(), verticalLog());
        set(level, crown.south().east(), verticalLog());
        set(level, crown.south().west(), verticalLog());
        set(level, crown.north().east(), verticalLog());
        for (Direction first : new Direction[]{Direction.NORTH, Direction.SOUTH}) {
            for (Direction second : new Direction[]{Direction.WEST, Direction.EAST}) {
                if (random.nextInt(3) == 0) set(level, crown.relative(first).relative(second).below(), verticalLog());
            }
        }
        branch(level, crown, Direction.WEST);
        branch(level, crown, Direction.EAST);
        branch(level, crown, Direction.NORTH);
        branch(level, crown, Direction.SOUTH);
    }

    private static void root(WorldGenLevel level, BlockPos base, Direction direction) {
        Direction.Axis axis = direction.getAxis();
        set(level, base.relative(direction, 2), horizontalLog(axis));
        set(level, base.relative(direction, 2).below(), verticalLog());
    }

    private static void branch(WorldGenLevel level, BlockPos crown, Direction direction) {
        set(level, crown.relative(direction, 2), horizontalLog(direction.getAxis()));
    }

    private static void generateShimmerleaf(WorldGenLevel level, RandomSource random, BlockPos base) {
        for (int attempt = 0; attempt < 18; attempt++) {
            BlockPos candidate = base.offset(random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4),
                    random.nextInt(8) - random.nextInt(8));
            BlockPos surface = candidate;
            while (surface.getY() > level.getMinBuildHeight() && level.isEmptyBlock(surface.below())) surface = surface.below();
            if (level.isEmptyBlock(surface) && ModBlocks.SHIMMERLEAF.get().defaultBlockState().canSurvive(level, surface)) {
                set(level, surface, ModBlocks.SHIMMERLEAF.get().defaultBlockState());
            }
        }
    }

    private static boolean replaceableByLeaves(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(BlockTags.LEAVES) || state.canBeReplaced();
    }

    private static BlockState verticalLog() {
        return ModBlocks.SILVERWOOD_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
    }

    private static BlockState horizontalLog(Direction.Axis axis) {
        return ModBlocks.SILVERWOOD_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (pos.getY() >= level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight()) {
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
