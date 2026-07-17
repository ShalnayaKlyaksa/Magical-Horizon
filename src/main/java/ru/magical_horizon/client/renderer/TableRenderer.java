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
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.block.TableBlock;
import ru.magical_horizon.common.block.entity.TableBlockEntity;

public final class TableRenderer implements BlockEntityRenderer<TableBlockEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(MagicalHorizon.id("table"), "main");
    private static final ResourceLocation TEXTURE = MagicalHorizon.id("textures/model/table.png");
    private final ModelPart root;

    public TableRenderer(BlockEntityRendererProvider.Context context) {
        root = context.bakeLayer(LAYER);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("top", cube(0, 0).addBox(0, 0, 0, 16, 4, 16),
                PartPose.offset(-8, 0, -8));
        root.addOrReplaceChild("leg1", cube(0, 20).addBox(0, 0, 0, 4, 8, 4),
                PartPose.offset(2, 4, -2));
        root.addOrReplaceChild("leg2", cube(0, 20).addBox(0, 0, 0, 4, 8, 4),
                PartPose.offset(-6, 4, -2));
        root.addOrReplaceChild("crossbar", cube(16, 20).addBox(0, 0, 0, 16, 4, 8),
                PartPose.offset(-8, 12, -4));
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static CubeListBuilder cube(int u, int v) {
        return CubeListBuilder.create().texOffs(u, v).mirror();
    }

    @Override
    public void render(
            TableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int packedLight, int packedOverlay
    ) {
        pose.pushPose();
        pose.translate(0.5F, 1.0F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        if (table.getBlockState().getValue(TableBlock.AXIS) == Direction.Axis.Z) {
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        }
        int light = table.getLevel() == null
                ? packedLight
                : LevelRenderer.getLightColor(table.getLevel(), table.getBlockPos().above());
        VertexConsumer vertex = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        root.render(pose, vertex, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
