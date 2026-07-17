package ru.magical_horizon.common.infusion;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.api.wand.WandCapMaterial;
import ru.magical_horizon.common.registry.ModItems;
import ru.magical_horizon.common.research.PlayerKnowledgeSavedData;

import java.util.ArrayList;
import java.util.List;


public final class InfusionRecipes {
    private InfusionRecipes() {}

    public static List<InfusionRecipe> all() {
        return List.of(
                cap("CAP_silver", ModItems.INERT_SILVER_CAP.get().getDefaultInstance(),
                        ModItems.WAND_CAP_SILVER.get().getDefaultInstance(), WandCapMaterial.SILVER, 4, 2),
                cap("CAP_thaumium", ModItems.INERT_THAUMIUM_CAP.get().getDefaultInstance(),
                        ModItems.WAND_CAP_THAUMIUM.get().getDefaultInstance(), WandCapMaterial.THAUMIUM, 5, 3),
                infusion("ELEMENTALAXE", ModItems.THAUMIUM_AXE.get().getDefaultInstance(),
                        ModItems.AXE_OF_THE_STREAM.get().getDefaultInstance(), 1,
                        AspectList.builder().add(BuiltInAspects.AQUA, 16).add(BuiltInAspects.ARBOR, 8).build(),
                        ModItems.SHARD_AQUA.get(), ModItems.SHARD_AQUA.get(), Items.IRON_INGOT, ModItems.GREATWOOD_LOG.get()),
                infusion("ELEMENTALPICK", ModItems.THAUMIUM_PICKAXE.get().getDefaultInstance(),
                        ModItems.PICKAXE_OF_THE_CORE.get().getDefaultInstance(), 1,
                        AspectList.builder().add(BuiltInAspects.IGNIS, 8).add(BuiltInAspects.PERFODIO, 8)
                                .add(BuiltInAspects.SENSUS, 8).build(),
                        ModItems.SHARD_IGNIS.get(), ModItems.SHARD_IGNIS.get(), Items.IRON_INGOT, ModItems.GREATWOOD_LOG.get()),
                infusion("ELEMENTALSWORD", ModItems.THAUMIUM_SWORD.get().getDefaultInstance(),
                        ModItems.SWORD_OF_THE_ZEPHYR.get().getDefaultInstance(), 1,
                        AspectList.builder().add(BuiltInAspects.AER, 8).add(BuiltInAspects.MOTUS, 8)
                                .add(BuiltInAspects.POTENTIA, 8).build(),
                        ModItems.SHARD_AER.get(), ModItems.SHARD_AER.get(), Items.IRON_INGOT, ModItems.GREATWOOD_LOG.get()),
                infusion("ELEMENTALSHOVEL", ModItems.THAUMIUM_SHOVEL.get().getDefaultInstance(),
                        ModItems.SHOVEL_OF_THE_EARTHMOVER.get().getDefaultInstance(), 1,
                        AspectList.builder().add(BuiltInAspects.TERRA, 16).add(BuiltInAspects.FABRICO, 8).build(),
                        ModItems.SHARD_TERRA.get(), ModItems.SHARD_TERRA.get(), Items.IRON_INGOT, ModItems.GREATWOOD_LOG.get()),
                infusion("ELEMENTALHOE", ModItems.THAUMIUM_HOE.get().getDefaultInstance(),
                        ModItems.HOE_OF_GROWTH.get().getDefaultInstance(), 1,
                        AspectList.builder().add(BuiltInAspects.MESSIS, 8).add(BuiltInAspects.HERBA, 8)
                                .add(BuiltInAspects.TERRA, 8).build(),
                        ModItems.SHARD_ORDO.get(), ModItems.SHARD_PERDITIO.get(), Items.IRON_INGOT, ModItems.GREATWOOD_LOG.get()),
                infusion("LAMPGROWTH", ModItems.ARCANE_LAMP.get().getDefaultInstance(),
                        ModItems.LAMP_OF_GROWTH.get().getDefaultInstance(), 4,
                        AspectList.builder().add(BuiltInAspects.HERBA, 16).add(BuiltInAspects.LUX, 8)
                                .add(BuiltInAspects.VICTUS, 16).build(),
                        Items.GOLD_INGOT, Items.BONE_MEAL, ModItems.SHARD_TERRA.get(),
                        Items.GOLD_INGOT, Items.BONE_MEAL, ModItems.SHARD_TERRA.get()),
                infusion("LAMPFERTILITY", ModItems.ARCANE_LAMP.get().getDefaultInstance(),
                        ModItems.LAMP_OF_FERTILITY.get().getDefaultInstance(), 4,
                        AspectList.builder().add(BuiltInAspects.BESTIA, 16).add(BuiltInAspects.VICTUS, 16)
                                .add(BuiltInAspects.LUX, 8).build(),
                        Items.GOLD_INGOT, Items.WHEAT, ModItems.SHARD_IGNIS.get(),
                        Items.GOLD_INGOT, Items.CARROT, ModItems.SHARD_IGNIS.get())
        );
    }

    private static InfusionRecipe infusion(String research, ItemStack central, ItemStack output, int instability,
                                           AspectList aspects, net.minecraft.world.level.ItemLike... components) {
        return new InfusionRecipe(research, output, instability, aspects, Ingredient.of(central),
                java.util.Arrays.stream(components).map(Ingredient::of).toList());
    }

    private static InfusionRecipe cap(String research, ItemStack central, ItemStack output,
                                      WandCapMaterial material, int instability, int salisCount) {
        AspectList aspects = AspectList.builder()
                .add(BuiltInAspects.POTENTIA, material.craftCost() * 2)
                .add(BuiltInAspects.AURAM, material.craftCost()).build();
        List<Ingredient> components = new ArrayList<>();
        for (int i = 0; i < salisCount; i++) components.add(Ingredient.of(ModItems.SALIS_MUNDUS.get()));
        return new InfusionRecipe(research, output, instability, aspects,
                Ingredient.of(central), components);
    }

    public static InfusionRecipe find(ServerPlayer player, ItemStack central, List<ItemStack> supplied) {
        for (InfusionRecipe recipe : all()) {
            if (!recipe.central().test(central)) continue;
            if (!recipe.research().isEmpty() && !PlayerKnowledgeSavedData.get(player).knowledge(player)
                    .completedResearch().contains(recipe.research())) continue;
            List<ItemStack> remaining = supplied.stream().map(ItemStack::copy).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
            boolean matched = true;
            for (Ingredient ingredient : recipe.components()) {
                int index = -1;
                for (int i = 0; i < remaining.size(); i++) if (ingredient.test(remaining.get(i))) { index = i; break; }
                if (index < 0) { matched = false; break; }
                remaining.remove(index);
            }
            if (matched && remaining.isEmpty()) return recipe;
        }
        return null;
    }
}
