package ru.magical_horizon.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;


public final class ElementalAxeItem extends AxeItem {
    public ElementalAxeItem(Properties properties) { super(Tc4ToolTiers.ELEMENTAL, 5.0F, -3.0F, properties); }

    @Override public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        Level level = player.level();
        BlockState origin = level.getBlockState(pos);
        if (player.isShiftKeyDown() || !origin.is(BlockTags.LOGS)) return false;
        BlockPos furthest = furthestConnected(level, pos, origin, 10);
        if (furthest.equals(pos)) return false;
        if (!level.isClientSide && level.destroyBlock(furthest, true, player)) {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
        }
        return true;
    }

    private static BlockPos furthestConnected(Level level, BlockPos start, BlockState origin, int distance) {
        ArrayDeque<BlockPos> open = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        open.add(start); seen.add(start);
        BlockPos best = start;
        while (!open.isEmpty()) {
            BlockPos pos = open.removeFirst();
            if (pos.getY() > best.getY() || pos.getY() == best.getY() && pos.distSqr(start) > best.distSqr(start)) best = pos;
            for (BlockPos next : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                BlockPos immutable = next.immutable();
                if (seen.size() >= 512 || seen.contains(immutable) || immutable.distManhattan(start) > distance) continue;
                if (level.getBlockState(immutable).is(origin.getBlock())) { seen.add(immutable); open.add(immutable); }
            }
        }
        return best;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    @Override public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BOW; }
    @Override public int getUseDuration(ItemStack stack) { return 72000; }
    @Override public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (!(living instanceof Player player)) return;
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(player.blockPosition()).inflate(10.0))) {
            Vec3 pull = player.getEyePosition().subtract(item.position());
            if (pull.lengthSqr() < 0.01) continue;
            Vec3 motion = item.getDeltaMovement().add(pull.normalize().scale(0.3));
            item.setDeltaMovement(clamp(motion.x), clamp(motion.y), clamp(motion.z));
        }
    }
    private static double clamp(double value) { return Math.max(-0.35, Math.min(0.35, value)); }
}
