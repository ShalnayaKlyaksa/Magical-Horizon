package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.block.entity.AuraNodeBlockEntity;
import ru.magical_horizon.common.registry.ModItems;
import ru.magical_horizon.common.research.ClientKnowledge;
import ru.magical_horizon.common.research.ScanManager;
import ru.magical_horizon.common.research.ScanTarget;

import java.util.List;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;


@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ThaumometerRenderer {
    private static final ResourceLocation SCAN_SCREEN =
            MagicalHorizon.id("textures/item/thaumometer_screen.png");
    
    private static final float FIRST_PERSON_CENTER_X = -0.25F;

    private ThaumometerRenderer() {
    }

    @SubscribeEvent
    public static void renderFirstPersonModel(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getHand() != InteractionHand.MAIN_HAND || !isActive(minecraft, event.getItemStack())) return;
        event.setCanceled(true);

        PoseStack pose = event.getPoseStack();
        pose.pushPose();

        pose.translate(FIRST_PERSON_CENTER_X, -0.17F, 0.0F);

        float swing = event.getSwingProgress();
        float swingSin = Mth.sin(swing * Mth.PI);
        float swingRootSin = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        pose.translate(
                -swingRootSin * 0.4F,
                Mth.sin(Mth.sqrt(swing) * Mth.PI * 2.0F) * 0.2F,
                -swingSin * 0.2F
        );
        pose.translate(0.7F * 0.8F, -0.65F * 0.8F - (1.0F - event.getEquipProgress()) * 0.6F, -0.9F * 0.8F);
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));
        pose.mulPose(Axis.YN.rotationDegrees(Mth.sin(swing * swing * Mth.PI) * 20.0F));
        pose.mulPose(Axis.ZN.rotationDegrees(swingRootSin * 20.0F));
        pose.mulPose(Axis.XN.rotationDegrees(swingRootSin * 80.0F));
        pose.scale(0.4F, 0.4F, 0.4F);

        pose.translate(1.0F, 0.75F, -1.0F);
        pose.mulPose(Axis.YN.rotationDegrees(135.0F));
        pose.translate(-0.7F * 0.8F, 0.65F * 0.8F + (1.0F - event.getEquipProgress()) * 1.5F, 0.9F * 0.8F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        pose.translate(0.0F, 0.0F, -0.9F * 0.8F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        renderArms(pose, event, minecraft);
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
        pose.translate(0.4F, -0.4F, 0.0F);
        pose.scale(2.0F, 2.0F, 2.0F);

        ThaumometerItemRenderer.renderComplete(
                event.getItemStack(), pose, event.getMultiBufferSource(),
                event.getPackedLight(), OverlayTexture.NO_OVERLAY
        );
        pose.popPose();
    }

    private static void renderArms(PoseStack pose, RenderHandEvent event, Minecraft minecraft) {
        if (minecraft.player == null
                || !(minecraft.getEntityRenderDispatcher().getRenderer(minecraft.player) instanceof PlayerRenderer renderer)) {
            return;
        }
        pose.pushPose();
        pose.scale(5.0F, 5.0F, 5.0F);
        for (int side : new int[]{-1, 1}) {
            pose.pushPose();
            pose.translate(0.0F, -0.6F, 1.1F * side);
            pose.mulPose(Axis.XN.rotationDegrees(45.0F * side));
            pose.mulPose(Axis.ZN.rotationDegrees(90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(59.0F));
            pose.mulPose(Axis.YN.rotationDegrees(65.0F * side));
            renderer.renderRightHand(
                    pose,
                    event.getMultiBufferSource(),
                    event.getPackedLight(),
                    minecraft.player
            );
            pose.popPose();
        }
        pose.popPose();
    }

    @SubscribeEvent
    public static void renderScanner(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) return;
        ItemStack stack = minecraft.player.getMainHandItem();
        if (!isActive(minecraft, stack)) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;
        int lensHeight = Math.round(screenHeight * 0.51F);
        RenderSystem.enableBlend();
        renderReadout(graphics, minecraft, centerX, centerY, lensHeight);
        RenderSystem.disableBlend();
    }

    static void renderLens(PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers) {
        pose.pushPose();
        
        
        pose.translate(0.0F, 0.11F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
        pose.scale(2.5F, 2.5F, 2.5F);
        VertexConsumer vertex = buffers.getBuffer(RenderType.entityTranslucent(SCAN_SCREEN));
        PoseStack.Pose last = pose.last();
        lensVertex(vertex, last, -0.5F, 0.5F, 0.0F, 0, 1);
        lensVertex(vertex, last, 0.5F, 0.5F, 0.0F, 1, 1);
        lensVertex(vertex, last, 0.5F, -0.5F, 0.0F, 1, 0);
        lensVertex(vertex, last, -0.5F, -0.5F, 0.0F, 0, 0);
        pose.popPose();
    }

    private static void lensVertex(
            VertexConsumer vertex,
            PoseStack.Pose pose,
            float x,
            float y,
            float z,
            float u,
            float v
    ) {
        vertex.vertex(pose.pose(), x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                
                .uv2(LightTexture.pack(12, 0))
                .normal(pose.normal(), 0, 0, -1)
                .endVertex();
    }

    private static void renderReadout(
            GuiGraphics graphics,
            Minecraft minecraft,
            int centerX,
            int centerY,
            int lensHeight
    ) {
        ScanTarget target = ScanManager.findTarget(minecraft.player);
        if (target == null) return;

        Component name = targetName(target);
        int textY = centerY - Math.round(lensHeight * 0.36F);
        graphics.drawCenteredString(minecraft.font, name, centerX, textY, 0xFFFFFF);
        if (!ClientKnowledge.get().isScanned(target.kind(), target.key())) return;

        ru.magical_horizon.api.aspect.AspectList displayAspects = displayedAspects(minecraft, target);
        renderNodeDescription(graphics, minecraft, target, centerX, centerY, lensHeight);
        List<AspectDefinition> aspects = displayAspects.asMap().keySet().stream()
                .map(id -> AspectRegistryManager.client().get(id).orElse(null))
                .filter(java.util.Objects::nonNull)
                .sorted(java.util.Comparator.comparing(value -> value.id().toString()))
                .toList();
        int iconSize = 24;
        int gap = 3;
        int positionX = 0;
        int positionY = 0;
        int remaining = aspects.size();
        int rowCapacity = 5;
        int rowCount = Math.min(rowCapacity, remaining);
        int startX = centerX - (rowCount * (iconSize + gap) - gap) / 2;
        for (AspectDefinition aspect : aspects) {
            int x = startX + positionX * (iconSize + gap);
            int y = centerY - iconSize / 2 + positionY * (iconSize + gap);
            AspectRenderer.drawTinted(graphics, aspect, x, y, iconSize, 1.0F);
            drawSmallAmount(graphics, minecraft, Integer.toString(displayAspects.get(aspect.id())),
                    x + iconSize, y + iconSize);
            positionX++;
            if (positionX >= rowCapacity - positionY) {
                remaining -= rowCapacity - positionY;
                positionX = 0;
                positionY++;
                rowCount = Math.min(rowCapacity - positionY, remaining);
                startX = centerX - (rowCount * (iconSize + gap) - gap) / 2;
            }
        }
    }

    private static ru.magical_horizon.api.aspect.AspectList displayedAspects(
            Minecraft minecraft, ScanTarget target
    ) {
        if (target.kind() == ScanTarget.Kind.PHENOMENA && target.key().startsWith("NODE")) {
            HitResult hit = minecraft.player.pick(ScanManager.SCAN_RANGE, 1.0F, true);
            if (hit instanceof BlockHitResult blockHit
                    && minecraft.level.getBlockEntity(blockHit.getBlockPos()) instanceof AuraNodeBlockEntity node) {
                return node.vis();
            }
        }
        return target.aspects();
    }

    private static void renderNodeDescription(
            GuiGraphics graphics, Minecraft minecraft, ScanTarget target,
            int centerX, int centerY, int lensHeight
    ) {
        if (target.kind() != ScanTarget.Kind.PHENOMENA || !target.key().startsWith("NODE")) return;
        HitResult hit = minecraft.player.pick(ScanManager.SCAN_RANGE, 1.0F, true);
        if (!(hit instanceof BlockHitResult blockHit)
                || !(minecraft.level.getBlockEntity(blockHit.getBlockPos()) instanceof AuraNodeBlockEntity node)) return;
        String type = titleCase(node.nodeType().name());
        String modifier = node.nodeModifier() == null ? "" : ", " + titleCase(node.nodeModifier().name());
        graphics.drawCenteredString(
                minecraft.font,
                type + modifier,
                centerX,
                centerY - Math.round(lensHeight * 0.245F),
                0xEEDC96
        );
    }

    private static String titleCase(String value) {
        String lower = value.toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    private static void drawSmallAmount(
            GuiGraphics graphics, Minecraft minecraft, String text, int right, int bottom
    ) {
        graphics.pose().pushPose();
        graphics.pose().translate(right, bottom, 100.0F);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(minecraft.font, text,
                -minecraft.font.width(text), -minecraft.font.lineHeight, 0xFFFFFF, true);
        graphics.pose().popPose();
    }

    private static Component targetName(ScanTarget target) {
        if (target.kind() == ScanTarget.Kind.PHENOMENA && target.key().startsWith("NODE")) {
            return Component.translatable("block.magical_horizon.aura_node");
        }
        ResourceLocation id = ResourceLocation.tryParse(target.key());
        if (target.kind() == ScanTarget.Kind.BLOCK && id != null) {
            if (BuiltInRegistries.ITEM.containsKey(id)) return BuiltInRegistries.ITEM.get(id).getDescription();
            if (BuiltInRegistries.BLOCK.containsKey(id)) return BuiltInRegistries.BLOCK.get(id).getName();
        }
        if (target.kind() == ScanTarget.Kind.ENTITY) {
            String key = target.key();
            int secondColon = key.indexOf(':', key.indexOf(':') + 1);
            id = ResourceLocation.tryParse(secondColon < 0 ? key : key.substring(0, secondColon));
            if (id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                return BuiltInRegistries.ENTITY_TYPE.get(id).getDescription();
            }
        }
        return Component.literal("?");
    }

    private static boolean isActive(Minecraft minecraft, ItemStack stack) {
        return minecraft.options.getCameraType() == CameraType.FIRST_PERSON
                && stack.is(ModItems.THAUMOMETER.get());
    }
}
