package ru.magical_horizon.common.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.registry.ModItems;

import java.util.List;


@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID)
public final class ElementalToolEvents {
    private ElementalToolEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void replaceOreDrops(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof ElementalPickaxeItem) || player.isShiftKeyDown()
                || !(event.getLevel() instanceof ServerLevel level)) return;
        List<ItemStack> drops = Block.getDrops(event.getState(), level, event.getPos(),
                level.getBlockEntity(event.getPos()), player, tool);
        int fortune = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);
        float chance = 0.2F + fortune * 0.075F;
        boolean changed = false;
        for (int index = 0; index < drops.size(); index++) {
            ItemStack replacement = specialResult(drops.get(index), chance, level);
            if (ItemStack.isSameItemSameTags(replacement, drops.get(index))) continue;
            drops.set(index, replacement);
            changed = true;
        }
        if (!changed) return;
        event.setCanceled(true);
        level.removeBlock(event.getPos(), false);
        for (ItemStack drop : drops) if (!drop.isEmpty()) level.addFreshEntity(new ItemEntity(level,
                event.getPos().getX() + .5, event.getPos().getY() + .5, event.getPos().getZ() + .5, drop));
        level.playSound(null, event.getPos(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS,
                .2F, .7F + level.random.nextFloat() * .2F);
        tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
    }

    private static ItemStack specialResult(ItemStack original, float chance, ServerLevel level) {
        if (level.random.nextFloat() >= chance) return original;
        ItemStack result;
        if (original.is(Items.RAW_IRON)) result = new ItemStack(ModItems.NATIVE_IRON_CLUSTER.get());
        else if (original.is(Items.RAW_COPPER)) result = new ItemStack(ModItems.NATIVE_COPPER_CLUSTER.get());
        else if (original.is(Items.RAW_GOLD)) result = new ItemStack(ModItems.NATIVE_GOLD_CLUSTER.get());
        else if (original.is(ModItems.QUICKSILVER_DROP.get())) result = new ItemStack(ModItems.NATIVE_CINNABAR_CLUSTER.get());
        else return original;
        result.setCount(original.getCount());
        return result;
    }
}
