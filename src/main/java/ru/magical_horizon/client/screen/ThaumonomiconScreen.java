package ru.magical_horizon.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.client.research.Tc4ResearchCatalog;
import ru.magical_horizon.client.research.Tc4ResearchCatalog.Category;
import ru.magical_horizon.client.research.Tc4ResearchCatalog.Entry;
import ru.magical_horizon.common.research.ClientKnowledge;
import ru.magical_horizon.common.registry.ModSounds;
import ru.magical_horizon.common.network.ModNetwork;
import ru.magical_horizon.common.item.ResearchNotesItem;
import ru.magical_horizon.common.item.ScribingToolsItem;
import ru.magical_horizon.common.research.ResearchNoteData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public final class ThaumonomiconScreen extends Screen {
    private static final ResourceLocation FRAME = MagicalHorizon.id("textures/gui/gui_research.png");
    private static final int PANE_WIDTH = 256;
    private static final int PANE_HEIGHT = 230;
    private static final int VIEW_WIDTH = 224;
    private static final int VIEW_HEIGHT = 196;
    private static final int RESEARCH_UV_SIZE = 256;
    private static final Map<String, Camera> CAMERAS = new HashMap<>();
    private static String selectedCategory = "BASICS";

    private Entry highlighted;
    private boolean dragging;

    public ThaumonomiconScreen() {
        super(Component.translatable("screen.magical_horizon.thaumonomicon"));
    }

    static void restore(String category, double cameraX, double cameraY) {
        selectedCategory = category;
        CAMERAS.put(category, new Camera(cameraX, cameraY));
    }

    @Override
    protected void init() {
        if (Tc4ResearchCatalog.category(selectedCategory) == null) {
            selectedCategory = "BASICS";
        }
        CAMERAS.computeIfAbsent(selectedCategory, ignored -> initialCamera(category()));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int paneLeft = (width - PANE_WIDTH) / 2;
        int paneTop = (height - PANE_HEIGHT) / 2;
        int viewLeft = paneLeft + 16;
        int viewTop = paneTop + 17;
        Camera camera = camera();

        highlighted = null;
        graphics.enableScissor(viewLeft, viewTop, viewLeft + VIEW_WIDTH, viewTop + VIEW_HEIGHT);
        drawMapBackground(graphics, viewLeft, viewTop, camera);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 10.0F);
        drawConnections(graphics, viewLeft, viewTop, camera, partialTick);
        graphics.pose().popPose();
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 20.0F);
        drawEntries(graphics, viewLeft, viewTop, camera, mouseX, mouseY);
        graphics.pose().popPose();
        graphics.disableScissor();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        drawTabs(graphics, paneLeft, paneTop, mouseX, mouseY);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 30.0F);
        graphics.blit(FRAME, paneLeft, paneTop, 0, 0, PANE_WIDTH, PANE_HEIGHT, 256, 256);
        graphics.pose().popPose();
        drawTooltip(graphics, mouseX, mouseY);
        RenderSystem.disableBlend();
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawMapBackground(GuiGraphics graphics, int x, int y, Camera camera) {
        Bounds bounds = bounds(category());
        int cameraX = Mth.floor(camera.x);
        int cameraY = Mth.floor(camera.y);
        double horizontal = bounds.maxX == bounds.minX ? 0.5D
                : (cameraX - bounds.minX) / (bounds.maxX - bounds.minX);
        double vertical = bounds.maxY == bounds.minY ? 0.5D
                : (cameraY - bounds.minY) / (bounds.maxY - bounds.minY);
        int u = clamp((int) Math.round(horizontal * 144.0D), 0, 144);
        int v = clamp((int) Math.round(vertical * 158.0D), 0, 158);
        graphics.blit(category().background(), x, y, VIEW_WIDTH, VIEW_HEIGHT,
                u, v, 112, 98, RESEARCH_UV_SIZE, RESEARCH_UV_SIZE);
    }

    private void drawConnections(GuiGraphics graphics, int viewLeft, int viewTop,
                                 Camera camera, float partialTick) {
        for (Entry entry : category().entries()) {
            if (!isVisible(entry)) continue;
            for (String parentKey : entry.parents()) {
                Entry parent = category().entry(parentKey);
                if (parent == null || !isVisible(parent)) continue;
                int x1 = nodeX(entry, viewLeft, camera) + 11;
                int y1 = nodeY(entry, viewTop, camera) + 11;
                int x2 = nodeX(parent, viewLeft, camera) + 11;
                int y2 = nodeY(parent, viewTop, camera) + 11;
                if (isComplete(entry)) {
                    drawTc4Line(graphics, x1, y1, x2, y2, 0xFF191919, partialTick, false);
                } else if (isComplete(parent)) {
                    drawTc4Line(graphics, x1, y1, x2, y2, 0xFF00FF00, partialTick, true);
                } else {
                    drawTc4Line(graphics, x1, y1, x2, y2, 0xFF0000FF, partialTick, true);
                }
            }
            Tc4ResearchCatalog.ResearchData data = Tc4ResearchCatalog.researchData(entry.key());
            if (data == null) continue;
            for (String siblingKey : data.siblings()) {
                Entry sibling = category().entry(siblingKey);
                if (sibling == null || !isVisible(sibling) || sibling.parents().contains(entry.key())) continue;
                int x1 = nodeX(entry, viewLeft, camera) + 11;
                int y1 = nodeY(entry, viewTop, camera) + 11;
                int x2 = nodeX(sibling, viewLeft, camera) + 11;
                int y2 = nodeY(sibling, viewTop, camera) + 11;
                if (isComplete(entry)) drawTc4Line(graphics, x1, y1, x2, y2, 0xFF191933, partialTick, false);
                else if (isComplete(sibling)) drawTc4Line(graphics, x1, y1, x2, y2, 0xFF00FF00, partialTick, true);
                else drawTc4Line(graphics, x1, y1, x2, y2, 0xFF0000FF, partialTick, true);
            }
        }
    }

    private void drawEntries(GuiGraphics graphics, int viewLeft, int viewTop, Camera camera,
                             int mouseX, int mouseY) {
        for (Entry entry : category().entries()) {
            if (!isVisible(entry)) continue;
            int x = nodeX(entry, viewLeft, camera);
            int y = nodeY(entry, viewTop, camera);
            if (x < viewLeft - 24 || y < viewTop - 24
                    || x > viewLeft + VIEW_WIDTH || y > viewTop + VIEW_HEIGHT) continue;

            boolean unlockable = canUnlock(entry);
            boolean complete = isComplete(entry);
            float brightness = complete ? 1.0F : unlockable
                    ? (float) (Math.sin(System.currentTimeMillis() % 600L / 600.0D * Math.PI * 2.0D) * 0.25D + 0.75D)
                    : 0.30F;
            RenderSystem.setShaderColor(brightness, brightness, brightness, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int frameU = switch (entry.frame()) {
                case ROUND -> 54;
                case HIDDEN -> 86;
                case NORMAL -> 0;
            };
            graphics.blit(FRAME, x - 2, y - 2, frameU, 230, 26, 26, 256, 256);
            if (entry.special()) {
                graphics.blit(FRAME, x - 2, y - 2, 26, 230, 26, 26, 256, 256);
            }

            if (entry.textureIcon() != null) {
                graphics.blit(entry.textureIcon(), x + 3, y + 3, 0, 0, 16, 16, 16, 16);
            } else if (!entry.iconStack().isEmpty()) {
                graphics.renderItem(entry.iconStack(), x + 3, y + 3);
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
            }
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

            if (mouseX >= viewLeft && mouseY >= viewTop
                    && mouseX < viewLeft + VIEW_WIDTH && mouseY < viewTop + VIEW_HEIGHT
                    && mouseX >= x && mouseX <= x + 22 && mouseY >= y && mouseY <= y + 22) {
                highlighted = entry;
            }
        }
    }

    private void drawTabs(GuiGraphics graphics, int paneLeft, int paneTop, int mouseX, int mouseY) {
        List<Category> categories = visibleCategories();
        for (int index = 0; index < categories.size(); index++) {
            Category category = categories.get(index);
            int x = paneLeft - 24;
            int y = paneTop + index * 24;
            boolean selected = category.key().equals(selectedCategory);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.blit(FRAME, x, y, selected ? 152 : 176, 232, 24, 24, 256, 256);
            graphics.blit(category.icon(), x + 5, y + 4, 0, 0, 16, 16, 16, 16);
            if (!selected) {
                graphics.blit(FRAME, x, y, 224, 232, 24, 24, 256, 256);
            }
            if (mouseX >= x && mouseX < x + 24 && mouseY >= y && mouseY < y + 24) {
                graphics.renderTooltip(font, Component.translatable("tc.research_category." + category.key()), mouseX, mouseY);
            }
        }
    }

    private void drawTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (highlighted == null) return;
        Component name = Component.translatable("tc.research_name." + highlighted.key());
        Component description;
        if (!canUnlock(highlighted)) description = Component.translatable("tc.researchmissing");
        else if (!isComplete(highlighted) && hasResearchNote(highlighted.key())) {
            description = Component.translatable("tc.research.hasnote");
        } else if (!isComplete(highlighted) && Tc4ResearchCatalog.researchData(highlighted.key()) != null) {
            description = Component.translatable(hasScribeStuff() ? "tc.research.getprim" : "tc.research.shortprim");
        } else description = Component.translatable("tc.research_text." + highlighted.key());
        graphics.renderComponentTooltip(font, List.of(name, description), mouseX, mouseY);
    }

    private static void drawTc4Line(GuiGraphics graphics, int x, int y, int x2, int y2,
                                    int color, float partialTick, boolean wiggle) {
        double d3 = x - x2;
        double d4 = y - y2;
        float distance = (float) Math.sqrt(d3 * d3 + d4 * d4);
        int increments = Math.max(1, (int) (distance / 2.0F));
        float dx = (float) (d3 / increments);
        float dy = (float) (d4 / increments);
        if (Math.abs(d3) > Math.abs(d4)) dx *= 2.0F;
        else dy *= 2.0F;

        float red = ((color >> 16) & 255) / 255.0F;
        float green = ((color >> 8) & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
        float ticks = (net.minecraft.client.Minecraft.getInstance().player == null ? 0
                : net.minecraft.client.Minecraft.getInstance().player.tickCount) + partialTick;
        List<ResearchLinePoint> points = new java.util.ArrayList<>(increments + 1);
        for (int index = 0; index <= increments; index++) {
            float phase = index / (float) increments;
            float moveX = 0.0F;
            float moveY = 0.0F;
            float alpha = 0.6F;
            float r = red, g = green, b = blue;
            if (wiggle) {
                moveX = (float) Math.sin((ticks + index) / 7.0F) * 5.0F * (1.0F - phase);
                moveY = (float) Math.sin((ticks + index) / 5.0F) * 5.0F * (1.0F - phase);
                r *= 1.0F - phase;
                g *= 1.0F - phase;
                b *= 1.0F - phase;
                alpha *= phase;
            }
            points.add(new ResearchLinePoint(
                    x - dx * index + moveX,
                    y - dy * index + moveY,
                    r, g, b, alpha
            ));
            if (Math.abs(d3) > Math.abs(d4)) dx *= 1.0F - 1.0F / (increments * 1.5F);
            else dy *= 1.0F - 1.0F / (increments * 1.5F);
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        var matrix = graphics.pose().last().pose();
        for (int index = 0; index < points.size(); index++) {
            ResearchLinePoint point = points.get(index);
            ResearchLinePoint before = points.get(Math.max(0, index - 1));
            ResearchLinePoint after = points.get(Math.min(points.size() - 1, index + 1));
            float tangentX = after.x - before.x;
            float tangentY = after.y - before.y;
            float tangentLength = Mth.sqrt(tangentX * tangentX + tangentY * tangentY);
            float normalX = tangentLength < 1.0E-4F ? 0.0F : -tangentY / tangentLength * 1.5F;
            float normalY = tangentLength < 1.0E-4F ? 1.5F : tangentX / tangentLength * 1.5F;
            buffer.vertex(matrix, point.x + normalX, point.y + normalY, 0.0F)
                    .color(point.red, point.green, point.blue, point.alpha).endVertex();
            buffer.vertex(matrix, point.x - normalX, point.y - normalY, 0.0F)
                    .color(point.red, point.green, point.blue, point.alpha).endVertex();
        }
        BufferUploader.drawWithShader(buffer.end());
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
    }

    private record ResearchLinePoint(float x, float y, float red, float green, float blue, float alpha) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int paneLeft = (width - PANE_WIDTH) / 2;
            int paneTop = (height - PANE_HEIGHT) / 2;
            List<Category> categories = visibleCategories();
            for (int index = 0; index < categories.size(); index++) {
                if (mouseX >= paneLeft - 24 && mouseX < paneLeft
                        && mouseY >= paneTop + index * 24 && mouseY < paneTop + index * 24 + 24) {
                    selectedCategory = categories.get(index).key();
                    CAMERAS.computeIfAbsent(selectedCategory, ignored -> initialCamera(category()));
                    minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.CAMERA_CLACK.get(), 1.0F, 0.4F));
                    return true;
                }
            }
            if (highlighted != null && isComplete(highlighted)) {
                Camera camera = camera();
                minecraft.setScreen(new ThaumonomiconEntryScreen(
                        category(), highlighted, camera.x, camera.y
                ));
                return true;
            }
            if (highlighted != null && canUnlock(highlighted)
                    && Tc4ResearchCatalog.researchData(highlighted.key()) != null) {
                if (!hasResearchNote(highlighted.key())) {
                    ModNetwork.sendResearchRequest(highlighted.key());
                    minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.WRITE.get(), 0.75F, 1.0F));
                }
                return true;
            }
            int viewLeft = paneLeft + 16;
            int viewTop = paneTop + 17;
            if (mouseX >= viewLeft && mouseX < viewLeft + VIEW_WIDTH
                    && mouseY >= viewTop && mouseY < viewTop + VIEW_HEIGHT) {
                dragging = true;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            Camera camera = camera();
            camera.x -= dragX;
            camera.y -= dragY;
            clampCamera(camera, category());
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        Camera camera = camera();
        camera.y -= delta * 18.0D;
        clampCamera(camera, category());
        return true;
    }

    private Category category() {
        return Tc4ResearchCatalog.category(selectedCategory);
    }

    private Camera camera() {
        return CAMERAS.computeIfAbsent(selectedCategory, ignored -> initialCamera(category()));
    }

    private List<Category> visibleCategories() {
        boolean eldritch = ClientKnowledge.get().completedResearch().contains("ELDRITCHMINOR");
        return Tc4ResearchCatalog.categories().stream()
                .filter(category -> !category.key().equals("ELDRITCH") || eldritch)
                .toList();
    }

    private static Camera initialCamera(Category category) {
        Bounds bounds = bounds(category);
        Camera result = new Camera((bounds.minX + bounds.maxX) / 2.0D,
                (bounds.minY + bounds.maxY) / 2.0D);
        clampCamera(result, category);
        return result;
    }

    private static Bounds bounds(Category category) {
        if (category.entries().isEmpty()) return new Bounds(-112, 112, -98, 98);
        int minColumn = category.entries().stream().mapToInt(Entry::column).min().orElse(0);
        int maxColumn = category.entries().stream().mapToInt(Entry::column).max().orElse(0);
        int minRow = category.entries().stream().mapToInt(Entry::row).min().orElse(0);
        int maxRow = category.entries().stream().mapToInt(Entry::row).max().orElse(0);

        double minCameraX = minColumn * 24.0D - 85.0D;
        double maxCameraX = maxColumn * 24.0D - 112.0D;
        double minCameraY = minRow * 24.0D - 112.0D;
        double maxCameraY = maxRow * 24.0D - 61.0D;

        if (maxCameraX < minCameraX) {
            double center = (minCameraX + maxCameraX) * 0.5D;
            minCameraX = maxCameraX = center;
        }
        if (maxCameraY < minCameraY) {
            double center = (minCameraY + maxCameraY) * 0.5D;
            minCameraY = maxCameraY = center;
        }
        return new Bounds(minCameraX, maxCameraX, minCameraY, maxCameraY);
    }

    private static void clampCamera(Camera camera, Category category) {
        Bounds bounds = bounds(category);
        double maxX = bounds.maxX == bounds.minX ? bounds.maxX : bounds.maxX - 1.0D;
        double maxY = bounds.maxY == bounds.minY ? bounds.maxY : bounds.maxY - 1.0D;
        camera.x = Math.max(bounds.minX, Math.min(maxX, camera.x));
        camera.y = Math.max(bounds.minY, Math.min(maxY, camera.y));
    }

    private static int nodeX(Entry entry, int viewLeft, Camera camera) {
        return viewLeft + entry.column() * 24 - Mth.floor(camera.x);
    }

    private static int nodeY(Entry entry, int viewTop, Camera camera) {
        return viewTop + entry.row() * 24 - Mth.floor(camera.y);
    }

    private static boolean isComplete(Entry entry) {
        return entry.automatic() || ClientKnowledge.get().completedResearch().contains(entry.key());
    }

    private static boolean canUnlock(Entry entry) {
        if (isComplete(entry)) return true;
        return entry.parents().stream().allMatch(parent -> {
            for (Category category : Tc4ResearchCatalog.categories()) {
                Entry parentEntry = category.entry(parent);
                if (parentEntry != null && parentEntry.automatic()) return true;
            }
            return ClientKnowledge.get().completedResearch().contains(parent);
        });
    }

    private static boolean isVisible(Entry entry) {
        if (entry.concealed() && !canUnlock(entry)) return false;
        if (entry.frame() != Tc4ResearchCatalog.Frame.HIDDEN) return true;
        return isComplete(entry) || ClientKnowledge.get().completedResearch().contains("@" + entry.key());
    }

    private boolean hasResearchNote(String key) {
        if (minecraft == null || minecraft.player == null) return false;
        for (ItemStack stack : minecraft.player.getInventory().items) {
            if (!(stack.getItem() instanceof ResearchNotesItem)) continue;
            ResearchNoteData data = ResearchNoteData.read(stack);
            if (data != null && data.key().equals(key)) return true;
        }
        return false;
    }

    private boolean hasScribeStuff() {
        if (minecraft == null || minecraft.player == null) return false;
        boolean paper = false;
        boolean ink = false;
        for (ItemStack stack : minecraft.player.getInventory().items) {
            paper |= stack.is(Items.PAPER);
            ink |= stack.getItem() instanceof ScribingToolsItem
                    && stack.getDamageValue() < stack.getMaxDamage();
        }
        return paper && ink;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class Camera {
        private double x;
        private double y;

        private Camera(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    private record Bounds(double minX, double maxX, double minY, double maxY) {
    }
}
