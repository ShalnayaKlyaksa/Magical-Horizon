package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.api.node.AuraNodeModifier;
import ru.magical_horizon.api.node.AuraNodeType;
import ru.magical_horizon.common.aspect.AspectListNbt;
import ru.magical_horizon.common.registry.ModBlockEntities;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class AuraNodeBlockEntity extends BlockEntity {
    private static final int DEFAULT_RECHARGE_INTERVAL = 600;
    private static final int SPECIAL_NODE_RARITY = 18;

    private static final List<ResourceLocation> PRIMAL_ASPECTS = List.of(
            BuiltInAspects.AER, BuiltInAspects.TERRA, BuiltInAspects.IGNIS,
            BuiltInAspects.AQUA, BuiltInAspects.ORDO, BuiltInAspects.PERDITIO
    );
    private static final List<ResourceLocation> COMPOUND_ASPECTS = List.of(
            BuiltInAspects.VACUOS, BuiltInAspects.LUX, BuiltInAspects.TEMPESTAS,
            BuiltInAspects.MOTUS, BuiltInAspects.GELUM, BuiltInAspects.VITREUS,
            BuiltInAspects.VICTUS, BuiltInAspects.VENENUM, BuiltInAspects.POTENTIA,
            BuiltInAspects.PERMUTATIO, BuiltInAspects.METALLUM, BuiltInAspects.MORTUUS,
            BuiltInAspects.VOLATUS, BuiltInAspects.TENEBRAE, BuiltInAspects.SPIRITUS,
            BuiltInAspects.SANO, BuiltInAspects.ITER, BuiltInAspects.ALIENIS,
            BuiltInAspects.PRAECANTATIO, BuiltInAspects.AURAM, BuiltInAspects.VITIUM,
            BuiltInAspects.LIMUS, BuiltInAspects.HERBA, BuiltInAspects.ARBOR,
            BuiltInAspects.BESTIA, BuiltInAspects.CORPUS, BuiltInAspects.EXANIMIS,
            BuiltInAspects.COGNITIO, BuiltInAspects.SENSUS, BuiltInAspects.HUMANUS,
            BuiltInAspects.MESSIS, BuiltInAspects.PERFODIO, BuiltInAspects.INSTRUMENTUM,
            BuiltInAspects.METO, BuiltInAspects.TELUM, BuiltInAspects.TUTAMEN,
            BuiltInAspects.FAMES, BuiltInAspects.LUCRUM, BuiltInAspects.FABRICO,
            BuiltInAspects.PANNUS, BuiltInAspects.MACHINA, BuiltInAspects.VINCULUM
    );

    private AspectList vis;
    private AspectList baseVis;
    private int drainColor = 0xFFFFFF;
    private AuraNodeType nodeType;
    @Nullable
    private AuraNodeModifier nodeModifier;
    private String nodeId;
    private long lastActive;
    private int count;
    private int wait;
    private boolean catchUp;
    private boolean nodeIdLoaded;
    private boolean nodeStateLoaded;

    public AuraNodeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AURA_NODE.get(), pos, state);
        InitialState initial = createInitialState(pos);
        this.vis = initial.vis();
        this.baseVis = initial.vis();
        this.nodeType = initial.type();
        this.nodeModifier = initial.modifier();
        this.nodeId = createNodeId(pos);
    }

    public AspectList vis() {
        return vis;
    }

    public AspectList baseVis() {
        return baseVis;
    }

    public int drainColor() {
        return drainColor;
    }

    public void setDrainColor(int drainColor) {
        this.drainColor = drainColor & 0xFFFFFF;
    }

    public AuraNodeType nodeType() {
        return nodeType;
    }

    @Nullable
    public AuraNodeModifier nodeModifier() {
        return nodeModifier;
    }

    public String nodeId() {
        return nodeId;
    }

    public int rechargeInterval() {
        return nodeModifier == null ? DEFAULT_RECHARGE_INTERVAL : nodeModifier.rechargeInterval();
    }

    public void setNodeType(AuraNodeType nodeType) {
        this.nodeType = nodeType;
        syncChanged();
    }

    public void setNodeModifier(@Nullable AuraNodeModifier nodeModifier) {
        this.nodeModifier = nodeModifier;
        syncChanged();
    }

    public void setVis(AspectList vis) {
        this.vis = vis;
        this.baseVis = vis;
        syncChanged();
    }

    public void initializeSilverwoodNode(RandomSource random) {
        AspectList.Builder reduced = AspectList.builder();
        for (Map.Entry<ResourceLocation, Integer> entry : vis.asMap().entrySet()) {
            reduced.add(entry.getKey(), Math.max(1, entry.getValue() / 4));
        }
        ResourceLocation pureAspect = random.nextBoolean() ? BuiltInAspects.VICTUS : BuiltInAspects.ORDO;
        reduced.add(pureAspect, 2);
        nodeType = AuraNodeType.PURE;
        nodeModifier = null;
        vis = reduced.build();
        baseVis = vis;
        nodeStateLoaded = true;
        syncChanged();
    }

    public int addToContainer(ResourceLocation aspect, int amount) {
        int left = Math.max(0, amount + vis.get(aspect) - baseVis.get(aspect));
        int accepted = amount - left;
        if (accepted > 0) {
            vis = vis.withAmount(aspect, vis.get(aspect) + accepted);
            syncChanged();
        }
        return left;
    }

    public boolean takeFromContainer(ResourceLocation aspect, int amount) {
        if (vis.get(aspect) < amount) {
            return false;
        }
        vis = vis.minus(aspect, amount);
        syncChanged();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AuraNodeBlockEntity node) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        node.count++;
        if (node.nodeType == AuraNodeType.HUNGRY) {
            node.handleHungryEntities(serverLevel);
            if (node.count % 50 == 0) {
                node.handleHungryBlocks(serverLevel);
            }
        }
        boolean changed = node.handleDischarge(serverLevel);
        changed |= node.handleRecharge(serverLevel);
        if (changed) {
            node.syncChanged();
        }
    }

    private boolean handleDischarge(ServerLevel level) {
        if (nodeModifier == AuraNodeModifier.FADING) {
            return false;
        }
        boolean shiny = nodeType == AuraNodeType.HUNGRY || nodeModifier == AuraNodeModifier.BRIGHT;
        int increment = nodeModifier == null ? 2 : shiny ? 1 : nodeModifier == AuraNodeModifier.PALE ? 3 : 2;
        if (count % increment != 0) {
            return false;
        }

        int x = level.random.nextInt(5) - level.random.nextInt(5);
        int y = level.random.nextInt(5) - level.random.nextInt(5);
        int z = level.random.nextInt(5) - level.random.nextInt(5);
        if (nodeModifier == AuraNodeModifier.PALE && level.random.nextBoolean() || x == 0 && y == 0 && z == 0) {
            return false;
        }
        if (!(level.getBlockEntity(worldPosition.offset(x, y, z)) instanceof AuraNodeBlockEntity other)) {
            return false;
        }

        int otherAverage = (other.vis.totalAmount() + other.baseVis.totalAmount()) / 2;
        int thisAverage = (vis.totalAmount() + baseVis.totalAmount()) / 2;
        List<ResourceLocation> available = other.vis.asMap().entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(Map.Entry::getKey)
                .toList();
        if (otherAverage >= thisAverage || available.isEmpty()) {
            return false;
        }

        ResourceLocation aspect = available.get(level.random.nextInt(available.size()));
        boolean transferred = false;
        if (vis.get(aspect) < baseVis.get(aspect) && other.takeFromContainer(aspect, 1)) {
            vis = vis.withAmount(aspect, vis.get(aspect) + 1);
            transferred = true;
        } else if (other.takeFromContainer(aspect, 1)) {
            int growthChance = 1 + (int) (baseVis.get(aspect) / (shiny ? 1.5 : 1.0));
            if (level.random.nextInt(growthChance) == 0) {
                baseVis = baseVis.withAmount(aspect, baseVis.get(aspect) + 1);
                if (nodeModifier == AuraNodeModifier.PALE && level.random.nextInt(100) == 0) {
                    nodeModifier = null;
                }
                if (level.random.nextInt(3) == 0) {
                    other.baseVis = other.baseVis.withAmount(
                            aspect,
                            Math.max(0, other.baseVis.get(aspect) - 1)
                    );
                }
            }
            transferred = true;
        }

        if (transferred) {
            other.wait = other.rechargeInterval() / 2;
            other.syncChanged();
        }
        return transferred;
    }

    private void handleHungryEntities(ServerLevel level) {
        Vec3 center = Vec3.atCenterOf(worldPosition);
        for (Entity entity : level.getEntities(null, new AABB(worldPosition).inflate(15.0))) {
            if (!entity.isAlive() || entity.isInvulnerable()
                    || entity instanceof Player player && player.getAbilities().instabuild) {
                continue;
            }

            double distanceSquared = entity.position().distanceToSqr(center);
            if (distanceSquared < 2.0) {
                entity.hurt(level.damageSources().fellOutOfWorld(), 1.0F);
            }

            double dx = (center.x - entity.getX()) / 15.0;
            double dy = (center.y - entity.getY()) / 15.0;
            double dz = (center.z - entity.getZ()) / 15.0;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double factor = 1.0 - distance;
            if (factor > 0.0 && distance > 0.0) {
                factor *= factor;
                entity.setDeltaMovement(entity.getDeltaMovement().add(
                        dx / distance * factor * 0.15,
                        dy / distance * factor * 0.25,
                        dz / distance * factor * 0.15
                ));
                entity.hurtMarked = true;
            }
        }
    }

    private void handleHungryBlocks(ServerLevel level) {
        BlockPos target = worldPosition.offset(
                level.random.nextInt(16) - level.random.nextInt(16),
                level.random.nextInt(16) - level.random.nextInt(16),
                level.random.nextInt(16) - level.random.nextInt(16)
        );
        target = new BlockPos(target.getX(), Math.max(level.getMinBuildHeight(),
                Math.min(level.getMaxBuildHeight() - 1, target.getY())), target.getZ());
        Vec3 start = Vec3.atCenterOf(worldPosition);
        BlockHitResult hit = level.clip(new ClipContext(
                start,
                Vec3.atCenterOf(target),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                null
        ));
        if (hit.getType() != HitResult.Type.BLOCK || start.distanceToSqr(hit.getLocation()) >= 256.0) {
            return;
        }
        BlockPos hitPos = hit.getBlockPos();
        BlockState hitState = level.getBlockState(hitPos);
        float hardness = hitState.getDestroySpeed(level, hitPos);
        if (hardness >= 0.0F && hardness < 5.0F) {
            level.destroyBlock(hitPos, true);
        }
    }

    private boolean handleRecharge(ServerLevel level) {
        int regeneration = rechargeInterval();
        boolean changed = false;

        if (catchUp) {
            catchUp = false;
            int incrementMillis = regeneration * 75;
            int amount = incrementMillis > 0
                    ? (int) ((System.currentTimeMillis() - lastActive) / incrementMillis)
                    : 0;
            int attempts = Math.min(amount, baseVis.totalAmount());
            for (int index = 0; index < attempts; index++) {
                changed |= rechargeOne(level.random);
            }
        }

        if (count % 1200 == 0) {
            for (ResourceLocation aspect : List.copyOf(baseVis.asMap().keySet())) {
                if (vis.get(aspect) <= 0) {
                    int reducedBase = baseVis.get(aspect) - 1;
                    if (level.random.nextInt(20) == 0 || reducedBase <= 0) {
                        baseVis = baseVis.withAmount(aspect, 0);
                        vis = vis.withAmount(aspect, 0);
                        if (level.random.nextInt(5) == 0) {
                            if (nodeModifier == AuraNodeModifier.BRIGHT) {
                                nodeModifier = null;
                            } else if (nodeModifier == null) {
                                nodeModifier = AuraNodeModifier.PALE;
                            }
                            if (nodeModifier == AuraNodeModifier.PALE && level.random.nextInt(5) == 0) {
                                nodeModifier = AuraNodeModifier.FADING;
                            }
                        }
                    } else {
                        baseVis = baseVis.withAmount(aspect, reducedBase);
                    }
                    changed = true;
                    break;
                }
            }

            if (baseVis.isEmpty()) {
                level.removeBlock(worldPosition, false);
                return true;
            }
        }

        if (wait > 0) {
            wait--;
        }
        if (regeneration > 0 && wait == 0 && count % regeneration == 0 && rechargeOne(level.random)) {
            lastActive = System.currentTimeMillis();
            changed = true;
        }
        return changed;
    }

    private boolean rechargeOne(RandomSource random) {
        List<ResourceLocation> depleted = new ArrayList<>();
        for (ResourceLocation aspect : baseVis.asMap().keySet()) {
            if (vis.get(aspect) < baseVis.get(aspect)) {
                depleted.add(aspect);
            }
        }
        if (depleted.isEmpty()) {
            return false;
        }
        ResourceLocation aspect = depleted.get(random.nextInt(depleted.size()));
        vis = vis.withAmount(aspect, vis.get(aspect) + 1);
        return true;
    }

    public static AspectList createInitialVis(BlockPos pos) {
        return createInitialState(pos).vis();
    }

    public static InitialState createInitialState(BlockPos pos) {
        RandomSource random = RandomSource.create(pos.asLong() ^ 0x4D41474943414C48L);
        return createInitialState(random, null, pos);
    }

    private static InitialState createInitialState(RandomSource random, @Nullable ServerLevel level, BlockPos pos) {
        AuraNodeType type = AuraNodeType.NORMAL;
        if (random.nextInt(SPECIAL_NODE_RARITY) == 0) {
            type = switch (random.nextInt(10)) {
                case 0, 1, 2 -> AuraNodeType.DARK;
                case 3, 4, 5 -> AuraNodeType.UNSTABLE;
                case 6, 7, 8 -> AuraNodeType.PURE;
                default -> AuraNodeType.HUNGRY;
            };
        }

        AuraNodeModifier modifier = null;
        if (random.nextInt(SPECIAL_NODE_RARITY / 2) == 0) {
            modifier = AuraNodeModifier.values()[random.nextInt(3)];
        }

        int value = random.nextInt(50) + 50; 
        Map<ResourceLocation, Integer> weights = new TreeMap<>();
        mergeMaximum(weights, randomAspect(COMPOUND_ASPECTS, random), 1);
        mergeMaximum(weights, randomAspect(PRIMAL_ASPECTS, random), 1);
        for (int index = 0; index < 3; index++) {
            if (random.nextBoolean()) {
                List<ResourceLocation> source = random.nextInt(SPECIAL_NODE_RARITY) == 0
                        ? COMPOUND_ASPECTS
                        : PRIMAL_ASPECTS;
                mergeMaximum(weights, randomAspect(source, random), 1);
            }
        }

        if (type == AuraNodeType.HUNGRY) {
            mergeMaximum(weights, BuiltInAspects.FAMES, 2);
            if (random.nextBoolean()) mergeMaximum(weights, BuiltInAspects.LUCRUM, 1);
        } else if (type == AuraNodeType.PURE) {
            mergeMaximum(weights, random.nextBoolean() ? BuiltInAspects.VICTUS : BuiltInAspects.ORDO, 2);
        } else if (type == AuraNodeType.DARK) {
            if (random.nextBoolean()) mergeMaximum(weights, BuiltInAspects.MORTUUS, 1);
            if (random.nextBoolean()) mergeMaximum(weights, BuiltInAspects.EXANIMIS, 1);
            if (random.nextBoolean()) mergeMaximum(weights, BuiltInAspects.PERDITIO, 1);
            if (random.nextBoolean()) mergeMaximum(weights, BuiltInAspects.TENEBRAE, 1);
        }

        if (level != null) {
            int water = 0;
            int lava = 0;
            int stone = 0;
            int foliage = 0;
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int xx = -5; xx <= 5; xx++) {
                for (int yy = -5; yy <= 5; yy++) {
                    for (int zz = -5; zz <= 5; zz++) {
                        cursor.setWithOffset(pos, xx, yy, zz);
                        BlockState nearby = level.getBlockState(cursor);
                        if (nearby.getFluidState().is(FluidTags.WATER)) {
                            water++;
                        } else if (nearby.getFluidState().is(FluidTags.LAVA)) {
                            lava++;
                        } else if (nearby.is(Blocks.STONE)) {
                            stone++;
                        }
                        if (nearby.is(BlockTags.LEAVES)) {
                            foliage++;
                        }
                    }
                }
            }
            if (water > 100) mergeMaximum(weights, BuiltInAspects.AQUA, 1);
            if (lava > 100) {
                mergeMaximum(weights, BuiltInAspects.IGNIS, 1);
                mergeMaximum(weights, BuiltInAspects.TERRA, 1);
            }
            if (stone > 500) mergeMaximum(weights, BuiltInAspects.TERRA, 1);
            if (foliage > 100) mergeMaximum(weights, BuiltInAspects.HERBA, 1);
        }

        Map<ResourceLocation, Integer> spread = new LinkedHashMap<>();
        float total = 0;
        for (Map.Entry<ResourceLocation, Integer> entry : weights.entrySet()) {
            int share = entry.getValue() == 2 ? 50 + random.nextInt(25) : 25 + random.nextInt(50);
            spread.put(entry.getKey(), share);
            total += share;
        }
        AspectList.Builder result = AspectList.builder();
        for (Map.Entry<ResourceLocation, Integer> entry : weights.entrySet()) {
            int amount = Math.max(entry.getValue(), (int) (spread.get(entry.getKey()) / total * value));
            result.add(entry.getKey(), amount);
        }
        return new InitialState(type, modifier, result.build());
    }

    private static ResourceLocation randomAspect(List<ResourceLocation> aspects, RandomSource random) {
        return aspects.get(random.nextInt(aspects.size()));
    }

    private static void mergeMaximum(Map<ResourceLocation, Integer> amounts, ResourceLocation aspect, int amount) {
        amounts.merge(aspect, amount, Math::max);
    }

    private static String createNodeId(BlockPos pos) {
        return "minecraft:overworld:" + pos.getX() + ":" + pos.getY() + ":" + pos.getZ();
    }

    private static String createNodeId(Level level, BlockPos pos) {
        return level.dimension().location() + ":" + pos.getX() + ":" + pos.getY() + ":" + pos.getZ();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !nodeIdLoaded) {
            nodeId = createNodeId(level, worldPosition);
        }
        if (level instanceof ServerLevel serverLevel && !nodeStateLoaded) {
            InitialState initial = createInitialState(
                    RandomSource.create(serverLevel.getSeed() ^ worldPosition.asLong()),
                    serverLevel,
                    worldPosition
            );
            vis = initial.vis();
            baseVis = initial.vis();
            nodeType = initial.type();
            nodeModifier = initial.modifier();
            nodeStateLoaded = true;
            syncChanged();
        }
    }

    private void syncChanged() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("lastActive", lastActive);
        tag.put("Aspects", AspectListNbt.writeTc4(vis));
        tag.put("AspectsBase", AspectListNbt.writeTc4(baseVis));
        tag.putString("nodeId", nodeId);
        tag.putByte("type", (byte) nodeType.ordinal());
        tag.putByte("modifier", nodeModifier == null ? (byte) -1 : (byte) nodeModifier.ordinal());
        tag.putInt("draincolor", drainColor);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        nodeStateLoaded = tag.contains("Aspects");
        AspectList loadedVis = AspectListNbt.readTc4(tag, "Aspects");
        if (loadedVis.isEmpty()) {
            loadedVis = AspectListNbt.read(tag, "vis");
        }
        if (!loadedVis.isEmpty()) {
            vis = loadedVis;
        }
        AspectList loadedBase = AspectListNbt.readTc4(tag, "AspectsBase");
        baseVis = loadedBase.isEmpty() ? vis : loadedBase;
        lastActive = tag.getLong("lastActive");
        nodeIdLoaded = tag.contains("nodeId") && !tag.getString("nodeId").isBlank();
        nodeId = nodeIdLoaded ? tag.getString("nodeId") : createNodeId(worldPosition);
        int typeOrdinal = Byte.toUnsignedInt(tag.getByte("type"));
        nodeType = typeOrdinal < AuraNodeType.values().length ? AuraNodeType.values()[typeOrdinal] : AuraNodeType.NORMAL;
        int modifierOrdinal = tag.getByte("modifier");
        nodeModifier = modifierOrdinal >= 0 && modifierOrdinal < AuraNodeModifier.values().length
                ? AuraNodeModifier.values()[modifierOrdinal]
                : null;
        drainColor = tag.contains("draincolor") ? tag.getInt("draincolor") & 0xFFFFFF : 0xFFFFFF;
        int regeneration = rechargeInterval();
        int incrementMillis = regeneration * 75;
        catchUp = regeneration > 0 && lastActive > 0
                && System.currentTimeMillis() > lastActive + incrementMillis;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public record InitialState(
            AuraNodeType type,
            @Nullable AuraNodeModifier modifier,
            AspectList vis
    ) {
    }
}
