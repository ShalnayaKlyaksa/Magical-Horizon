package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import ru.magical_horizon.api.aspect.AspectDefinition;

public final class AspectRenderer {
    public static final int TEXTURE_SIZE = 32;

    private AspectRenderer() {
    }

    public static void draw(GuiGraphics graphics, ResourceLocation texture, int x, int y, int size) {
        graphics.blit(texture, x, y, size, size, 0, 0, TEXTURE_SIZE, TEXTURE_SIZE,
                TEXTURE_SIZE, TEXTURE_SIZE);
    }

    public static void drawTinted(
            GuiGraphics graphics, AspectDefinition aspect, int x, int y, int size, float alpha
    ) {
        drawTinted(graphics, aspect, x, y, size, alpha, false);
    }

    public static void drawTinted(
            GuiGraphics graphics, AspectDefinition aspect, int x, int y, int size, float alpha, boolean grayscale
    ) {
        if (grayscale) {
            graphics.setColor(0.1F, 0.1F, 0.1F, alpha * 0.8F);
            draw(graphics, aspect.icon(), x, y, size);
            graphics.setColor(1, 1, 1, 1);
            return;
        }
        int color = aspect.color();
        graphics.setColor(
                ((color >> 16) & 0xFF) / 255.0F,
                ((color >> 8) & 0xFF) / 255.0F,
                (color & 0xFF) / 255.0F,
                alpha
        );
        draw(graphics, aspect.icon(), x, y, size);
        graphics.setColor(1, 1, 1, 1);
    }

    public static void drawTintedWithoutOutline(
            GuiGraphics graphics, AspectDefinition aspect, int x, int y, int size,
            float alpha, boolean grayscale
    ) {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE);
        if (grayscale) {
            graphics.setColor(0.42F, 0.42F, 0.42F, alpha * 0.8F);
            draw(graphics, aspect.icon(), x, y, size);
            graphics.setColor(1, 1, 1, 1);
        } else {
            int color = aspect.color();
            graphics.setColor(
                    ((color >> 16) & 0xFF) / 255.0F,
                    ((color >> 8) & 0xFF) / 255.0F,
                    (color & 0xFF) / 255.0F,
                    alpha
            );
            draw(graphics, aspect.icon(), x, y, size);
            graphics.setColor(1, 1, 1, 1);
        }
        RenderSystem.defaultBlendFunc();
    }
}
