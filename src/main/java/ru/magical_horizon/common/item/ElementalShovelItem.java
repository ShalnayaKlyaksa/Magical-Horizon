package ru.magical_horizon.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;


public final class ElementalShovelItem extends ShovelItem {
    public ElementalShovelItem(Properties properties) { super(Tc4ToolTiers.ELEMENTAL, 1.5F, -3.0F, properties); }

    @Override public boolean onBlockStartBreak(ItemStack stack, BlockPos origin, Player player) {
        if (player.isShiftKeyDown() || player.level().isClientSide) return false;
        Level level = player.level();
        BlockState hit = level.getBlockState(origin);
        if (!hit.is(BlockTags.MINEABLE_WITH_SHOVEL)) return false;
        Direction face = player.pick(5.0, 0.0F, false) instanceof BlockHitResult bhr ? bhr.getDirection() : Direction.UP;
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
            BlockPos pos = switch (face.getAxis()) {
                case Y -> origin.offset(a, 0, b);
                case Z -> origin.offset(a, b, 0);
                case X -> origin.offset(0, b, a);
            };
            if (pos.equals(origin) || !level.getBlockState(pos).is(BlockTags.MINEABLE_WITH_SHOVEL)) continue;
            if (level.destroyBlock(pos, true, player)) stack.hurtAndBreak(1, player,
                    p -> p.broadcastBreakEvent(player.getUsedItemHand()));
        }
        return false;
    }

    @Override public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown() || context.getLevel().isClientSide) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        BlockState source = level.getBlockState(origin);
        if (level.getBlockEntity(origin) != null || source.getBlock().asItem() == net.minecraft.world.item.Items.AIR)
            return InteractionResult.PASS;
        Direction face = context.getClickedFace();
        boolean changed = false;
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
            BlockPos target = switch (face.getAxis()) {
                case Y -> origin.relative(face).offset(a, 0, b);
                case Z -> origin.relative(face).offset(a, b, 0);
                case X -> origin.relative(face).offset(0, b, a);
            };
            if (!level.getBlockState(target).canBeReplaced()) continue;
            int slot = findBlock(player, source.getBlock().asItem());
            if (!player.getAbilities().instabuild && slot < 0) continue;
            if (level.setBlock(target, source, 3)) {
                if (!player.getAbilities().instabuild) player.getInventory().getItem(slot).shrink(1);
                context.getItemInHand().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(context.getHand()));
                changed = true;
            }
        }
        return changed ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private static int findBlock(Player player, net.minecraft.world.item.Item item) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++)
            if (player.getInventory().getItem(slot).is(item)) return slot;
        return -1;
    }
}
