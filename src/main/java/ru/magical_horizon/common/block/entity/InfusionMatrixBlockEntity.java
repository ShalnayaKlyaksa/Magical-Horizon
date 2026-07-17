package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.common.aspect.AspectListNbt;
import ru.magical_horizon.common.infusion.InfusionRecipe;
import ru.magical_horizon.common.infusion.InfusionRecipes;
import ru.magical_horizon.common.infusion.InfusionStabilizer;
import ru.magical_horizon.common.registry.ModBlockEntities;
import ru.magical_horizon.common.registry.ModBlocks;
import ru.magical_horizon.common.registry.ModMobEffects;
import ru.magical_horizon.common.research.PlayerKnowledgeSavedData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class InfusionMatrixBlockEntity extends BlockEntity {
    private final List<BlockPos> pedestals = new ArrayList<>();
    private boolean active;
    private boolean crafting;
    private int symmetry;
    private int instability;
    private int recipeInstability;
    private int count;
    private int itemDelay;
    private AspectList requiredEssentia = AspectList.empty();
    private final List<Ingredient> remainingIngredients = new ArrayList<>();
    private ItemStack recipeInput = ItemStack.EMPTY;
    private ItemStack recipeOutput = ItemStack.EMPTY;
    @Nullable private UUID recipePlayer;
    @Nullable private BlockPos sourceFx;
    @Nullable private BlockPos pedestalFx;
    @Nullable private ResourceLocation sourceAspect;
    private int fxTicks;

    public InfusionMatrixBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INFUSION_MATRIX.get(), pos, state);
    }

    public boolean active() { return active; }
    public boolean crafting() { return crafting; }
    public int symmetry() { return symmetry; }
    public int instability() { return instability; }
    public AspectList requiredEssentia() { return requiredEssentia; }
    @Nullable public BlockPos sourceFx() { return sourceFx; }
    @Nullable public BlockPos pedestalFx() { return pedestalFx; }
    @Nullable public ResourceLocation sourceAspect() { return sourceAspect; }
    public int fxTicks() { return fxTicks; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, InfusionMatrixBlockEntity matrix) {
        matrix.count++;
        if (matrix.fxTicks > 0 && --matrix.fxTicks == 0) matrix.sync();
        if (matrix.count % (matrix.crafting ? 20 : 100) == 0 && !matrix.validLocation()) {
            matrix.active = false;
            if (matrix.crafting) matrix.abortCraft();
            matrix.sync();
        }
        if (matrix.active && matrix.crafting && matrix.count % 10 == 0) matrix.craftCycle((ServerLevel) level);
    }

    public boolean validLocation() {
        if (level == null || !(level.getBlockEntity(worldPosition.below(2)) instanceof ArcanePedestalBlockEntity)) return false;
        for (int x : new int[]{-1, 1}) for (int z : new int[]{-1, 1}) {
            if (!level.getBlockState(worldPosition.offset(x, -2, z)).is(ModBlocks.INFUSION_PILLAR.get())) return false;
            if (!level.getBlockState(worldPosition.offset(x, -1, z)).is(ModBlocks.INFUSION_PILLAR_CAP.get())) return false;
        }
        return true;
    }

    public boolean onWandRightClick(ServerPlayer player) {
        if (active && !crafting) return startCraft(player);
        if (!active && validLocation()) {
            active = true;
            refreshSurroundings();
            level.playSound(null, worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
            sync();
            return true;
        }
        return false;
    }

    private boolean startCraft(ServerPlayer player) {
        refreshSurroundings();
        ArcanePedestalBlockEntity center = centralPedestal();
        if (center == null || center.item().isEmpty()) return false;
        List<ItemStack> sideItems = new ArrayList<>();
        for (BlockPos pos : pedestals) {
            if (level.getBlockEntity(pos) instanceof ArcanePedestalBlockEntity pedestal && !pedestal.item().isEmpty()) sideItems.add(pedestal.item());
        }
        InfusionRecipe recipe = InfusionRecipes.find(player, center.item(), sideItems);
        if (recipe == null) return false;
        recipeInput = center.item().copy();
        recipeOutput = recipe.output().copy();
        recipeInstability = recipe.instability();
        requiredEssentia = recipe.essentia();
        remainingIngredients.clear();
        remainingIngredients.addAll(recipe.components());
        recipePlayer = player.getUUID();
        instability = symmetry + recipeInstability;
        crafting = true;
        itemDelay = 0;
        level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8F, 1.0F);
        sync();
        return true;
    }

    private void craftCycle(ServerLevel level) {
        ArcanePedestalBlockEntity center = centralPedestal();
        boolean valid = center != null && sameItem(center.item(), recipeInput);
        int chanceBound = 500;
        if (!valid || instability > 0 && level.random.nextInt(chanceBound) <= instability) {
            instabilityEvent(level);
            if (valid) { refreshSurroundings(); return; }
            abortCraft();
            level.playSound(null, worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.8F, 0.7F);
            return;
        }

        if (!requiredEssentia.isEmpty()) {
            for (var entry : requiredEssentia.asMap().entrySet()) {
                if (drainEssentia(level, entry.getKey())) {
                    requiredEssentia = requiredEssentia.withAmount(entry.getKey(), entry.getValue() - 1);
                    sync();
                    return;
                }
                int bound = Math.max(1, 100 - recipeInstability * 3);
                if (level.random.nextInt(bound) == 0) instability = Math.min(25, instability + 1);
            }
            refreshSurroundings();
            return;
        }

        if (!remainingIngredients.isEmpty()) {
            ArcanePedestalBlockEntity found = null;
            int foundIngredient = -1;
            outer: for (int ingredientIndex = 0; ingredientIndex < remainingIngredients.size(); ingredientIndex++) {
                Ingredient wanted = remainingIngredients.get(ingredientIndex);
                for (BlockPos pos : pedestals) {
                    if (level.getBlockEntity(pos) instanceof ArcanePedestalBlockEntity pedestal && wanted.test(pedestal.item())) {
                        found = pedestal; foundIngredient = ingredientIndex; break outer;
                    }
                }
            }
            if (found == null) {
                refreshSurroundings();
                return;
            }
            pedestalFx = found.getBlockPos();
            sourceFx = null;
            sourceAspect = null;
            fxTicks = 12;
            if (itemDelay == 0) itemDelay = 5;
            else if (--itemDelay <= 1) {
                ItemStack consumed = found.item().copy();
                found.consumeOne();
                if (consumed.hasCraftingRemainingItem()) found.setItem(consumed.getCraftingRemainingItem());
                remainingIngredients.remove(foundIngredient);
                itemDelay = 0;
            }
            sync();
            return;
        }

        instability = 0;
        crafting = false;
        center.setItem(recipeOutput.copy());
        level.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7F, 1.0F);
        sync();
    }

    private boolean drainEssentia(ServerLevel level, ResourceLocation aspect) {
        BlockPos min = worldPosition.offset(-12, -12, -12);
        BlockPos max = worldPosition.offset(12, 12, 11);
        for (BlockPos cursor : BlockPos.betweenClosed(min, max)) {
            if (level.getBlockEntity(cursor) instanceof EssentiaJarBlockEntity jar && jar.containsDirect(aspect, 1)) {
                jar.takeDirect(aspect, 1);
                sourceFx = cursor.immutable();
                sourceAspect = aspect;
                pedestalFx = null;
                fxTicks = 12;
                return true;
            }
        }
        return false;
    }

    public void refreshSurroundings() {
        if (level == null) return;
        pedestals.clear();
        List<BlockPos> stabilizers = new ArrayList<>();
        for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) {
            boolean pedestalFound = false;
            for (int yy = -5; yy <= 10; yy++) {
                BlockPos pos = worldPosition.offset(x, -yy, z);
                if ((x != 0 || z != 0) && !pedestalFound && yy > 0 && Math.abs(x) <= 8 && Math.abs(z) <= 8
                        && level.getBlockEntity(pos) instanceof ArcanePedestalBlockEntity) {
                    pedestals.add(pos.immutable()); pedestalFound = true; continue;
                }
                var block = level.getBlockState(pos).getBlock();
                if ((x != 0 || z != 0) && (block instanceof AbstractSkullBlock
                        || block instanceof InfusionStabilizer stabilizer && stabilizer.canStabilizeInfusion(level, pos))) stabilizers.add(pos.immutable());
            }
        }
        int pedestalSymmetry = 0;
        for (BlockPos pos : pedestals) {
            pedestalSymmetry += 2;
            boolean occupied = level.getBlockEntity(pos) instanceof ArcanePedestalBlockEntity p && !p.item().isEmpty();
            if (occupied) pedestalSymmetry++;
            BlockPos mirror = mirror(pos);
            if (level.getBlockEntity(mirror) instanceof ArcanePedestalBlockEntity other) {
                pedestalSymmetry -= 2;
                if (occupied && !other.item().isEmpty()) pedestalSymmetry--;
            }
        }
        float stabilizerSymmetry = 0;
        for (BlockPos pos : stabilizers) {
            stabilizerSymmetry += 0.1F;
            if (isStabilizer(mirror(pos))) stabilizerSymmetry -= 0.2F;
        }
        symmetry = (int) (pedestalSymmetry + stabilizerSymmetry);
        sync();
    }

    private boolean isStabilizer(BlockPos pos) {
        var block = level.getBlockState(pos).getBlock();
        return block instanceof AbstractSkullBlock || block instanceof InfusionStabilizer stabilizer && stabilizer.canStabilizeInfusion(level, pos);
    }
    private BlockPos mirror(BlockPos pos) { return new BlockPos(worldPosition.getX() * 2 - pos.getX(), pos.getY(), worldPosition.getZ() * 2 - pos.getZ()); }

    private void instabilityEvent(ServerLevel level) {
        RandomSource random = level.random;
        int event = random.nextInt(21);
        switch (event) {
            case 0, 2, 10, 13 -> ejectRandomPedestal(level, 0);
            case 1, 11 -> ejectRandomPedestal(level, 2);
            case 3, 8, 14 -> zap(level, false);
            case 4, 15 -> ejectRandomPedestal(level, 5);
            case 5, 16 -> harm(level, false);
            case 6, 17 -> ejectRandomPedestal(level, 1);
            case 7 -> ejectRandomPedestal(level, 4);
            case 9 -> level.explode(null, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5,
                    1.5F + random.nextFloat(), Level.ExplosionInteraction.NONE);
            case 12 -> zap(level, true);
            case 18 -> harm(level, true);
            case 19 -> ejectRandomPedestal(level, 3);
            case 20 -> warp(level);
        }
        instability = Math.min(25, instability + 1);
        sync();
    }

    private void ejectRandomPedestal(ServerLevel level, int type) {
        List<ArcanePedestalBlockEntity> occupied = new ArrayList<>();
        for (BlockPos pos : pedestals) if (level.getBlockEntity(pos) instanceof ArcanePedestalBlockEntity p && !p.item().isEmpty()) occupied.add(p);
        if (occupied.isEmpty()) return;
        ArcanePedestalBlockEntity pedestal = occupied.get(level.random.nextInt(occupied.size()));
        ItemStack stack = pedestal.removeItem();
        if (type < 3 || type == 5) {
            ItemEntity entity = new ItemEntity(level, pedestal.getBlockPos().getX() + .5, pedestal.getBlockPos().getY() + 1,
                    pedestal.getBlockPos().getZ() + .5, stack);
            entity.setDeltaMovement((level.random.nextDouble() - .5) * .3, .25, (level.random.nextDouble() - .5) * .3);
            level.addFreshEntity(entity);
        }
        if (type == 5) level.explode(null, pedestal.getBlockPos().getX() + .5, pedestal.getBlockPos().getY() + .5,
                pedestal.getBlockPos().getZ() + .5, 1.0F, Level.ExplosionInteraction.NONE);
        BlockPos fluxPos = pedestal.getBlockPos().above();
        if (level.isEmptyBlock(fluxPos)) {
            if (type == 1 || type == 3) level.setBlock(fluxPos, ModBlocks.FLUX_GOO.get().defaultBlockState()
                    .setValue(ru.magical_horizon.common.block.FluxBlock.LEVEL, 7), 3);
            if (type == 2 || type == 4) level.setBlock(fluxPos, ModBlocks.FLUX_GAS.get().defaultBlockState()
                    .setValue(ru.magical_horizon.common.block.FluxBlock.LEVEL, 7), 3);
        }
        level.playSound(null, pedestal.getBlockPos(), type == 1 || type == 3 ? SoundEvents.SLIME_SQUISH : SoundEvents.FIRE_EXTINGUISH,
                SoundSource.BLOCKS, .3F, 1.0F);
            pedestalFx = pedestal.getBlockPos(); fxTicks = 12;
            sourceFx = null; sourceAspect = null;
    }

    private void zap(ServerLevel level, boolean all) {
        List<net.minecraft.world.entity.LivingEntity> targets = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new AABB(worldPosition).inflate(10));
        for (net.minecraft.world.entity.LivingEntity target : targets) {
            target.hurt(level.damageSources().magic(), 4 + level.random.nextInt(4));
            if (!all) break;
        }
    }

    private void harm(ServerLevel level, boolean all) {
        List<net.minecraft.world.entity.LivingEntity> targets = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new AABB(worldPosition).inflate(10));
        for (net.minecraft.world.entity.LivingEntity target : targets) {
            if (level.random.nextBoolean()) target.addEffect(new net.minecraft.world.effect.MobEffectInstance(ModMobEffects.FLUX_TAINT.get(), 120));
            else target.addEffect(new net.minecraft.world.effect.MobEffectInstance(ModMobEffects.VIS_EXHAUST.get(), 2400));
            if (!all) break;
        }
    }

    private void warp(ServerLevel level) {
        List<ServerPlayer> targets = level.getEntitiesOfClass(ServerPlayer.class, new AABB(worldPosition).inflate(10));
        if (!targets.isEmpty()) {
            ServerPlayer target = targets.get(level.random.nextInt(targets.size()));
            PlayerKnowledgeSavedData.PlayerKnowledge knowledge = PlayerKnowledgeSavedData.get(target).knowledge(target);
            if (level.random.nextInt(4) == 0) knowledge.addStickyWarp(1);
            else knowledge.addTemporaryWarp(1 + level.random.nextInt(5));
        }
    }

    private ArcanePedestalBlockEntity centralPedestal() {
        return level != null && level.getBlockEntity(worldPosition.below(2)) instanceof ArcanePedestalBlockEntity pedestal ? pedestal : null;
    }
    private static boolean sameItem(ItemStack a, ItemStack b) { return !a.isEmpty() && ItemStack.isSameItemSameTags(a, b); }
    private void abortCraft() { crafting = false; instability = 0; requiredEssentia = AspectList.empty(); remainingIngredients.clear(); sync(); }
    private void sync() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("active", active); tag.putBoolean("crafting", crafting); tag.putInt("symmetry", symmetry);
        tag.putInt("instability", instability); tag.putInt("recipeInstability", recipeInstability); tag.putInt("itemDelay", itemDelay);
        tag.put("essentia", AspectListNbt.write(requiredEssentia));
        if (!recipeInput.isEmpty()) tag.put("recipeInput", recipeInput.save(new CompoundTag()));
        if (!recipeOutput.isEmpty()) tag.put("recipeOutput", recipeOutput.save(new CompoundTag()));
        if (recipePlayer != null) tag.putUUID("recipePlayer", recipePlayer);
        ListTag ingredients = new ListTag();
        for (Ingredient ingredient : remainingIngredients) {
            ItemStack[] choices = ingredient.getItems();
            if (choices.length > 0) ingredients.add(choices[0].save(new CompoundTag()));
        }
        tag.put("ingredients", ingredients);
        if (sourceFx != null) tag.putLong("sourceFx", sourceFx.asLong());
        if (pedestalFx != null) tag.putLong("pedestalFx", pedestalFx.asLong());
        if (sourceAspect != null) tag.putString("sourceAspect", sourceAspect.toString());
        tag.putInt("fxTicks", fxTicks);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        active = tag.getBoolean("active"); crafting = tag.getBoolean("crafting"); symmetry = tag.getInt("symmetry");
        instability = tag.getInt("instability"); recipeInstability = tag.getInt("recipeInstability"); itemDelay = tag.getInt("itemDelay");
        requiredEssentia = AspectListNbt.read(tag, "essentia");
        recipeInput = tag.contains("recipeInput") ? ItemStack.of(tag.getCompound("recipeInput")) : ItemStack.EMPTY;
        recipeOutput = tag.contains("recipeOutput") ? ItemStack.of(tag.getCompound("recipeOutput")) : ItemStack.EMPTY;
        recipePlayer = tag.hasUUID("recipePlayer") ? tag.getUUID("recipePlayer") : null;
        remainingIngredients.clear();
        ListTag ingredients = tag.getList("ingredients", Tag.TAG_COMPOUND);
        for (int i = 0; i < ingredients.size(); i++) remainingIngredients.add(Ingredient.of(ItemStack.of(ingredients.getCompound(i))));
        sourceFx = tag.contains("sourceFx") ? BlockPos.of(tag.getLong("sourceFx")) : null;
        pedestalFx = tag.contains("pedestalFx") ? BlockPos.of(tag.getLong("pedestalFx")) : null;
        sourceAspect = tag.contains("sourceAspect") ? ResourceLocation.tryParse(tag.getString("sourceAspect")) : null;
        fxTicks = tag.getInt("fxTicks");
    }

    @Override public CompoundTag getUpdateTag() { CompoundTag tag = new CompoundTag(); saveAdditional(tag); return tag; }
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() { return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this); }
}
