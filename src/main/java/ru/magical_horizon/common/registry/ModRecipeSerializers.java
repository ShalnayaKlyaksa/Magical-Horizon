package ru.magical_horizon.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.crafting.WandAssemblyRecipe;
import ru.magical_horizon.common.crafting.ClusterSmeltingRecipe;

public final class ModRecipeSerializers {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, MagicalHorizon.MOD_ID);

    public static final RegistryObject<RecipeSerializer<WandAssemblyRecipe>> WAND_ASSEMBLY =
            SERIALIZERS.register("wand_assembly", () -> new SimpleCraftingRecipeSerializer<>(WandAssemblyRecipe::new));
    public static final RegistryObject<RecipeSerializer<ClusterSmeltingRecipe>> CLUSTER_SMELTING =
            SERIALIZERS.register("cluster_smelting", ClusterSmeltingRecipe.Serializer::new);

    private ModRecipeSerializers() {
    }

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }
}
