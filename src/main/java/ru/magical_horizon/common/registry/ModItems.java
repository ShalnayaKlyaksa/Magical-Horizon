package ru.magical_horizon.common.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.item.ThaumometerItem;
import ru.magical_horizon.common.item.ThaumonomiconItem;
import ru.magical_horizon.common.item.ResearchNotesItem;
import ru.magical_horizon.common.item.ScribingToolsItem;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.common.item.WandCapItem;
import ru.magical_horizon.common.item.WandRodItem;
import ru.magical_horizon.common.item.TableBlockItem;
import ru.magical_horizon.common.item.ArcaneWorkbenchBlockItem;
import ru.magical_horizon.api.wand.WandCapMaterial;
import ru.magical_horizon.api.wand.WandRodMaterial;
import ru.magical_horizon.common.item.EssentiaLabelItem;
import ru.magical_horizon.common.item.EssentiaJarBlockItem;
import ru.magical_horizon.common.item.AspectShardItem;
import ru.magical_horizon.common.item.GogglesOfRevealingItem;
import ru.magical_horizon.common.item.ThaumiumArmorItem;
import ru.magical_horizon.common.item.VoidArmorItem;
import ru.magical_horizon.common.item.Tc4ToolTiers;
import ru.magical_horizon.common.item.ElementalAxeItem;
import ru.magical_horizon.common.item.ElementalPickaxeItem;
import ru.magical_horizon.common.item.ElementalSwordItem;
import ru.magical_horizon.common.item.ElementalShovelItem;
import ru.magical_horizon.common.item.ElementalHoeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.HoeItem;
import ru.magical_horizon.common.item.ArcaneCandleItem;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MagicalHorizon.MOD_ID);

    public static final RegistryObject<Item> THAUMOMETER = ITEMS.register(
            "thaumometer",
            () -> new ThaumometerItem(new Item.Properties().stacksTo(1))
    );
    public static final RegistryObject<Item> THAUMONOMICON = ITEMS.register(
            "thaumonomicon",
            () -> new ThaumonomiconItem(new Item.Properties().stacksTo(1))
    );
    public static final RegistryObject<Item> SCRIBING_TOOLS = ITEMS.register(
            "scribing_tools", () -> new ScribingToolsItem(new Item.Properties())
    );
    public static final RegistryObject<Item> RESEARCH_NOTES = ITEMS.register(
            "research_notes", () -> new ResearchNotesItem(new Item.Properties())
    );
    public static final RegistryObject<Item> TABLE = ITEMS.register(
            "table",
            () -> new TableBlockItem(ModBlocks.TABLE.get(), new Item.Properties(), false)
    );
    public static final RegistryObject<Item> RESEARCH_TABLE = ITEMS.register(
            "research_table",
            () -> new TableBlockItem(ModBlocks.RESEARCH_TABLE.get(), new Item.Properties(), true)
    );
    public static final RegistryObject<Item> AURA_NODE = ITEMS.register(
            "aura_node",
            () -> new BlockItem(ModBlocks.AURA_NODE.get(), new Item.Properties())
    );
    public static final RegistryObject<Item> CASTING_WAND = ITEMS.register(
            "casting_wand", () -> new CastingWandItem(new Item.Properties().stacksTo(1))
    );
    public static final RegistryObject<Item> ARCANE_WORKBENCH = ITEMS.register(
            "arcane_workbench", () -> new ArcaneWorkbenchBlockItem(ModBlocks.ARCANE_WORKBENCH.get(), new Item.Properties())
    );
    public static final RegistryObject<Item> CRUCIBLE = ITEMS.register(
            "crucible", () -> new BlockItem(ModBlocks.CRUCIBLE.get(), new Item.Properties())
    );
    public static final RegistryObject<Item> NITOR = ITEMS.register(
            "nitor", () -> new BlockItem(ModBlocks.NITOR.get(), new Item.Properties())
    );
    public static final RegistryObject<Item> ARCANE_LAMP = block("arcane_lamp", ModBlocks.ARCANE_LAMP);
    public static final RegistryObject<Item> ARCANE_STONE = block("arcane_stone", ModBlocks.ARCANE_STONE);
    public static final RegistryObject<Item> LAMP_OF_GROWTH = block("lamp_of_growth", ModBlocks.LAMP_OF_GROWTH);
    public static final RegistryObject<Item> LAMP_OF_FERTILITY = block("lamp_of_fertility", ModBlocks.LAMP_OF_FERTILITY);
    public static final RegistryObject<Item> ESSENTIA_JAR = ITEMS.register("essentia_jar", () -> new EssentiaJarBlockItem(ModBlocks.ESSENTIA_JAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> ESSENTIA_TUBE = ITEMS.register("essentia_tube", () -> new BlockItem(ModBlocks.ESSENTIA_TUBE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ALEMBIC = ITEMS.register("alembic", () -> new BlockItem(ModBlocks.ALEMBIC.get(), new Item.Properties()));
    public static final RegistryObject<Item> ALCHEMY_FURNACE = ITEMS.register("alchemy_furnace", () -> new BlockItem(ModBlocks.ALCHEMY_FURNACE.get(), new Item.Properties()));
    public static final RegistryObject<Item> THAUMATORIUM = ITEMS.register("thaumatorium", () -> new BlockItem(ModBlocks.THAUMATORIUM.get(), new Item.Properties()));
    public static final RegistryObject<Item> ESSENTIA_LABEL = ITEMS.register("essentia_label", () -> new EssentiaLabelItem(new Item.Properties()));
    public static final RegistryObject<Item> ARCANE_PEDESTAL = ITEMS.register("arcane_pedestal", () -> new BlockItem(ModBlocks.ARCANE_PEDESTAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> INFUSION_PILLAR = ITEMS.register("infusion_pillar", () -> new BlockItem(ModBlocks.INFUSION_PILLAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> INFUSION_PILLAR_CAP = ITEMS.register("infusion_pillar_cap", () -> new BlockItem(ModBlocks.INFUSION_PILLAR_CAP.get(), new Item.Properties()));
    public static final RegistryObject<Item> INFUSION_MATRIX = ITEMS.register("infusion_matrix", () -> new BlockItem(ModBlocks.INFUSION_MATRIX.get(), new Item.Properties()));
    public static final RegistryObject<Item> ARCANE_CANDLE = ITEMS.register("arcane_candle", () -> new ArcaneCandleItem(ModBlocks.ARCANE_CANDLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_CLUSTER = ITEMS.register("crystal_cluster", () -> new BlockItem(ModBlocks.CRYSTAL_CLUSTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> SALIS_MUNDUS = ITEMS.register("salis_mundus", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> INERT_SILVER_CAP = ITEMS.register("inert_silver_cap", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> INERT_THAUMIUM_CAP = ITEMS.register("inert_thaumium_cap", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> CINNABAR_ORE = block("cinnabar_ore", ModBlocks.CINNABAR_ORE);
    public static final RegistryObject<Item> INFUSED_STONE_AER = block("infused_stone_aer", ModBlocks.INFUSED_STONE_AER);
    public static final RegistryObject<Item> INFUSED_STONE_IGNIS = block("infused_stone_ignis", ModBlocks.INFUSED_STONE_IGNIS);
    public static final RegistryObject<Item> INFUSED_STONE_AQUA = block("infused_stone_aqua", ModBlocks.INFUSED_STONE_AQUA);
    public static final RegistryObject<Item> INFUSED_STONE_TERRA = block("infused_stone_terra", ModBlocks.INFUSED_STONE_TERRA);
    public static final RegistryObject<Item> INFUSED_STONE_ORDO = block("infused_stone_ordo", ModBlocks.INFUSED_STONE_ORDO);
    public static final RegistryObject<Item> INFUSED_STONE_PERDITIO = block("infused_stone_perditio", ModBlocks.INFUSED_STONE_PERDITIO);
    public static final RegistryObject<Item> AMBER_BEARING_STONE = block("amber_bearing_stone", ModBlocks.AMBER_BEARING_STONE);
    public static final RegistryObject<Item> GREATWOOD_LOG = block("greatwood_log", ModBlocks.GREATWOOD_LOG);
    public static final RegistryObject<Item> SILVERWOOD_LOG = block("silverwood_log", ModBlocks.SILVERWOOD_LOG);
    public static final RegistryObject<Item> GREATWOOD_LEAVES = block("greatwood_leaves", ModBlocks.GREATWOOD_LEAVES);
    public static final RegistryObject<Item> SILVERWOOD_LEAVES = block("silverwood_leaves", ModBlocks.SILVERWOOD_LEAVES);
    public static final RegistryObject<Item> GREATWOOD_SAPLING = block("greatwood_sapling", ModBlocks.GREATWOOD_SAPLING);
    public static final RegistryObject<Item> SILVERWOOD_SAPLING = block("silverwood_sapling", ModBlocks.SILVERWOOD_SAPLING);
    public static final RegistryObject<Item> GREATWOOD_PLANKS = block("greatwood_planks", ModBlocks.GREATWOOD_PLANKS);
    public static final RegistryObject<Item> SILVERWOOD_PLANKS = block("silverwood_planks", ModBlocks.SILVERWOOD_PLANKS);
    public static final RegistryObject<Item> SHIMMERLEAF = block("shimmerleaf", ModBlocks.SHIMMERLEAF);

    public static final RegistryObject<Item> ALUMENTUM = simple("alumentum");
    public static final RegistryObject<Item> THAUMIUM_INGOT = simple("thaumium_ingot");
    public static final RegistryObject<Item> QUICKSILVER = simple("quicksilver");
    public static final RegistryObject<Item> MAGIC_TALLOW = simple("magic_tallow");
    public static final RegistryObject<Item> AMBER = simple("amber");
    public static final RegistryObject<Item> VOID_METAL_INGOT = simple("void_metal_ingot");
    public static final RegistryObject<Item> VOID_SEED = simple("void_seed");

    public static final RegistryObject<Item> GOGGLES_OF_REVEALING = ITEMS.register("goggles_of_revealing",
            () -> new GogglesOfRevealingItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> THAUMIUM_HELMET = thaumiumArmor("thaumium_helmet", ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> THAUMIUM_CHESTPLATE = thaumiumArmor("thaumium_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> THAUMIUM_LEGGINGS = thaumiumArmor("thaumium_leggings", ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> THAUMIUM_BOOTS = thaumiumArmor("thaumium_boots", ArmorItem.Type.BOOTS);
    public static final RegistryObject<Item> VOID_HELMET = voidArmor("void_helmet", ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> VOID_CHESTPLATE = voidArmor("void_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> VOID_LEGGINGS = voidArmor("void_leggings", ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> VOID_BOOTS = voidArmor("void_boots", ArmorItem.Type.BOOTS);

    public static final RegistryObject<Item> THAUMIUM_AXE = ITEMS.register("thaumium_axe",
            () -> new AxeItem(Tc4ToolTiers.THAUMIUM, 5.0F, -3.0F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> THAUMIUM_PICKAXE = ITEMS.register("thaumium_pickaxe",
            () -> new PickaxeItem(Tc4ToolTiers.THAUMIUM, 1, -2.8F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> THAUMIUM_SWORD = ITEMS.register("thaumium_sword",
            () -> new SwordItem(Tc4ToolTiers.THAUMIUM, 3, -2.4F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> THAUMIUM_SHOVEL = ITEMS.register("thaumium_shovel",
            () -> new ShovelItem(Tc4ToolTiers.THAUMIUM, 1.5F, -3.0F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> THAUMIUM_HOE = ITEMS.register("thaumium_hoe",
            () -> new HoeItem(Tc4ToolTiers.THAUMIUM, -1, -1.0F, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> AXE_OF_THE_STREAM = ITEMS.register("axe_of_the_stream",
            () -> new ElementalAxeItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> PICKAXE_OF_THE_CORE = ITEMS.register("pickaxe_of_the_core",
            () -> new ElementalPickaxeItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SWORD_OF_THE_ZEPHYR = ITEMS.register("sword_of_the_zephyr",
            () -> new ElementalSwordItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SHOVEL_OF_THE_EARTHMOVER = ITEMS.register("shovel_of_the_earthmover",
            () -> new ElementalShovelItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> HOE_OF_GROWTH = ITEMS.register("hoe_of_growth",
            () -> new ElementalHoeItem(new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> SHARD_AER = shard("shard_aer", 0xFFFF7E);
    public static final RegistryObject<Item> SHARD_IGNIS = shard("shard_ignis", 0xFF3C01);
    public static final RegistryObject<Item> SHARD_AQUA = shard("shard_aqua", 0x0090FF);
    public static final RegistryObject<Item> SHARD_TERRA = shard("shard_terra", 0x00A000);
    public static final RegistryObject<Item> SHARD_ORDO = shard("shard_ordo", 0xEEC2FF);
    public static final RegistryObject<Item> SHARD_PERDITIO = shard("shard_perditio", 0x555577);
    public static final RegistryObject<Item> BALANCED_SHARD = simple("balanced_shard");

    public static final RegistryObject<Item> QUICKSILVER_DROP = simple("quicksilver_drop");
    public static final RegistryObject<Item> COPPER_NUGGET = simple("copper_nugget");
    public static final RegistryObject<Item> THAUMIUM_NUGGET = simple("thaumium_nugget");
    public static final RegistryObject<Item> VOID_NUGGET = simple("void_nugget");
    public static final RegistryObject<Item> NATIVE_IRON_CLUSTER = simple("native_iron_cluster");
    public static final RegistryObject<Item> NATIVE_COPPER_CLUSTER = simple("native_copper_cluster");
    public static final RegistryObject<Item> NATIVE_GOLD_CLUSTER = simple("native_gold_cluster");
    public static final RegistryObject<Item> NATIVE_CINNABAR_CLUSTER = simple("native_cinnabar_cluster");

    public static final RegistryObject<Item> WAND_CAP_IRON = cap("wand_cap_iron", WandCapMaterial.IRON);
    public static final RegistryObject<Item> WAND_CAP_GOLD = cap("wand_cap_gold", WandCapMaterial.GOLD);
    public static final RegistryObject<Item> WAND_CAP_COPPER = cap("wand_cap_copper", WandCapMaterial.COPPER);
    public static final RegistryObject<Item> WAND_CAP_SILVER = cap("wand_cap_silver", WandCapMaterial.SILVER);
    public static final RegistryObject<Item> WAND_CAP_THAUMIUM = cap("wand_cap_thaumium", WandCapMaterial.THAUMIUM);
    public static final RegistryObject<Item> WAND_CAP_VOID = cap("wand_cap_void", WandCapMaterial.VOID);

    public static final RegistryObject<Item> WAND_ROD_GREATWOOD = rod("wand_rod_greatwood", WandRodMaterial.GREATWOOD);
    public static final RegistryObject<Item> WAND_ROD_OBSIDIAN = rod("wand_rod_obsidian", WandRodMaterial.OBSIDIAN);
    public static final RegistryObject<Item> WAND_ROD_SILVERWOOD = rod("wand_rod_silverwood", WandRodMaterial.SILVERWOOD);
    public static final RegistryObject<Item> WAND_ROD_ICE = rod("wand_rod_ice", WandRodMaterial.ICE);
    public static final RegistryObject<Item> WAND_ROD_QUARTZ = rod("wand_rod_quartz", WandRodMaterial.QUARTZ);
    public static final RegistryObject<Item> WAND_ROD_REED = rod("wand_rod_reed", WandRodMaterial.REED);
    public static final RegistryObject<Item> WAND_ROD_BLAZE = rod("wand_rod_blaze", WandRodMaterial.BLAZE);
    public static final RegistryObject<Item> WAND_ROD_BONE = rod("wand_rod_bone", WandRodMaterial.BONE);

    private ModItems() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }

    private static RegistryObject<Item> cap(String name, WandCapMaterial material) {
        return ITEMS.register(name, () -> new WandCapItem(material, new Item.Properties()));
    }

    private static RegistryObject<Item> rod(String name, WandRodMaterial material) {
        return ITEMS.register(name, () -> new WandRodItem(material, new Item.Properties()));
    }

    private static RegistryObject<Item> simple(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> shard(String name, int color) {
        return ITEMS.register(name, () -> new AspectShardItem(new Item.Properties(), color));
    }

    private static RegistryObject<Item> thaumiumArmor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ThaumiumArmorItem(type,
                new Item.Properties().rarity(Rarity.UNCOMMON)));
    }

    private static RegistryObject<Item> voidArmor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new VoidArmorItem(type,
                new Item.Properties().rarity(Rarity.UNCOMMON)));
    }

    private static RegistryObject<Item> block(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
