package ru.magical_horizon.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;


public final class VisExhaustEffect extends MobEffect {
    public VisExhaustEffect() {
        super(MobEffectCategory.HARMFUL, 0x664C88);
    }

    @Override
    public void applyEffectTick(LivingEntity target, int amplifier) {
        
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
