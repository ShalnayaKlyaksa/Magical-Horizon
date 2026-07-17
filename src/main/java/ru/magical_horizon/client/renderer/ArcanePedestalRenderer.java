package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import ru.magical_horizon.common.block.entity.ArcanePedestalBlockEntity;

public final class ArcanePedestalRenderer implements BlockEntityRenderer<ArcanePedestalBlockEntity> {
    public ArcanePedestalRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public void render(ArcanePedestalBlockEntity pedestal, float partialTick, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (pedestal.item().isEmpty()) return;
        pose.pushPose();
        pose.translate(.5, 1.18, .5);
        long time = pedestal.getLevel() == null ? 0 : pedestal.getLevel().getGameTime();
        pose.mulPose(Axis.YP.rotationDegrees((time + partialTick) * 2.0F));
        pose.scale(.65F, .65F, .65F);
        Minecraft.getInstance().getItemRenderer().renderStatic(pedestal.item(), ItemDisplayContext.FIXED,
                light, OverlayTexture.NO_OVERLAY, pose, buffers, pedestal.getLevel(), 0);
        pose.popPose();
    }
}
