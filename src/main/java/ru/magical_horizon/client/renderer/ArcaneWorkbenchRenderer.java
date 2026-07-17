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
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.block.ArcaneWorkbenchBlock;
import ru.magical_horizon.common.block.entity.ArcaneWorkbenchBlockEntity;

public final class ArcaneWorkbenchRenderer implements BlockEntityRenderer<ArcaneWorkbenchBlockEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MagicalHorizon.id("arcane_workbench"), "main");
    private static final ResourceLocation TEXTURE = MagicalHorizon.id("textures/model/worktable.png");
    private final ModelPart root;
    private final net.minecraft.client.renderer.entity.ItemRenderer itemRenderer;

    public ArcaneWorkbenchRenderer(BlockEntityRendererProvider.Context context) {
        root = context.bakeLayer(LAYER);
        itemRenderer = context.getItemRenderer();
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("top", cube(0, 0).addBox(0, 0, 0, 16, 8, 16), PartPose.offset(-8, 0, -8));
        root.addOrReplaceChild("base", cube(0, 32).addBox(0, 0, 0, 16, 4, 16), PartPose.offset(-8, 12, -8));
        root.addOrReplaceChild("leg1", cube(72, 0).addBox(0, 0, 0, 4, 4, 4), PartPose.offset(3, 8, -7));
        root.addOrReplaceChild("leg2", cube(72, 0).addBox(0, 0, 0, 4, 4, 4), PartPose.offset(-7, 8, 3));
        root.addOrReplaceChild("leg3", cube(72, 0).addBox(0, 0, 0, 4, 4, 4), PartPose.offset(3, 8, 3));
        root.addOrReplaceChild("leg4", cube(72, 0).addBox(0, 0, 0, 4, 4, 4), PartPose.offset(-7, 8, -7));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static CubeListBuilder cube(int u, int v) { return CubeListBuilder.create().texOffs(u, v).mirror(); }

    @Override
    public void render(ArcaneWorkbenchBlockEntity table, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        pose.pushPose();
        pose.translate(0.5F, 1.0F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        if (table.getBlockState().getValue(ArcaneWorkbenchBlock.AXIS) == Direction.Axis.Z) {
            pose.mulPose(Axis.YP.rotationDegrees(90));
        }
        int light = table.getLevel() == null ? packedLight
                : LevelRenderer.getLightColor(table.getLevel(), table.getBlockPos().above());
        VertexConsumer vertex = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        root.render(pose, vertex, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();

        if (!table.getItem(ArcaneWorkbenchBlockEntity.WAND_SLOT).isEmpty()) {
            pose.pushPose();
            pose.translate(0.65, 1.0625, 0.25);
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.mulPose(Axis.ZP.rotationDegrees(20));
            pose.scale(0.65F, 0.65F, 0.65F);
            itemRenderer.renderStatic(table.getItem(ArcaneWorkbenchBlockEntity.WAND_SLOT), ItemDisplayContext.FIXED,
                    packedLight, OverlayTexture.NO_OVERLAY, pose, buffers, table.getLevel(), 0);
            pose.popPose();
        }
    }
}
