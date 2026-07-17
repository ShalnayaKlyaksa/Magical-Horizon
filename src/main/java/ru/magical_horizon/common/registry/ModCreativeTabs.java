package ru.magical_horizon.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.wand.WandCapMaterial;
import ru.magical_horizon.api.wand.WandRodMaterial;
import ru.magical_horizon.common.item.CastingWandItem;
import ru.magical_horizon.common.item.ArcaneCandleItem;

public final class ModCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MagicalHorizon.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register(
            "main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.magical_horizon.main"))
                    .icon(() -> ModItems.THAUMONOMICON.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.THAUMOMETER.get());
                        output.accept(ModItems.THAUMONOMICON.get());
                        output.accept(ModItems.SCRIBING_TOOLS.get());
                        output.accept(ModItems.RESEARCH_NOTES.get());
                        output.accept(ModItems.TABLE.get());
                        output.accept(ModItems.AURA_NODE.get());
                        output.accept(ModItems.ARCANE_WORKBENCH.get());
                        output.accept(ModItems.CRUCIBLE.get());
                        output.accept(ModItems.NITOR.get());
                        output.accept(ModItems.ARCANE_LAMP.get());
                        output.accept(ModItems.ARCANE_STONE.get());
                        output.accept(ModItems.LAMP_OF_GROWTH.get());
                        output.accept(ModItems.LAMP_OF_FERTILITY.get());
                        output.accept(ModItems.ALCHEMY_FURNACE.get());
                        output.accept(ModItems.ALEMBIC.get());
                        output.accept(ModItems.ESSENTIA_TUBE.get());
                        output.accept(ModItems.ESSENTIA_JAR.get());
                        output.accept(ModItems.THAUMATORIUM.get());
                        output.accept(ModItems.ESSENTIA_LABEL.get());
                        output.accept(ModItems.ARCANE_PEDESTAL.get());
                        output.accept(ModItems.INFUSION_PILLAR.get());
                        output.accept(ModItems.INFUSION_PILLAR_CAP.get());
                        output.accept(ModItems.INFUSION_MATRIX.get());
                        for (int color = 0; color < 16; color++) {
                            output.accept(ArcaneCandleItem.forColor(ModItems.ARCANE_CANDLE.get(), color));
                        }
                        output.accept(ModItems.CRYSTAL_CLUSTER.get());
                        output.accept(ModItems.SALIS_MUNDUS.get());
                        output.accept(ModItems.INERT_SILVER_CAP.get());
                        output.accept(ModItems.INERT_THAUMIUM_CAP.get());
                        output.accept(ModItems.CINNABAR_ORE.get());
                        output.accept(ModItems.INFUSED_STONE_AER.get());
                        output.accept(ModItems.INFUSED_STONE_IGNIS.get());
                        output.accept(ModItems.INFUSED_STONE_AQUA.get());
                        output.accept(ModItems.INFUSED_STONE_TERRA.get());
                        output.accept(ModItems.INFUSED_STONE_ORDO.get());
                        output.accept(ModItems.INFUSED_STONE_PERDITIO.get());
                        output.accept(ModItems.AMBER_BEARING_STONE.get());
                        output.accept(ModItems.GREATWOOD_LOG.get());
                        output.accept(ModItems.SILVERWOOD_LOG.get());
                        output.accept(ModItems.GREATWOOD_LEAVES.get());
                        output.accept(ModItems.SILVERWOOD_LEAVES.get());
                        output.accept(ModItems.GREATWOOD_SAPLING.get());
                        output.accept(ModItems.SILVERWOOD_SAPLING.get());
                        output.accept(ModItems.GREATWOOD_PLANKS.get());
                        output.accept(ModItems.SILVERWOOD_PLANKS.get());
                        output.accept(ModItems.SHIMMERLEAF.get());
                        output.accept(ModItems.SHARD_AER.get());
                        output.accept(ModItems.SHARD_IGNIS.get());
                        output.accept(ModItems.SHARD_AQUA.get());
                        output.accept(ModItems.SHARD_TERRA.get());
                        output.accept(ModItems.SHARD_ORDO.get());
                        output.accept(ModItems.SHARD_PERDITIO.get());
                        output.accept(ModItems.BALANCED_SHARD.get());
                        output.accept(ModItems.ALUMENTUM.get());
                        output.accept(ModItems.THAUMIUM_INGOT.get());
                        output.accept(ModItems.QUICKSILVER.get());
                        output.accept(ModItems.QUICKSILVER_DROP.get());
                        output.accept(ModItems.MAGIC_TALLOW.get());
                        output.accept(ModItems.AMBER.get());
                        output.accept(ModItems.COPPER_NUGGET.get());
                        output.accept(ModItems.THAUMIUM_NUGGET.get());
                        output.accept(ModItems.VOID_METAL_INGOT.get());
                        output.accept(ModItems.VOID_SEED.get());
                        output.accept(ModItems.VOID_NUGGET.get());
                        output.accept(ModItems.GOGGLES_OF_REVEALING.get());
                        output.accept(ModItems.THAUMIUM_HELMET.get());
                        output.accept(ModItems.THAUMIUM_CHESTPLATE.get());
                        output.accept(ModItems.THAUMIUM_LEGGINGS.get());
                        output.accept(ModItems.THAUMIUM_BOOTS.get());
                        output.accept(ModItems.VOID_HELMET.get());
                        output.accept(ModItems.VOID_CHESTPLATE.get());
                        output.accept(ModItems.VOID_LEGGINGS.get());
                        output.accept(ModItems.VOID_BOOTS.get());
                        output.accept(ModItems.THAUMIUM_AXE.get());
                        output.accept(ModItems.THAUMIUM_PICKAXE.get());
                        output.accept(ModItems.THAUMIUM_SWORD.get());
                        output.accept(ModItems.THAUMIUM_SHOVEL.get());
                        output.accept(ModItems.THAUMIUM_HOE.get());
                        output.accept(ModItems.AXE_OF_THE_STREAM.get());
                        output.accept(ModItems.PICKAXE_OF_THE_CORE.get());
                        output.accept(ModItems.SWORD_OF_THE_ZEPHYR.get());
                        output.accept(ModItems.SHOVEL_OF_THE_EARTHMOVER.get());
                        output.accept(ModItems.HOE_OF_GROWTH.get());
                        output.accept(ModItems.NATIVE_IRON_CLUSTER.get());
                        output.accept(ModItems.NATIVE_COPPER_CLUSTER.get());
                        output.accept(ModItems.NATIVE_GOLD_CLUSTER.get());
                        output.accept(ModItems.NATIVE_CINNABAR_CLUSTER.get());
                        output.accept(CastingWandItem.createFull(WandRodMaterial.WOOD, WandCapMaterial.IRON));
                        output.accept(CastingWandItem.createFull(WandRodMaterial.GREATWOOD, WandCapMaterial.GOLD));
                        output.accept(CastingWandItem.createFull(WandRodMaterial.SILVERWOOD, WandCapMaterial.THAUMIUM));
                        output.accept(ModItems.WAND_CAP_IRON.get());
                        output.accept(ModItems.WAND_CAP_GOLD.get());
                        output.accept(ModItems.WAND_CAP_COPPER.get());
                        output.accept(ModItems.WAND_CAP_SILVER.get());
                        output.accept(ModItems.WAND_CAP_THAUMIUM.get());
                        output.accept(ModItems.WAND_CAP_VOID.get());
                        output.accept(ModItems.WAND_ROD_GREATWOOD.get());
                        output.accept(ModItems.WAND_ROD_OBSIDIAN.get());
                        output.accept(ModItems.WAND_ROD_SILVERWOOD.get());
                        output.accept(ModItems.WAND_ROD_ICE.get());
                        output.accept(ModItems.WAND_ROD_QUARTZ.get());
                        output.accept(ModItems.WAND_ROD_REED.get());
                        output.accept(ModItems.WAND_ROD_BLAZE.get());
                        output.accept(ModItems.WAND_ROD_BONE.get());
                    })
                    .build()
    );

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
