package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.block.entity.InfusionMatrixBlockEntity;

public final class InfusionMatrixRenderer implements BlockEntityRenderer<InfusionMatrixBlockEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MagicalHorizon.id("infusion_matrix"), "main");
    private static final ResourceLocation TEXTURE = MagicalHorizon.id("textures/model/infuser.png");
    private final ModelPart base;
    private final ModelPart glow;

    public InfusionMatrixRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(LAYER);
        base = root.getChild("base");
        glow = root.getChild("glow");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("base",
                CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-8, -8, -8, 16, 16, 16), PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("glow",
                CubeListBuilder.create().mirror().texOffs(0, 32).addBox(-8.03F, -8.03F, -8.03F, 16.06F, 16.06F, 16.06F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void render(InfusionMatrixBlockEntity matrix, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(.5, .5, .5);
        float ticks = (matrix.getLevel() == null ? 0 : matrix.getLevel().getGameTime()) + partialTick;
        if (matrix.active()) {
            pose.mulPose(Axis.YP.rotationDegrees(ticks % 360.0F));
            pose.mulPose(Axis.XP.rotationDegrees(35.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(45.0F));
        }
        float instability = Math.min(6.0F, 1.0F + matrix.instability() * 0.66F);
        for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++) for (int c = 0; c < 2; c++) {
            int aa = a == 0 ? -1 : 1;
            int bb = b == 0 ? -1 : 1;
            int cc = c == 0 ? -1 : 1;
            float dx = matrix.active() ? (float)Math.sin((ticks + a * 10) / (15.0F - instability / 2.0F)) * .01F * instability : 0;
            float dy = matrix.active() ? (float)Math.sin((ticks + b * 10) / (14.0F - instability / 2.0F)) * .01F * instability : 0;
            float dz = matrix.active() ? (float)Math.sin((ticks + c * 10) / (13.0F - instability / 2.0F)) * .01F * instability : 0;
            pose.pushPose();
            pose.translate(dx + aa * .25F, dy + bb * .25F, dz + cc * .25F);
            if (a > 0) pose.mulPose(Axis.XP.rotationDegrees(90));
            if (b > 0) pose.mulPose(Axis.YP.rotationDegrees(90));
            if (c > 0) pose.mulPose(Axis.ZP.rotationDegrees(90));
            pose.scale(.45F, .45F, .45F);
            base.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light,
                    OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            if (matrix.active()) {
                float alpha = ((float)Math.sin((ticks + a * 2 + b * 3 + c * 4) / 4.0F) * .1F + .2F);
                glow.render(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE)), LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, .8F, .1F, 1.0F, alpha);
            }
            pose.popPose();
        }
        pose.popPose();

        if (matrix.fxTicks() <= 0) return;
        if (matrix.sourceFx() != null && matrix.sourceAspect() != null) {
            int color = AspectRegistryManager.client().get(matrix.sourceAspect()).map(a -> a.color()).orElse(0xFFFFFF);
            beam(pose, buffers, matrix.getBlockPos(), matrix.sourceFx(), color);
        }
        if (matrix.pedestalFx() != null) beam(pose, buffers, matrix.getBlockPos(), matrix.pedestalFx(), 0xA96BFF);
    }

    private static void beam(PoseStack pose, MultiBufferSource buffers, BlockPos matrix, BlockPos source, int color) {
        float x0 = source.getX() - matrix.getX() + .5F, y0 = source.getY() - matrix.getY() + 1.0F, z0 = source.getZ() - matrix.getZ() + .5F;
        float r = ((color >> 16) & 255) / 255F, g = ((color >> 8) & 255) / 255F, b = (color & 255) / 255F;
        VertexConsumer out = buffers.getBuffer(RenderType.lines());
        Matrix4f m = pose.last().pose(); Matrix3f n = pose.last().normal();
        out.vertex(m, x0, y0, z0).color(r, g, b, .9F).normal(n, 0, 1, 0).endVertex();
        out.vertex(m, .5F, .5F, .5F).color(r, g, b, .2F).normal(n, 0, 1, 0).endVertex();
    }

    @Override public boolean shouldRenderOffScreen(InfusionMatrixBlockEntity entity) { return true; }
    @Override public int getViewDistance() { return 96; }
}
