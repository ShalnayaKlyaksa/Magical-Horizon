package ru.magical_horizon.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;


public record Tc4TreeConfiguration(boolean worldgen, int minHeight, int randomHeight) implements FeatureConfiguration {
    public static final Codec<Tc4TreeConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("worldgen", true).forGetter(Tc4TreeConfiguration::worldgen),
            Codec.intRange(1, 64).optionalFieldOf("min_height", 7).forGetter(Tc4TreeConfiguration::minHeight),
            Codec.intRange(1, 32).optionalFieldOf("random_height", 5).forGetter(Tc4TreeConfiguration::randomHeight)
    ).apply(instance, Tc4TreeConfiguration::new));
}
