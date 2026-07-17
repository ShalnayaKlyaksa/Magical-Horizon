package ru.magical_horizon.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import ru.magical_horizon.MagicalHorizon;

public final class ModDamageTypes {
    public static final ResourceKey<DamageType> TAINT = ResourceKey.create(
            Registries.DAMAGE_TYPE, MagicalHorizon.id("taint"));

    private ModDamageTypes() {}
}
