package ru.magical_horizon.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.registry.ModItems;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AspectGainRenderer {
    private static final List<FlyingAspect> ASPECTS = new ArrayList<>();
    private static final List<Notification> NOTIFICATIONS = new ArrayList<>();
    private static final long NOTIFICATION_LIFETIME = 5_000L;
    private static final int MAX_NOTIFICATIONS = 15;

    private AspectGainRenderer() {
    }

    public static void add(ResourceLocation aspect, int amount) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        for (int index = 0; index < amount; index++) {
            long created = monotonicMillis() + minecraft.level.random.nextInt(1000);
            ASPECTS.add(new FlyingAspect(
                    aspect,
                    0.4F + minecraft.level.random.nextFloat() * 0.2F,
                    0.4F + minecraft.level.random.nextFloat() * 0.2F,
                    created,
                    created + 1500L
            ));
        }
        addAspectNotification(aspect, amount);
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                0.9F + minecraft.level.random.nextFloat() * 0.2F,
                0.1F
        ));
    }

    public static void addScanFailure(Component message) {
        long now = monotonicMillis();
        if (!NOTIFICATIONS.isEmpty()) {
            Notification latest = NOTIFICATIONS.get(NOTIFICATIONS.size() - 1);
            if (latest.aspect == null && latest.message.getString().equals(message.getString())) {
                latest.message = message;
                latest.created = now;
                latest.expires = now + NOTIFICATION_LIFETIME;
                return;
            }
        }
        NOTIFICATIONS.add(Notification.scanFailure(message, now));
        trimNotifications();
    }

    private static void addAspectNotification(ResourceLocation aspect, int amount) {
        if (amount <= 0) return;
        long now = monotonicMillis();
        for (int index = NOTIFICATIONS.size() - 1; index >= 0; index--) {
            Notification notification = NOTIFICATIONS.get(index);
            if (aspect.equals(notification.aspect)) {
                notification.amount += amount;
                notification.created = now;
                notification.expires = now + NOTIFICATION_LIFETIME;
                NOTIFICATIONS.remove(index);
                NOTIFICATIONS.add(notification);
                return;
            }
        }
        NOTIFICATIONS.add(Notification.aspect(aspect, amount, now));
        trimNotifications();
    }

    private static void trimNotifications() {
        while (NOTIFICATIONS.size() > MAX_NOTIFICATIONS) NOTIFICATIONS.remove(0);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        long now = monotonicMillis();
        renderNotifications(event.getGuiGraphics(), event.getWindow().getGuiScaledWidth(),
                event.getWindow().getGuiScaledHeight(), now);
        if (ASPECTS.isEmpty()) return;
        ASPECTS.removeIf(aspect -> aspect.expires < now);
        if (ASPECTS.isEmpty()) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        float mainAlpha = 0.0F;

        
        for (FlyingAspect flying : List.copyOf(ASPECTS)) {
            if (flying.created > now) continue;
            double t = (double) (now - flying.created) / (flying.expires - flying.created);
            double startX = width * flying.startX;
            double startY = height * flying.startY;
            double controlX = width * (0.25F + flying.startX);
            double controlY = height * flying.startY;
            double x = bezier(startX, controlX, width, t);
            double y = bezier(startY, controlY, -8.0, t);
            float alpha = t < 0.3
                    ? (float) (t / 0.3)
                    : t > 0.66 ? (float) (1.0 - (t - 0.66) / 0.34) : 1.0F;
            alpha = Math.max(0.0F, Math.min(1.0F, alpha));
            mainAlpha = Math.max(mainAlpha, alpha);

            var definition = AspectRegistryManager.client().get(flying.aspect).orElse(null);
            if (definition == null) continue;
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 500.0F);
            graphics.pose().scale(alpha, alpha, 1.0F);
            
            AspectRenderer.drawTinted(graphics, definition, 0, 0, 19, alpha * 0.66F);
            graphics.pose().popPose();
        }

        if (mainAlpha > 0.0F) {
            graphics.setColor(1, 1, 1, mainAlpha);
            graphics.renderItem(new ItemStack(ModItems.THAUMONOMICON.get()), width - 16, 0);
            graphics.setColor(1, 1, 1, 1);
        }
    }

    private static void renderNotifications(GuiGraphics graphics, int screenWidth, int screenHeight,
                                            long now) {
        NOTIFICATIONS.removeIf(notification -> notification.expires <= now);
        if (NOTIFICATIONS.isEmpty()) return;
        Minecraft minecraft = Minecraft.getInstance();
        int visible = Math.min(NOTIFICATIONS.size(), MAX_NOTIFICATIONS);
        for (int index = 0; index < visible; index++) {
            Notification notification = NOTIFICATIONS.get(index);
            float alpha = notificationAlpha(notification, now);
            Component message = notification.component();
            int textWidth = minecraft.font.width(message);
            long remaining = notification.expires - now;
            float verticalOffset = remaining < 1_000L ? -8.0F * alpha : -8.0F;

            
            
            graphics.pose().pushPose();
            graphics.pose().translate(
                    screenWidth - textWidth * 0.5F - 10.0F,
                    screenHeight - index * 8.0F + verticalOffset,
                    500.0F
            );
            graphics.pose().scale(0.5F, 0.5F, 1.0F);
            int textAlpha = Math.round(127.0F * alpha);
            graphics.drawString(minecraft.font, message, -4, -8,
                    (textAlpha << 24) | 0xFFFFFF, true);
            graphics.pose().popPose();

            if (notification.aspect != null) {
                graphics.setColor(1.0F, 1.0F, 1.0F, alpha * 0.5F);
                int iconX = screenWidth - 9;
                int iconY = Math.round(screenHeight - index * 8.0F + verticalOffset - 6.0F);
                AspectRegistryManager.client().get(notification.aspect).ifPresent(definition ->
                        AspectRenderer.drawTinted(graphics, definition, iconX, iconY, 8, alpha * 0.5F));
            }
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static float notificationAlpha(Notification notification, long now) {
        long age = now - notification.created;
        long remaining = notification.expires - now;
        if (age < 200L) return Math.max(0.0F, age / 200.0F);
        if (remaining < 1_000L) return Math.max(0.0F, remaining / 1_000.0F);
        return 1.0F;
    }

    private static double bezier(double start, double control, double end, double t) {
        double inverse = 1.0 - t;
        return inverse * inverse * start + 2.0 * inverse * t * control + t * t * end;
    }

    private static long monotonicMillis() {
        return System.nanoTime() / 1_000_000L;
    }

    private record FlyingAspect(ResourceLocation aspect, float startX, float startY, long created, long expires) { }

    private static final class Notification {
        private final ResourceLocation aspect;
        private Component message;
        private int amount;
        private long created;
        private long expires;

        private Notification(ResourceLocation aspect, Component message, int amount, long created) {
            this.aspect = aspect;
            this.message = message;
            this.amount = amount;
            this.created = created;
            this.expires = created + NOTIFICATION_LIFETIME;
        }

        private static Notification aspect(ResourceLocation aspect, int amount, long created) {
            return new Notification(aspect, Component.empty(), amount, created);
        }

        private static Notification scanFailure(Component message, long created) {
            return new Notification(null, message, 0, created);
        }

        private Component component() {
            if (aspect == null) return message;
            return Component.translatable(
                    "message.magical_horizon.aspect_gained",
                    amount,
                    Component.translatable("aspect." + aspect.getNamespace() + "." + aspect.getPath())
            );
        }
    }
}
