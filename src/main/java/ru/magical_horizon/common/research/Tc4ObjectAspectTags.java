package ru.magical_horizon.common.research;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.Tags;
import net.minecraft.world.level.block.state.BlockState;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.api.aspect.BuiltInAspects;

import java.util.LinkedHashMap;
import java.util.Map;








public final class Tc4ObjectAspectTags {
    private static final Map<ResourceLocation, AspectList> TAGS = createTags();

    private Tc4ObjectAspectTags() {
    }

    public static AspectList forItem(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        AspectList result = TAGS.getOrDefault(id, AspectList.empty());

        if (result.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
            result = ObjectAspectTags.forBlock(blockItem.getBlock().defaultBlockState());
        }
        if (result.isEmpty()) {
            if (stack.is(ItemTags.LOGS)) result = AspectList.of(BuiltInAspects.ARBOR, 4);
            else if (stack.is(ItemTags.PLANKS) || stack.is(ItemTags.WOODEN_SLABS)
                    || stack.is(ItemTags.WOODEN_STAIRS) || stack.is(Items.STICK)) {
                result = AspectList.of(BuiltInAspects.ARBOR, 1);
            } else if (stack.is(ItemTags.SAPLINGS)) {
                result = AspectList.builder().add(BuiltInAspects.ARBOR, 1).add(BuiltInAspects.HERBA, 2).build();
            } else if (stack.is(ItemTags.LEAVES)) result = AspectList.of(BuiltInAspects.HERBA, 1);
            else if (stack.is(ItemTags.WOOL)) {
                result = AspectList.builder().add(BuiltInAspects.PANNUS, 4).add(BuiltInAspects.FABRICO, 1).build();
            } else if (stack.is(Tags.Items.DYES)) result = AspectList.of(BuiltInAspects.SENSUS, 1);
        }

        if (stack.getItem() instanceof ArmorItem armor) {
            result = result.plus(AspectList.of(BuiltInAspects.TUTAMEN, armor.getDefense()));
        } else if (stack.getItem() instanceof SwordItem sword) {
            result = result.plus(AspectList.of(BuiltInAspects.TELUM, Math.max(1, Math.round(sword.getDamage()))));
        } else if (stack.getItem() instanceof BowItem) {
            result = result.plus(AspectList.builder()
                    .add(BuiltInAspects.TELUM, 3)
                    .add(BuiltInAspects.VOLATUS, 1)
                    .build());
        } else if (stack.getItem() instanceof PickaxeItem pickaxe) {
            result = result.plus(AspectList.of(BuiltInAspects.PERFODIO, pickaxe.getTier().getLevel() + 1));
        } else if (stack.getItem() instanceof ShearsItem || stack.getItem() instanceof HoeItem) {
            result = result.plus(AspectList.of(BuiltInAspects.METO, harvestLevel(stack)));
        } else if (stack.getItem() instanceof DiggerItem tool) {
            result = result.plus(AspectList.of(BuiltInAspects.INSTRUMENTUM, tool.getTier().getLevel() + 1));
        }
        return result;
    }

    public static AspectList exactForBlock(BlockState state) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return TAGS.getOrDefault(id, AspectList.empty());
    }

    private static int harvestLevel(ItemStack stack) {
        int durability = stack.getMaxDamage();
        if (durability <= 59) return 1;
        if (durability <= 131) return 2;
        if (durability <= 250) return 3;
        return 4;
    }

    private static Map<ResourceLocation, AspectList> createTags() {
        Map<ResourceLocation, AspectList> map = new LinkedHashMap<>();
        put(map, "minecraft:activator_rail", "machina", 2);
        put(map, "minecraft:anvil", "metallum", 64, "fabrico", 2, "instrumentum", 2);
        put(map, "minecraft:apple", "messis", 2, "fames", 1);
        put(map, "minecraft:arrow", "telum", 1);
        put(map, "minecraft:baked_potato", "messis", 1, "fames", 2);
        put(map, "minecraft:beacon", "auram", 2, "praecantatio", 2, "permutatio", 2);
        put(map, "minecraft:bedrock", "vacuos", 16, "perditio", 16, "terra", 16, "tenebrae", 16);
        put(map, "minecraft:beef", "corpus", 4, "victus", 2, "bestia", 1);
        put(map, "minecraft:blaze_rod", "ignis", 4, "praecantatio", 2);
        put(map, "minecraft:bone", "mortuus", 2, "corpus", 1);
        put(map, "minecraft:book", "cognitio", 3);
        put(map, "minecraft:bookshelf", "cognitio", 8);
        put(map, "minecraft:bowl", "vacuos", 1);
        put(map, "minecraft:brewing_stand", "fabrico", 2, "aqua", 2);
        put(map, "minecraft:brick", "terra", 1, "ignis", 1);
        put(map, "minecraft:brown_mushroom", "herba", 1, "tenebrae", 1, "terra", 1);
        put(map, "minecraft:brown_mushroom_block", "herba", 2, "tenebrae", 1, "terra", 1);
        put(map, "minecraft:bucket", "metallum", 8, "vacuos", 1);
        put(map, "minecraft:cactus", "herba", 3, "aqua", 1, "perditio", 1);
        put(map, "minecraft:cake", "aqua", 4, "fames", 4, "victus", 4);
        put(map, "minecraft:carrot", "messis", 1, "fames", 1, "sensus", 1);
        put(map, "minecraft:carrot_on_a_stick", "iter", 4);
        put(map, "minecraft:chainmail_boots", "metallum", 7);
        put(map, "minecraft:chainmail_chestplate", "metallum", 12);
        put(map, "minecraft:chainmail_helmet", "metallum", 8);
        put(map, "minecraft:chainmail_leggings", "metallum", 11);
        put(map, "minecraft:chest", "vacuos", 4);
        put(map, "minecraft:chicken", "corpus", 3, "victus", 2, "bestia", 1);
        put(map, "minecraft:chiseled_sandstone", "praecantatio", 1);
        put(map, "minecraft:chiseled_stone_bricks", "ordo", 1);
        put(map, "minecraft:clay", "terra", 3, "aqua", 3);
        put(map, "minecraft:clay_ball", "aqua", 1, "terra", 1);
        put(map, "minecraft:clock", "machina", 2);
        put(map, "minecraft:coal", "potentia", 2, "ignis", 2);
        put(map, "minecraft:coal_ore", "terra", 1, "potentia", 2, "ignis", 1);
        put(map, "minecraft:cobweb", "vinculum", 2, "pannus", 1);
        put(map, "minecraft:cod", "corpus", 3, "victus", 1, "aqua", 1);
        put(map, "minecraft:cooked_beef", "fabrico", 1, "corpus", 4, "fames", 4);
        put(map, "minecraft:cooked_chicken", "fabrico", 1, "corpus", 4, "fames", 3);
        put(map, "minecraft:cooked_cod", "fabrico", 1, "corpus", 4, "fames", 3);
        put(map, "minecraft:cooked_porkchop", "fabrico", 1, "corpus", 3, "fames", 3);
        put(map, "minecraft:cookie", "fames", 1);
        put(map, "minecraft:cracked_stone_bricks", "perditio", 1);
        put(map, "minecraft:crafting_table", "fabrico", 4);
        put(map, "minecraft:creeper_head", "mortuus", 4, "spiritus", 4, "perditio", 2, "ignis", 2);
        put(map, "minecraft:cut_sandstone", "ordo", 1);
        put(map, "minecraft:dandelion", "herba", 1, "victus", 1, "sensus", 1);
        put(map, "minecraft:daylight_detector", "sensus", 2, "lux", 3, "machina", 3);
        put(map, "minecraft:dead_bush", "herba", 1, "perditio", 1);
        put(map, "minecraft:detector_rail", "machina", 1, "sensus", 1);
        put(map, "minecraft:diamond_horse_armor", "tutamen", 6, "bestia", 2);
        put(map, "minecraft:dirt", "terra", 2);
        put(map, "minecraft:dispenser", "machina", 1, "permutatio", 1, "vacuos", 1);
        put(map, "minecraft:dragon_egg", "alienis", 8, "bestia", 8, "praecantatio", 8);
        put(map, "minecraft:dropper", "machina", 1, "permutatio", 1, "vacuos", 1);
        put(map, "minecraft:egg", "limus", 1, "victus", 1, "bestia", 1);
        put(map, "minecraft:enchanted_golden_apple", "praecantatio", 4, "sano", 8);
        put(map, "minecraft:enchanting_table", "praecantatio", 8, "fabrico", 4);
        put(map, "minecraft:end_portal", "alienis", 4, "iter", 4);
        put(map, "minecraft:end_portal_frame", "alienis", 4, "machina", 4, "iter", 4);
        put(map, "minecraft:end_stone", "terra", 1, "tenebrae", 1);
        put(map, "minecraft:ender_chest", "permutatio", 2, "iter", 2, "vacuos", 4);
        put(map, "minecraft:ender_eye", "sensus", 4);
        put(map, "minecraft:ender_pearl", "alienis", 4, "praecantatio", 2, "iter", 4);
        put(map, "minecraft:farmland", "terra", 1, "meto", 2);
        put(map, "minecraft:feather", "volatus", 2, "aer", 1);
        put(map, "minecraft:oak_fence_gate", "machina", 1, "iter", 1);
        put(map, "minecraft:fire", "ignis", 4);
        put(map, "minecraft:fishing_rod", "aqua", 1, "instrumentum", 1);
        put(map, "minecraft:flint", "terra", 1, "instrumentum", 1);
        put(map, "minecraft:flint_and_steel", "ignis", 4);
        put(map, "minecraft:flower_pot", "vacuos", 1, "herba", 1);
        put(map, "minecraft:furnace", "ignis", 2);
        put(map, "minecraft:furnace", "ignis", 4);
        put(map, "minecraft:ghast_tear", "aqua", 1, "exanimis", 4, "spiritus", 4);
        put(map, "minecraft:glass", "vitreus", 1);
        put(map, "minecraft:glass_bottle", "vacuos", 1);
        put(map, "minecraft:gold_ingot", "metallum", 3, "lucrum", 2);
        put(map, "minecraft:gold_nugget", "metallum", 1);
        put(map, "minecraft:golden_apple", "praecantatio", 2, "sano", 4);
        put(map, "minecraft:golden_carrot", "sensus", 2);
        put(map, "minecraft:golden_horse_armor", "tutamen", 4, "bestia", 2);
        put(map, "minecraft:grass_block", "terra", 1, "herba", 1);
        put(map, "minecraft:gravel", "terra", 2);
        put(map, "minecraft:gunpowder", "ignis", 4, "perditio", 4);
        put(map, "minecraft:heavy_weighted_pressure_plate", "machina", 1, "sensus", 1);
        put(map, "minecraft:hopper", "machina", 1, "permutatio", 1, "vacuos", 1);
        put(map, "minecraft:ice", "gelum", 4);
        put(map, "minecraft:infested_stone", "terra", 2, "bestia", 1, "vinculum", 1);
        put(map, "minecraft:iron_door", "machina", 2, "motus", 1);
        put(map, "minecraft:iron_horse_armor", "tutamen", 2, "bestia", 2);
        put(map, "minecraft:iron_ingot", "metallum", 4);
        put(map, "minecraft:jukebox", "sensus", 4, "machina", 2, "aer", 4);
        put(map, "minecraft:lava", "ignis", 3, "terra", 1);
        put(map, "minecraft:lava_bucket", "ignis", 4, "terra", 1);
        put(map, "minecraft:leather", "pannus", 2, "bestia", 1, "tutamen", 1);
        put(map, "minecraft:lever", "machina", 1);
        put(map, "minecraft:light_weighted_pressure_plate", "machina", 1, "sensus", 1);
        put(map, "minecraft:lily_pad", "herba", 2, "aqua", 1);
        put(map, "minecraft:melon", "messis", 2);
        put(map, "minecraft:melon_seeds", "herba", 1);
        put(map, "minecraft:melon_slice", "fames", 1);
        put(map, "minecraft:milk_bucket", "fames", 2, "sano", 2, "aqua", 2);
        put(map, "minecraft:minecart", "machina", 2, "iter", 4);
        put(map, "minecraft:mossy_cobblestone", "terra", 1, "herba", 1, "praecantatio", 1);
        put(map, "minecraft:mossy_stone_bricks", "herba", 1);
        put(map, "minecraft:mushroom_stew", "fames", 4);
        put(map, "minecraft:music_disc_11", "sensus", 4, "aer", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_13", "sensus", 4, "aer", 4, "aqua", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_blocks", "sensus", 4, "aer", 4, "instrumentum", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_cat", "sensus", 4, "aer", 4, "bestia", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_chirp", "sensus", 4, "aer", 4, "terra", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_far", "sensus", 4, "aer", 4, "alienis", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_mall", "sensus", 4, "aer", 4, "humanus", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_mellohi", "sensus", 4, "aer", 4, "fabrico", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_stal", "sensus", 4, "aer", 4, "tenebrae", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_strad", "sensus", 4, "aer", 4, "machina", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_wait", "sensus", 4, "aer", 4, "vinculum", 4, "lucrum", 4);
        put(map, "minecraft:music_disc_ward", "sensus", 4, "aer", 4, "praecantatio", 4, "lucrum", 4);
        put(map, "minecraft:mycelium", "terra", 1, "herba", 1);
        put(map, "minecraft:name_tag", "cognitio", 2, "bestia", 2);
        put(map, "minecraft:nether_brick", "ignis", 1);
        put(map, "minecraft:nether_bricks", "terra", 2, "ignis", 1);
        put(map, "minecraft:nether_portal", "ignis", 4, "iter", 4);
        put(map, "minecraft:nether_star", "alienis", 8, "praecantatio", 8, "ordo", 8, "lux", 8);
        put(map, "minecraft:nether_wart", "herba", 1, "praecantatio", 1);
        put(map, "minecraft:netherrack", "terra", 2, "ignis", 1);
        put(map, "minecraft:note_block", "sensus", 4, "machina", 1, "aer", 4);
        put(map, "minecraft:oak_boat", "aqua", 4, "iter", 4);
        put(map, "minecraft:oak_button", "machina", 1);
        put(map, "minecraft:oak_door", "machina", 1, "motus", 1);
        put(map, "minecraft:oak_pressure_plate", "machina", 1, "sensus", 1);
        put(map, "minecraft:obsidian", "terra", 2, "ignis", 2, "tenebrae", 1);
        put(map, "minecraft:packed_ice", "gelum", 3, "terra", 1);
        put(map, "minecraft:paper", "cognitio", 1);
        put(map, "minecraft:piston", "machina", 2, "motus", 4);
        put(map, "minecraft:player_head", "mortuus", 4, "spiritus", 4, "humanus", 4);
        put(map, "minecraft:podzol", "terra", 1, "herba", 1);
        put(map, "minecraft:poisonous_potato", "messis", 1, "venenum", 2);
        put(map, "minecraft:poppy", "herba", 1, "victus", 1, "sensus", 1);
        put(map, "minecraft:porkchop", "corpus", 3, "victus", 1, "bestia", 1);
        put(map, "minecraft:potato", "messis", 1, "fames", 1, "terra", 1);
        put(map, "minecraft:potion", "aqua", 1, "vitreus", 1);
        put(map, "minecraft:powered_rail", "machina", 1, "potentia", 1);
        put(map, "minecraft:pumpkin", "messis", 2);
        put(map, "minecraft:pumpkin_seeds", "herba", 1);
        put(map, "minecraft:quartz", "vitreus", 1, "potentia", 1);
        put(map, "minecraft:rail", "metallum", 1, "iter", 1);
        put(map, "minecraft:red_mushroom", "herba", 1, "tenebrae", 1, "ignis", 1);
        put(map, "minecraft:red_mushroom_block", "herba", 2, "tenebrae", 1, "ignis", 1);
        put(map, "minecraft:redstone_ore", "terra", 1, "potentia", 3, "machina", 2);
        put(map, "minecraft:redstone_torch", "machina", 2);
        put(map, "minecraft:rotten_flesh", "humanus", 1, "corpus", 2);
        put(map, "minecraft:saddle", "bestia", 2, "pannus", 3, "iter", 3);
        put(map, "minecraft:sand", "terra", 1, "perditio", 1);
        put(map, "minecraft:grass", "herba", 1, "aer", 1);
        put(map, "minecraft:skeleton_skull", "mortuus", 4, "spiritus", 4, "exanimis", 4);
        put(map, "minecraft:slime_ball", "limus", 2);
        put(map, "minecraft:snowball", "gelum", 1);
        put(map, "minecraft:soul_sand", "terra", 1, "vinculum", 1, "spiritus", 1);
        put(map, "minecraft:spawner", "bestia", 4, "iter", 4, "exanimis", 4, "praecantatio", 4);
        put(map, "minecraft:spider_eye", "sensus", 2, "bestia", 2, "venenum", 2);
        put(map, "minecraft:sticky_piston", "machina", 2, "motus", 4);
        put(map, "minecraft:stone_bricks", "terra", 2);
        put(map, "minecraft:stone_button", "machina", 1);
        put(map, "minecraft:stone_pressure_plate", "machina", 1, "sensus", 1);
        put(map, "minecraft:string", "bestia", 1, "pannus", 1);
        put(map, "minecraft:sugar_cane", "herba", 1, "aqua", 1, "aer", 1);
        put(map, "minecraft:sunflower", "herba", 1, "aer", 1);
        put(map, "minecraft:terracotta", "terra", 4, "ignis", 1);
        put(map, "minecraft:torch", "lux", 1);
        put(map, "minecraft:oak_trapdoor", "motus", 1);
        put(map, "minecraft:tripwire_hook", "sensus", 1, "machina", 1, "vinculum", 1);
        put(map, "minecraft:vine", "herba", 1);
        put(map, "minecraft:water", "aqua", 4);
        put(map, "minecraft:water_bucket", "aqua", 4);
        put(map, "minecraft:wheat", "messis", 2, "fames", 1);
        put(map, "minecraft:wheat_seeds", "herba", 1);
        put(map, "minecraft:white_stained_glass", "vitreus", 1);
        put(map, "minecraft:white_terracotta", "terra", 3, "ignis", 1, "sensus", 1);
        put(map, "minecraft:wither_skeleton_skull", "mortuus", 4, "spiritus", 4, "exanimis", 4, "venenum", 4);
        put(map, "minecraft:zombie_head", "mortuus", 4, "spiritus", 4, "corpus", 4);
        
        put(map, "minecraft:water_bucket", "metallum", 8, "vacuos", 1, "aqua", 4);
        put(map, "minecraft:lava_bucket", "metallum", 8, "vacuos", 1, "ignis", 4, "terra", 1);
        put(map, "minecraft:milk_bucket", "metallum", 8, "vacuos", 1, "fames", 2, "sano", 2, "aqua", 2);

        
        put(map, "minecraft:diamond", "vitreus", 4, "lucrum", 4);
        put(map, "minecraft:diamond_ore", "terra", 1, "lucrum", 3, "vitreus", 3);
        put(map, "minecraft:deepslate_diamond_ore", "terra", 1, "lucrum", 3, "vitreus", 3);
        put(map, "minecraft:emerald", "vitreus", 4, "lucrum", 5);
        put(map, "minecraft:emerald_ore", "terra", 1, "lucrum", 4, "vitreus", 3);
        put(map, "minecraft:deepslate_emerald_ore", "terra", 1, "lucrum", 4, "vitreus", 3);
        put(map, "minecraft:iron_ore", "terra", 1, "metallum", 3);
        put(map, "minecraft:deepslate_iron_ore", "terra", 1, "metallum", 3);
        put(map, "minecraft:raw_iron", "metallum", 3, "perditio", 1);
        put(map, "minecraft:gold_ore", "terra", 1, "metallum", 2, "lucrum", 1);
        put(map, "minecraft:deepslate_gold_ore", "terra", 1, "metallum", 2, "lucrum", 1);
        put(map, "minecraft:raw_gold", "metallum", 2, "perditio", 1, "lucrum", 1);
        put(map, "minecraft:redstone", "potentia", 2, "machina", 1);
        put(map, "minecraft:glowstone_dust", "sensus", 1, "lux", 2);
        put(map, "minecraft:glowstone", "sensus", 3, "lux", 10);
        put(map, "minecraft:copper_ore", "metallum", 2, "terra", 1, "permutatio", 1);
        put(map, "minecraft:deepslate_copper_ore", "metallum", 2, "terra", 1, "permutatio", 1);
        put(map, "minecraft:copper_ingot", "metallum", 3, "permutatio", 1);
        put(map, "minecraft:raw_copper", "metallum", 2, "perditio", 1, "permutatio", 1);

        
        put(map, "magical_horizon:research_table", "arbor", 4, "instrumentum", 1, "cognitio", 4);
        put(map, "magical_horizon:thaumonomicon", "cognitio", 5, "praecantatio", 2, "lucrum", 1);
        put(map, "magical_horizon:thaumometer", "metallum", 12, "lucrum", 8, "sensus", 4, "vitreus", 4, "praecantatio", 2);
        put(map, "magical_horizon:goggles_of_revealing", "sensus", 4);
        put(map, "magical_horizon:scribing_tools", "fabrico", 2, "cognitio", 1);
        put(map, "magical_horizon:research_notes", "cognitio", 3, "praecantatio", 1);
        put(map, "magical_horizon:table", "arbor", 4, "instrumentum", 1);
        put(map, "magical_horizon:arcane_workbench", "arbor", 4, "instrumentum", 1, "fabrico", 4);
        put(map, "magical_horizon:crucible", "metallum", 16, "vacuos", 4, "fabrico", 4, "praecantatio", 4);
        put(map, "magical_horizon:nitor", "ignis", 3, "lux", 3, "potentia", 3);
        put(map, "magical_horizon:arcane_lamp", "metallum", 6, "fabrico", 4, "praecantatio", 4);
        put(map, "magical_horizon:arcane_stone", "terra", 2, "praecantatio", 1);
        put(map, "magical_horizon:lamp_of_growth", "metallum", 6, "fabrico", 4, "praecantatio", 4);
        put(map, "magical_horizon:lamp_of_fertility", "metallum", 6, "fabrico", 4, "praecantatio", 4);
        put(map, "magical_horizon:greatwood_log", "arbor", 3, "praecantatio", 1);
        put(map, "magical_horizon:silverwood_log", "arbor", 3, "praecantatio", 1, "ordo", 1);
        put(map, "magical_horizon:greatwood_leaves", "herba", 1);
        put(map, "magical_horizon:silverwood_leaves", "herba", 1);
        put(map, "magical_horizon:greatwood_sapling", "herba", 2, "arbor", 1, "praecantatio", 1);
        put(map, "magical_horizon:silverwood_sapling", "herba", 2, "arbor", 1, "praecantatio", 1);
        put(map, "magical_horizon:shimmerleaf", "herba", 2, "permutatio", 2, "praecantatio", 2);

        
        put(map, "magical_horizon:cinnabar_ore", "terra", 1, "metallum", 2,
                "permutatio", 2, "venenum", 1);
        put(map, "magical_horizon:amber_bearing_stone", "terra", 1, "vinculum", 3, "vitreus", 2);
        put(map, "magical_horizon:infused_stone_aer", "terra", 1, "aer", 3, "vitreus", 2);
        put(map, "magical_horizon:infused_stone_ignis", "terra", 1, "ignis", 3, "vitreus", 2);
        put(map, "magical_horizon:infused_stone_aqua", "terra", 1, "aqua", 3, "vitreus", 2);
        put(map, "magical_horizon:infused_stone_terra", "terra", 4, "vitreus", 2);
        put(map, "magical_horizon:infused_stone_ordo", "terra", 1, "ordo", 3, "vitreus", 2);
        put(map, "magical_horizon:infused_stone_perditio", "terra", 1, "perditio", 3, "vitreus", 2);
        put(map, "magical_horizon:shard_aer", "praecantatio", 1, "aer", 2, "vitreus", 1);
        put(map, "magical_horizon:shard_ignis", "praecantatio", 1, "ignis", 2, "vitreus", 1);
        put(map, "magical_horizon:shard_aqua", "praecantatio", 1, "aqua", 2, "vitreus", 1);
        put(map, "magical_horizon:shard_terra", "praecantatio", 1, "terra", 2, "vitreus", 1);
        put(map, "magical_horizon:shard_ordo", "praecantatio", 1, "ordo", 2, "vitreus", 1);
        put(map, "magical_horizon:shard_perditio", "praecantatio", 1, "perditio", 2, "vitreus", 1);
        put(map, "magical_horizon:quicksilver", "metallum", 3, "venenum", 1, "permutatio", 2);
        put(map, "magical_horizon:quicksilver_drop", "metallum", 1);
        put(map, "magical_horizon:amber", "vinculum", 2, "vitreus", 2);
        put(map, "magical_horizon:thaumium_nugget", "metallum", 1);
        put(map, "magical_horizon:native_iron_cluster", "ordo", 1, "metallum", 6, "terra", 1);
        put(map, "magical_horizon:native_copper_cluster", "ordo", 1, "metallum", 5,
                "terra", 1, "permutatio", 2);
        put(map, "magical_horizon:native_gold_cluster", "ordo", 1, "metallum", 4,
                "terra", 1, "lucrum", 2);
        put(map, "magical_horizon:native_cinnabar_cluster", "ordo", 1, "metallum", 4,
                "terra", 1, "permutatio", 4, "venenum", 2);

        return Map.copyOf(map);
    }

    private static void put(Map<ResourceLocation, AspectList> map, String objectId, Object... pairs) {
        AspectList.Builder builder = AspectList.builder();
        for (int index = 0; index < pairs.length; index += 2) {
            builder.add(MagicalHorizon.id((String) pairs[index]), (Integer) pairs[index + 1]);
        }
        ResourceLocation id = ResourceLocation.tryParse(objectId);
        if (id != null) map.put(id, builder.build());
    }
}
