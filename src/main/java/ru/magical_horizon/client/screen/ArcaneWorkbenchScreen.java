package ru.magical_horizon.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.client.renderer.AspectRenderer;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.common.menu.ArcaneWorkbenchMenu;

public final class ArcaneWorkbenchScreen extends AbstractContainerScreen<ArcaneWorkbenchMenu> {
    private static final ResourceLocation TEXTURE = MagicalHorizon.id("textures/gui/gui_arcaneworkbench.png");
    private static final int[][] ASPECT_LOCS = {{72, 21}, {24, 43}, {24, 102}, {72, 124}, {120, 102}, {120, 43}};
    private static final java.text.DecimalFormat COST_FORMAT = new java.text.DecimalFormat("0.##");

    public ArcaneWorkbenchScreen(ArcaneWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 190;
        imageHeight = 234;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        RenderSystem.disableBlend();

        var costs = menu.arcaneCosts();
        for (int index = 0; index < CastingWandItem.PRIMALS.size(); index++) {
            ResourceLocation aspect = CastingWandItem.PRIMALS.get(index);
            int amount = costs.get(aspect);
            if (amount <= 0) continue;
            boolean enough = CastingWandItem.consumeVis(menu.wand(), aspect, amount * 100, false);
            float displayed = amount * CastingWandItem.consumptionModifier(menu.wand(), aspect);
            float alpha = enough ? 1.0F : 0.35F + 0.15F * (float)Math.sin((minecraft.player.tickCount + index * 10) / 2.0F);
            int x = leftPos + ASPECT_LOCS[index][0] - 8;
            int y = topPos + ASPECT_LOCS[index][1] - 8;
            AspectRegistryManager.client().get(aspect).ifPresent(definition ->
                    AspectRenderer.drawTintedWithoutOutline(graphics, definition, x, y, 16, alpha, false));
            drawHalfScale(graphics, COST_FORMAT.format(displayed), x + 17, y + 14,
                    enough ? 0xFFFFFF : 0xEE7777);
        }
    }

    private void drawHalfScale(GuiGraphics graphics, String text, int right, int bottom, int color) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(right, bottom, 200);
        pose.scale(0.5F, 0.5F, 1);
        graphics.drawString(font, text, -font.width(text), -font.lineHeight, color, true);
        pose.popPose();
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (!menu.arcaneCosts().isEmpty() && !menu.hasSufficientVis()) {
            graphics.fill(leftPos + 159, topPos + 63, leftPos + 177, topPos + 81, 0x99000000);
            PoseStack pose = graphics.pose();
            pose.pushPose();
            pose.translate(leftPos + 168, topPos + 46, 250);
            pose.scale(0.5F, 0.5F, 1);
            Component text = Component.translatable("gui.magical_horizon.insufficient_vis");
            graphics.drawString(font, text, -font.width(text) / 2, 0, 0xEE7777, false);
            pose.popPose();
        }
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {}
}
