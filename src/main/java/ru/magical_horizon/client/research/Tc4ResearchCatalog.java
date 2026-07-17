package ru.magical_horizon.client.research;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.registry.ModItems;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.api.wand.WandCapMaterial;
import ru.magical_horizon.api.wand.WandRodMaterial;
import ru.magical_horizon.api.aspect.BuiltInAspects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class Tc4ResearchCatalog {
    private static final Map<String, Category> CATEGORIES = new LinkedHashMap<>();
    private static final Map<String, ResearchData> RESEARCH_DATA = new LinkedHashMap<>();

    static {
        Category basics = category("BASICS", "category_basics.png", "gui_researchback.png");
        texture(basics, "ASPECTS", 0, 0, "r_aspects.png", Frame.ROUND, true, false, List.of(), pages("ASPECTS", 1, 3));
        texture(basics, "PECH", -4, -4, "r_pech.png", Frame.ROUND, true, false, List.of(), pages("PECH", 1, 2));
        texture(basics, "NODES", -2, 0, "r_nodes.png", Frame.ROUND, true, false, List.of(), pages("NODES", 1, 3));
        texture(basics, "WARP", 0, 2, "r_warp.png", Frame.ROUND, true, false, List.of(), pages("WARP", 1, 3));
        item(basics, "RESEARCH", 2, 0, () -> new ItemStack(ModItems.SCRIBING_TOOLS.get()), Frame.ROUND, true, false, List.of(), pages("RESEARCH", 1, 16));
        item(basics, "KNOWFRAG", 3, -2, () -> new ItemStack(Items.PAPER), Frame.ROUND, true, false, List.of("RESEARCH"), pages("KNOWFRAG", 1, 2));
        item(basics, "THAUMONOMICON", 1, -2, () -> new ItemStack(ModItems.THAUMONOMICON.get()), Frame.ROUND, true, false, List.of("RESEARCH"), pages("THAUMONOMICON", 1, 1));
        item(basics, "ORE", -2, -2, () -> new ItemStack(Items.DIAMOND_ORE), Frame.ROUND, true, false, List.of(), pages("ORE", 1, 5));
        item(basics, "PLANTS", -2, -4, () -> new ItemStack(Items.OAK_SAPLING), Frame.ROUND, true, false, List.of(), pages("PLANTS", 1, 8));
        texture(basics, "ENCHANT", -4, -2, "r_enchant.png", Frame.ROUND, true, false, List.of(), pages("ENCHANT", 1, 2));
        texture(basics, "NODETAPPER1", -4, 1, "r_nodetap1.png", Frame.ROUND, false, false, List.of("NODES"), pages("NODETAPPER1", 1, 2));
        texture(basics, "NODEPRESERVE", -6, 2, "r_nodepreserve.png", Frame.ROUND, false, false,
                List.of("NODETAPPER1"), List.of("tc.research_page.NODEPRESERVE"));
        item(basics, "NODEJAR", -7, 4, () -> new ItemStack(Items.GLASS), Frame.NORMAL, false, false, List.of("NODEPRESERVE"), pages("NODEJAR", 1, 3));
        texture(basics, "NODETAPPER2", -3, 3, "r_nodetap2.png", Frame.ROUND, false, true, List.of("NODETAPPER1"), pages("NODETAPPER2", 1, 2));
        texture(basics, "RESEARCHER1", 4, 1, "r_researcher1.png", Frame.ROUND, false, false, List.of("RESEARCH"), pages("RESEARCHER1", 1, 2));
        item(basics, "DECONSTRUCTOR", 6, 2, () -> new ItemStack(ModItems.TABLE.get()), Frame.ROUND, false, false, List.of("RESEARCHER1"), pages("DECONSTRUCTOR", 1, 2));
        texture(basics, "RESEARCHER2", 3, 3, "r_researcher2.png", Frame.ROUND, false, true, List.of("RESEARCHER1"), pages("RESEARCHER2", 1, 2));
        texture(basics, "RESEARCHDUPE", 4, 5, "r_resdupe.png", Frame.ROUND, false, false, List.of("RESEARCHER2"), pages("RESEARCHDUPE", 1, 2));
        item(basics, "CRIMSON", 0, 4, () -> new ItemStack(Items.WRITABLE_BOOK), Frame.HIDDEN, false, true, List.of(), pages("CRIMSON", 1, 1));

        Category thaumaturgy = category("THAUMATURGY", "r_thaumaturgy.png", "gui_researchback.png");
        item(thaumaturgy, "BASICTHAUMATURGY", 0, 0,
                () -> CastingWandItem.create(WandRodMaterial.WOOD, WandCapMaterial.IRON),
                Frame.ROUND, true, false, List.of(), pages("BASICTHAUMATURGY", 1, 5));
        item(thaumaturgy, "CAP_gold", 3, 2, () -> new ItemStack(ModItems.WAND_CAP_GOLD.get()), Frame.NORMAL, false, false,
                List.of("BASICTHAUMATURGY"), pages("CAP_gold", 1, 1));
        item(thaumaturgy, "CAP_copper", 2, 0, () -> new ItemStack(ModItems.WAND_CAP_COPPER.get()), Frame.NORMAL, false, false,
                List.of("BASICTHAUMATURGY"), pages("CAP_copper", 1, 1));
        item(thaumaturgy, "CAP_thaumium", 5, 4, () -> new ItemStack(ModItems.WAND_CAP_THAUMIUM.get()), Frame.NORMAL, false, false,
                List.of("CAP_gold", "THAUMIUM", "INFUSION"), pages("CAP_thaumium", 1, 1));
        itemConcealed(thaumaturgy, "CAP_silver", 5, 1, () -> new ItemStack(ModItems.WAND_CAP_SILVER.get()), Frame.NORMAL, false, false,
                List.of("CAP_gold", "INFUSION"), pages("CAP_silver", 1, 1));
        item(thaumaturgy, "ROD_greatwood", -5, 2, () -> new ItemStack(ModItems.WAND_ROD_GREATWOOD.get()), Frame.NORMAL, false, false,
                List.of("BASICTHAUMATURGY"), pages("ROD_greatwood", 1, 1));
        itemConcealed(thaumaturgy, "ROD_reed", -5, -1, () -> new ItemStack(ModItems.WAND_ROD_REED.get()), Frame.NORMAL, false, false,
                List.of("ROD_greatwood", "INFUSION"), pages("ROD_reed", 1, 1));
        itemConcealed(thaumaturgy, "ROD_blaze", -7, 0, () -> new ItemStack(ModItems.WAND_ROD_BLAZE.get()), Frame.NORMAL, false, false,
                List.of("ROD_greatwood", "INFUSION"), pages("ROD_blaze", 1, 1));
        itemConcealed(thaumaturgy, "ROD_obsidian", -8, 2, () -> new ItemStack(ModItems.WAND_ROD_OBSIDIAN.get()), Frame.NORMAL, false, false,
                List.of("ROD_greatwood", "INFUSION"), pages("ROD_obsidian", 1, 1));
        itemConcealed(thaumaturgy, "ROD_ice", -7, 4, () -> new ItemStack(ModItems.WAND_ROD_ICE.get()), Frame.NORMAL, false, false,
                List.of("ROD_greatwood", "INFUSION"), pages("ROD_ice", 1, 1));
        itemConcealed(thaumaturgy, "ROD_quartz", -5, 5, () -> new ItemStack(ModItems.WAND_ROD_QUARTZ.get()), Frame.NORMAL, false, false,
                List.of("ROD_greatwood", "INFUSION"), pages("ROD_quartz", 1, 1));
        itemConcealed(thaumaturgy, "ROD_bone", -3, 0, () -> new ItemStack(ModItems.WAND_ROD_BONE.get()), Frame.NORMAL, false, false,
                List.of("ROD_greatwood", "INFUSION"), pages("ROD_bone", 1, 1));
        item(thaumaturgy, "ROD_silverwood", -2, 5, () -> new ItemStack(ModItems.WAND_ROD_SILVERWOOD.get()), Frame.NORMAL, false, false,
                List.of("ROD_greatwood", "INFUSION"), pages("ROD_silverwood", 1, 1));

        Category alchemy = category("ALCHEMY", "r_crucible.png", "gui_researchback.png");
        item(alchemy, "PHIAL", 0, -2, () -> new ItemStack(Items.GLASS_BOTTLE), Frame.ROUND, true, false, List.of(), pages("PHIAL", 1, 2));
        item(alchemy, "CRUCIBLE", 0, 0, () -> new ItemStack(Items.CAULDRON), Frame.NORMAL, true, false, List.of(), pages("CRUCIBLE", 1, 6));
        item(alchemy, "NITOR", 2, -1, () -> new ItemStack(ModItems.NITOR.get()), Frame.NORMAL, false, false,
                List.of("CRUCIBLE"), pages("NITOR", 1, 1));
        itemConcealed(alchemy, "THAUMIUM", -1, 3, () -> new ItemStack(ModItems.THAUMIUM_INGOT.get()), Frame.HIDDEN,
                false, false, List.of("CRUCIBLE"), pages("THAUMIUM", 1, 1));
        item(alchemy, "DISTILESSENTIA", 5, -1, () -> new ItemStack(ModItems.ALEMBIC.get()), Frame.NORMAL, false, false,
                List.of("NITOR"), pages("DISTILESSENTIA", 1, 2));
        item(alchemy, "JARLABEL", 4, -3, () -> new ItemStack(ModItems.ESSENTIA_JAR.get()), Frame.ROUND, true, false,
                List.of("DISTILESSENTIA"), pages("JARLABEL", 1, 3));
        item(alchemy, "TUBES", 7, 0, () -> new ItemStack(ModItems.ESSENTIA_TUBE.get()), Frame.NORMAL, false, false,
                List.of("JARLABEL"), pages("TUBES", 1, 4));
        itemConcealed(alchemy, "THAUMATORIUM", 10, -2, () -> new ItemStack(ModItems.THAUMATORIUM.get()), Frame.HIDDEN, false, false,
                List.of("TUBES"), pages("THAUMATORIUM", 1, 3));

        Category artifice = category("ARTIFICE", "r_artifice.png", "gui_researchback.png");
        item(artifice, "BASICARTIFACE", 0, 1, () -> new ItemStack(Items.CRAFTING_TABLE), Frame.ROUND, true, false, List.of(), pages("BASICARTIFACE", 1, 3));
        item(artifice, "ARCANESTONE", 5, -2, () -> new ItemStack(Items.STONE_BRICKS), Frame.ROUND, true, false, List.of(), pages("ARCANESTONE", 1, 3));
        item(artifice, "GRATE", 2, -1, () -> new ItemStack(Items.IRON_BARS), Frame.ROUND, true, false, List.of(), pages("GRATE", 1, 2));
        item(artifice, "TABLE", 0, -1, () -> new ItemStack(ModItems.TABLE.get()), Frame.ROUND, true, false, List.of(), pages("TABLE", 1, 2));
        item(artifice, "ARCTABLE", -1, -3, () -> new ItemStack(Items.CRAFTING_TABLE), Frame.ROUND, true, false, List.of("TABLE"), pages("ARCTABLE", 1, 2));
        item(artifice, "RESTABLE", 1, -3, () -> new ItemStack(ModItems.RESEARCH_TABLE.get()), Frame.ROUND, true, false, List.of("TABLE"), pages("RESTABLE", 1, 2));
        itemConcealed(artifice, "GOGGLES", 4, 1, () -> new ItemStack(ModItems.GOGGLES_OF_REVEALING.get()), Frame.NORMAL,
                false, false, List.of("THAUMOMETER"), pages("GOGGLES", 1, 1));
        itemConcealed(artifice, "INFUSION", -4, 5, () -> new ItemStack(ModItems.INFUSION_MATRIX.get()), Frame.NORMAL,
                false, false, List.of("DISTILESSENTIA"), pages("INFUSION", 1, 5));
        item(artifice, "ARCANELAMP", -3, 1, () -> new ItemStack(ModItems.ARCANE_LAMP.get()), Frame.ROUND,
                false, false, List.of("NITOR"), pages("ARCANELAMP", 1, 2));
        itemConcealed(artifice, "LAMPGROWTH", -4, 3, () -> new ItemStack(ModItems.LAMP_OF_GROWTH.get()), Frame.HIDDEN,
                false, false, List.of("ARCANELAMP", "INFUSION"), pages("LAMPGROWTH", 1, 1));
        itemConcealed(artifice, "LAMPFERTILITY", -2, 3, () -> new ItemStack(ModItems.LAMP_OF_FERTILITY.get()), Frame.HIDDEN,
                false, false, List.of("ARCANELAMP", "INFUSION"), pages("LAMPFERTILITY", 1, 1));
        itemConcealed(artifice, "ELEMENTALPICK", -7, 3, () -> new ItemStack(ModItems.PICKAXE_OF_THE_CORE.get()), Frame.NORMAL,
                false, false, List.of("THAUMIUM", "INFUSION"), pages("ELEMENTALPICK", 1, 2));
        itemConcealed(artifice, "ELEMENTALAXE", -7, 4, () -> new ItemStack(ModItems.AXE_OF_THE_STREAM.get()), Frame.NORMAL,
                false, false, List.of("THAUMIUM", "INFUSION"), pages("ELEMENTALAXE", 1, 2));
        itemConcealed(artifice, "ELEMENTALSWORD", -7, 5, () -> new ItemStack(ModItems.SWORD_OF_THE_ZEPHYR.get()), Frame.NORMAL,
                false, false, List.of("THAUMIUM", "INFUSION"), pages("ELEMENTALSWORD", 1, 1));
        itemConcealed(artifice, "ELEMENTALSHOVEL", -7, 6, () -> new ItemStack(ModItems.SHOVEL_OF_THE_EARTHMOVER.get()), Frame.NORMAL,
                false, false, List.of("THAUMIUM", "INFUSION"), pages("ELEMENTALSHOVEL", 1, 2));
        itemConcealed(artifice, "ELEMENTALHOE", -7, 7, () -> new ItemStack(ModItems.HOE_OF_GROWTH.get()), Frame.NORMAL,
                false, false, List.of("THAUMIUM", "INFUSION"), pages("ELEMENTALHOE", 1, 1));

        Category golemancy = category("GOLEMANCY", "r_golemancy.png", "gui_researchback.png");
        item(golemancy, "HUNGRYCHEST", -1, 0, () -> new ItemStack(Items.CHEST), Frame.NORMAL,
                false, false, List.of(), pages("HUNGRYCHEST", 1, 1));
        item(golemancy, "GOLEMSTRAW", 0, 2, () -> new ItemStack(Items.HAY_BLOCK), Frame.NORMAL, false, false, List.of("HUNGRYCHEST"), pages("GOLEMSTRAW", 1, 3));
        item(golemancy, "GOLEMBELL", 3, 0, () -> new ItemStack(Items.BELL), Frame.NORMAL, false, false, List.of("GOLEMSTRAW"), pages("GOLEMBELL", 1, 2));
        item(golemancy, "GOLEMWOOD", 2, 4, () -> new ItemStack(Items.OAK_PLANKS), Frame.NORMAL, false, false, List.of("GOLEMSTRAW"), pages("GOLEMWOOD", 1, 1));

        Category eldritch = category("ELDRITCH", "r_eldritch.png", "gui_researchbackeldritch.png");
        texture(eldritch, "ELDRITCHMINOR", 1, 0, "r_eldritchminor.png", Frame.HIDDEN, false, true, List.of(), pages("ELDRITCHMINOR", 1, 1));
        texture(eldritch, "ELDRITCHMAJOR", -1, 0, "r_eldritchmajor.png", Frame.HIDDEN, false, true, List.of(), pages("ELDRITCHMAJOR", 1, 2));
        item(eldritch, "VOIDMETAL", 2, -2, () -> new ItemStack(ModItems.VOID_METAL_INGOT.get()), Frame.NORMAL,
                false, false, List.of("THAUMIUM", "ELDRITCHMINOR"), pages("VOIDMETAL", 1, 2));
        itemConcealed(eldritch, "CAP_void", 5, -1, () -> new ItemStack(ModItems.WAND_CAP_VOID.get()), Frame.NORMAL,
                false, false, List.of("CAP_thaumium", "VOIDMETAL"), pages("CAP_void", 1, 1));

        research("NODETAPPER1", 2, costs(BuiltInAspects.AURAM, 3, BuiltInAspects.PRAECANTATIO, 3,
                BuiltInAspects.MOTUS, 3, BuiltInAspects.PERMUTATIO, 3));
        research("NODEPRESERVE", 2, costs(BuiltInAspects.AURAM, 3, BuiltInAspects.LUCRUM, 3,
                BuiltInAspects.SENSUS, 3));
        research("NODEJAR", 3, costs(BuiltInAspects.AURAM, 6, BuiltInAspects.LUCRUM, 3,
                BuiltInAspects.PERMUTATIO, 3, BuiltInAspects.MOTUS, 3));
        research("NODETAPPER2", 2, costs(BuiltInAspects.AURAM, 6, BuiltInAspects.PRAECANTATIO, 3,
                BuiltInAspects.MOTUS, 3, BuiltInAspects.PERMUTATIO, 3));
        research("RESEARCHER1", 1, costs(BuiltInAspects.COGNITIO, 3, BuiltInAspects.SENSUS, 3,
                BuiltInAspects.ORDO, 3));
        research("DECONSTRUCTOR", 1, costs(BuiltInAspects.COGNITIO, 3, BuiltInAspects.FABRICO, 3,
                BuiltInAspects.PERDITIO, 3));
        research("RESEARCHER2", 2, costs(BuiltInAspects.COGNITIO, 6, BuiltInAspects.ORDO, 3,
                BuiltInAspects.SENSUS, 3, BuiltInAspects.PRAECANTATIO, 3));
        research("RESEARCHDUPE", 3, costs(BuiltInAspects.COGNITIO, 6, BuiltInAspects.PERMUTATIO, 3,
                BuiltInAspects.SENSUS, 3, BuiltInAspects.LUCRUM, 3, BuiltInAspects.FABRICO, 3));

        research("CAP_gold", 1, costs(BuiltInAspects.METALLUM, 3, BuiltInAspects.LUCRUM, 3,
                BuiltInAspects.INSTRUMENTUM, 3));
        research("GOGGLES", 1, costs(BuiltInAspects.SENSUS, 3, BuiltInAspects.AURAM, 3,
                BuiltInAspects.PRAECANTATIO, 3));
        research("THAUMIUM", 1, costs(BuiltInAspects.METALLUM, 3, BuiltInAspects.PRAECANTATIO, 3));
        research("VOIDMETAL", 2, costs(BuiltInAspects.METALLUM, 3, BuiltInAspects.ALIENIS, 3,
                BuiltInAspects.TENEBRAE, 3, BuiltInAspects.VACUOS, 5));
        research("CAP_copper", 1, costs(BuiltInAspects.METALLUM, 3, BuiltInAspects.PERMUTATIO, 3,
                BuiltInAspects.INSTRUMENTUM, 3));
        research("CAP_silver", 1, costs(BuiltInAspects.METALLUM, 3, BuiltInAspects.LUCRUM, 3,
                BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.AURAM, 3));
        research("CAP_thaumium", 2, costs(BuiltInAspects.METALLUM, 6, BuiltInAspects.PRAECANTATIO, 6,
                BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.AURAM, 3));
        research("CAP_void", 3, costs(BuiltInAspects.VACUOS, 5, BuiltInAspects.ALIENIS, 5,
                BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.PRAECANTATIO, 3, BuiltInAspects.AURAM, 3));
        research("ROD_greatwood", 1, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.ARBOR, 6,
                BuiltInAspects.PRAECANTATIO, 3));
        research("ROD_reed", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.AER, 6,
                BuiltInAspects.HERBA, 3, BuiltInAspects.PRAECANTATIO, 3));
        research("ROD_blaze", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.IGNIS, 6,
                BuiltInAspects.POTENTIA, 3, BuiltInAspects.PRAECANTATIO, 3));
        research("ROD_obsidian", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.TERRA, 6,
                BuiltInAspects.IGNIS, 3, BuiltInAspects.PRAECANTATIO, 3));
        research("ROD_ice", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.GELUM, 6,
                BuiltInAspects.AQUA, 3, BuiltInAspects.PRAECANTATIO, 3));
        research("ROD_quartz", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.ORDO, 6,
                BuiltInAspects.VITREUS, 3, BuiltInAspects.PRAECANTATIO, 3));
        research("ROD_bone", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.PERDITIO, 6,
                BuiltInAspects.EXANIMIS, 3, BuiltInAspects.PRAECANTATIO, 3));
        research("ROD_silverwood", 3, costs(BuiltInAspects.INSTRUMENTUM, 6, BuiltInAspects.ARBOR, 6,
                BuiltInAspects.PRAECANTATIO, 9));
        research("GOLEMSTRAW", 2, costs(BuiltInAspects.SPIRITUS, 3, BuiltInAspects.MOTUS, 3,
                BuiltInAspects.MESSIS, 3, BuiltInAspects.PERMUTATIO, 3), List.of("GOLEMBELL"));
        research("HUNGRYCHEST", 1, costs(BuiltInAspects.FAMES, 3, BuiltInAspects.VACUOS, 3));
        research("NITOR", 1, costs(BuiltInAspects.LUX, 3, BuiltInAspects.IGNIS, 1));
        research("DISTILESSENTIA", 1, costs(BuiltInAspects.PRAECANTATIO, 3, BuiltInAspects.AQUA, 3,
                BuiltInAspects.LIMUS, 3), List.of("JARLABEL"));
        research("TUBES", 1, costs(BuiltInAspects.AQUA, 3, BuiltInAspects.PRAECANTATIO, 3,
                BuiltInAspects.PERMUTATIO, 3));
        research("THAUMATORIUM", 3, costs(BuiltInAspects.AQUA, 3, BuiltInAspects.PRAECANTATIO, 6,
                BuiltInAspects.PERMUTATIO, 3, BuiltInAspects.FABRICO, 3));
        research("INFUSION", 2, costs(BuiltInAspects.PRAECANTATIO, 6, BuiltInAspects.MACHINA, 3,
                BuiltInAspects.FABRICO, 6));
        research("LAMPGROWTH", 2, costs(BuiltInAspects.LUX, 3, BuiltInAspects.HERBA, 6,
                BuiltInAspects.VICTUS, 3, BuiltInAspects.MESSIS, 3));
        research("LAMPFERTILITY", 2, costs(BuiltInAspects.BESTIA, 6, BuiltInAspects.VICTUS, 6,
                BuiltInAspects.LUX, 3));
        research("ELEMENTALAXE", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.AQUA, 3,
                BuiltInAspects.MOTUS, 3));
        research("ELEMENTALPICK", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.IGNIS, 3,
                BuiltInAspects.SENSUS, 3));
        research("ELEMENTALSWORD", 2, costs(BuiltInAspects.TELUM, 3, BuiltInAspects.AER, 3,
                BuiltInAspects.POTENTIA, 3));
        research("ELEMENTALSHOVEL", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.TERRA, 3,
                BuiltInAspects.FABRICO, 3));
        research("ELEMENTALHOE", 2, costs(BuiltInAspects.INSTRUMENTUM, 3, BuiltInAspects.VICTUS, 3,
                BuiltInAspects.MESSIS, 3));
        research("GOLEMWOOD", 2, costs(BuiltInAspects.SPIRITUS, 4, BuiltInAspects.MOTUS, 4,
                BuiltInAspects.ARBOR, 3, BuiltInAspects.PERMUTATIO, 3));
    }

    private Tc4ResearchCatalog() {
    }

    public static List<Category> categories() {
        return List.copyOf(CATEGORIES.values());
    }

    public static Category category(String key) {
        return CATEGORIES.get(key);
    }

    public static Entry entry(String key) {
        for (Category category : CATEGORIES.values()) {
            Entry entry = category.entry(key);
            if (entry != null) return entry;
        }
        return null;
    }

    public static ResearchData researchData(String key) {
        return RESEARCH_DATA.get(key);
    }

    private static Map<ResourceLocation, Integer> costs(Object... values) {
        Map<ResourceLocation, Integer> result = new LinkedHashMap<>();
        for (int index = 0; index < values.length; index += 2) {
            result.put((ResourceLocation) values[index], (Integer) values[index + 1]);
        }
        return Collections.unmodifiableMap(result);
    }

    private static void research(String key, int complexity, Map<ResourceLocation, Integer> aspects) {
        research(key, complexity, aspects, List.of());
    }

    private static void research(String key, int complexity, Map<ResourceLocation, Integer> aspects,
                                 List<String> siblings) {
        RESEARCH_DATA.put(key, new ResearchData(complexity, aspects, List.copyOf(siblings)));
    }

    private static Category category(String key, String icon, String background) {
        Category category = new Category(
                key,
                MagicalHorizon.id("textures/research/" + icon),
                MagicalHorizon.id("textures/gui/" + background),
                new ArrayList<>()
        );
        CATEGORIES.put(key, category);
        return category;
    }

    private static void texture(Category category, String key, int column, int row, String icon,
                                Frame frame, boolean automatic, boolean special, List<String> parents,
                                List<String> pages) {
        category.entries.add(new Entry(key, column, row, MagicalHorizon.id("textures/research/" + icon),
                null, frame, automatic, special, false, parents, pages));
    }

    private static void item(Category category, String key, int column, int row, Supplier<ItemStack> icon,
                             Frame frame, boolean automatic, boolean special, List<String> parents,
                             List<String> pages) {
        category.entries.add(new Entry(key, column, row, null, icon, frame, automatic, special, false, parents, pages));
    }

    private static void itemConcealed(Category category, String key, int column, int row, Supplier<ItemStack> icon,
                                      Frame frame, boolean automatic, boolean special, List<String> parents,
                                      List<String> pages) {
        category.entries.add(new Entry(key, column, row, null, icon, frame, automatic, special, true, parents, pages));
    }

    private static List<String> pages(String key, int first, int last) {
        List<String> result = new ArrayList<>();
        for (int index = first; index <= last; index++) {
            result.add("tc.research_page." + key + "." + index);
        }
        return List.copyOf(result);
    }

    public enum Frame {
        NORMAL,
        ROUND,
        HIDDEN
    }

    public record Category(String key, ResourceLocation icon, ResourceLocation background,
                           List<Entry> entries) {
        public Entry entry(String key) {
            return entries.stream().filter(entry -> entry.key.equals(key)).findFirst().orElse(null);
        }
    }

    public record Entry(String key, int column, int row, ResourceLocation textureIcon,
                        Supplier<ItemStack> itemIcon, Frame frame, boolean automatic,
                        boolean special, boolean concealed, List<String> parents, List<String> pages) {
        public ItemStack iconStack() {
            return itemIcon == null ? ItemStack.EMPTY : itemIcon.get();
        }
    }

    public record ResearchData(int complexity, Map<ResourceLocation, Integer> aspects,
                               List<String> siblings) {
        public ResearchData {
            aspects = Collections.unmodifiableMap(new LinkedHashMap<>(aspects));
            siblings = List.copyOf(siblings);
        }

        public ResourceLocation primaryAspect() {
            ResourceLocation result = null;
            int highest = 0;
            for (Map.Entry<ResourceLocation, Integer> entry : aspects.entrySet()) {
                if (entry.getValue() > highest) {
                    result = entry.getKey();
                    highest = entry.getValue();
                }
            }
            return result;
        }
    }
}
