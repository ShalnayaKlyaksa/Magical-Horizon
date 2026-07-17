package ru.magical_horizon.common.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.block.entity.AuraNodeBlockEntity;
import ru.magical_horizon.common.block.entity.ResearchTableBlockEntity;
import ru.magical_horizon.common.block.entity.TableBlockEntity;
import ru.magical_horizon.common.block.entity.ArcaneWorkbenchBlockEntity;
import ru.magical_horizon.common.block.entity.CrucibleBlockEntity;
import ru.magical_horizon.common.block.entity.NitorBlockEntity;
import ru.magical_horizon.common.block.entity.EssentiaJarBlockEntity;
import ru.magical_horizon.common.block.entity.EssentiaTubeBlockEntity;
import ru.magical_horizon.common.block.entity.AlembicBlockEntity;
import ru.magical_horizon.common.block.entity.AlchemyFurnaceBlockEntity;
import ru.magical_horizon.common.block.entity.ThaumatoriumBlockEntity;
import ru.magical_horizon.common.block.entity.ArcanePedestalBlockEntity;
import ru.magical_horizon.common.block.entity.InfusionMatrixBlockEntity;
import ru.magical_horizon.common.block.entity.EssentiaLampBlockEntity;
import ru.magical_horizon.common.block.entity.ArcaneLampBlockEntity;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MagicalHorizon.MOD_ID);

    public static final RegistryObject<BlockEntityType<AuraNodeBlockEntity>> AURA_NODE = BLOCK_ENTITIES.register(
            "aura_node",
            () -> BlockEntityType.Builder.of(AuraNodeBlockEntity::new,
                    ModBlocks.AURA_NODE.get(), ModBlocks.SILVERWOOD_NODE_LOG.get()).build(null)
    );
    public static final RegistryObject<BlockEntityType<TableBlockEntity>> TABLE = BLOCK_ENTITIES.register(
            "table",
            () -> BlockEntityType.Builder.of(TableBlockEntity::new, ModBlocks.TABLE.get()).build(null)
    );
    public static final RegistryObject<BlockEntityType<ResearchTableBlockEntity>> RESEARCH_TABLE = BLOCK_ENTITIES.register(
            "research_table",
            () -> BlockEntityType.Builder.of(ResearchTableBlockEntity::new, ModBlocks.RESEARCH_TABLE.get()).build(null)
    );
    public static final RegistryObject<BlockEntityType<ArcaneWorkbenchBlockEntity>> ARCANE_WORKBENCH = BLOCK_ENTITIES.register(
            "arcane_workbench",
            () -> BlockEntityType.Builder.of(ArcaneWorkbenchBlockEntity::new, ModBlocks.ARCANE_WORKBENCH.get()).build(null)
    );
    public static final RegistryObject<BlockEntityType<CrucibleBlockEntity>> CRUCIBLE = BLOCK_ENTITIES.register(
            "crucible",
            () -> BlockEntityType.Builder.of(CrucibleBlockEntity::new, ModBlocks.CRUCIBLE.get()).build(null)
    );
    public static final RegistryObject<BlockEntityType<NitorBlockEntity>> NITOR = BLOCK_ENTITIES.register(
            "nitor", () -> BlockEntityType.Builder.of(NitorBlockEntity::new, ModBlocks.NITOR.get()).build(null)
    );
    public static final RegistryObject<BlockEntityType<EssentiaJarBlockEntity>> ESSENTIA_JAR = BLOCK_ENTITIES.register("essentia_jar",
            () -> BlockEntityType.Builder.of(EssentiaJarBlockEntity::new, ModBlocks.ESSENTIA_JAR.get()).build(null));
    public static final RegistryObject<BlockEntityType<EssentiaTubeBlockEntity>> ESSENTIA_TUBE = BLOCK_ENTITIES.register("essentia_tube",
            () -> BlockEntityType.Builder.of(EssentiaTubeBlockEntity::new, ModBlocks.ESSENTIA_TUBE.get()).build(null));
    public static final RegistryObject<BlockEntityType<AlembicBlockEntity>> ALEMBIC = BLOCK_ENTITIES.register("alembic",
            () -> BlockEntityType.Builder.of(AlembicBlockEntity::new, ModBlocks.ALEMBIC.get()).build(null));
    public static final RegistryObject<BlockEntityType<AlchemyFurnaceBlockEntity>> ALCHEMY_FURNACE = BLOCK_ENTITIES.register("alchemy_furnace",
            () -> BlockEntityType.Builder.of(AlchemyFurnaceBlockEntity::new, ModBlocks.ALCHEMY_FURNACE.get()).build(null));
    public static final RegistryObject<BlockEntityType<ThaumatoriumBlockEntity>> THAUMATORIUM = BLOCK_ENTITIES.register("thaumatorium",
            () -> BlockEntityType.Builder.of(ThaumatoriumBlockEntity::new, ModBlocks.THAUMATORIUM.get()).build(null));
    public static final RegistryObject<BlockEntityType<ArcanePedestalBlockEntity>> ARCANE_PEDESTAL = BLOCK_ENTITIES.register("arcane_pedestal",
            () -> BlockEntityType.Builder.of(ArcanePedestalBlockEntity::new, ModBlocks.ARCANE_PEDESTAL.get()).build(null));
    public static final RegistryObject<BlockEntityType<InfusionMatrixBlockEntity>> INFUSION_MATRIX = BLOCK_ENTITIES.register("infusion_matrix",
            () -> BlockEntityType.Builder.of(InfusionMatrixBlockEntity::new, ModBlocks.INFUSION_MATRIX.get()).build(null));
    public static final RegistryObject<BlockEntityType<EssentiaLampBlockEntity>> ESSENTIA_LAMP = BLOCK_ENTITIES.register("essentia_lamp",
            () -> BlockEntityType.Builder.of(EssentiaLampBlockEntity::new,
                    ModBlocks.LAMP_OF_GROWTH.get(), ModBlocks.LAMP_OF_FERTILITY.get()).build(null));
    public static final RegistryObject<BlockEntityType<ArcaneLampBlockEntity>> ARCANE_LAMP = BLOCK_ENTITIES.register("arcane_lamp",
            () -> BlockEntityType.Builder.of(ArcaneLampBlockEntity::new, ModBlocks.ARCANE_LAMP.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
    }
}
