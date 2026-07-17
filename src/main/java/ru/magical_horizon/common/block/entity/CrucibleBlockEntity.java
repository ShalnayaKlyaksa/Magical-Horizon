package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.common.alchemy.CrucibleRecipes;
import ru.magical_horizon.common.aspect.AspectListNbt;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.registry.ModBlockEntities;
import ru.magical_horizon.common.registry.ModBlocks;
import ru.magical_horizon.common.registry.ModSounds;
import ru.magical_horizon.common.research.Tc4ObjectAspectTags;

import java.util.ArrayList;
import java.util.List;

public final class CrucibleBlockEntity extends BlockEntity {
    public static final int CAPACITY = 1000;
    public static final int MAX_ASPECTS = 100;
    private int water;
    private short heat;
    private long counter;
    private AspectList aspects = AspectList.empty();

    public CrucibleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRUCIBLE.get(), pos, state);
    }

    public int water() { return water; }
    public short heat() { return heat; }
    public AspectList aspects() { return aspects; }
    public boolean isBoiling() { return heat > 150; }

    public void setWater(int amount) {
        water = Math.max(0, Math.min(CAPACITY, amount));
        syncChanged();
    }

    public float fluidHeight() {
        float base = 0.3F + 0.5F * (water / (float) CAPACITY);
        float out = base + aspects.totalAmount() / 100.0F * (1.0F - base);
        if (out > 1.0F) return 1.001F;
        return out == 1.0F ? 0.9999F : out;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrucibleBlockEntity crucible) {
        if (!(level instanceof ServerLevel server)) return;
        short previous = crucible.heat;
        if (crucible.water <= 0) {
            if (crucible.heat > 0) crucible.heat--;
        } else if (isHeatSource(level.getBlockState(pos.below()))) {
            if (crucible.heat < 200) crucible.heat++;
        } else if (crucible.heat > 0) crucible.heat--;

        if (previous < 151 && crucible.heat >= 151) {
            level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT,
                    SoundSource.BLOCKS, 0.4F, 1.1F);
        }

        crucible.counter++;
        if (crucible.counter > 100 && crucible.isBoiling()) {
            crucible.counter = 0;
            crucible.decayOne(server);
            if (!crucible.aspects.isEmpty()) crucible.water = Math.max(0, crucible.water - 2);
            crucible.trimOverflow(server);
        }

        if (crucible.isBoiling() && crucible.water > 0 && level.getGameTime() % 2 == 0) {
            AABB inside = new AABB(pos.getX() + 0.18, pos.getY() + 0.45, pos.getZ() + 0.18,
                    pos.getX() + 0.82, pos.getY() + 1.12, pos.getZ() + 0.82);
            List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, inside,
                    item -> item.isAlive() && item.getPersistentData().getLong("mhCrucibleOutputUntil") <= level.getGameTime());
            if (!items.isEmpty()) crucible.attemptSmelt(server, items.get(0));
        }

        if (previous != crucible.heat && level.getGameTime() % 10 == 0) crucible.syncChanged();
    }

    private static boolean isHeatSource(BlockState state) {
        return state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)
                || state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)
                || state.is(ModBlocks.NITOR.get());
    }

    private void attemptSmelt(ServerLevel level, ItemEntity entity) {
        ItemStack stack = entity.getItem();
        int remaining = stack.getCount();
        boolean dissolved = false;
        boolean crafted = false;
        ServerPlayer thrower = resolveThrower(level, entity);

        for (int index = 0; index < stack.getCount(); index++) {
            var recipe = thrower == null ? null : CrucibleRecipes.find(thrower, stack, aspects);
            if (recipe != null && water > 0) {
                removeAspects(recipe.aspects());
                water = Math.max(0, water - 50);
                eject(level, recipe.result().copy());
                remaining--;
                counter = -250;
                crafted = true;
                continue;
            }

            AspectList objectTags = Tc4ObjectAspectTags.forItem(stack);
            if (objectTags.isEmpty()) {
                entity.setDeltaMovement((level.random.nextDouble() - level.random.nextDouble()) * 0.2,
                        0.35, (level.random.nextDouble() - level.random.nextDouble()) * 0.2);
                level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2F, 1);
                return;
            }
            aspects = aspects.plus(objectTags);
            remaining--;
            counter = -150;
            dissolved = true;
        }

        if (remaining <= 0) entity.discard(); else stack.setCount(remaining);
        if (dissolved || crafted) {
            level.playSound(null, worldPosition, dissolved ? ModSounds.BUBBLE.get() : SoundEvents.BREWING_STAND_BREW,
                    SoundSource.BLOCKS, 0.35F, dissolved ? 1.2F : 1.0F);
            syncChanged();
        }
    }

    @Nullable
    private static ServerPlayer resolveThrower(ServerLevel level, ItemEntity item) {
        return item.getOwner() instanceof ServerPlayer player ? player : null;
    }

    private void eject(ServerLevel level, ItemStack output) {
        ItemEntity result = new ItemEntity(level, worldPosition.getX() + 0.5,
                worldPosition.getY() + 0.71, worldPosition.getZ() + 0.5, output);
        result.setDeltaMovement(0, 0.1, 0);
        result.setDefaultPickUpDelay();
        result.getPersistentData().putLong("mhCrucibleOutputUntil", level.getGameTime() + 20);
        level.addFreshEntity(result);
    }

    private void removeAspects(AspectList costs) {
        for (var entry : costs.asMap().entrySet()) {
            int amount = Math.min(aspects.get(entry.getKey()), entry.getValue());
            if (amount > 0) aspects = aspects.withAmount(entry.getKey(), aspects.get(entry.getKey()) - amount);
        }
    }

    private void decayOne(ServerLevel level) {
        if (aspects.isEmpty()) return;
        List<net.minecraft.resources.ResourceLocation> ids = new ArrayList<>(aspects.asMap().keySet());
        var aspect = ids.get(level.random.nextInt(ids.size()));
        aspects = aspects.withAmount(aspect, aspects.get(aspect) - 1);
        AspectRegistryManager.server().get(aspect).ifPresent(definition -> {
            if (!definition.components().isEmpty()) {
                var component = definition.components().get(level.random.nextInt(2));
                aspects = aspects.plus(AspectList.of(component, 1));
            }
        });
    }

    private void trimOverflow(ServerLevel level) {
        while (aspects.totalAmount() > MAX_ASPECTS && !aspects.isEmpty()) {
            List<net.minecraft.resources.ResourceLocation> ids = new ArrayList<>(aspects.asMap().keySet());
            var id = ids.get(level.random.nextInt(ids.size()));
            aspects = aspects.withAmount(id, aspects.get(id) - 1);
        }
    }

    public void spillRemnants() {
        aspects = AspectList.empty();
        counter = -100;
        syncChanged();
    }

    private void syncChanged() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Water", water);
        tag.putShort("Heat", heat);
        tag.putLong("Counter", counter);
        tag.put("Aspects", AspectListNbt.writeTc4(aspects));
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        water = Math.max(0, Math.min(CAPACITY, tag.getInt("Water")));
        heat = (short)Math.max(0, Math.min(200, tag.getShort("Heat")));
        counter = tag.getLong("Counter");
        aspects = AspectListNbt.readTc4(tag, "Aspects");
    }

    @Override public CompoundTag getUpdateTag() { CompoundTag tag = new CompoundTag(); saveAdditional(tag); return tag; }
    @Nullable @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag(); if (tag != null) load(tag);
    }
}
