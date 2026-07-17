package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.common.registry.ModItems;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class WandHudRenderer {
    private static final ResourceLocation HUD = MagicalHorizon.id("textures/gui/hud.png");
    private static final Map<Integer, Snapshot> OLD_VALUES = new HashMap<>();

    private WandHudRenderer() {
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null || minecraft.options.hideGui) return;
        ItemStack wand = minecraft.player.getMainHandItem();
        if (!wand.is(ModItems.CASTING_WAND.get())) return;

        int selectedSlot = minecraft.player.getInventory().selected;
        long now = System.currentTimeMillis();
        Snapshot snapshot = OLD_VALUES.computeIfAbsent(selectedSlot, ignored -> Snapshot.capture(wand, now));
        if (now >= snapshot.nextRefresh) {
            snapshot = Snapshot.capture(wand, now);
            OLD_VALUES.put(selectedSlot, snapshot);
        }

        GuiGraphics graphics = event.getGuiGraphics();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 250.0F);

        graphics.blit(HUD, 0, 0, 32, 32, 0, 0, 64, 64, 256, 256);
        graphics.pose().translate(16.0F, 16.0F, 0.0F);

        int maximum = Math.max(1, CastingWandItem.getMaxVis(wand));
        for (int index = 0; index < CastingWandItem.PRIMALS.size(); index++) {
            ResourceLocation aspect = CastingWandItem.PRIMALS.get(index);
            int amount = CastingWandItem.getVis(wand, aspect);
            int previous = snapshot.amounts.getOrDefault(aspect, amount);
            int fill = Mth.clamp((int) (30.0F * amount / maximum), 0, 30);

            graphics.pose().pushPose();

            graphics.pose().mulPose(Axis.ZP.rotationDegrees(90.0F));
            graphics.pose().mulPose(Axis.ZP.rotationDegrees(-15.0F + index * 24.0F));
            graphics.pose().translate(0.0F, -32.0F, 0.0F);
            graphics.pose().scale(0.5F, 0.5F, 1.0F);

            AspectDefinition definition = AspectRegistryManager.client().get(aspect).orElse(null);
            int color = definition == null ? 0xFFFFFF : definition.color();
            graphics.setColor(
                    ((color >> 16) & 255) / 255.0F,
                    ((color >> 8) & 255) / 255.0F,
                    (color & 255) / 255.0F,
                    0.8F
            );
            if (fill > 0) {
                graphics.blit(HUD, -4, 35 - fill, 104, 0, 8, fill, 256, 256);
            }
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.blit(HUD, -8, -3, 72, 0, 16, 42, 256, 256);

            if (previous != amount) {
                int sourceX = previous < amount ? 120 : 128;
                graphics.blit(HUD, -4, -8, sourceX, 0, 8, 8, 256, 256);
            }

            if (minecraft.player.isShiftKeyDown()) {
                graphics.pose().mulPose(Axis.ZN.rotationDegrees(90.0F));
                String text = Integer.toString(amount / 100);
                graphics.drawString(minecraft.font, text, -32, -4, 0xFFFFFF, true);
            }
            graphics.pose().popPose();
        }

        graphics.pose().popPose();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private record Snapshot(Map<ResourceLocation, Integer> amounts, long nextRefresh) {
        private static Snapshot capture(ItemStack wand, long now) {
            Map<ResourceLocation, Integer> values = new HashMap<>();
            CastingWandItem.PRIMALS.forEach(aspect -> values.put(aspect, CastingWandItem.getVis(wand, aspect)));
            return new Snapshot(Map.copyOf(values), now + 1_000L);
        }
    }
}
