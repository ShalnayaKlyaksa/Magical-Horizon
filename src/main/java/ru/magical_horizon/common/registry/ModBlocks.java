package ru.magical_horizon.common.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.block.AuraNodeBlock;
import ru.magical_horizon.common.block.ResearchTableBlock;
import ru.magical_horizon.common.block.TableBlock;
import ru.magical_horizon.common.block.ArcaneWorkbenchBlock;
import ru.magical_horizon.common.block.CrucibleBlock;
import ru.magical_horizon.common.block.NitorBlock;
import ru.magical_horizon.common.block.EssentiaJarBlock;
import ru.magical_horizon.common.block.EssentiaTubeBlock;
import ru.magical_horizon.common.block.AlembicBlock;
import ru.magical_horizon.common.block.AlchemyFurnaceBlock;
import ru.magical_horizon.common.block.ThaumatoriumBlock;
import ru.magical_horizon.common.block.ArcanePedestalBlock;
import ru.magical_horizon.common.block.RunicMatrixBlock;
import ru.magical_horizon.common.block.InfusionStabilizerBlock;
import ru.magical_horizon.common.block.FluxBlock;
import ru.magical_horizon.common.block.InfusedStoneBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.material.PushReaction;
import ru.magical_horizon.common.block.MagicalLeavesBlock;
import ru.magical_horizon.common.block.ShimmerleafBlock;
import ru.magical_horizon.common.block.SilverwoodNodeLogBlock;
import ru.magical_horizon.common.block.Tc4SaplingBlock;
import ru.magical_horizon.common.block.ArcaneLampBlock;
import ru.magical_horizon.common.block.EssentiaLampBlock;
import ru.magical_horizon.common.block.entity.EssentiaLampBlockEntity;
import ru.magical_horizon.common.block.ArcaneLampLightBlock;
import ru.magical_horizon.common.block.ArcaneCandleBlock;
import ru.magical_horizon.common.worldgen.ModTreeGrowers;

public final class ModBlocks {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MagicalHorizon.MOD_ID);

    public static final RegistryObject<Block> TABLE = BLOCKS.register(
            "table",
            () -> new TableBlock(BlockBehaviour.Properties.of()
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion())
    );

    public static final RegistryObject<Block> RESEARCH_TABLE = BLOCKS.register(
            "research_table",
            () -> new ResearchTableBlock(BlockBehaviour.Properties.of()
                    .strength(2.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion())
    );

    public static final RegistryObject<Block> AURA_NODE = BLOCKS.register(
            "aura_node",
            () -> new AuraNodeBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .noOcclusion()
                    .strength(1.0F)
                    .sound(SoundType.GLASS))
    );

    public static final RegistryObject<Block> ARCANE_WORKBENCH = BLOCKS.register(
            "arcane_workbench",
            () -> new ArcaneWorkbenchBlock(BlockBehaviour.Properties.of()
                    .strength(2.5F).sound(SoundType.WOOD).noOcclusion())
    );

    public static final RegistryObject<Block> CRUCIBLE = BLOCKS.register(
            "crucible",
            () -> new CrucibleBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F).sound(SoundType.METAL).noOcclusion())
    );

    public static final RegistryObject<Block> NITOR = BLOCKS.register(
            "nitor",
            () -> new NitorBlock(BlockBehaviour.Properties.of()
                    .noCollission().noOcclusion().replaceable().instabreak()
                    .sound(SoundType.WOOL).lightLevel(state -> 15))
    );

    public static final RegistryObject<Block> ARCANE_LAMP = BLOCKS.register("arcane_lamp",
            () -> new ArcaneLampBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL)
                    .lightLevel(state -> 15).noOcclusion()));
    public static final RegistryObject<Block> ARCANE_STONE = BLOCKS.register("arcane_stone",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE_BRICKS).strength(2.0F, 10.0F)));
    public static final RegistryObject<Block> ARCANE_LAMP_LIGHT = BLOCKS.register("arcane_lamp_light",
            () -> new ArcaneLampLightBlock(BlockBehaviour.Properties.of().replaceable().noCollission().noOcclusion()
                    .air().instabreak().lightLevel(state -> 15)));
    public static final RegistryObject<Block> LAMP_OF_GROWTH = BLOCKS.register("lamp_of_growth",
            () -> new EssentiaLampBlock(EssentiaLampBlockEntity.Kind.GROWTH,
                    BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL)
                            .lightLevel(state -> state.getValue(EssentiaLampBlock.LIT) ? 15 : 3).noOcclusion()));
    public static final RegistryObject<Block> LAMP_OF_FERTILITY = BLOCKS.register("lamp_of_fertility",
            () -> new EssentiaLampBlock(EssentiaLampBlockEntity.Kind.FERTILITY,
                    BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL)
                            .lightLevel(state -> state.getValue(EssentiaLampBlock.LIT) ? 15 : 3).noOcclusion()));

    public static final RegistryObject<Block> ESSENTIA_JAR = BLOCKS.register("essentia_jar",
            () -> new EssentiaJarBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.GLASS).noOcclusion()));
    public static final RegistryObject<Block> ESSENTIA_TUBE = BLOCKS.register("essentia_tube",
            () -> new EssentiaTubeBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> ALEMBIC = BLOCKS.register("alembic",
            () -> new AlembicBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> ALCHEMY_FURNACE = BLOCKS.register("alchemy_furnace",
            () -> new AlchemyFurnaceBlock(BlockBehaviour.Properties.of().strength(3.5F).sound(SoundType.STONE)));
    public static final RegistryObject<Block> THAUMATORIUM = BLOCKS.register("thaumatorium",
            () -> new ThaumatoriumBlock(BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> ARCANE_PEDESTAL = BLOCKS.register("arcane_pedestal",
            () -> new ArcanePedestalBlock(BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.STONE).noOcclusion()));
    public static final RegistryObject<Block> INFUSION_PILLAR = BLOCKS.register("infusion_pillar",
            () -> new Block(BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.STONE).noOcclusion()));
    public static final RegistryObject<Block> INFUSION_PILLAR_CAP = BLOCKS.register("infusion_pillar_cap",
            () -> new Block(BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.STONE).noOcclusion()));
    public static final RegistryObject<Block> INFUSION_MATRIX = BLOCKS.register("infusion_matrix",
            () -> new RunicMatrixBlock(BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.STONE).noOcclusion()));
    public static final RegistryObject<Block> ARCANE_CANDLE = BLOCKS.register("arcane_candle",
            () -> new ArcaneCandleBlock(BlockBehaviour.Properties.of().strength(0.1F).sound(SoundType.WOOL).noOcclusion().noCollission()
                    .lightLevel(state -> 12)));
    public static final RegistryObject<Block> CRYSTAL_CLUSTER = BLOCKS.register("crystal_cluster",
            () -> new InfusionStabilizerBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.GLASS).noOcclusion()
                    .lightLevel(state -> 1)));
    public static final RegistryObject<Block> FLUX_GOO = BLOCKS.register("flux_goo",
            () -> new FluxBlock(BlockBehaviour.Properties.of().noOcclusion().noCollission().replaceable()
                    .strength(100.0F).sound(SoundType.SLIME_BLOCK), false));
    public static final RegistryObject<Block> FLUX_GAS = BLOCKS.register("flux_gas",
            () -> new FluxBlock(BlockBehaviour.Properties.of().noOcclusion().noCollission().replaceable()
                    .strength(100.0F).sound(SoundType.EMPTY), true));

    public static final RegistryObject<Block> CINNABAR_ORE = BLOCKS.register("cinnabar_ore",
            () -> new Block(BlockBehaviour.Properties.of().strength(1.5F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> INFUSED_STONE_AER = infused("infused_stone_aer", 0xFFFF7E, "shard_aer");
    public static final RegistryObject<Block> INFUSED_STONE_IGNIS = infused("infused_stone_ignis", 0xFF3C01, "shard_ignis");
    public static final RegistryObject<Block> INFUSED_STONE_AQUA = infused("infused_stone_aqua", 0x0090FF, "shard_aqua");
    public static final RegistryObject<Block> INFUSED_STONE_TERRA = infused("infused_stone_terra", 0x00A000, "shard_terra");
    public static final RegistryObject<Block> INFUSED_STONE_ORDO = infused("infused_stone_ordo", 0xEEC2FF, "shard_ordo");
    public static final RegistryObject<Block> INFUSED_STONE_PERDITIO = infused("infused_stone_perditio", 0x555577, "shard_perditio");
    public static final RegistryObject<Block> AMBER_BEARING_STONE = BLOCKS.register("amber_bearing_stone",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.of().strength(1.5F, 5.0F).sound(SoundType.STONE)
                    .requiresCorrectToolForDrops(), UniformInt.of(1, 4)));

    public static final RegistryObject<Block> GREATWOOD_LOG = BLOCKS.register("greatwood_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).ignitedByLava()));
    public static final RegistryObject<Block> SILVERWOOD_LOG = BLOCKS.register("silverwood_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD)
                    .ignitedByLava().lightLevel(state -> 7)));
    public static final RegistryObject<Block> SILVERWOOD_NODE_LOG = BLOCKS.register("silverwood_node_log",
            () -> new SilverwoodNodeLogBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD)
                    .ignitedByLava().lightLevel(state -> 7)));
    public static final RegistryObject<Block> GREATWOOD_LEAVES = BLOCKS.register("greatwood_leaves",
            () -> new MagicalLeavesBlock(false, BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
    public static final RegistryObject<Block> SILVERWOOD_LEAVES = BLOCKS.register("silverwood_leaves",
            () -> new MagicalLeavesBlock(true, BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)
                    .lightLevel(state -> 7)));
    public static final RegistryObject<Block> GREATWOOD_SAPLING = BLOCKS.register("greatwood_sapling",
            () -> new Tc4SaplingBlock(ModTreeGrowers.GREATWOOD, 25,
                    BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)));
    public static final RegistryObject<Block> SILVERWOOD_SAPLING = BLOCKS.register("silverwood_sapling",
            () -> new Tc4SaplingBlock(ModTreeGrowers.SILVERWOOD, 50,
                    BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING).lightLevel(state -> 8)));
    public static final RegistryObject<Block> GREATWOOD_PLANKS = BLOCKS.register("greatwood_planks",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)));
    public static final RegistryObject<Block> SILVERWOOD_PLANKS = BLOCKS.register("silverwood_planks",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).lightLevel(state -> 7)));
    public static final RegistryObject<Block> SHIMMERLEAF = BLOCKS.register("shimmerleaf",
            () -> new ShimmerleafBlock(BlockBehaviour.Properties.copy(Blocks.POPPY).noCollission().instabreak()
                    .lightLevel(state -> 8).pushReaction(PushReaction.DESTROY)));

    private ModBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }

    private static RegistryObject<Block> infused(String name, int color, String shardId) {
        return BLOCKS.register(name, () -> new InfusedStoneBlock(BlockBehaviour.Properties.of()
                .strength(1.5F, 5.0F).sound(SoundType.STONE).requiresCorrectToolForDrops(), color, shardId));
    }
}
