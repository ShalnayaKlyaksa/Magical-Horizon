package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import ru.magical_horizon.MagicalHorizon;

public final class TableItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation TABLE = MagicalHorizon.id("textures/model/table.png");
    private static final ResourceLocation RESEARCH = MagicalHorizon.id("textures/model/research_table.png");
    private final boolean research;
    private final ModelPart root;

    public TableItemRenderer(boolean research) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.research = research;
        this.root = Minecraft.getInstance().getEntityModels().bakeLayer(
                research ? ResearchTableRenderer.LAYER : TableRenderer.LAYER
        );
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int packedLight, int packedOverlay) {
        pose.pushPose();
        pose.translate(research ? 0.0F : 0.5F, 1.0F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        VertexConsumer vertex = buffers.getBuffer(RenderType.entityCutoutNoCull(research ? RESEARCH : TABLE));
        if (research) {
            for (String part : new String[]{"top", "leg1", "leg2", "leg3", "leg4", "crossbar", "inkwell"}) {
                root.getChild(part).render(pose, vertex, packedLight, OverlayTexture.NO_OVERLAY);
            }
        } else {
            root.render(pose, vertex, packedLight, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
    }
}
