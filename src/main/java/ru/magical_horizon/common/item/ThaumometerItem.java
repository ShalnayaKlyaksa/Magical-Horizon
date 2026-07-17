package ru.magical_horizon.common.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import ru.magical_horizon.common.registry.ModSounds;
import ru.magical_horizon.common.network.ModNetwork;
import net.minecraft.network.chat.Component;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.research.ClientKnowledge;
import ru.magical_horizon.common.research.ScanManager;
import ru.magical_horizon.common.research.ScanTarget;

import java.util.function.Consumer;


public final class ThaumometerItem extends Item {
    private static final String TARGET_KIND = "mhScanKind";
    private static final String TARGET_KEY = "mhScanKey";

    public ThaumometerItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 25;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ScanTarget target = ScanManager.findTarget(player);

        
        
        
        if (level.isClientSide) {
            if (!canStartClientScan(target)) {
                return InteractionResultHolder.fail(stack);
            }
        } else if (player instanceof ServerPlayer serverPlayer) {
            if (target == null) {
                ModNetwork.sendScanNotification(serverPlayer,
                        Component.translatable("message.magical_horizon.thaumometer.no_target"));
                return InteractionResultHolder.fail(stack);
            }
            if (!ScanManager.isNewTarget(serverPlayer, target)) {
                ModNetwork.sendScanNotification(serverPlayer,
                        Component.translatable("message.magical_horizon.thaumometer.already_scanned"));
                return InteractionResultHolder.fail(stack);
            }
            if (!ScanManager.isValid(serverPlayer, target, true)) {
                return InteractionResultHolder.fail(stack);
            }
            remember(stack, target);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    private static boolean canStartClientScan(ScanTarget target) {
        if (target == null || target.aspects().isEmpty()
                || ClientKnowledge.get().isScanned(target.kind(), target.key())) {
            return false;
        }

        
        
        for (var aspect : target.aspects().asMap().keySet()) {
            var definition = AspectRegistryManager.client().get(aspect).orElse(null);
            if (definition == null
                    || definition.components().stream().anyMatch(parent ->
                    !ClientKnowledge.get().hasDiscovered(parent))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseTicks) {
        if (level.isClientSide || !(living instanceof ServerPlayer player)) {
            return;
        }
        ScanTarget current = ScanManager.findTarget(player);
        if (!matches(stack, current)) {
            ModNetwork.sendScanNotification(player,
                    Component.translatable("message.magical_horizon.thaumometer.target_lost"));
            clear(stack);
            player.stopUsingItem();
            return;
        }
        if (remainingUseTicks % 2 == 0) {
            level.playSound(
                    null,
                    player.blockPosition(),
                    ModSounds.CAMERA_TICKS.get(),
                    SoundSource.PLAYERS,
                    0.2F,
                    0.45F + level.random.nextFloat() * 0.1F
            );
        }
        if (remainingUseTicks <= 5) {
            if (ScanManager.complete(player, current)) {
                level.playSound(null, player.blockPosition(), ModSounds.CAMERA_CLACK.get(),
                        SoundSource.PLAYERS, 0.4F, 1.0F);
            }
            clear(stack);
            player.stopUsingItem();
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeCharged) {
        clear(stack);
        super.releaseUsing(stack, level, living, timeCharged);
    }

    private static void remember(ItemStack stack, ScanTarget target) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(TARGET_KIND, target.kind().name());
        tag.putString(TARGET_KEY, target.key());
    }

    private static boolean matches(ItemStack stack, ScanTarget target) {
        if (target == null || !stack.hasTag()) return false;
        CompoundTag tag = stack.getTag();
        return tag != null
                && tag.getString(TARGET_KIND).equals(target.kind().name())
                && tag.getString(TARGET_KEY).equals(target.key());
    }

    private static void clear(ItemStack stack) {
        if (!stack.hasTag()) return;
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(TARGET_KIND);
            tag.remove(TARGET_KEY);
            if (tag.isEmpty()) stack.setTag(null);
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new ru.magical_horizon.client.renderer.ThaumometerItemRenderer();
                }
                return renderer;
            }
        });
    }
}
