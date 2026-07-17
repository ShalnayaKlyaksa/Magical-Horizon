package ru.magical_horizon.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.client.renderer.AspectRenderer;
import ru.magical_horizon.common.aspect.AspectComposition;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.menu.ResearchTableMenu;
import ru.magical_horizon.common.network.ModNetwork;
import ru.magical_horizon.common.network.ServerboundAspectCombinationPacket;
import ru.magical_horizon.common.network.ServerboundResearchPlacePacket;
import ru.magical_horizon.common.research.ClientKnowledge;
import ru.magical_horizon.common.research.ResearchHexGrid;
import ru.magical_horizon.common.research.ResearchNoteData;
import ru.magical_horizon.common.registry.ModSounds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ResearchTableScreen extends AbstractContainerScreen<ResearchTableMenu> {
    private static final ResourceLocation GUI = MagicalHorizon.id("textures/gui/guiresearchtable2.png");
    private static final ResourceLocation PARCHMENT = MagicalHorizon.id("textures/misc/parchment3.png");
    private static final ResourceLocation HEX = MagicalHorizon.id("textures/gui/hex1.png");
    private static final ResourceLocation HEX_HIGHLIGHT = MagicalHorizon.id("textures/gui/hex2.png");
    private static final int HEX_SIZE = 9;

    private int page;
    @Nullable private ResourceLocation selectedFirst;
    @Nullable private ResourceLocation selectedSecond;
    @Nullable private ResourceLocation draggedAspect;

    public ResearchTableScreen(ResearchTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 255;
        imageHeight = 255;
        inventoryLabelY = 163;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        graphics.blit(GUI, leftPos, topPos, 0, 0, 255, 167, 256, 256);
        graphics.blit(GUI, leftPos + 40, topPos + 167, 0, 166, 184, 88, 256, 256);
        renderAspectPool(graphics, mouseX, mouseY);
        renderNote(graphics, mouseX, mouseY);
        renderControls(graphics);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (draggedAspect != null) drawAspect(graphics, draggedAspect, mouseX - 8, mouseY - 8, 1.0F, false);
        renderTooltip(graphics, mouseX, mouseY);
        ResourceLocation hovered = clickedAspect(mouseX, mouseY, true);
        if (hovered != null) {
            AspectRegistryManager.client().get(hovered).ifPresent(definition -> graphics.renderComponentTooltip(
                    font,
                    List.of(
                            Component.translatable("aspect." + hovered.getNamespace() + "." + hovered.getPath()),
                            Component.literal(hovered.toString()).withStyle(net.minecraft.ChatFormatting.DARK_GRAY)
                    ),
                    mouseX,
                    mouseY
            ));
        }
    }

    private void renderAspectPool(GuiGraphics graphics, int mouseX, int mouseY) {
        List<ResourceLocation> aspects = visibleAspects();
        if (selectedFirst != null && available(selectedFirst) <= 0) selectedFirst = null;
        if (selectedSecond != null && available(selectedSecond) <= 0) selectedSecond = null;
        int lastPage = Math.max(0, (aspects.size() - 20) / 5);
        page = Math.min(page, lastPage);
        int start = page * 5;
        for (int drawn = 0; drawn < 25 && start + drawn < aspects.size(); drawn++) {
            ResourceLocation aspect = aspects.get(start + drawn);
            int x = leftPos + 10 + drawn / 5 * 16;
            int y = topPos + 40 + drawn % 5 * 16;
            int amount = ClientKnowledge.get().aspectPools().getOrDefault(aspect, 0);
            int bonus = menu.table().bonusAspects().get(aspect);
            drawAspect(graphics, aspect, x, y, amount <= 0 && bonus <= 0 ? 0.33F : 1.0F, true);
            if (amount > 0) {
                drawSmallAmount(graphics, Integer.toString(amount), x + 16, y + 16, 0xFFFFFF);
            }
            if (bonus > 0) {
                drawSmallAmount(graphics, Integer.toString(bonus), x + 5, y + 16, 0x55FF55);
            }
        }
        boolean invalidCombination = selectedFirst != null && selectedSecond != null && combinationResult() == null;
        if (selectedFirst != null) drawAspect(graphics, selectedFirst, leftPos + 13, topPos + 139,
                invalidCombination ? 0.66F : 1.0F, false, invalidCombination);
        if (selectedSecond != null) drawAspect(graphics, selectedSecond, leftPos + 71, topPos + 139,
                invalidCombination ? 0.66F : 1.0F, false, invalidCombination);
    }

    private void renderControls(GuiGraphics graphics) {
        int count = visibleAspects().size();
        int lastPage = Math.max(0, (count - 20) / 5);
        if (page < lastPage) graphics.blit(GUI, leftPos + 51, topPos + 121, 208, 208, 24, 8, 256, 256);
        if (page > 0) graphics.blit(GUI, leftPos + 27, topPos + 121, 184, 208, 24, 8, 256, 256);
        if (combinationResult() != null) {
            graphics.blit(GUI, leftPos + 35, topPos + 139, 184, 184, 32, 16, 256, 256);
        }
    }

    private void renderNote(GuiGraphics graphics, int mouseX, int mouseY) {
        ResearchNoteData note = ResearchNoteData.read(menu.table().getItem(1));
        if (note == null || note.key().isBlank()) return;
        graphics.blit(PARCHMENT, leftPos + 94, topPos + 8, 0, 0, 150, 150, 256, 256);

        Set<ResearchHexGrid.Hex> connected = connectedHexes(note);
        for (Map.Entry<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> entry : note.grid().entrySet()) {
            if (!connected.contains(entry.getKey())) continue;
            for (int direction = 0; direction < 6; direction++) {
                ResearchHexGrid.Hex target = entry.getKey().neighbour(direction);
                if (connected.contains(target) && note.grid().containsKey(target)
                        && entry.getKey().toString().compareTo(target.toString()) < 0
                        && aspectsConnect(entry.getValue().aspect(), note.grid().get(target).aspect())) {
                    drawConnection(graphics, entry.getKey(), target);
                }
            }
        }

        ResearchHexGrid.Hex hovered = pixelToHex(mouseX - (leftPos + 169), mouseY - (topPos + 83));
        if (!note.complete()) {
            for (Map.Entry<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> entry : note.grid().entrySet()) {
                if (entry.getValue().type() == 1) continue;
                Pixel pixel = toPixel(entry.getKey());
                int x = leftPos + 161 + pixel.x;
                int y = topPos + 75 + pixel.y;
                if (entry.getKey().equals(hovered)) {
                    drawHexTexture(graphics, HEX_HIGHLIGHT, x, y, 1.0F, true);
                }
                drawHexTexture(graphics, HEX, x, y, 0.25F, false);
            }
        }

        for (Map.Entry<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> entry : note.grid().entrySet()) {
            ResourceLocation aspect = entry.getValue().aspect();
            if (aspect == null) continue;
            Pixel pixel = toPixel(entry.getKey());
            boolean discovered = ClientKnowledge.get().hasDiscovered(aspect);
            boolean grayscale = entry.getValue().type() == 2 && !connected.contains(entry.getKey());
            float alpha = grayscale ? 0.66F : 1.0F;
            AspectDefinition definition = discovered
                    ? AspectRegistryManager.client().get(aspect).orElse(null)
                    : null;
            if (definition != null) {
                AspectRenderer.drawTintedWithoutOutline(graphics, definition,
                        leftPos + 161 + pixel.x, topPos + 75 + pixel.y, 16, alpha, grayscale);
            } else {
                graphics.setColor(0, 0, 0, 0.5F);
                AspectRenderer.draw(graphics, MagicalHorizon.id("textures/aspect/_unknown.png"),
                        leftPos + 161 + pixel.x, topPos + 75 + pixel.y, 16);
                graphics.setColor(1, 1, 1, 1);
            }
        }
    }

    private static void drawHexTexture(GuiGraphics graphics, ResourceLocation texture,
                                       int x, int y, float alpha, boolean additive) {
        RenderSystem.enableBlend();
        if (additive) {
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,
                    com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
        } else {
            RenderSystem.defaultBlendFunc();
        }
        graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        graphics.blit(texture, x, y, 16, 16, 0, 0, 32, 32, 32, 32);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
    }

    private void drawConnection(GuiGraphics graphics, ResearchHexGrid.Hex first, ResearchHexGrid.Hex second) {
        Pixel p1 = toPixel(first);
        Pixel p2 = toPixel(second);
        float x1 = leftPos + 169 + p1.x;
        float y1 = topPos + 83 + p1.y;
        float x2 = leftPos + 169 + p2.x;
        float y2 = topPos + 83 + p2.y;
        float alpha = 0.6F + net.minecraft.util.Mth.sin(
                (minecraft == null || minecraft.player == null ? 0 : minecraft.player.tickCount) + x1
        ) * 0.3F;

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,
                com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(3.0F);
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        var matrix = graphics.pose().last().pose();
        buffer.vertex(matrix, x1, y1, 1.0F).color(0.0F, 0.6F, 0.8F, alpha).endVertex();
        buffer.vertex(matrix, x2, y2, 1.0F).color(0.0F, 0.6F, 0.8F, alpha).endVertex();
        BufferUploader.drawWithShader(buffer.end());
        RenderSystem.lineWidth(1.0F);
        RenderSystem.defaultBlendFunc();
    }

    private Set<ResearchHexGrid.Hex> connectedHexes(ResearchNoteData note) {
        Set<ResearchHexGrid.Hex> result = new HashSet<>();
        List<ResearchHexGrid.Hex> open = new ArrayList<>();
        note.grid().forEach((hex, entry) -> {
            if (entry.type() == 1 && entry.aspect() != null && ClientKnowledge.get().hasDiscovered(entry.aspect())) open.add(hex);
        });
        while (!open.isEmpty()) {
            ResearchHexGrid.Hex current = open.remove(open.size() - 1);
            if (!result.add(current)) continue;
            for (int direction = 0; direction < 6; direction++) {
                ResearchHexGrid.Hex target = current.neighbour(direction);
                ResearchHexGrid.HexEntry targetEntry = note.grid().get(target);
                if (targetEntry != null && targetEntry.type() >= 1
                        && aspectsConnect(note.grid().get(current).aspect(), targetEntry.aspect())) open.add(target);
            }
        }
        return result;
    }

    private boolean aspectsConnect(@Nullable ResourceLocation first, @Nullable ResourceLocation second) {
        return AspectComposition.connects(
                first, second, AspectRegistryManager.client(), ClientKnowledge.get()::hasDiscovered
        );
    }

    private void drawAspect(GuiGraphics graphics, ResourceLocation aspect, int x, int y, float alpha, boolean background) {
        drawAspect(graphics, aspect, x, y, alpha, background, false);
    }

    private void drawAspect(GuiGraphics graphics, ResourceLocation aspect, int x, int y, float alpha,
                            boolean background, boolean grayscale) {
        AspectRegistryManager.client().get(aspect).ifPresent(definition -> {
            AspectRenderer.drawTintedWithoutOutline(graphics, definition, x, y, 16, alpha, grayscale);
        });
    }

    @Nullable
    private ResourceLocation combinationResult() {
        if (selectedFirst == null || selectedSecond == null) return null;
        return AspectComposition.combinationResult(
                selectedFirst, selectedSecond, AspectRegistryManager.client()
        ).map(AspectDefinition::id).orElse(null);
    }

    private void drawSmallAmount(GuiGraphics graphics, String text, int right, int bottom, int color) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(right, bottom, 100.0F);
        pose.scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(font, text, -font.width(text), -font.lineHeight, color, true);
        pose.popPose();
    }

    private List<ResourceLocation> visibleAspects() {
        return ClientKnowledge.get().aspectPools().keySet().stream()
                .filter(ClientKnowledge.get()::hasDiscovered)
                .sorted(Comparator.comparing(ResourceLocation::getPath))
                .toList();
    }

    private int available(ResourceLocation aspect) {
        return ClientKnowledge.get().aspectPools().getOrDefault(aspect, 0)
                + menu.table().bonusAspects().get(aspect);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            ResourceLocation clicked = clickedAspect(mouseX, mouseY, false);
            if (clicked != null) {
                draggedAspect = clicked;
                play(ModSounds.HHOFF.get(), 0.2F, 1.05F);
                return true;
            }
            if (inside(mouseX, mouseY, leftPos + 35, topPos + 139, 32, 16)
                    && combinationResult() != null) {
                ModNetwork.sendAspectCombination(new ServerboundAspectCombinationPacket(menu.blockPos(), selectedFirst, selectedSecond));
                play(ModSounds.HHON.get(), 0.3F, 1.0F);
                return true;
            }
            if (selectedFirst != null && inside(mouseX, mouseY, leftPos + 11, topPos + 137, 16, 16)) {
                selectedFirst = null;
                play(ModSounds.HHOFF.get(), 0.2F, 1.05F);
                return true;
            }
            if (selectedSecond != null && inside(mouseX, mouseY, leftPos + 71, topPos + 137, 16, 16)) {
                selectedSecond = null;
                play(ModSounds.HHOFF.get(), 0.2F, 1.05F);
                return true;
            }
            if (inside(mouseX, mouseY, leftPos + 27, topPos + 121, 24, 8) && page > 0) { page--; play(ModSounds.KEY.get(), 0.3F, 1.0F); return true; }
            int lastPage = Math.max(0, (visibleAspects().size() - 20) / 5);
            if (inside(mouseX, mouseY, leftPos + 51, topPos + 121, 24, 8) && page < lastPage) { page++; play(ModSounds.KEY.get(), 0.3F, 1.0F); return true; }

            ResearchNoteData note = ResearchNoteData.read(menu.table().getItem(1));
            if (note != null && !note.complete()) {
                ResearchHexGrid.Hex hex = pixelToHex(mouseX - (leftPos + 169), mouseY - (topPos + 83));
                ResearchHexGrid.HexEntry entry = note.grid().get(hex);
                if (entry != null && entry.type() == 2) {
                    ModNetwork.sendResearchPlace(new ServerboundResearchPlacePacket(menu.blockPos(), hex.q(), hex.r(), null));
                    play(ModSounds.HHON.get(), 0.3F, 1.0F);
                    play(ModSounds.ERASE.get(), 0.2F, 1.05F);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggedAspect != null) {
            ResourceLocation released = draggedAspect;
            ResearchNoteData note = ResearchNoteData.read(menu.table().getItem(1));
            if (note != null && !note.complete()) {
                ResearchHexGrid.Hex hex = pixelToHex(mouseX - (leftPos + 169), mouseY - (topPos + 83));
                ResearchHexGrid.HexEntry entry = note.grid().get(hex);
                if (entry != null && entry.type() == 0) {
                    ModNetwork.sendResearchPlace(new ServerboundResearchPlacePacket(menu.blockPos(), hex.q(), hex.r(), released));
                    play(ModSounds.HHON.get(), 0.3F, 1.0F);
                    play(ModSounds.WRITE.get(), 0.2F, 1.0F);
                    draggedAspect = null;
                    return true;
                }
            }
            if (inside(mouseX, mouseY, leftPos + 4, topPos + 130, 32, 32)) selectedFirst = released;
            else if (inside(mouseX, mouseY, leftPos + 63, topPos + 130, 32, 32)) selectedSecond = released;
            else if (selectedFirst == null) selectedFirst = released;
            else if (selectedSecond == null) selectedSecond = released;
            draggedAspect = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Nullable
    private ResourceLocation clickedAspect(double mouseX, double mouseY, boolean ignoreZero) {
        List<ResourceLocation> aspects = visibleAspects();
        int start = page * 5;
        for (int drawn = 0; drawn < 25 && start + drawn < aspects.size(); drawn++) {
            ResourceLocation aspect = aspects.get(start + drawn);
            int x = leftPos + 10 + drawn / 5 * 16;
            int y = topPos + 40 + drawn % 5 * 16;
            if (inside(mouseX, mouseY, x, y, 16, 16)
                    && (ignoreZero || ClientKnowledge.get().aspectPools().getOrDefault(aspect, 0) > 0
                    || menu.table().bonusAspects().get(aspect) > 0)) return aspect;
        }
        return null;
    }

    private static boolean inside(double x, double y, int left, int top, int width, int height) {
        return x >= left && y >= top && x < left + width && y < top + height;
    }

    private void play(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        if (minecraft != null && minecraft.player != null) minecraft.player.playSound(sound, volume, pitch);
    }

    private static Pixel toPixel(ResearchHexGrid.Hex hex) {
        return new Pixel((int) Math.round(HEX_SIZE * 1.5 * hex.q()),
                (int) Math.round(HEX_SIZE * Math.sqrt(3.0) * (hex.r() + hex.q() / 2.0)));
    }

    private static ResearchHexGrid.Hex pixelToHex(double x, double y) {
        double q = (2.0 / 3.0 * x) / HEX_SIZE;
        double r = ((Math.sqrt(3.0) / 3.0 * -y) - x / 3.0) / HEX_SIZE;
        double cubeX = q, cubeY = r, cubeZ = -q - r;
        int rx = (int) Math.round(cubeX), ry = (int) Math.round(cubeY), rz = (int) Math.round(cubeZ);
        double dx = Math.abs(rx - cubeX), dy = Math.abs(ry - cubeY), dz = Math.abs(rz - cubeZ);
        if (dx > dy && dx > dz) rx = -ry - rz;
        else if (dy > dz) ry = -rx - rz;
        return new ResearchHexGrid.Hex(rx, rz);
    }

    private record Pixel(int x, int y) { }
}
