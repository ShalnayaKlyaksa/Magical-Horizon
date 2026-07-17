package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import ru.magical_horizon.common.block.entity.CrucibleBlockEntity;

public final class CrucibleRenderer implements BlockEntityRenderer<CrucibleBlockEntity> {
    private static final ResourceLocation WATER = ResourceLocation.fromNamespaceAndPath("minecraft", "block/water_still");

    public CrucibleRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CrucibleBlockEntity crucible, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light, int overlay) {
        if (crucible.water() <= 0) return;
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(WATER);
        VertexConsumer vertex = buffers.getBuffer(RenderType.translucentMovingBlock());
        float amount = Math.min(1.0F, crucible.aspects().totalAmount() / 100.0F);
        if (amount > 0) amount = 0.5F + amount / 2.0F;
        float red = 1.0F - amount / 3.0F;
        float green = 1.0F - amount;
        float blue = 1.0F - amount / 2.0F;
        float y = Math.min(0.999F, crucible.fluidHeight());
        var matrix = pose.last().pose();
        var normal = pose.last().normal();
        quad(vertex, matrix, normal, 0.1875F, y, 0.1875F, sprite.getU0(), sprite.getV0(), red, green, blue, light);
        quad(vertex, matrix, normal, 0.8125F, y, 0.1875F, sprite.getU1(), sprite.getV0(), red, green, blue, light);
        quad(vertex, matrix, normal, 0.8125F, y, 0.8125F, sprite.getU1(), sprite.getV1(), red, green, blue, light);
        quad(vertex, matrix, normal, 0.1875F, y, 0.8125F, sprite.getU0(), sprite.getV1(), red, green, blue, light);
    }

    private static void quad(VertexConsumer vertex, org.joml.Matrix4f matrix, org.joml.Matrix3f normal,
                             float x, float y, float z, float u, float v,
                             float red, float green, float blue, int light) {
        vertex.vertex(matrix, x, y, z).color(red, green, blue, 0.88F).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normal, 0, 1, 0).endVertex();
    }
}
