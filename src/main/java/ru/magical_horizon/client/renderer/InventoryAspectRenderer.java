package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.research.ClientKnowledge;
import ru.magical_horizon.common.research.ScanTarget;
import ru.magical_horizon.common.research.Tc4ObjectAspectTags;

import java.util.Comparator;
import java.util.Map;

@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class InventoryAspectRenderer {
    private static final ResourceLocation TAG_BACKGROUND =
            MagicalHorizon.id("textures/aspect/_back.png");
    private static final ResourceLocation UNKNOWN_ASPECT =
            MagicalHorizon.id("textures/aspect/_unknown.png");

    private InventoryAspectRenderer() {
    }

    @SubscribeEvent
    public static void renderScannedItemAspects(ScreenEvent.Render.Post event) {
        if (!Screen.hasShiftDown()
                || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }

        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !slot.hasItem()) return;

        ItemStack stack = slot.getItem();
        if (!isScanned(stack)) return;

        var aspects = Tc4ObjectAspectTags.forItem(stack);
        if (aspects.isEmpty()) return;

        var sorted = aspects.asMap().entrySet().stream()
                .sorted(Map.Entry.<ResourceLocation, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(entry -> entry.getKey().toString()))
                .toList();

        GuiGraphics graphics = event.getGuiGraphics();
        
        
        int startX = event.getMouseX() + 9;
        int y = event.getMouseY() - 34;

        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 500.0F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        for (int index = 0; index < sorted.size(); index++) {
            Map.Entry<ResourceLocation, Integer> entry = sorted.get(index);
            int x = startX + index * 18;

            
            AspectRenderer.draw(graphics, TAG_BACKGROUND, x - 2, y - 2, 20);
            AspectDefinition definition = ClientKnowledge.get().hasDiscovered(entry.getKey())
                    ? AspectRegistryManager.client().get(entry.getKey()).orElse(null)
                    : null;
            if (definition == null) {
                AspectRenderer.draw(graphics, UNKNOWN_ASPECT, x, y, 16);
            } else {
                AspectRenderer.drawTinted(graphics, definition, x, y, 16, 1.0F);
            }
            drawAmount(graphics, entry.getValue(), x + 16, y + 16);
        }

        RenderSystem.disableBlend();
        graphics.pose().popPose();
    }

    private static boolean isScanned(ItemStack stack) {
        ClientKnowledge.Snapshot knowledge = ClientKnowledge.get();
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (knowledge.isScanned(ScanTarget.Kind.BLOCK, itemId.toString())) return true;

        
        
        if (stack.getItem() instanceof BlockItem blockItem) {
            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(blockItem.getBlock());
            return knowledge.isScanned(ScanTarget.Kind.BLOCK, blockId.toString());
        }
        return false;
    }

    private static void drawAmount(GuiGraphics graphics, int amount, int right, int bottom) {
        Minecraft minecraft = Minecraft.getInstance();
        String text = Integer.toString(amount);
        graphics.pose().pushPose();
        graphics.pose().translate(right, bottom, 1.0F);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(minecraft.font, text,
                -minecraft.font.width(text), -minecraft.font.lineHeight, 0xFFFFFF, true);
        graphics.pose().popPose();
    }
}
