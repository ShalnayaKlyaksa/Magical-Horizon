package ru.magical_horizon.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.client.renderer.AspectRenderer;
import ru.magical_horizon.client.research.Tc4ResearchCatalog.Category;
import ru.magical_horizon.client.research.Tc4ResearchCatalog.Entry;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.research.ClientKnowledge;
import ru.magical_horizon.common.registry.ModSounds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ThaumonomiconEntryScreen extends Screen {
    private static final ResourceLocation BOOK = MagicalHorizon.id("textures/gui/gui_researchbook.png");
    private static final float BOOK_SCALE = 1.3F;

    private static final int BOOK_UV_SIZE = 256;
    private static final int PANE_WIDTH = 256;
    private static final int PANE_HEIGHT = 181;
    private static final int TEXT_WIDTH = 139;
    private static final Pattern IMAGE_MARKUP = Pattern.compile("(?is)<IMG>([^<]+)</IMG>");

    private final Category category;
    private final Entry entry;
    private final double cameraX;
    private final double cameraY;
    private final List<Page> pages;
    private int page;

    public ThaumonomiconEntryScreen(Category category, Entry entry, double cameraX, double cameraY) {
        super(Component.translatable("tc.research_name." + entry.key()));
        this.category = category;
        this.entry = entry;
        this.cameraX = cameraX;
        this.cameraY = cameraY;
        this.pages = buildPages(entry);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int paneLeft = (width - PANE_WIDTH) / 2;
        int paneTop = (height - PANE_HEIGHT) / 2;
        float frameLeft = (width - PANE_WIDTH * BOOK_SCALE) / 2.0F;
        float frameTop = (height - PANE_HEIGHT * BOOK_SCALE) / 2.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.pose().pushPose();
        graphics.pose().translate(frameLeft, frameTop, 0.0F);
        graphics.pose().scale(BOOK_SCALE, BOOK_SCALE, 1.0F);
        graphics.blit(BOOK, 0, 0, 0, 0, PANE_WIDTH, PANE_HEIGHT, BOOK_UV_SIZE, BOOK_UV_SIZE);
        graphics.pose().popPose();

        if (page < pages.size()) {
            drawPage(graphics, pages.get(page), 0, paneLeft, paneTop, mouseX, mouseY);
        }
        if (page + 1 < pages.size()) {
            drawPage(graphics, pages.get(page + 1), 1, paneLeft, paneTop, mouseX, mouseY);
        }

        if (page > 0) {
            graphics.blit(BOOK, paneLeft - 16, paneTop + 190, 0, 184, 12, 8,
                    BOOK_UV_SIZE, BOOK_UV_SIZE);
        }
        if (page < pages.size() - 2) {
            graphics.blit(BOOK, paneLeft + 262, paneTop + 190, 12, 184, 12, 8,
                    BOOK_UV_SIZE, BOOK_UV_SIZE);
        }
        RenderSystem.disableBlend();
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawPage(GuiGraphics graphics, Page researchPage, int side, int x, int y,
                          int mouseX, int mouseY) {
        int pageX = x - 15 + side * 152;
        int pageY = y - 10;
        if (page == 0 && side == 0) {
            graphics.blit(BOOK, x + 4, y - 13, 24, 184, 96, 4, BOOK_UV_SIZE, BOOK_UV_SIZE);
            graphics.blit(BOOK, x + 4, y + 4, 24, 184, 96, 4, BOOK_UV_SIZE, BOOK_UV_SIZE);
            graphics.drawCenteredString(font, title, x + 52, y - 6, 0xFF303030);
            pageY += 25;
        }

        if (researchPage.aspectPage != null) {
            drawAspectPage(graphics, researchPage.aspectPage, pageX, pageY, mouseX, mouseY);
        } else {
            drawTextPage(graphics, researchPage.translationKey, pageX, pageY);
        }
    }

    private void drawTextPage(GuiGraphics graphics, String translationKey, int x, int y) {
        String translated = Component.translatable(translationKey).getString();
        Matcher matcher = IMAGE_MARKUP.matcher(translated);
        int cursor = 0;
        int lineY = y;
        while (matcher.find()) {
            lineY = drawPlainText(graphics, translated.substring(cursor, matcher.start()), x, y, lineY);
            ImageSpec image = ImageSpec.parse(matcher.group(1));
            if (image != null && lineY <= y + 174) {
                int drawX = x + (TEXT_WIDTH - image.drawWidth) / 2;
                graphics.blit(image.texture, drawX, lineY, image.drawWidth, image.drawHeight,
                        image.u, image.v, image.sourceWidth, image.sourceHeight,
                        image.textureSize, image.textureSize);
                lineY += image.drawHeight + 3;
            }
            cursor = matcher.end();
        }
        drawPlainText(graphics, translated.substring(cursor), x, y, lineY);
    }

    private int drawPlainText(GuiGraphics graphics, String text, int x, int pageTop, int lineY) {
        String[] paragraphs = normalizeLegacyMarkup(text).split("\\n", -1);
        for (String paragraph : paragraphs) {
            if (paragraph.isEmpty()) {
                lineY += 6;
                continue;
            }
            List<FormattedCharSequence> lines = font.split(Component.literal(paragraph), TEXT_WIDTH);
            for (FormattedCharSequence line : lines) {
                if (lineY > pageTop + 174) return lineY;
                graphics.drawString(font, line, x, lineY, 0xFF202020, false);
                lineY += 9;
            }
        }
        return lineY;
    }

    private void drawAspectPage(GuiGraphics graphics, List<AspectDefinition> aspects, int x, int y,
                                int mouseX, int mouseY) {
        for (int index = 0; index < aspects.size(); index++) {
            AspectDefinition aspect = aspects.get(index);
            int iconX = x + 8;
            int iconY = y + 10 + index * 39;
            AspectRenderer.drawTinted(graphics, aspect, iconX, iconY, 24, 1.0F);
            String nameKey = "aspect." + aspect.id().getNamespace() + "." + aspect.id().getPath();
            graphics.drawString(font, Component.translatable(nameKey), iconX + 31, iconY + 3, 0xFF303030, false);
            int amount = ClientKnowledge.get().aspectPools().getOrDefault(aspect.id(), 0);
            graphics.drawString(font, Integer.toString(amount), iconX + 31, iconY + 14, 0xFF705830, false);
            if (mouseX >= iconX && mouseX < iconX + 24 && mouseY >= iconY && mouseY < iconY + 24) {
                graphics.renderTooltip(font, Component.translatable(nameKey), mouseX, mouseY);
            }
        }
    }

    private static List<Page> buildPages(Entry entry) {
        List<Page> result = new ArrayList<>();
        for (String translationKey : entry.pages()) {
            if (I18n.exists(translationKey)) result.add(Page.text(translationKey));
        }
        if (entry.key().equals("ASPECTS")) {
            List<AspectDefinition> known = AspectRegistryManager.client().values().stream()
                    .filter(aspect -> ClientKnowledge.get().hasDiscovered(aspect.id()))
                    .sorted(Comparator.comparing(aspect -> aspect.id().toString()))
                    .toList();
            for (int offset = 0; offset < known.size(); offset += 4) {
                result.add(Page.aspects(known.subList(offset, Math.min(offset + 4, known.size()))));
            }
        }
        if (result.isEmpty()) result.add(Page.text("tc.research_page." + entry.key() + ".1"));
        return List.copyOf(result);
    }

    private static String normalizeLegacyMarkup(String text) {
        return text
                .replaceAll("(?i)<BR>", "\n\n")
                .replaceAll("(?i)<LINE>", "\n")
                .replaceAll("(?i)<PAGE>", "\n\n")
                .replaceAll("(?i)<DIV>", "\n")
                .replaceAll("(?i)</?(?:B|I|U)>", "")
                .replaceAll("(?i)<[^>]+>", "")
                .replace("\\n", "\n")
                .replace("\r", "")
                .trim();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int paneLeft = (width - PANE_WIDTH) / 2;
            int paneTop = (height - PANE_HEIGHT) / 2;
            if (page > 0 && mouseX >= paneLeft - 17 && mouseX < paneLeft - 3
                    && mouseY >= paneTop + 189 && mouseY < paneTop + 199) {
                page = Math.max(0, page - 2);
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.PAGE.get(), 1.0F, 0.66F));
                return true;
            }
            if (page < pages.size() - 2 && mouseX >= paneLeft + 261 && mouseX < paneLeft + 275
                    && mouseY >= paneTop + 189 && mouseY < paneTop + 199) {
                page += 2;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.PAGE.get(), 1.0F, 0.66F));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        ThaumonomiconScreen.restore(category.key(), cameraX, cameraY);
        minecraft.setScreen(new ThaumonomiconScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record Page(String translationKey, List<AspectDefinition> aspectPage) {
        private static Page text(String key) {
            return new Page(key, null);
        }

        private static Page aspects(List<AspectDefinition> aspects) {
            return new Page(null, List.copyOf(aspects));
        }
    }

    private record ImageSpec(ResourceLocation texture, int u, int v, int sourceWidth, int sourceHeight,
                             int drawWidth, int drawHeight, int textureSize) {
        private static ImageSpec parse(String descriptor) {
            String[] parts = descriptor.trim().split(":");
            if (parts.length != 7) return null;
            try {
                String sourcePath = parts[1];
                String fileName = sourcePath.substring(sourcePath.lastIndexOf('/') + 1);
                ResourceLocation texture;
                int textureSize;
                if (sourcePath.startsWith("textures/misc/research")) {
                    texture = MagicalHorizon.id("textures/research/" + fileName);
                    textureSize = 256;
                } else if (sourcePath.equals("textures/gui/gui_researchbook.png")) {
                    texture = BOOK;
                    textureSize = BOOK_UV_SIZE;
                } else {
                    return null;
                }
                int u = Integer.parseInt(parts[2]);
                int v = Integer.parseInt(parts[3]);
                int width = Integer.parseInt(parts[4]);
                int height = Integer.parseInt(parts[5]);
                float scale = Float.parseFloat(parts[6]);
                return new ImageSpec(texture, u, v, width, height,
                        Math.max(1, Math.round(width * scale)),
                        Math.max(1, Math.round(height * scale)), textureSize);
            } catch (RuntimeException ignored) {
                return null;
            }
        }
    }
}
