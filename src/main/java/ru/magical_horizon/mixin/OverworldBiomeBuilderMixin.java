package ru.magical_horizon.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.magical_horizon.common.registry.ModBiomes;

@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {
    @Unique
    private int magicalHorizon$forestSlot;

    @ModifyVariable(method = "addSurfaceBiome", at = @At("HEAD"), argsOnly = true)
    private ResourceKey<Biome> magicalHorizon$insertMagicalForest(ResourceKey<Biome> biome) {
        if (biome == Biomes.FOREST || biome == Biomes.FLOWER_FOREST
                || biome == Biomes.BIRCH_FOREST || biome == Biomes.DARK_FOREST) {
            
            if (++magicalHorizon$forestSlot % 7 == 0) return ModBiomes.MAGICAL_FOREST;
        }
        return biome;
    }
}
