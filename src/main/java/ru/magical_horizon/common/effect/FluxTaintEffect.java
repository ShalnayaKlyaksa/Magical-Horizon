package ru.magical_horizon.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import ru.magical_horizon.common.registry.ModDamageTypes;


public final class FluxTaintEffect extends MobEffect {
    public FluxTaintEffect() {
        super(MobEffectCategory.HARMFUL, 0x660066);
    }

    @Override
    public void applyEffectTick(LivingEntity target, int amplifier) {
        if (target.getMobType() == net.minecraft.world.entity.MobType.UNDEAD) return;
        if (target.getHealth() > 1.0F || target instanceof net.minecraft.world.entity.player.Player) {
            var type = target.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(ModDamageTypes.TAINT);
            target.hurt(new DamageSource(type), 1.0F);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        int period = 40 >> amplifier;
        return period <= 0 || duration % period == 0;
    }
}
