package ru.magical_horizon.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;


public final class ElementalHoeItem extends HoeItem {
    public ElementalHoeItem(Properties properties) { super(Tc4ToolTiers.ELEMENTAL, -1, -1.0F, properties); }

    @Override public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) return super.useOn(context);
        BlockPos origin = context.getClickedPos();
        BlockState state = context.getLevel().getBlockState(origin);
        if (state.getBlock() instanceof BonemealableBlock growable && context.getLevel() instanceof ServerLevel server
                && growable.isValidBonemealTarget(server, origin, state, false)) {
            if (growable.isBonemealSuccess(server, server.random, origin, state)) growable.performBonemeal(server, server.random, origin, state);
            context.getItemInHand().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        if (!context.getLevel().isClientSide) {
            boolean changed = false;
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                BlockPos pos = origin.offset(x, 0, z);
                BlockState soil = context.getLevel().getBlockState(pos);
                if ((soil.is(Blocks.DIRT) || soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.DIRT_PATH))
                        && context.getLevel().getBlockState(pos.above()).isAir()) {
                    context.getLevel().setBlock(pos, Blocks.FARMLAND.defaultBlockState(), 11);
                    context.getItemInHand().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
                    changed = true;
                }
            }
            if (changed) return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
