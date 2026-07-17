package ru.magical_horizon.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.api.node.AuraNodeModifier;
import ru.magical_horizon.api.node.NodeRevealer;
import ru.magical_horizon.common.registry.ModBlocks;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.block.entity.AuraNodeBlockEntity;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.common.registry.ModItems;

import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AuraNodeRenderer implements BlockEntityRenderer<AuraNodeBlockEntity> {
    private static final ResourceLocation NODE_TEXTURE = MagicalHorizon.id("textures/misc/nodes.png");
    private static final ResourceLocation WISPY_TEXTURE = MagicalHorizon.id("textures/misc/wispy.png");
    private static final ResourceLocation PARTICLES_TEXTURE = MagicalHorizon.id("textures/misc/particles.png");
    private static final RenderType ADDITIVE_DEPTH = NodeRenderTypes.create(NODE_TEXTURE, true, false);
    private static final RenderType TRANSLUCENT_DEPTH = NodeRenderTypes.create(NODE_TEXTURE, false, false);
    private static final RenderType ADDITIVE_SEE_THROUGH = NodeRenderTypes.create(NODE_TEXTURE, true, true);
    private static final RenderType TRANSLUCENT_SEE_THROUGH = NodeRenderTypes.create(NODE_TEXTURE, false, true);
    private static final RenderType HIDDEN_GLIMMER = NodeRenderTypes.createHidden(NODE_TEXTURE);
    private static final RenderType VIS_STREAM = NodeRenderTypes.create(WISPY_TEXTURE, true, false);
    private static final RenderType ESSENTIA_TRAIL = NodeRenderTypes.create(PARTICLES_TEXTURE, true, false);
    private static final Map<DrainKey, TrailState> VIS_TRAILS = new HashMap<>();
    private static final TagKey<Item> NODE_REVEALERS = TagKey.create(Registries.ITEM, MagicalHorizon.id("node_revealers"));
    private static final int FRAMES = 32;
    private static final float HIDDEN_ALPHA = 0.055F;
    private static final double HIDDEN_VIEW_DISTANCE = 28.0D;

    public AuraNodeRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AuraNodeBlockEntity node, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer viewer = minecraft.player;
        if (viewer == null || node.vis().isEmpty()) return;
        double distance = Math.sqrt(viewer.distanceToSqr(Vec3.atCenterOf(node.getBlockPos())));
        boolean visible = isRevealed(viewer, node);
        double viewDistance = visible ? 48.0 : HIDDEN_VIEW_DISTANCE;
        if (distance > viewDistance) return;
        renderVisStream(node, partialTick, poseStack, buffers, packedOverlay);
        long nanoTime = System.nanoTime();
        int frame = (int) ((nanoTime / 40_000_000L + node.getBlockPos().getX()) % FRAMES);
        if (!visible) {
            float distanceFade = Mth.clamp((float) ((HIDDEN_VIEW_DISTANCE - distance) / 14.0D), 0.0F, 1.0F);
            float pulse = 0.72F + Mth.sin((viewer.tickCount + partialTick) * 0.075F) * 0.12F;
            float hiddenAlpha = HIDDEN_ALPHA * distanceFade * pulse;
            if (hiddenAlpha <= 0.002F) return;
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(minecraft.gameRenderer.getMainCamera().rotation());
            drawHiddenGlimmer(poseStack, buffers, 0.32F, hiddenAlpha, frame,
                    0xC8D0DC, packedLight, packedOverlay);
            poseStack.popPose();
            return;
        }

        float alpha = (float) ((viewDistance - distance) / viewDistance);
        if (node.nodeModifier() == AuraNodeModifier.BRIGHT) alpha *= 1.5F;
        else if (node.nodeModifier() == AuraNodeModifier.PALE) alpha *= 0.66F;
        else if (node.nodeModifier() == AuraNodeModifier.FADING) alpha *= Mth.sin(viewer.tickCount / 3.0F) * 0.25F + 0.33F;

        poseStack.pushPose();
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(minecraft.gameRenderer.getMainCamera().rotation());
        int count = 0;
        float average = 0.0F;
        float lastAngle = 0.0F;
        for (Map.Entry<ResourceLocation, Integer> entry : node.vis().asMap().entrySet()) {
            boolean alphaBlend = entry.getKey().equals(BuiltInAspects.PERDITIO)
                    || entry.getKey().equals(BuiltInAspects.VACUOS);
            float layerAlpha = alphaBlend ? alpha * 1.5F : alpha;
            average += entry.getValue();
            float scale = Mth.sin(viewer.tickCount / (14.0F - count)) * 0.25F + 0.5F;
            scale = 0.2F + scale * (entry.getValue() / 50.0F);
            lastAngle = (float) (nanoTime / 5_000_000L % (5000 + 500L * count))
                    / (5000.0F + 500.0F * count) * Mth.TWO_PI;
            int color = AspectRegistryManager.client().get(entry.getKey()).map(AspectDefinition::color).orElse(0xFFFFFF);
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotation(lastAngle));
            drawStrip(poseStack, buffers, scale,
                    layerAlpha / Math.max(1.0F, node.vis().size() / 2.0F),
                    0, frame, color, !alphaBlend, true, packedOverlay);
            poseStack.popPose();
            count++;
        }

        average /= node.vis().size();
        float coreScale = 0.1F + average / 150.0F;
        int strip;
        boolean additive;
        float coreAngle = lastAngle;
        switch (node.nodeType()) {
            case NORMAL -> { strip = 1; additive = true; }
            case UNSTABLE -> { strip = 6; additive = true; coreAngle = 0.0F; }
            case DARK -> { strip = 2; additive = false; }
            case TAINTED -> { strip = 5; additive = false; }
            case PURE -> { strip = 4; additive = true; }
            case HUNGRY -> { strip = 3; additive = true; coreScale *= 0.75F; }
            default -> throw new IllegalStateException("Unknown node type " + node.nodeType());
        }
        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotation(coreAngle));
        drawStrip(poseStack, buffers, coreScale, alpha, strip, frame,
                0xFFFFFF, additive, true, packedOverlay);
        poseStack.popPose();
        poseStack.popPose();
    }

    private static boolean isRevealed(LocalPlayer player, AuraNodeBlockEntity node) {
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(NODE_REVEALERS)
                || head.getItem() instanceof NodeRevealer revealer && revealer.revealsNodes(head, player)) {
            return true;
        }
        
        
        if (!player.getMainHandItem().is(ModItems.THAUMOMETER.get())) return false;
        Vec3 target = Vec3.atCenterOf(node.getBlockPos()).subtract(player.getEyePosition()).normalize();
        return player.getViewVector(1.0F).dot(target) > 0.44;
    }

    private static void renderVisStream(AuraNodeBlockEntity node, float partialTick, PoseStack poseStack,
                                        MultiBufferSource buffers, int packedOverlay) {
        if (node.getLevel() == null) return;
        Set<DrainKey> active = new HashSet<>();
        for (Player player : node.getLevel().players()) {
            if (!player.isUsingItem()) continue;
            ItemStack wand = player.getUseItem();
            if (!wand.is(ModItems.CASTING_WAND.get())
                    || !node.getBlockPos().equals(CastingWandItem.getDrainNode(wand))) {
                continue;
            }

            float useTicks = player.getTicksUsingItem() + partialTick;
            float streamAlpha = Math.min(useTicks, 10.0F) / 10.0F;
            Vec3 handWorld = wandTip(player, partialTick, useTicks);

            Vec3 origin = Vec3.atLowerCornerOf(node.getBlockPos());
            Vec3 nodePoint = new Vec3(0.5D, 0.5D, 0.5D);
            Vec3 handPoint = handWorld.subtract(origin);
            drawFloatyLine(poseStack, buffers, nodePoint, handPoint, partialTick,
                    node.drainColor(), -0.02F, streamAlpha, packedOverlay);

            DrainKey key = new DrainKey(node.getBlockPos(), player.getId());
            active.add(key);
            TrailState trail = VIS_TRAILS.computeIfAbsent(key, ignored -> new TrailState());
            trail.advance(node.getLevel().getGameTime(), nodePoint, handPoint,
                    node.drainColor(), node.getLevel().random, true);
            trail.render(poseStack, buffers, partialTick, packedOverlay);
        }

        
        long gameTime = node.getLevel().getGameTime();
        List<DrainKey> remove = new ArrayList<>();
        VIS_TRAILS.forEach((key, trail) -> {
            if (!key.nodePos.equals(node.getBlockPos()) || active.contains(key)) return;
            trail.advance(gameTime, null, trail.target, node.drainColor(), node.getLevel().random, false);
            trail.render(poseStack, buffers, partialTick, packedOverlay);
            if (trail.particles.isEmpty() && gameTime - trail.lastActiveTick > 20L) remove.add(key);
        });
        remove.forEach(VIS_TRAILS::remove);
    }

    private static Vec3 wandTip(Player player, float partialTick, float useTicks) {
        Vec3 forward = player.getViewVector(partialTick).normalize();
        Vec3 right = forward.cross(new Vec3(0.0D, 1.0D, 0.0D));
        if (right.lengthSqr() < 1.0E-5D) right = new Vec3(1.0D, 0.0D, 0.0D);
        else right = right.normalize();
        Vec3 up = right.cross(forward).normalize();
        HumanoidArm usedArm = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? player.getMainArm()
                : player.getMainArm().getOpposite();
        double arm = usedArm == HumanoidArm.RIGHT ? 1.0D : -1.0D;

        
        
        double sidewaysWave = Mth.sin(useTicks / 10.0F) * 0.035D;
        double verticalWave = Mth.sin(useTicks / 15.0F) * 0.035D;
        return player.getEyePosition(partialTick)
                .add(forward.scale(0.52D))
                .add(right.scale(arm * (0.30D + sidewaysWave)))
                .add(up.scale(-0.20D + verticalWave));
    }

    private static void drawFloatyLine(PoseStack poseStack, MultiBufferSource buffers,
                                       Vec3 start, Vec3 end, float partialTick, int rgb,
                                       float width, float alpha, int packedOverlay) {
        Vec3 delta = end.subtract(start);
        float distance = (float) delta.length();
        int segments = Math.max(8, Math.round(distance) * 4);
        float time = System.nanoTime() / 30_000_000.0F;
        Vec3[] points = new Vec3[segments + 1];
        float[] envelope = new float[segments + 1];
        float[] textureU = new float[segments + 1];

        for (int index = 0; index <= segments; index++) {
            float t = index / (float) segments;
            float edge = 1.0F - Math.abs(index - segments / 2.0F) / (segments / 2.0F);
            envelope[index] = Mth.clamp(edge, 0.0F, 1.0F);
            double phase = distance * (1.0F - t) * 2.0F - (time % 32767.0F) / 5.0F;
            double noiseX = Mth.sin((float) ((delta.z % 16.0D + phase) / 4.0D)) * 0.5F * edge;
            double noiseY = Mth.sin((float) ((delta.x % 16.0D + phase) / 3.0D)) * 0.5F * edge;
            double noiseZ = Mth.sin((float) ((delta.y % 16.0D + phase) / 2.0D)) * 0.5F * edge;
            points[index] = start.add(
                    delta.x * t + noiseX * t,
                    delta.y * t + noiseY * t,
                    delta.z * t + noiseZ * t
            );
            textureU[index] = (1.0F - t) * distance - time * 0.15F;
        }

        VertexConsumer vertices = buffers.getBuffer(VIS_STREAM);
        PoseStack.Pose pose = poseStack.last();
        float red = ((rgb >> 16) & 255) / 255.0F;
        float green = ((rgb >> 8) & 255) / 255.0F;
        float blue = (rgb & 255) / 255.0F;
        Vec3 yOffset = new Vec3(0.0D, width, 0.0D);
        Vec3 xOffset = new Vec3(width, 0.0D, 0.0D);

        for (int index = 0; index < segments; index++) {
            float a0 = alpha * envelope[index];
            float a1 = alpha * envelope[index + 1];
            streamQuad(vertices, pose, points[index], points[index + 1], yOffset,
                    textureU[index], textureU[index + 1], red, green, blue, a0, a1, packedOverlay);
            streamQuad(vertices, pose, points[index], points[index + 1], xOffset,
                    textureU[index], textureU[index + 1], red, green, blue, a0, a1, packedOverlay);
        }
        if (buffers instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch(VIS_STREAM);
        }
    }

    private static void streamQuad(VertexConsumer vertices, PoseStack.Pose pose,
                                   Vec3 first, Vec3 second, Vec3 offset,
                                   float u0, float u1, float red, float green, float blue,
                                   float alpha0, float alpha1, int packedOverlay) {
        streamVertex(vertices, pose, first.subtract(offset), u0, 1.0F,
                red, green, blue, alpha0, packedOverlay);
        streamVertex(vertices, pose, first.add(offset), u0, 0.0F,
                red, green, blue, alpha0, packedOverlay);
        streamVertex(vertices, pose, second.add(offset), u1, 0.0F,
                red, green, blue, alpha1, packedOverlay);
        streamVertex(vertices, pose, second.subtract(offset), u1, 1.0F,
                red, green, blue, alpha1, packedOverlay);
    }

    private static void streamVertex(VertexConsumer vertices, PoseStack.Pose pose, Vec3 point,
                                     float u, float v, float red, float green, float blue,
                                     float alpha, int packedOverlay) {
        vertices.vertex(pose.pose(), (float) point.x, (float) point.y, (float) point.z)
                .color(red, green, blue, Mth.clamp(alpha, 0.0F, 1.0F))
                .uv(u, v).overlayCoords(packedOverlay).uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0.0F, 1.0F, 0.0F).endVertex();
    }

    private record DrainKey(net.minecraft.core.BlockPos nodePos, int playerId) {
    }

    private static final class TrailState {
        private final List<EssentiaMote> particles = new ArrayList<>();
        private long lastTick = Long.MIN_VALUE;
        private long lastActiveTick;
        private int sequence;
        private Vec3 target = Vec3.ZERO;

        private void advance(long gameTime, Vec3 source, Vec3 newTarget, int color,
                             RandomSource random, boolean emit) {
            if (newTarget != null) target = newTarget;
            if (lastTick == Long.MIN_VALUE) lastTick = gameTime - 1L;
            long steps = Math.min(20L, Math.max(0L, gameTime - lastTick));
            for (long step = 0; step < steps; step++) {
                particles.forEach(particle -> particle.tick(target));
                particles.removeIf(EssentiaMote::dead);
            }
            if (emit && source != null && gameTime % 5L == 0L && lastTick < gameTime) {
                particles.add(new EssentiaMote(source, target, color, sequence++, random));
                lastActiveTick = gameTime;
            }
            lastTick = gameTime;
        }

        private void render(PoseStack poseStack, MultiBufferSource buffers, float partialTick,
                            int packedOverlay) {
            if (particles.isEmpty()) return;
            VertexConsumer vertices = buffers.getBuffer(ESSENTIA_TRAIL);
            var cameraRotation = Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
            for (EssentiaMote particle : particles) {
                Vec3 point = particle.previous.lerp(particle.position, partialTick);
                float pulse = Mth.sin((particle.age - particle.count + partialTick) / 5.0F) * 0.25F + 1.0F;
                float size = 0.1F * particle.scale * pulse;
                poseStack.pushPose();
                poseStack.translate(point.x, point.y, point.z);
                poseStack.mulPose(cameraRotation);
                PoseStack.Pose pose = poseStack.last();
                trailVertex(vertices, pose, -size, -size, 9.0F / 16.0F, 2.0F / 16.0F,
                        particle, packedOverlay);
                trailVertex(vertices, pose, size, -size, 10.0F / 16.0F, 2.0F / 16.0F,
                        particle, packedOverlay);
                trailVertex(vertices, pose, size, size, 10.0F / 16.0F, 1.0F / 16.0F,
                        particle, packedOverlay);
                trailVertex(vertices, pose, -size, size, 9.0F / 16.0F, 1.0F / 16.0F,
                        particle, packedOverlay);
                poseStack.popPose();
            }
            if (buffers instanceof MultiBufferSource.BufferSource bufferSource) {
                bufferSource.endBatch(ESSENTIA_TRAIL);
            }
        }
    }

    private static final class EssentiaMote {
        private Vec3 previous;
        private Vec3 position;
        private Vec3 velocity;
        private final int count;
        private final int lifetime;
        private final float red;
        private final float green;
        private final float blue;
        private float scale;
        private int age;
        private boolean dead;

        private EssentiaMote(Vec3 source, Vec3 target, int color, int count, RandomSource random) {
            this.previous = source;
            this.position = source;
            this.count = count;
            this.scale = (Mth.sin(count / 2.0F) * 0.1F + 1.0F);
            int distanceTicks = Math.max(1, (int) (source.distanceTo(target) * 30.0D));
            this.lifetime = distanceTicks / 2 + random.nextInt(distanceTicks);
            this.velocity = new Vec3(
                    Mth.sin(count / 4.0F) * 0.015F + random.nextGaussian() * 0.002D,
                    0.1D + Mth.sin(count / 3.0F) * 0.01F,
                    Mth.sin(count / 2.0F) * 0.015F + random.nextGaussian() * 0.002D
            );
            float baseRed = ((color >> 16) & 255) / 255.0F;
            float baseGreen = ((color >> 8) & 255) / 255.0F;
            float baseBlue = (color & 255) / 255.0F;
            this.red = baseRed * (0.8F + random.nextFloat() * 0.2F);
            this.green = baseGreen * (0.8F + random.nextFloat() * 0.2F);
            this.blue = baseBlue * (0.8F + random.nextFloat() * 0.2F);
        }

        private void tick(Vec3 target) {
            previous = position;
            if (++age >= lifetime) {
                dead = true;
                return;
            }
            velocity = velocity.add(0.0D, 0.002D, 0.0D);
            position = position.add(velocity);
            velocity = new Vec3(
                    Mth.clamp(velocity.x * 0.985D, -0.05D, 0.05D),
                    Mth.clamp(velocity.y * 0.985D, -0.05D, 0.05D),
                    Mth.clamp(velocity.z * 0.985D, -0.05D, 0.05D)
            );

            Vec3 delta = target.subtract(position);
            double distance = delta.length();
            if (distance < 2.0D) scale *= 0.98F;
            if (scale < 0.2F || distance < 0.08D) {
                dead = true;
                return;
            }
            if (distance > 1.0E-5D) {
                double acceleration = 0.01D / Math.min(1.0D, distance);
                velocity = velocity.add(delta.scale(acceleration / distance));
            }
        }

        private boolean dead() {
            return dead;
        }
    }

    private static void trailVertex(VertexConsumer vertices, PoseStack.Pose pose,
                                    float x, float y, float u, float v,
                                    EssentiaMote particle, int packedOverlay) {
        vertices.vertex(pose.pose(), x, y, 0.0F)
                .color(particle.red, particle.green, particle.blue, 0.5F)
                .uv(u, v).overlayCoords(packedOverlay).uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
    }

    @SubscribeEvent
    public static void hideSelectionOutline(RenderHighlightEvent.Block event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null
                && minecraft.level.getBlockState(event.getTarget().getBlockPos()).is(ModBlocks.AURA_NODE.get())) {
            event.setCanceled(true);
        }
    }

    private static void drawStrip(PoseStack poseStack, MultiBufferSource buffers, float scale, float alpha,
                                  int strip, int frame, int rgb, boolean additive,
                                  boolean ignoreDepth, int packedOverlay) {
        RenderType type = additive
                ? ignoreDepth ? ADDITIVE_SEE_THROUGH : ADDITIVE_DEPTH
                : ignoreDepth ? TRANSLUCENT_SEE_THROUGH : TRANSLUCENT_DEPTH;
        VertexConsumer vertices = buffers.getBuffer(type);
        float u0 = frame / (float) FRAMES;
        float u1 = (frame + 1) / (float) FRAMES;
        float v0 = strip / (float) FRAMES;
        float v1 = (strip + 1) / (float) FRAMES;
        float red = ((rgb >> 16) & 255) / 255.0F;
        float green = ((rgb >> 8) & 255) / 255.0F;
        float blue = (rgb & 255) / 255.0F;
        PoseStack.Pose pose = poseStack.last();
        vertex(vertices, pose.pose(), pose.normal(), -scale, scale, u1, v1, red, green, blue, alpha, packedOverlay);
        vertex(vertices, pose.pose(), pose.normal(), scale, scale, u1, v0, red, green, blue, alpha, packedOverlay);
        vertex(vertices, pose.pose(), pose.normal(), scale, -scale, u0, v0, red, green, blue, alpha, packedOverlay);
        vertex(vertices, pose.pose(), pose.normal(), -scale, -scale, u0, v1, red, green, blue, alpha, packedOverlay);
        
        
        
        if (buffers instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch(type);
        }
    }

    private static void drawHiddenGlimmer(PoseStack poseStack, MultiBufferSource buffers,
                                          float scale, float alpha, int frame, int rgb,
                                          int packedLight, int packedOverlay) {
        VertexConsumer vertices = buffers.getBuffer(HIDDEN_GLIMMER);
        float u0 = frame / (float) FRAMES;
        float u1 = (frame + 1) / (float) FRAMES;
        float v0 = 1.0F / FRAMES;
        float v1 = 2.0F / FRAMES;
        float red = ((rgb >> 16) & 255) / 255.0F;
        float green = ((rgb >> 8) & 255) / 255.0F;
        float blue = (rgb & 255) / 255.0F;
        PoseStack.Pose pose = poseStack.last();
        hiddenVertex(vertices, pose, -scale, scale, u1, v1, red, green, blue, alpha, packedLight, packedOverlay);
        hiddenVertex(vertices, pose, scale, scale, u1, v0, red, green, blue, alpha, packedLight, packedOverlay);
        hiddenVertex(vertices, pose, scale, -scale, u0, v0, red, green, blue, alpha, packedLight, packedOverlay);
        hiddenVertex(vertices, pose, -scale, -scale, u0, v1, red, green, blue, alpha, packedLight, packedOverlay);
        if (buffers instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch(HIDDEN_GLIMMER);
        }
    }

    private static void hiddenVertex(VertexConsumer consumer, PoseStack.Pose pose,
                                     float x, float y, float u, float v,
                                     float red, float green, float blue, float alpha,
                                     int packedLight, int packedOverlay) {
        consumer.vertex(pose.pose(), x, y, 0.0F)
                .color(red, green, blue, Mth.clamp(alpha, 0.0F, 1.0F))
                .uv(u, v).overlayCoords(packedOverlay).uv2(packedLight)
                .normal(pose.normal(), 0.0F, 0.0F, 1.0F).endVertex();
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, Matrix3f normal,
                               float x, float y, float u, float v, float red, float green, float blue,
                               float alpha, int packedOverlay) {
        consumer.vertex(matrix, x, y, 0).color(red, green, blue, Mth.clamp(alpha, 0, 1))
                .uv(u, v).overlayCoords(packedOverlay).uv2(LightTexture.FULL_BRIGHT)
                .normal(normal, 0, 0, 1).endVertex();
    }

    @Override public boolean shouldRenderOffScreen(AuraNodeBlockEntity node) { return true; }
    @Override public int getViewDistance() { return 64; }
}
