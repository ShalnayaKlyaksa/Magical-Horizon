package ru.magical_horizon.common.registry;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.effect.FluxTaintEffect;
import ru.magical_horizon.common.effect.VisExhaustEffect;

public final class ModMobEffects {
    private static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MagicalHorizon.MOD_ID);

    public static final RegistryObject<MobEffect> FLUX_TAINT = EFFECTS.register("flux_taint", FluxTaintEffect::new);
    public static final RegistryObject<MobEffect> VIS_EXHAUST = EFFECTS.register("vis_exhaust", VisExhaustEffect::new);

    private ModMobEffects() {}

    public static void register(IEventBus bus) {
        EFFECTS.register(bus);
    }
}
