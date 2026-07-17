package ru.magical_horizon.common.research;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.block.entity.AuraNodeBlockEntity;
import ru.magical_horizon.common.network.ModNetwork;

import java.util.Map;
import java.util.Random;


public final class ScanManager {
    public static final double SCAN_RANGE = 10.0;
    public static final int ASPECT_POOL_SOFT_CAP = 100;

    private ScanManager() {
    }

    public static ScanTarget findTarget(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(SCAN_RANGE));
        AABB search = player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                player,
                eye,
                end,
                search,
                
                
                
                entity -> !entity.isSpectator()
                        && (entity instanceof ItemEntity || entity.isPickable()),
                SCAN_RANGE * SCAN_RANGE
        );
        HitResult blockHit = player.pick(SCAN_RANGE, 1.0F, true);
        if (entityHit != null && (blockHit.getType() == HitResult.Type.MISS
                || eye.distanceToSqr(entityHit.getLocation()) < eye.distanceToSqr(blockHit.getLocation()))) {
            if (entityHit.getEntity() instanceof ItemEntity itemEntity) {
                ItemStack stack = itemEntity.getItem();
                ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                return new ScanTarget(ScanTarget.Kind.BLOCK, itemId.toString(), Tc4ObjectAspectTags.forItem(stack));
            }
            return entityTarget(entityHit.getEntity());
        }
        if (blockHit instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockEntity blockEntity = player.level().getBlockEntity(hit.getBlockPos());
            if (blockEntity instanceof AuraNodeBlockEntity node) {
                return nodeTarget(node);
            }
            var state = player.level().getBlockState(hit.getBlockPos());
            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            return new ScanTarget(ScanTarget.Kind.BLOCK, blockId.toString(), ObjectAspectTags.forBlock(state));
        }
        return null;
    }

    private static ScanTarget entityTarget(Entity entity) {
        ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        AspectList aspects = AspectList.empty();
        if (entity instanceof Player targetPlayer) {
            AspectList.Builder builder = AspectList.builder().add(BuiltInAspects.HUMANUS, 4);
            String name = targetPlayer.getGameProfile().getName();
            if (name.equalsIgnoreCase("azanor")) {
                builder.add(BuiltInAspects.ALIENIS, 20);
            } else {
                Random random = new Random(("player_" + name).hashCode());
                var all = AspectRegistryManager.server().values().stream().map(AspectDefinition::id).toList();
                for (int index = 0; index < 3 && !all.isEmpty(); index++) {
                    builder.add(all.get(random.nextInt(all.size())), 4);
                }
            }
            aspects = builder.build();
        }
        
        
        String key = entity instanceof Player targetPlayer
                ? typeId + ":" + targetPlayer.getGameProfile().getName().toLowerCase(java.util.Locale.ROOT)
                : typeId.toString();
        return new ScanTarget(ScanTarget.Kind.ENTITY, key, aspects);
    }

    private static ScanTarget nodeTarget(AuraNodeBlockEntity node) {
        AspectList.Builder aspects = AspectList.builder();
        node.vis().asMap().forEach((aspect, amount) -> aspects.add(aspect, Math.max(4, amount / 10)));
        switch (node.nodeType()) {
            case UNSTABLE -> aspects.add(BuiltInAspects.PERDITIO, 4);
            case HUNGRY -> aspects.add(BuiltInAspects.FAMES, 4);
            case TAINTED -> aspects.add(BuiltInAspects.VITIUM, 4);
            case PURE -> aspects.add(BuiltInAspects.SANO, 2).add(BuiltInAspects.ORDO, 2);
            case DARK -> aspects.add(BuiltInAspects.MORTUUS, 2).add(BuiltInAspects.TENEBRAE, 2);
            case NORMAL -> { }
        }
        return new ScanTarget(ScanTarget.Kind.PHENOMENA, "NODE" + node.nodeId(), aspects.build());
    }

    public static boolean isValid(ServerPlayer player, ScanTarget target, boolean notify) {
        PlayerKnowledgeSavedData.PlayerKnowledge knowledge = PlayerKnowledgeSavedData.get(player).knowledge(player);
        if (target == null || target.aspects().isEmpty() || knowledge.isScanned(target.kind(), target.key())) {
            if (notify && target != null && target.aspects().isEmpty()) {
                ModNetwork.sendScanNotification(
                        player,
                        Component.translatable("message.magical_horizon.thaumometer.unknown")
                );
            }
            return false;
        }
        for (ResourceLocation aspect : target.aspects().asMap().keySet()) {
            if (!knowledge.hasDiscoveredParents(aspect)) {
                if (notify) {
                    AspectDefinition definition = AspectRegistryManager.server().get(aspect).orElse(null);
                    ResourceLocation missing = definition == null ? aspect : definition.components().stream()
                            .filter(parent -> !knowledge.hasDiscovered(parent))
                            .findFirst().orElse(aspect);
                    ModNetwork.sendScanNotification(player, Component.translatable(
                            "message.magical_horizon.thaumometer.missing_parent",
                            Component.translatable("aspect." + missing.getNamespace() + "." + missing.getPath())
                    ));
                }
                return false;
            }
        }
        return true;
    }

    public static boolean isNewTarget(ServerPlayer player, ScanTarget target) {
        return target != null && !PlayerKnowledgeSavedData.get(player).knowledge(player)
                .isScanned(target.kind(), target.key());
    }

    public static boolean complete(ServerPlayer player, ScanTarget target) {
        if (!isValid(player, target, true)) {
            return false;
        }
        PlayerKnowledgeSavedData data = PlayerKnowledgeSavedData.get(player);
        PlayerKnowledgeSavedData.PlayerKnowledge knowledge = data.knowledge(player);
        if (!knowledge.markScanned(target.kind(), target.key())) {
            return false;
        }

        for (Map.Entry<ResourceLocation, Integer> entry : target.aspects().asMap().entrySet()) {
            ResourceLocation aspect = entry.getKey();
            if (!knowledge.hasDiscoveredParents(aspect)) continue;
            int amount = entry.getValue();
            if (!knowledge.hasDiscovered(aspect)) amount += 2;
            int pool = knowledge.aspectPool(aspect);
            if (pool >= ASPECT_POOL_SOFT_CAP) amount = (int) Math.sqrt(amount);
            if (amount > 1 && pool >= ASPECT_POOL_SOFT_CAP * 1.25F) amount = 1;
            int newTotal = knowledge.addAspectPool(aspect, amount);
            ModNetwork.sendAspectGain(player, aspect, newTotal - pool);
        }
        data.setDirty();
        ModNetwork.sendKnowledge(player);
        return true;
    }
}
