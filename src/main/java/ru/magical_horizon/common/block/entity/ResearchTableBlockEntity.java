package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.common.aspect.AspectListNbt;
import ru.magical_horizon.common.aspect.AspectComposition;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.item.ResearchNotesItem;
import ru.magical_horizon.common.item.ScribingToolsItem;
import ru.magical_horizon.common.menu.ResearchTableMenu;
import ru.magical_horizon.common.network.ModNetwork;
import ru.magical_horizon.common.registry.ModBlockEntities;
import ru.magical_horizon.common.research.PlayerKnowledgeSavedData;
import ru.magical_horizon.common.research.ResearchHexGrid;
import ru.magical_horizon.common.research.ResearchNoteData;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ResearchTableBlockEntity extends BlockEntity implements Container, net.minecraft.world.MenuProvider {
    private final NonNullList<ItemStack> contents = NonNullList.withSize(2, ItemStack.EMPTY);
    private AspectList bonusAspects = AspectList.empty();
    private int nextRecalc;

    public ResearchTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RESEARCH_TABLE.get(), pos, state);
    }

    @Override
    public AABB getRenderBoundingBox() {
        Direction direction = getBlockState().getValue(ru.magical_horizon.common.block.ResearchTableBlock.FACING)
                .getCounterClockWise();
        return new AABB(worldPosition).minmax(new AABB(worldPosition.relative(direction)));
    }

    public AspectList bonusAspects() {
        return bonusAspects;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ResearchTableBlockEntity table) {
        if (!(level instanceof ServerLevel serverLevel) || table.nextRecalc++ <= 600) return;
        table.nextRecalc = 0;
        if (table.recalculateBonus(serverLevel)) table.syncChanged();
    }

    private boolean recalculateBonus(ServerLevel level) {
        if (!level.isDay() && level.getBrightness(LightLayer.SKY, worldPosition.above()) < 4
                && !level.canSeeSky(worldPosition.above()) && level.random.nextInt(20) == 0
                && addBonus(BuiltInAspects.PERDITIO)) return true;
        float relativeHeight = (worldPosition.getY() - level.getMinBuildHeight())
                / (float) (level.getMaxBuildHeight() - level.getMinBuildHeight());
        if (relativeHeight > 0.5F && level.random.nextInt(20) == 0 && addBonus(BuiltInAspects.AER)) return true;
        if (relativeHeight > 0.66F && level.random.nextInt(20) == 0 && addBonus(BuiltInAspects.AER)) return true;
        if (relativeHeight > 0.75F && level.random.nextInt(20) == 0 && addBonus(BuiltInAspects.AER)) return true;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                for (int y = -8; y <= 8; y++) {
                    cursor.setWithOffset(worldPosition, x, y, z);
                    if (cursor.getY() <= level.getMinBuildHeight() || cursor.getY() >= level.getMaxBuildHeight()) continue;
                    BlockState nearby = level.getBlockState(cursor);
                    if ((nearby.getFluidState().is(FluidTags.LAVA) || nearby.is(BlockTags.FIRE))
                            && level.random.nextInt(20) == 0 && addBonus(BuiltInAspects.IGNIS)) return true;
                    if (nearby.is(BlockTags.DIRT) && level.random.nextInt(20) == 0
                            && addBonus(BuiltInAspects.TERRA)) return true;
                    if (nearby.getFluidState().is(FluidTags.WATER) && level.random.nextInt(15) == 0
                            && addBonus(BuiltInAspects.AQUA)) return true;
                    if ((nearby.is(Blocks.PISTON) || nearby.is(Blocks.STICKY_PISTON)
                            || nearby.is(Blocks.MOVING_PISTON) || nearby.is(Blocks.NETHER_PORTAL)
                            || nearby.is(Blocks.END_PORTAL)) && level.random.nextInt(20) == 0
                            && addBonus(BuiltInAspects.ORDO)) return true;
                    if (nearby.is(Blocks.BEACON) && level.random.nextInt(300) == 0) {
                        var aspects = AspectRegistryManager.server().values().stream().toList();
                        if (!aspects.isEmpty() && addBonus(aspects.get(level.random.nextInt(aspects.size())).id())) return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean addBonus(ResourceLocation aspect) {
        if (bonusAspects.get(aspect) >= 1) return false;
        bonusAspects = bonusAspects.withAmount(aspect, 1);
        return true;
    }

    public void placeAspect(ServerPlayer player, int q, int r, @Nullable ResourceLocation aspect) {
        if (!stillValid(player) || !(player.containerMenu instanceof ResearchTableMenu menu)
                || !menu.blockPos().equals(worldPosition) || !hasInk()) return;
        ItemStack noteStack = contents.get(1);
        if (!(noteStack.getItem() instanceof ResearchNotesItem)) return;
        ResearchNoteData note = ResearchNoteData.read(noteStack);
        if (note == null || note.complete()) return;
        ResearchHexGrid.Hex hex = new ResearchHexGrid.Hex(q, r);
        ResearchHexGrid.HexEntry old = note.grid().get(hex);
        if (old == null || old.type() == 1) return;

        PlayerKnowledgeSavedData data = PlayerKnowledgeSavedData.get(player);
        PlayerKnowledgeSavedData.PlayerKnowledge knowledge = data.knowledge(player);
        ResearchHexGrid.HexEntry replacement;
        if (aspect != null) {
            if (old.type() != 0 || !knowledge.hasDiscovered(aspect)) return;
            if (knowledge.aspectPool(aspect) > 0) {
                knowledge.addAspectPool(aspect, -1);
            } else if (bonusAspects.get(aspect) > 0) {
                bonusAspects = bonusAspects.minus(aspect, 1);
            } else {
                return;
            }
            replacement = new ResearchHexGrid.HexEntry(aspect, 2);
        } else {
            if (old.type() != 2) return;
            boolean researcher1 = knowledge.completedResearch().contains("RESEARCHER1");
            boolean researcher2 = knowledge.completedResearch().contains("RESEARCHER2");
            float chance = level == null ? 1.0F : level.random.nextFloat();
            if (old.aspect() != null && (researcher1 && chance < 0.25F || researcher2 && chance < 0.5F)) {
                knowledge.addAspectPool(old.aspect(), 1);
            }
            replacement = ResearchHexGrid.HexEntry.empty();
        }

        Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> changed = new LinkedHashMap<>(note.grid());
        changed.put(hex, replacement);
        ResearchNoteData updated = note.withGrid(changed);
        ResearchHexGrid.CompletionResult completion = ResearchHexGrid.checkCompletion(
                changed, AspectRegistryManager.server(), knowledge::hasDiscovered
        );
        if (completion.complete()) updated = updated.completed(completion.retained());
        updated.write(noteStack);
        consumeInk(player);
        data.setDirty();
        ModNetwork.sendKnowledge(player);
        syncChanged();
    }

    public void combineAspects(ServerPlayer player, ResourceLocation first, ResourceLocation second) {
        if (!stillValid(player) || !(player.containerMenu instanceof ResearchTableMenu menu)
                || !menu.blockPos().equals(worldPosition)) return;
        PlayerKnowledgeSavedData data = PlayerKnowledgeSavedData.get(player);
        PlayerKnowledgeSavedData.PlayerKnowledge knowledge = data.knowledge(player);
        var result = AspectComposition.combinationResult(first, second, AspectRegistryManager.server()).orElse(null);
        if (result == null) return;
        Map<ResourceLocation, Integer> required = new java.util.HashMap<>();
        required.merge(first, 1, Integer::sum);
        required.merge(second, 1, Integer::sum);
        if (required.entrySet().stream().anyMatch(entry ->
                knowledge.aspectPool(entry.getKey()) + bonusAspects.get(entry.getKey()) < entry.getValue())) return;
        if (!consumeAspect(knowledge, first) || !consumeAspect(knowledge, second)) return;

        knowledge.addAspectPool(result.id(), 1);
        data.setDirty();
        ModNetwork.sendKnowledge(player);
        ModNetwork.sendAspectGain(player, result.id(), 1);
        syncChanged();
    }

    private boolean consumeAspect(PlayerKnowledgeSavedData.PlayerKnowledge knowledge, ResourceLocation aspect) {
        if (knowledge.aspectPool(aspect) > 0) {
            knowledge.addAspectPool(aspect, -1);
            return true;
        }
        if (bonusAspects.get(aspect) > 0) {
            bonusAspects = bonusAspects.minus(aspect, 1);
            return true;
        }
        return false;
    }

    private boolean hasInk() {
        ItemStack tools = contents.get(0);
        return tools.getItem() instanceof ScribingToolsItem && tools.getDamageValue() < tools.getMaxDamage();
    }

    private void consumeInk(ServerPlayer player) {
        ItemStack tools = contents.get(0);
        
        tools.setDamageValue(Math.min(tools.getMaxDamage(), tools.getDamageValue() + 1));
    }

    private void syncChanged() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.magical_horizon.research_table");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ResearchTableMenu(id, inventory, this);
    }

    @Override public int getContainerSize() { return 2; }
    @Override public boolean isEmpty() { return contents.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return contents.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) {
        ItemStack result = net.minecraft.world.ContainerHelper.removeItem(contents, slot, amount);
        if (!result.isEmpty()) syncChanged();
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) { return net.minecraft.world.ContainerHelper.takeItem(contents, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        contents.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        syncChanged();
    }
    @Override public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64.0;
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 ? stack.getItem() instanceof ScribingToolsItem : stack.getItem() instanceof ResearchNotesItem;
    }
    @Override public void clearContent() { contents.clear(); syncChanged(); }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag inventory = new ListTag();
        for (int slot = 0; slot < contents.size(); slot++) {
            if (!contents.get(slot).isEmpty()) {
                CompoundTag item = new CompoundTag();
                item.putByte("Slot", (byte) slot);
                contents.get(slot).save(item);
                inventory.add(item);
            }
        }
        tag.put("Inventory", inventory);
        tag.putInt("nextRecalc", nextRecalc);
        tag.put("bonusAspects", AspectListNbt.writeTc4(bonusAspects));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        contents.clear();
        ListTag inventory = tag.getList("Inventory", Tag.TAG_COMPOUND);
        for (int index = 0; index < inventory.size(); index++) {
            CompoundTag item = inventory.getCompound(index);
            int slot = Byte.toUnsignedInt(item.getByte("Slot"));
            if (slot < contents.size()) contents.set(slot, ItemStack.of(item));
        }
        nextRecalc = tag.getInt("nextRecalc");
        bonusAspects = AspectListNbt.readTc4(tag, "bonusAspects");
        if (bonusAspects.isEmpty()) {
            AspectList.Builder builder = AspectList.builder();
            ListTag bonuses = tag.getList("bonusAspects", Tag.TAG_COMPOUND);
            for (int index = 0; index < bonuses.size(); index++) {
                String value = bonuses.getCompound(index).getString("tag");
                ResourceLocation id = value.contains(":") ? ResourceLocation.tryParse(value) : ru.magical_horizon.MagicalHorizon.id(value);
                if (id != null) builder.add(id, 1);
            }
            bonusAspects = builder.build();
        }
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Nullable @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
