package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import ru.magical_horizon.MagicalHorizon;


public final class ThaumometerItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ResourceLocation FRAME_MODEL_ID = MagicalHorizon.id("thaumometer_frame");

    public ThaumometerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
                             MultiBufferSource buffers, int packedLight, int packedOverlay) {
        renderComplete(stack, pose, buffers, packedLight, packedOverlay);
    }

    static void renderComplete(ItemStack stack, PoseStack pose, MultiBufferSource buffers,
                               int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel frame = minecraft.getModelManager().getModel(FRAME_MODEL_ID);

        pose.pushPose();
        VertexConsumer vertices = ItemRenderer.getFoilBufferDirect(
                buffers, Sheets.translucentItemSheet(), true, stack.hasFoil()
        );
        minecraft.getItemRenderer().renderModelLists(
                frame, stack, packedLight, packedOverlay, pose, vertices
        );
        pose.popPose();

        ThaumometerRenderer.renderLens(pose, buffers);
    }
}
