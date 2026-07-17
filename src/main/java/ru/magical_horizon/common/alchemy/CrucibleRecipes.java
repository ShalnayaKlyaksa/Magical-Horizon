package ru.magical_horizon.common.alchemy;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.Tags;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.common.registry.ModItems;
import ru.magical_horizon.common.research.PlayerKnowledgeSavedData;

import java.util.ArrayList;
import java.util.List;

public final class CrucibleRecipes {
    private static final List<Recipe> RECIPES = createRecipes();

    private CrucibleRecipes() {}

    @Nullable
    public static Recipe find(ServerPlayer player, ItemStack catalyst, AspectList stored) {
        for (Recipe recipe : RECIPES) {
            if (!recipe.catalyst().test(catalyst) || !contains(stored, recipe.aspects())) continue;
            if (!recipe.research().isEmpty() && !PlayerKnowledgeSavedData.get(player).knowledge(player)
                    .completedResearch().contains(recipe.research())) continue;
            return recipe;
        }
        return null;
    }

    public static boolean contains(AspectList stored, AspectList required) {
        return required.asMap().entrySet().stream().allMatch(entry -> stored.get(entry.getKey()) >= entry.getValue());
    }

    public static List<Recipe> all() { return RECIPES; }

    @Nullable
    public static Recipe findMachine(ItemStack catalyst) {
        return RECIPES.stream().filter(recipe -> recipe.catalyst().test(catalyst)).findFirst().orElse(null);
    }

    public record Recipe(String research, Ingredient catalyst, ItemStack result, AspectList aspects) {}

    private static List<Recipe> createRecipes() {
        List<Recipe> recipes = new ArrayList<>();
        recipes.add(recipe("ALUMENTUM", Ingredient.of(Items.COAL, Items.CHARCOAL), ModItems.ALUMENTUM.get(), 1,
                BuiltInAspects.POTENTIA, 3, BuiltInAspects.IGNIS, 3, BuiltInAspects.PERDITIO, 3));
        recipes.add(recipe("NITOR", Ingredient.of(Items.GLOWSTONE_DUST), ModItems.NITOR.get(), 1,
                BuiltInAspects.POTENTIA, 3, BuiltInAspects.IGNIS, 3, BuiltInAspects.LUX, 3));
        recipes.add(recipe("THAUMIUM", Ingredient.of(Items.IRON_INGOT), ModItems.THAUMIUM_INGOT.get(), 1,
                BuiltInAspects.PRAECANTATIO, 4));
        recipes.add(recipe("TALLOW", Ingredient.of(Items.ROTTEN_FLESH), ModItems.MAGIC_TALLOW.get(), 1,
                BuiltInAspects.PRAECANTATIO, 2));
        recipes.add(recipe("VOIDMETAL", Ingredient.of(Items.NETHER_STAR), ModItems.VOID_SEED.get(), 1,
                BuiltInAspects.TENEBRAE, 8, BuiltInAspects.VACUOS, 8, BuiltInAspects.ALIENIS, 2));
        recipes.add(recipe("VOIDMETAL", Ingredient.of(ModItems.VOID_SEED.get()), ModItems.VOID_METAL_INGOT.get(), 1,
                BuiltInAspects.METALLUM, 8));

        recipes.add(recipe("PUREIRON", Ingredient.of(Tags.Items.ORES_IRON), ModItems.NATIVE_IRON_CLUSTER.get(), 1,
                BuiltInAspects.METALLUM, 1, BuiltInAspects.ORDO, 1));
        recipes.add(recipe("PURECOPPER", Ingredient.of(Tags.Items.ORES_COPPER), ModItems.NATIVE_COPPER_CLUSTER.get(), 1,
                BuiltInAspects.METALLUM, 1, BuiltInAspects.ORDO, 1));
        recipes.add(recipe("PUREGOLD", Ingredient.of(Tags.Items.ORES_GOLD), ModItems.NATIVE_GOLD_CLUSTER.get(), 1,
                BuiltInAspects.METALLUM, 1, BuiltInAspects.ORDO, 1));

        recipes.add(recipe("TRANSIRON", Ingredient.of(Items.IRON_NUGGET), Items.IRON_NUGGET, 3,
                BuiltInAspects.METALLUM, 2));
        recipes.add(recipe("TRANSCOPPER", Ingredient.of(ModItems.COPPER_NUGGET.get()), ModItems.COPPER_NUGGET.get(), 3,
                BuiltInAspects.METALLUM, 2, BuiltInAspects.PERMUTATIO, 1));
        recipes.add(recipe("TRANSGOLD", Ingredient.of(Items.GOLD_NUGGET), Items.GOLD_NUGGET, 3,
                BuiltInAspects.METALLUM, 2, BuiltInAspects.LUCRUM, 1));

        addBalancedShardRecipes(recipes);
        return List.copyOf(recipes);
    }

    private static void addBalancedShardRecipes(List<Recipe> recipes) {
        var aspects = List.of(BuiltInAspects.AER, BuiltInAspects.IGNIS, BuiltInAspects.AQUA,
                BuiltInAspects.TERRA, BuiltInAspects.ORDO, BuiltInAspects.PERDITIO);
        var shards = List.of(ModItems.SHARD_AER.get(), ModItems.SHARD_IGNIS.get(), ModItems.SHARD_AQUA.get(),
                ModItems.SHARD_TERRA.get(), ModItems.SHARD_ORDO.get(), ModItems.SHARD_PERDITIO.get());
        for (int catalyst = 0; catalyst < shards.size(); catalyst++) {
            AspectList.Builder cost = AspectList.builder();
            for (int aspect = 0; aspect < aspects.size(); aspect++) {
                if (aspect != catalyst) cost.add(aspects.get(aspect), 2);
            }
            recipes.add(new Recipe("CRUCIBLE", Ingredient.of(shards.get(catalyst)),
                    new ItemStack(ModItems.BALANCED_SHARD.get()), cost.build()));
        }
    }

    private static Recipe recipe(String research, Ingredient catalyst, net.minecraft.world.level.ItemLike result,
                                 int count, Object... values) {
        AspectList.Builder aspects = AspectList.builder();
        for (int i = 0; i < values.length; i += 2) {
            aspects.add((net.minecraft.resources.ResourceLocation) values[i], (Integer) values[i + 1]);
        }
        return new Recipe(research, catalyst, new ItemStack(result, count), aspects.build());
    }
}
