package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.block.entity.EssentiaJarBlockEntity;

public final class EssentiaJarRenderer implements BlockEntityRenderer<EssentiaJarBlockEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MagicalHorizon.id("essentia_jar"), "main");
    private static final ResourceLocation TEXTURE = MagicalHorizon.id("textures/model/jar.png");
    private final ModelPart model;

    public EssentiaJarRenderer(BlockEntityRendererProvider.Context context) { model = context.bakeLayer(LAYER); }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("core", CubeListBuilder.create().mirror().texOffs(0, 0)
                .addBox(-5, -12, -5, 10, 12, 10), PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("lid", CubeListBuilder.create().mirror().texOffs(0, 24)
                .addBox(-3, 0, -3, 6, 2, 6), PartPose.offset(0, -14, 0));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void render(EssentiaJarBlockEntity jar, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(.5, .01, .5);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        model.render(pose, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), light,
                OverlayTexture.NO_OVERLAY, 1, 1, 1, .72F);
        pose.popPose();
        if (jar.aspect() == null || jar.amount() <= 0) return;
        float top = .12F + .55F * jar.amount() / 64F;
        EssentiaRenderHelper.cube(pose, buffers, light, jar.aspect(), .25F, .75F, .10F, top, .72F);
    }
}
