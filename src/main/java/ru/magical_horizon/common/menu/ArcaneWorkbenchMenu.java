package ru.magical_horizon.common.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.common.block.entity.ArcaneWorkbenchBlockEntity;
import ru.magical_horizon.common.crafting.ArcaneWandRecipe;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.common.registry.ModItems;
import ru.magical_horizon.common.registry.ModMenus;


public final class ArcaneWorkbenchMenu extends AbstractContainerMenu {
    private final ArcaneWorkbenchBlockEntity table;
    private final ResultContainer result = new ResultContainer();
    private final BlockPos blockPos;
    private final Player owner;
    @Nullable private CraftingRecipe vanillaRecipe;
    @Nullable private ArcaneWandRecipe.Match arcaneRecipe;

    public ArcaneWorkbenchMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, requireTable(inventory, buffer.readBlockPos()));
    }

    public ArcaneWorkbenchMenu(int id, Inventory inventory, ArcaneWorkbenchBlockEntity table) {
        super(ModMenus.ARCANE_WORKBENCH.get(), id);
        this.table = table;
        this.blockPos = table.getBlockPos();
        this.owner = inventory.player;

        addSlot(new OutputSlot(inventory.player, 160, 64));
        addSlot(new InputSlot(table, ArcaneWorkbenchBlockEntity.WAND_SLOT, 160, 24) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(ModItems.CASTING_WAND.get()); }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new InputSlot(table, column + row * 3, 40 + column * 24, 40 + row * 24));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 16 + column * 18, 151 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 16 + column * 18, 209));
        }
        updateResult();
    }

    private static ArcaneWorkbenchBlockEntity requireTable(Inventory inventory, BlockPos pos) {
        if (inventory.player.level().getBlockEntity(pos) instanceof ArcaneWorkbenchBlockEntity table) return table;
        throw new IllegalStateException("Missing arcane workbench at " + pos);
    }

    public AspectList arcaneCosts() { return arcaneRecipe == null ? AspectList.empty() : arcaneRecipe.costs(); }
    public ItemStack wand() { return table.getItem(ArcaneWorkbenchBlockEntity.WAND_SLOT); }

    private CraftingContainer craftingGrid() {
        CraftingContainer grid = new TransientCraftingContainer(this, 3, 3);
        for (int slot = 0; slot < 9; slot++) grid.setItem(slot, table.getItem(slot).copy());
        return grid;
    }

    private void updateResult() {
        if (table.getLevel() == null) return;
        vanillaRecipe = null;
        arcaneRecipe = ArcaneWandRecipe.find(table);
        ItemStack output = ItemStack.EMPTY;
        if (arcaneRecipe != null) {
            output = arcaneRecipe.result().copy();
        } else {
            CraftingContainer grid = craftingGrid();
            vanillaRecipe = table.getLevel().getRecipeManager()
                    .getRecipeFor(RecipeType.CRAFTING, grid, table.getLevel()).orElse(null);
            if (vanillaRecipe != null) output = vanillaRecipe.assemble(grid, table.getLevel().registryAccess());
        }
        result.setItem(0, output);
        broadcastChanges();
    }

    private boolean canPayVis() {
        if (arcaneRecipe == null) return true;
        ItemStack wand = wand();
        if (!(wand.getItem() instanceof CastingWandItem)) return false;
        for (var entry : arcaneRecipe.costs().asMap().entrySet()) {
            if (!CastingWandItem.consumeVis(wand, owner, entry.getKey(), entry.getValue() * 100, false)) return false;
        }
        return true;
    }

    public boolean hasSufficientVis() { return canPayVis(); }

    private void consumeCraft(Player player) {
        if (arcaneRecipe != null) {
            for (var entry : arcaneRecipe.costs().asMap().entrySet()) {
                CastingWandItem.consumeVis(wand(), player, entry.getKey(), entry.getValue() * 100, true);
            }
            for (int slot = 0; slot < 9; slot++) if (!table.getItem(slot).isEmpty()) table.removeItem(slot, 1);
        } else if (vanillaRecipe != null) {
            CraftingContainer grid = craftingGrid();
            NonNullList<ItemStack> remaining = vanillaRecipe.getRemainingItems(grid);
            for (int slot = 0; slot < 9; slot++) {
                ItemStack input = table.getItem(slot);
                if (!input.isEmpty()) table.removeItem(slot, 1);
                ItemStack remainder = remaining.get(slot);
                if (remainder.isEmpty()) continue;
                if (table.getItem(slot).isEmpty()) table.setItem(slot, remainder);
                else if (!player.getInventory().add(remainder)) player.drop(remainder, false);
            }
        }
        table.setChanged();
        updateResult();
    }

    @Override public boolean stillValid(Player player) { return table.stillValid(player); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index == 0) {
            if (!moveItemStackTo(source, 11, slots.size(), true)) return ItemStack.EMPTY;
            slot.onQuickCraft(source, copy);
        } else if (index < 11) {
            if (!moveItemStackTo(source, 11, slots.size(), false)) return ItemStack.EMPTY;
        } else if (source.is(ModItems.CASTING_WAND.get())) {
            if (!moveItemStackTo(source, 1, 2, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(source, 2, 11, false)) return ItemStack.EMPTY;
        if (source.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        if (index == 0) slot.onTake(player, source);
        return copy;
    }

    private class InputSlot extends Slot {
        InputSlot(net.minecraft.world.Container container, int slot, int x, int y) { super(container, slot, x, y); }
        @Override public void setChanged() { super.setChanged(); updateResult(); }
    }

    private final class OutputSlot extends Slot {
        private final Player player;
        OutputSlot(Player player, int x, int y) { super(result, 0, x, y); this.player = player; }
        @Override public boolean mayPlace(ItemStack stack) { return false; }
        @Override public boolean mayPickup(Player player) { return hasItem() && canPayVis(); }
        @Override public void onTake(Player player, ItemStack stack) { consumeCraft(player); super.onTake(player, stack); }
    }
}
