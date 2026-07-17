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
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.block.ResearchTableBlock;
import ru.magical_horizon.common.block.entity.ResearchTableBlockEntity;
import ru.magical_horizon.common.item.ScribingToolsItem;
import ru.magical_horizon.common.item.ResearchNotesItem;

public final class ResearchTableRenderer implements BlockEntityRenderer<ResearchTableBlockEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(MagicalHorizon.id("research_table"), "main");

    private static final ResourceLocation TABLE = MagicalHorizon.id("textures/model/research_table.png");
    private static final ResourceLocation PARCHMENT = MagicalHorizon.id("textures/misc/parchment.png");
    private static final ResourceLocation QUILL = MagicalHorizon.id("textures/block/research_table_quill.png");
    private static final String[] QUILL_ALPHA_MASK = {
            "...........#####",
            ".........#######",
            "........########",
            ".......########.",
            "......#########.",
            ".....#########..",
            "....##########..",
            "...##########...",
            "..##########....",
            "..#########.....",
            ".#########......",
            ".########.......",
            "#######.........",
            "###.............",
            "###.............",
            "##.............."
    };

    private final ModelPart root;

    public ResearchTableRenderer(BlockEntityRendererProvider.Context context) {
        root = context.bakeLayer(LAYER);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();

        
        root.addOrReplaceChild("top", mirrored(0, 0).addBox(0, 0, 0, 32, 4, 16),
                PartPose.offset(-8, 0, -8));
        root.addOrReplaceChild("leg1", mirrored(0, 24).addBox(0, 0, 0, 4, 12, 4),
                PartPose.offset(-6, 4, -6));
        root.addOrReplaceChild("leg2", mirrored(0, 24).addBox(0, 0, 0, 4, 12, 4),
                PartPose.offset(-6, 4, 2));
        root.addOrReplaceChild("leg3", mirrored(0, 24).addBox(0, 0, 0, 4, 12, 4),
                PartPose.offset(18, 4, -6));
        root.addOrReplaceChild("leg4", mirrored(0, 24).addBox(0, 0, 0, 4, 12, 4),
                PartPose.offset(18, 4, 2));
        root.addOrReplaceChild("crossbar", mirrored(24, 24).addBox(0, 0, 0, 24, 4, 4),
                PartPose.offset(-4, 10, -2));
        root.addOrReplaceChild("inkwell", mirrored(0, 44).addBox(0, 0, 0, 3, 2, 3),
                PartPose.offset(-6, -2, 3));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static CubeListBuilder mirrored(int u, int v) {
        return CubeListBuilder.create().texOffs(u, v).mirror();
    }

    @Override
    public void render(
            ResearchTableBlockEntity table,
            float partialTick,
            PoseStack pose,
            MultiBufferSource buffers,
            int packedLight,
            int packedOverlay
    ) {
        pose.pushPose();
        pose.translate(0.5F, 1.0F, 0.5F);

        
        float rotation = switch (table.getBlockState().getValue(ResearchTableBlock.FACING)) {
            case SOUTH -> 0.0F;
            case EAST -> 90.0F;
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));

        int light = table.getLevel() == null
                ? packedLight
                : LevelRenderer.getLightColor(table.getLevel(), table.getBlockPos().above());
        VertexConsumer wood = buffers.getBuffer(RenderType.entityCutoutNoCull(TABLE));
        for (String part : new String[]{"top", "leg1", "leg2", "leg3", "leg4", "crossbar"}) {
            root.getChild(part).render(pose, wood, light, OverlayTexture.NO_OVERLAY);
        }

        ItemStack tools = table.getItem(0);
        if (tools.getItem() instanceof ScribingToolsItem) {
            root.getChild("inkwell").render(
                    pose,
                    buffers.getBuffer(RenderType.entityTranslucent(TABLE)),
                    light,
                    OverlayTexture.NO_OVERLAY
            );
            renderQuill(pose, buffers, light);
        }

        if (table.getItem(1).getItem() instanceof ResearchNotesItem) {
            for (int sheet = 0; sheet < 6; sheet++) {
                pose.pushPose();
                pose.translate(0.1F, -0.01F - sheet * 0.015F, 0.35F);
                pose.mulPose(Axis.XN.rotationDegrees(90.0F));
                pose.mulPose(Axis.ZP.rotationDegrees(15.0F + sheet % 3 * 2.0F));
                pose.scale(0.5F, 0.6F, 0.6F);
                renderUnitQuad(pose, buffers.getBuffer(RenderType.entityTranslucent(PARCHMENT)), light);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static void renderQuill(PoseStack pose, MultiBufferSource buffers, int packedLight) {
        pose.pushPose();
        pose.mulPose(Axis.YN.rotationDegrees(90.0F));
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        pose.translate(-0.17F, 0.1F, -0.15F);
        pose.mulPose(Axis.YP.rotationDegrees(15.0F));
        pose.scale(0.5F, 0.5F, 0.5F);
        renderExtrudedQuill(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(QUILL)), packedLight);
        pose.popPose();
    }

    private static void renderExtrudedQuill(PoseStack pose, VertexConsumer vertex, int packedLight) {
        final float thickness = 0.025F;

        texturedVertex(vertex, pose.last(), 0, 0, 0, 1, 1, 0, 0, 1, packedLight);
        texturedVertex(vertex, pose.last(), 1, 0, 0, 0, 1, 0, 0, 1, packedLight);
        texturedVertex(vertex, pose.last(), 1, 1, 0, 0, 0, 0, 0, 1, packedLight);
        texturedVertex(vertex, pose.last(), 0, 1, 0, 1, 0, 0, 0, 1, packedLight);

        texturedVertex(vertex, pose.last(), 0, 1, -thickness, 1, 0, 0, 0, -1, packedLight);
        texturedVertex(vertex, pose.last(), 1, 1, -thickness, 0, 0, 0, 0, -1, packedLight);
        texturedVertex(vertex, pose.last(), 1, 0, -thickness, 0, 1, 0, 0, -1, packedLight);
        texturedVertex(vertex, pose.last(), 0, 0, -thickness, 1, 1, 0, 0, -1, packedLight);

        for (int textureY = 0; textureY < 16; textureY++) {
            for (int textureX = 0; textureX < 16; textureX++) {
                if (!quillOpaque(textureX, textureY)) continue;

                float x0 = 1.0F - (textureX + 1) / 16.0F;
                float x1 = 1.0F - textureX / 16.0F;
                float y0 = 1.0F - textureY / 16.0F;
                float y1 = 1.0F - (textureY + 1) / 16.0F;
                float u = (textureX + 0.5F) / 16.0F;
                float v = (textureY + 0.5F) / 16.0F;

                if (!quillOpaque(textureX - 1, textureY)) {
                    quillSideX(vertex, pose.last(), x1, y0, y1, thickness, u, v,
                            1.0F, packedLight);
                }
                if (!quillOpaque(textureX + 1, textureY)) {
                    quillSideX(vertex, pose.last(), x0, y1, y0, thickness, u, v,
                            -1.0F, packedLight);
                }
                if (!quillOpaque(textureX, textureY - 1)) {
                    quillSideY(vertex, pose.last(), y0, x0, x1, thickness, u, v,
                            1.0F, packedLight);
                }
                if (!quillOpaque(textureX, textureY + 1)) {
                    quillSideY(vertex, pose.last(), y1, x1, x0, thickness, u, v,
                            -1.0F, packedLight);
                }
            }
        }
    }

    private static boolean quillOpaque(int x, int y) {
        return x >= 0 && x < 16 && y >= 0 && y < 16 && QUILL_ALPHA_MASK[y].charAt(x) == '#';
    }

    private static void quillSideX(VertexConsumer vertex, PoseStack.Pose pose,
                                   float x, float y0, float y1, float thickness,
                                   float u, float v, float normalX, int packedLight) {
        texturedVertex(vertex, pose, x, y0, 0.0F, u, v, normalX, 0, 0, packedLight);
        texturedVertex(vertex, pose, x, y0, -thickness, u, v, normalX, 0, 0, packedLight);
        texturedVertex(vertex, pose, x, y1, -thickness, u, v, normalX, 0, 0, packedLight);
        texturedVertex(vertex, pose, x, y1, 0.0F, u, v, normalX, 0, 0, packedLight);
    }

    private static void quillSideY(VertexConsumer vertex, PoseStack.Pose pose,
                                   float y, float x0, float x1, float thickness,
                                   float u, float v, float normalY, int packedLight) {
        texturedVertex(vertex, pose, x0, y, 0.0F, u, v, 0, normalY, 0, packedLight);
        texturedVertex(vertex, pose, x0, y, -thickness, u, v, 0, normalY, 0, packedLight);
        texturedVertex(vertex, pose, x1, y, -thickness, u, v, 0, normalY, 0, packedLight);
        texturedVertex(vertex, pose, x1, y, 0.0F, u, v, 0, normalY, 0, packedLight);
    }

    private static void renderUnitQuad(PoseStack pose, VertexConsumer vertex, int packedLight) {
        PoseStack.Pose last = pose.last();
        quadVertex(vertex, last, 0, 1, 0, 0, 1, packedLight);
        quadVertex(vertex, last, 1, 1, 0, 1, 1, packedLight);
        quadVertex(vertex, last, 1, 0, 0, 1, 0, packedLight);
        quadVertex(vertex, last, 0, 0, 0, 0, 0, packedLight);
    }

    private static void quadVertex(
            VertexConsumer vertex, PoseStack.Pose pose,
            float x, float y, float z, float u, float v, int packedLight
    ) {
        vertex.vertex(pose.pose(), x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(packedLight)
                .normal(pose.normal(), 0, 0, -1)
                .endVertex();
    }

    private static void texturedVertex(
            VertexConsumer vertex, PoseStack.Pose pose,
            float x, float y, float z, float u, float v,
            float normalX, float normalY, float normalZ, int packedLight
    ) {
        vertex.vertex(pose.pose(), x, y, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(packedLight)
                .normal(pose.normal(), normalX, normalY, normalZ)
                .endVertex();
    }
}
