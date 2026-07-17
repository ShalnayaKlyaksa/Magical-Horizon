package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.block.entity.NitorBlockEntity;

public final class NitorRenderer implements BlockEntityRenderer<NitorBlockEntity> {
    private static final ResourceLocation TEXTURE = MagicalHorizon.id("textures/item/nitor.png");

    public NitorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(NitorBlockEntity nitor, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float ticks = (nitor.getLevel() == null ? 0 : nitor.getLevel().getGameTime()) + partialTick;
        pose.pushPose();
        pose.translate(.5, .5 + Math.sin(ticks / 9.0) * .025, .5);
        pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        float pulse = .27F + (float)Math.sin(ticks / 5.0F) * .025F;
        draw(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)), pulse, 1.0F, .72F, .18F, .92F);
        pose.scale(.55F, .55F, .55F);
        draw(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)), pulse, 1.0F, .95F, .65F, 1.0F);
        pose.popPose();
    }

    private static void draw(PoseStack pose, VertexConsumer out, float size, float r, float g, float b, float a) {
        Matrix4f matrix = pose.last().pose(); Matrix3f normal = pose.last().normal();
        vertex(out, matrix, normal, -size, -size, 0, 0, 1, r, g, b, a);
        vertex(out, matrix, normal, size, -size, 0, 1, 1, r, g, b, a);
        vertex(out, matrix, normal, size, size, 0, 1, 0, r, g, b, a);
        vertex(out, matrix, normal, -size, size, 0, 0, 0, r, g, b, a);
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, Matrix3f normal, float x, float y, float z,
                               float u, float v, float r, float g, float b, float a) {
        out.vertex(matrix, x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(normal, 0, 0, 1).endVertex();
    }
}
