package ru.magical_horizon.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.Tags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;


public final class ElementalPickaxeItem extends PickaxeItem {
    public ElementalPickaxeItem(Properties properties) { super(Tc4ToolTiers.ELEMENTAL, 1, -2.8F, properties); }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.setSecondsOnFire(2);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!context.getLevel().isClientSide && context.getLevel() instanceof ServerLevel server) {
            BlockPos center = context.getClickedPos();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -8, -8), center.offset(8, 8, 8))) {
                BlockState state = server.getBlockState(pos);
                if (!state.is(Tags.Blocks.ORES) && state.getFluidState().isEmpty()) continue;
                server.sendParticles(ParticleTypes.FLAME, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5,
                        1, 0, 0, 0, 0);
            }
            context.getItemInHand().hurtAndBreak(5, player, p -> p.broadcastBreakEvent(context.getHand()));
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
