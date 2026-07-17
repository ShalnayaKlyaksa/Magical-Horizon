package ru.magical_horizon.common.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import ru.magical_horizon.common.registry.ModItems;

import java.util.function.Supplier;

public final class Tc4ToolTiers {
    public static final Tier THAUMIUM = tier(3, 500, 7.0F, 2.5F, 22,
            () -> Ingredient.of(ModItems.THAUMIUM_INGOT.get()));
    public static final Tier ELEMENTAL = tier(3, 1500, 9.0F, 3.0F, 18,
            () -> Ingredient.of(ModItems.THAUMIUM_INGOT.get()));

    private Tc4ToolTiers() {}

    private static Tier tier(int level, int uses, float speed, float damage, int enchantment,
                             Supplier<Ingredient> repair) {
        return new Tier() {
            @Override public int getUses() { return uses; }
            @Override public float getSpeed() { return speed; }
            @Override public float getAttackDamageBonus() { return damage; }
            @Override public int getLevel() { return level; }
            @Override public int getEnchantmentValue() { return enchantment; }
            @Override public Ingredient getRepairIngredient() { return repair.get(); }
            @Override public TagKey<Block> getTag() { return BlockTags.NEEDS_DIAMOND_TOOL; }
        };
    }
}
