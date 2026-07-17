package ru.magical_horizon.common.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.registry.ModItems;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;


public enum Tc4ArmorMaterials implements ArmorMaterial {
    THAUMIUM("thaumium", 25, 25, 2, 6, 5, 2,
            () -> Ingredient.of(ModItems.THAUMIUM_INGOT.get())),
    SPECIAL("special", 25, 25, 1, 3, 2, 1,
            () -> Ingredient.of(net.minecraft.world.item.Items.GOLD_INGOT)),
    VOID("void", 10, 10, 3, 7, 6, 3,
            () -> Ingredient.of(ModItems.VOID_METAL_INGOT.get()));

    private static final Map<ArmorItem.Type, Integer> BASE_DURABILITY = Map.of(
            ArmorItem.Type.HELMET, 11,
            ArmorItem.Type.CHESTPLATE, 16,
            ArmorItem.Type.LEGGINGS, 15,
            ArmorItem.Type.BOOTS, 13
    );

    private final String name;
    private final int durabilityMultiplier;
    private final int enchantability;
    private final EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
    private final LazyLoadedValue<Ingredient> repairIngredient;

    Tc4ArmorMaterials(String name, int durabilityMultiplier, int enchantability,
                      int helmet, int chestplate, int leggings, int boots,
                      Supplier<Ingredient> repairIngredient) {
        this.name = MagicalHorizon.MOD_ID + ":" + name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.enchantability = enchantability;
        defense.put(ArmorItem.Type.HELMET, helmet);
        defense.put(ArmorItem.Type.CHESTPLATE, chestplate);
        defense.put(ArmorItem.Type.LEGGINGS, leggings);
        defense.put(ArmorItem.Type.BOOTS, boots);
        this.repairIngredient = new LazyLoadedValue<>(repairIngredient);
    }

    @Override public int getDurabilityForType(ArmorItem.Type type) { return BASE_DURABILITY.get(type) * durabilityMultiplier; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return defense.get(type); }
    @Override public int getEnchantmentValue() { return enchantability; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_IRON; }
    @Override public Ingredient getRepairIngredient() { return repairIngredient.get(); }
    @Override public String getName() { return name; }
    @Override public float getToughness() { return 0.0F; }
    @Override public float getKnockbackResistance() { return 0.0F; }
}
