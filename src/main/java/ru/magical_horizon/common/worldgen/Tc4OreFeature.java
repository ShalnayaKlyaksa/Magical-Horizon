package ru.magical_horizon.common.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import ru.magical_horizon.common.registry.ModBlocks;

import java.util.ArrayList;
import java.util.List;





public final class Tc4OreFeature extends Feature<NoneFeatureConfiguration> {
    private static final TagKey<Biome> WATER = forgeTag("is_water");
    private static final TagKey<Biome> OCEAN = forgeTag("is_ocean");
    private static final TagKey<Biome> RIVER = forgeTag("is_river");
    private static final TagKey<Biome> WET = forgeTag("is_wet");
    private static final TagKey<Biome> HOT = forgeTag("is_hot");
    private static final TagKey<Biome> DESERT = forgeTag("is_desert");
    private static final TagKey<Biome> NETHER = forgeTag("is_nether");
    private static final TagKey<Biome> MESA = forgeTag("is_mesa");
    private static final TagKey<Biome> DENSE = forgeTag("is_dense");
    private static final TagKey<Biome> SNOWY = forgeTag("is_snowy");
    private static final TagKey<Biome> COLD = forgeTag("is_cold");
    private static final TagKey<Biome> FROZEN = forgeTag("is_frozen");
    private static final TagKey<Biome> MUSHROOM = forgeTag("is_mushroom");
    private static final TagKey<Biome> CONIFEROUS = forgeTag("is_coniferous");
    private static final TagKey<Biome> FOREST = forgeTag("is_forest");
    private static final TagKey<Biome> SANDY = forgeTag("is_sandy");
    private static final TagKey<Biome> BEACH = forgeTag("is_beach");
    private static final TagKey<Biome> SAVANNA = forgeTag("is_savanna");
    private static final TagKey<Biome> MOUNTAIN = forgeTag("is_mountain");
    private static final TagKey<Biome> HILLS = forgeTag("is_hills");
    private static final TagKey<Biome> PLAINS = forgeTag("is_plains");
    private static final TagKey<Biome> DRY = forgeTag("is_dry");
    private static final TagKey<Biome> SPARSE = forgeTag("is_sparse");
    private static final TagKey<Biome> SWAMP = forgeTag("is_swamp");
    private static final TagKey<Biome> WASTELAND = forgeTag("is_wasteland");

    public Tc4OreFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int minY = level.getMinBuildHeight();
        int height = level.getHeight();
        int placed = 0;

        
        for (int i = 0; i < 18; i++) {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            int y = minY + random.nextInt(Math.max(1, height / 5));
            placed += replaceStone(level, new BlockPos(x, y, z), ModBlocks.CINNABAR_ORE.get().defaultBlockState());
        }

        
        for (int i = 0; i < 20; i++) {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
            int y = Math.max(minY, surface - random.nextInt(25));
            placed += replaceStone(level, new BlockPos(x, y, z), ModBlocks.AMBER_BEARING_STONE.get().defaultBlockState());
        }

        
        for (int i = 0; i < 8; i++) {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            int bound = Math.max(5, surface - minY - 5);
            int y = minY + random.nextInt(bound);
            BlockState ore = infusedState(level.getBiome(new BlockPos(x, y, z)), random);
            placed += placeVein(level, random, new BlockPos(x, y, z), ore, 6);
        }
        return placed > 0;
    }

    private static int placeVein(WorldGenLevel level, RandomSource random, BlockPos center, BlockState ore, int size) {
        int placed = 0;
        float angle = random.nextFloat() * (float) Math.PI;
        double x1 = center.getX() + 8 + Mth.sin(angle) * size / 8.0F;
        double x2 = center.getX() + 8 - Mth.sin(angle) * size / 8.0F;
        double z1 = center.getZ() + 8 + Mth.cos(angle) * size / 8.0F;
        double z2 = center.getZ() + 8 - Mth.cos(angle) * size / 8.0F;
        double y1 = center.getY() + random.nextInt(3) - 2;
        double y2 = center.getY() + random.nextInt(3) - 2;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        
        for (int step = 0; step <= size; step++) {
            double x = x1 + (x2 - x1) * step / size;
            double y = y1 + (y2 - y1) * step / size;
            double z = z1 + (z2 - z1) * step / size;
            double randomRadius = random.nextDouble() * size / 16.0D;
            double horizontal = (Mth.sin(step * (float) Math.PI / size) + 1.0F) * randomRadius + 1.0D;
            double vertical = (Mth.sin(step * (float) Math.PI / size) + 1.0F) * randomRadius + 1.0D;
            int minX = Mth.floor(x - horizontal / 2.0D);
            int minY = Mth.floor(y - vertical / 2.0D);
            int minZ = Mth.floor(z - horizontal / 2.0D);
            int maxX = Mth.floor(x + horizontal / 2.0D);
            int maxY = Mth.floor(y + vertical / 2.0D);
            int maxZ = Mth.floor(z + horizontal / 2.0D);
            for (int bx = minX; bx <= maxX; bx++) {
                double dx = (bx + 0.5D - x) / (horizontal / 2.0D);
                if (dx * dx >= 1.0D) continue;
                for (int by = minY; by <= maxY; by++) {
                    double dy = (by + 0.5D - y) / (vertical / 2.0D);
                    if (dx * dx + dy * dy >= 1.0D) continue;
                    for (int bz = minZ; bz <= maxZ; bz++) {
                        double dz = (bz + 0.5D - z) / (horizontal / 2.0D);
                        if (dx * dx + dy * dy + dz * dz < 1.0D) {
                            cursor.set(bx, by, bz);
                            placed += replaceStone(level, cursor, ore);
                        }
                    }
                }
            }
        }
        return placed;
    }

    private static int replaceStone(WorldGenLevel level, BlockPos pos, BlockState ore) {
        BlockState current = level.getBlockState(pos);
        if (!current.is(BlockTags.STONE_ORE_REPLACEABLES) && !current.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) {
            return 0;
        }
        level.setBlock(pos, ore, Block.UPDATE_CLIENTS);
        return 1;
    }

    private static BlockState infusedState(Holder<Biome> biome, RandomSource random) {
        int type = random.nextInt(6);
        if (random.nextInt(3) == 0) {
            List<Integer> preferred = new ArrayList<>();
            if (any(biome, WATER, OCEAN, RIVER, WET)) preferred.add(2);       
            if (any(biome, HOT, DESERT, NETHER, MESA)) preferred.add(1);     
            if (any(biome, DENSE, SNOWY, COLD, FROZEN, MUSHROOM)) preferred.add(4); 
            if (any(biome, CONIFEROUS, FOREST, SANDY, BEACH)) preferred.add(3);       
            if (any(biome, SAVANNA, MOUNTAIN, HILLS, PLAINS)) preferred.add(0);       
            if (any(biome, DRY, SPARSE, SWAMP, WASTELAND)) preferred.add(5);          
            if (!preferred.isEmpty()) type = preferred.get(random.nextInt(preferred.size()));
        }
        return switch (type) {
            case 1 -> ModBlocks.INFUSED_STONE_IGNIS.get().defaultBlockState();
            case 2 -> ModBlocks.INFUSED_STONE_AQUA.get().defaultBlockState();
            case 3 -> ModBlocks.INFUSED_STONE_TERRA.get().defaultBlockState();
            case 4 -> ModBlocks.INFUSED_STONE_ORDO.get().defaultBlockState();
            case 5 -> ModBlocks.INFUSED_STONE_PERDITIO.get().defaultBlockState();
            default -> ModBlocks.INFUSED_STONE_AER.get().defaultBlockState();
        };
    }

    @SafeVarargs
    private static boolean any(Holder<Biome> biome, TagKey<Biome>... tags) {
        for (TagKey<Biome> tag : tags) if (biome.is(tag)) return true;
        return false;
    }

    private static TagKey<Biome> forgeTag(String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("forge", path));
    }
}
