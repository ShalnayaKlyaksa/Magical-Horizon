package ru.magical_horizon.common.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import ru.magical_horizon.common.registry.ModBlocks;
import net.minecraftforge.common.IPlantable;

import java.util.ArrayList;
import java.util.List;






public final class GreatwoodTreeFeature extends Feature<Tc4TreeConfiguration> {
    public GreatwoodTreeFeature(Codec<Tc4TreeConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Tc4TreeConfiguration> context) {
        Generator generator = new Generator(context.level(), context.random(), context.origin());
        boolean generated = generator.generate();
        if (generated && context.config().worldgen() && context.random().nextInt(8) == 0) {
            createSpiderLair(context.level(), context.random(), context.origin());
        }
        return generated;
    }

    private static void createSpiderLair(WorldGenLevel level, RandomSource random, BlockPos base) {
        BlockPos spawnerPos = base.below();
        level.setBlock(spawnerPos, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(spawnerPos) instanceof SpawnerBlockEntity spawner) {
            spawner.getSpawner().setEntityId(EntityType.CAVE_SPIDER, level.getLevel(), random, spawnerPos);
        }
        for (int attempt = 0; attempt < 50; attempt++) {
            BlockPos pos = base.offset(random.nextInt(14) - 7, random.nextInt(10), random.nextInt(14) - 7);
            if (level.isEmptyBlock(pos) && touchingTree(level, pos)) {
                level.setBlock(pos, Blocks.COBWEB.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        BlockPos chestPos = base.below(2);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity chest) {
            chest.setLootTable(BuiltInLootTables.SIMPLE_DUNGEON, random.nextLong());
        }
    }

    private static boolean touchingTree(WorldGenLevel level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockState state = level.getBlockState(pos.relative(direction));
            if (state.is(ModBlocks.GREATWOOD_LOG.get()) || state.is(ModBlocks.GREATWOOD_LEAVES.get())) return true;
        }
        return false;
    }

    private static final class Generator {
        private static final int[] OTHER_COORD_PAIRS = {2, 0, 0, 1, 2, 1};
        private final WorldGenLevel level;
        private final RandomSource random;
        private final BlockPos requestedBase;
        private BlockPos base;
        private int heightLimit;
        private int trunkHeight;
        private double scaleWidth = 1.2D;
        private List<LeafNode> leafNodes = List.of();

        private Generator(WorldGenLevel level, RandomSource source, BlockPos requestedBase) {
            this.level = level;
            this.random = RandomSource.create(source.nextLong());
            this.requestedBase = requestedBase;
            this.base = requestedBase;
            this.heightLimit = 11 + random.nextInt(11);
        }

        private boolean generate() {
            boolean valid = false;
            for (int offsetX = -1; offsetX <= 1; offsetX++) {
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    boolean candidateValid = true;
                    for (int trunkX = 0; trunkX < 2; trunkX++) {
                        for (int trunkZ = 0; trunkZ < 2; trunkZ++) {
                            if (!validTreeLocation(requestedBase.offset(offsetX + trunkX, 0, offsetZ + trunkZ))) {
                                candidateValid = false;
                            }
                        }
                    }
                    if (!candidateValid) continue;
                    base = requestedBase.offset(offsetX, 0, offsetZ);
                    valid = true;
                    break;
                }
                if (valid) break;
            }
            if (!valid) return false;

            generateCrownAndTrunk();
            scaleWidth = 1.66D;
            base = new BlockPos(requestedBase.getX(), requestedBase.getY() + trunkHeight, requestedBase.getZ());
            generateCrownAndTrunk();
            return true;
        }

        private void generateCrownAndTrunk() {
            generateLeafNodeList();
            for (LeafNode node : leafNodes) generateLeafNode(node.pos());
            generateBranches();
            generateTrunk();
        }

        private void generateLeafNodeList() {
            trunkHeight = (int) (heightLimit * 0.618D);
            if (trunkHeight >= heightLimit) trunkHeight = heightLimit - 1;
            int nodesPerLayer = Math.max(1, (int) (1.382D + Math.pow(0.9D * heightLimit / 13.0D, 2.0D)));
            List<LeafNode> nodes = new ArrayList<>();
            int y = base.getY() + heightLimit - 4;
            int trunkTop = base.getY() + trunkHeight;
            nodes.add(new LeafNode(new BlockPos(base.getX(), y--, base.getZ()), trunkTop));
            int relativeY = y - base.getY() + 1;

            while (relativeY >= 0) {
                float layerRadius = layerSize(relativeY);
                if (layerRadius >= 0.0F) {
                    for (int index = 0; index < nodesPerLayer; index++) {
                        double distance = scaleWidth * layerRadius * (random.nextFloat() + 0.328D);
                        double angle = random.nextFloat() * Math.PI * 2.0D;
                        int x = Mth.floor(distance * Math.sin(angle) + base.getX() + 0.5D);
                        int z = Mth.floor(distance * Math.cos(angle) + base.getZ() + 0.5D);
                        BlockPos leaf = new BlockPos(x, y, z);
                        if (checkBlockLine(leaf, leaf.above(4)) != -1) continue;
                        double horizontal = Math.sqrt(Mth.square(base.getX() - x) + Mth.square(base.getZ() - z));
                        int branchY = y - horizontal * 0.38D > trunkTop ? trunkTop : (int) (y - horizontal * 0.38D);
                        BlockPos branchBase = new BlockPos(base.getX(), branchY, base.getZ());
                        if (checkBlockLine(branchBase, leaf) == -1) nodes.add(new LeafNode(leaf, branchY));
                    }
                }
                y--;
                relativeY--;
            }
            leafNodes = nodes;
        }

        private float layerSize(int relativeY) {
            if (relativeY < heightLimit * 0.3D) return -1.618F;
            float half = heightLimit / 2.0F;
            float delta = half - relativeY;
            float circle = delta == 0.0F ? half
                    : Math.abs(delta) >= half ? 0.0F
                    : (float) Math.sqrt(half * half - Math.abs(delta) * Math.abs(delta));
            return circle * 0.5F;
        }

        private void generateLeafNode(BlockPos node) {
            for (int layer = 0; layer < 4; layer++) {
                float radius = layer == 0 || layer == 3 ? 2.0F : 3.0F;
                placeLeafDisk(node.above(layer), radius);
            }
        }

        private void placeLeafDisk(BlockPos center, float radius) {
            int extent = (int) (radius + 0.618D);
            for (int x = -extent; x <= extent; x++) {
                for (int z = -extent; z <= extent; z++) {
                    double distance = Mth.square(Math.abs(x) + 0.5D) + Mth.square(Math.abs(z) + 0.5D);
                    if (distance <= radius * radius) {
                        BlockPos pos = center.offset(x, 0, z);
                        if (replaceableByLeaves(pos)) set(pos, ModBlocks.GREATWOOD_LEAVES.get().defaultBlockState());
                    }
                }
            }
        }

        private void generateBranches() {
            BlockPos trunk = base;
            for (LeafNode node : leafNodes) {
                BlockPos start = new BlockPos(trunk.getX(), node.branchY(), trunk.getZ());
                if (node.branchY() - base.getY() >= heightLimit * 0.2D) placeLogLine(start, node.pos());
            }
        }

        private void generateTrunk() {
            BlockPos top = base.above(trunkHeight);
            placeLogLine(base, top);
            placeLogLine(base.east(), top.east());
            placeLogLine(base.east().south(), top.east().south());
            placeLogLine(base.south(), top.south());
        }

        private void placeLogLine(BlockPos start, BlockPos end) {
            int[] delta = {end.getX() - start.getX(), end.getY() - start.getY(), end.getZ() - start.getZ()};
            int main = 0;
            for (int axis = 1; axis < 3; axis++) if (Math.abs(delta[axis]) > Math.abs(delta[main])) main = axis;
            if (delta[main] == 0) return;
            int second = OTHER_COORD_PAIRS[main];
            int third = OTHER_COORD_PAIRS[main + 3];
            int step = delta[main] > 0 ? 1 : -1;
            double slopeSecond = (double) delta[second] / delta[main];
            double slopeThird = (double) delta[third] / delta[main];
            int[] startArray = {start.getX(), start.getY(), start.getZ()};
            int length = delta[main] + step;
            for (int distance = 0; distance != length; distance += step) {
                int[] point = new int[3];
                point[main] = Mth.floor(startArray[main] + distance + 0.5D);
                point[second] = Mth.floor(startArray[second] + distance * slopeSecond + 0.5D);
                point[third] = Mth.floor(startArray[third] + distance * slopeThird + 0.5D);
                Direction.Axis axis = main == 0 ? Direction.Axis.X : main == 2 ? Direction.Axis.Z : Direction.Axis.Y;
                set(new BlockPos(point[0], point[1], point[2]),
                        ModBlocks.GREATWOOD_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis));
            }
        }

        private int checkBlockLine(BlockPos start, BlockPos end) {
            int[] delta = {end.getX() - start.getX(), end.getY() - start.getY(), end.getZ() - start.getZ()};
            int main = 0;
            for (int axis = 1; axis < 3; axis++) if (Math.abs(delta[axis]) > Math.abs(delta[main])) main = axis;
            if (delta[main] == 0) return -1;
            int second = OTHER_COORD_PAIRS[main];
            int third = OTHER_COORD_PAIRS[main + 3];
            int step = delta[main] > 0 ? 1 : -1;
            double slopeSecond = (double) delta[second] / delta[main];
            double slopeThird = (double) delta[third] / delta[main];
            int[] origin = {start.getX(), start.getY(), start.getZ()};
            int length = delta[main] + step;
            int distance;
            for (distance = 0; distance != length; distance += step) {
                int[] point = new int[3];
                point[main] = origin[main] + distance;
                point[second] = Mth.floor(origin[second] + distance * slopeSecond);
                point[third] = Mth.floor(origin[third] + distance * slopeThird);
                BlockState state = level.getBlockState(new BlockPos(point[0], point[1], point[2]));
                if (!state.isAir() && !state.is(ModBlocks.GREATWOOD_LEAVES.get()) && !state.canBeReplaced()) break;
            }
            return distance == length ? -1 : Math.abs(distance);
        }

        private boolean validTreeLocation(BlockPos trunkBase) {
            BlockPos soilPos = trunkBase.below();
            if (!level.getBlockState(soilPos).canSustainPlant(level, soilPos, Direction.UP,
                    (IPlantable) ModBlocks.GREATWOOD_SAPLING.get())) {
                return false;
            }
            int obstruction = checkBlockLine(trunkBase, trunkBase.above(heightLimit - 1));
            if (obstruction == -1) return true;
            if (obstruction < 6) return false;
            heightLimit = obstruction;
            return true;
        }

        private boolean replaceableByLeaves(BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            return state.isAir() || state.is(ModBlocks.GREATWOOD_LEAVES.get()) || state.canBeReplaced();
        }

        private void set(BlockPos pos, BlockState state) {
            if (pos.getY() >= level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight()) {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }

        private record LeafNode(BlockPos pos, int branchY) {
        }
    }
}
