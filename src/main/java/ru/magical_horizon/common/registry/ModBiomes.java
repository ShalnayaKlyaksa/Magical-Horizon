package ru.magical_horizon.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.BiomeManager;
import ru.magical_horizon.MagicalHorizon;

public final class ModBiomes {
    public static final ResourceKey<Biome> MAGICAL_FOREST = ResourceKey.create(
            Registries.BIOME, MagicalHorizon.id("magical_forest"));

    private ModBiomes() {
    }

    
    public static void registerOverworldPlacement() {
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(MAGICAL_FOREST, 5));
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(MAGICAL_FOREST, 5));
    }
}
