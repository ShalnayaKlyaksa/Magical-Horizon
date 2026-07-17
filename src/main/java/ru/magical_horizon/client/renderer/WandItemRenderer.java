package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.item.CastingWandItem;

public final class WandItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(MagicalHorizon.id("casting_wand"), "main");

    private final ModelPart root;

    public WandItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        root = Minecraft.getInstance().getEntityModels().bakeLayer(LAYER);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("cap_top",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1, -1, -1, 2, 2, 2),
                PartPose.ZERO);
        root.addOrReplaceChild("cap_bottom",
                CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-1, -1, -1, 2, 2, 2),
                PartPose.offset(0, 20, 0));
        root.addOrReplaceChild("rod",
                CubeListBuilder.create().texOffs(0, 8).mirror().addBox(-1, -1, -1, 2, 18, 2),
                PartPose.offset(0, 2, 0));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int packedLight, int packedOverlay) {
        pose.pushPose();
        pose.translate(0.5F, 1.18F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        float contextScale = switch (context) {
            case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> 0.48F;
            case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> 0.68F;
            default -> 0.82F;
        };
        pose.scale(contextScale, contextScale, contextScale);
        applyUseAnimation(stack, context, pose);

        VertexConsumer rod = buffers.getBuffer(RenderType.entityCutoutNoCull(
                CastingWandItem.getRod(stack).modelTexture()));
        root.getChild("rod").render(pose, rod, packedLight, OverlayTexture.NO_OVERLAY);

        VertexConsumer cap = buffers.getBuffer(RenderType.entityCutoutNoCull(
                CastingWandItem.getCap(stack).modelTexture()));
        root.getChild("cap_top").render(pose, cap, packedLight, OverlayTexture.NO_OVERLAY);
        root.getChild("cap_bottom").render(pose, cap, packedLight, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static void applyUseAnimation(ItemStack stack, ItemDisplayContext context, PoseStack pose) {
        if (context != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                && context != ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || !player.isUsingItem() || player.getUseItem() != stack) return;

        float useTicks = player.getTicksUsingItem() + minecraft.getFrameTime();
        float castingProgress = Mth.clamp(useTicks, 0.0F, 3.0F) / 3.0F;
        float hand = context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -1.0F : 1.0F;

        pose.translate(0.0F, 1.0F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(10.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(10.0F * hand));
        pose.mulPose(Axis.XN.rotationDegrees(60.0F * castingProgress));

        if (useTicks > 3.0F) {
            float waveZ = Mth.sin(useTicks / 10.0F) * 10.0F;
            float waveX = Mth.sin(useTicks / 15.0F) * 10.0F;
            pose.mulPose(Axis.ZP.rotationDegrees(waveZ * hand));
            pose.mulPose(Axis.XP.rotationDegrees(waveX));
        }
        pose.translate(0.0F, -1.0F, 0.0F);
    }
}
