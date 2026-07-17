package ru.magical_horizon.common.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;


public final class ElementalSwordItem extends SwordItem {
    public ElementalSwordItem(Properties properties) { super(Tc4ToolTiers.ELEMENTAL, 3, -2.4F, properties); }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.level().isClientSide) {
            for (LivingEntity other : player.level().getEntitiesOfClass(LivingEntity.class,
                    target.getBoundingBox().inflate(1.2, 1.1, 1.2), e -> e != player && e != target && e.isAlive())) {
                other.hurt(player.damageSources().playerAttack(player), 4.0F);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BLOCK; }
    @Override public int getUseDuration(ItemStack stack) { return 72000; }
    @Override public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (!(living instanceof Player player)) return;
        Vec3 motion = player.getDeltaMovement();
        double y = motion.y < 0.0 ? motion.y / 1.2 : motion.y;
        player.setDeltaMovement(motion.x, Math.min(0.5, y + 0.08), motion.z);
        player.resetFallDistance();
        for (Entity entity : level.getEntities(player, new AABB(player.blockPosition()).inflate(2.5),
                e -> !(e instanceof Player) && e.isAlive())) {
            Vec3 push = entity.position().subtract(player.position());
            if (push.lengthSqr() > 0.01) entity.setDeltaMovement(entity.getDeltaMovement().add(push.normalize().scale(0.4)));
        }
        int used = getUseDuration(stack) - remaining;
        if (!level.isClientSide && used > 0 && used % 20 == 0)
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
    }
}
