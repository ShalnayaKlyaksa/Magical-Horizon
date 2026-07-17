package ru.magical_horizon.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.client.renderer.AuraNodeRenderer;
import ru.magical_horizon.client.renderer.ResearchTableRenderer;
import ru.magical_horizon.client.renderer.TableRenderer;
import ru.magical_horizon.client.renderer.WandItemRenderer;
import ru.magical_horizon.client.renderer.ThaumometerItemRenderer;
import ru.magical_horizon.common.registry.ModBlockEntities;
import ru.magical_horizon.common.registry.ModMenus;
import ru.magical_horizon.common.registry.ModItems;
import ru.magical_horizon.common.registry.ModBlocks;
import ru.magical_horizon.common.research.ResearchNoteData;
import ru.magical_horizon.client.screen.ResearchTableScreen;
import ru.magical_horizon.client.screen.ArcaneWorkbenchScreen;
import ru.magical_horizon.client.renderer.ArcaneWorkbenchRenderer;
import ru.magical_horizon.client.renderer.CrucibleRenderer;
import ru.magical_horizon.client.screen.AlchemyFurnaceScreen;
import ru.magical_horizon.client.renderer.EssentiaJarRenderer;
import ru.magical_horizon.client.renderer.EssentiaTubeRenderer;
import ru.magical_horizon.client.renderer.AlembicRenderer;
import ru.magical_horizon.client.renderer.ArcanePedestalRenderer;
import ru.magical_horizon.client.renderer.InfusionMatrixRenderer;
import ru.magical_horizon.client.renderer.NitorRenderer;
import ru.magical_horizon.common.block.ArcaneCandleBlock;
import ru.magical_horizon.common.item.ArcaneCandleItem;

@Mod.EventBusSubscriber(modid = MagicalHorizon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.AURA_NODE.get(), AuraNodeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.RESEARCH_TABLE.get(), ResearchTableRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TABLE.get(), TableRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANE_WORKBENCH.get(), ArcaneWorkbenchRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CRUCIBLE.get(), CrucibleRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ESSENTIA_JAR.get(), EssentiaJarRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ESSENTIA_TUBE.get(), EssentiaTubeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ALEMBIC.get(), AlembicRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANE_PEDESTAL.get(), ArcanePedestalRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.INFUSION_MATRIX.get(), InfusionMatrixRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.NITOR.get(), NitorRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ResearchTableRenderer.LAYER, ResearchTableRenderer::createBodyLayer);
        event.registerLayerDefinition(TableRenderer.LAYER, TableRenderer::createBodyLayer);
        event.registerLayerDefinition(WandItemRenderer.LAYER, WandItemRenderer::createBodyLayer);
        event.registerLayerDefinition(ArcaneWorkbenchRenderer.LAYER, ArcaneWorkbenchRenderer::createBodyLayer);
        event.registerLayerDefinition(InfusionMatrixRenderer.LAYER, InfusionMatrixRenderer::createBodyLayer);
        event.registerLayerDefinition(EssentiaJarRenderer.LAYER, EssentiaJarRenderer::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(ThaumometerItemRenderer.FRAME_MODEL_ID);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.RESEARCH_TABLE.get(), ResearchTableScreen::new);
            MenuScreens.register(ModMenus.ARCANE_WORKBENCH.get(), ArcaneWorkbenchScreen::new);
            MenuScreens.register(ModMenus.ALCHEMY_FURNACE.get(), AlchemyFurnaceScreen::new);
            ItemProperties.register(ModItems.RESEARCH_NOTES.get(), MagicalHorizon.id("complete"),
                    (stack, level, entity, seed) -> {
                        ResearchNoteData data = ResearchNoteData.read(stack);
                        return data != null && data.complete() ? 1.0F : 0.0F;
                    });
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FLUX_GOO.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.FLUX_GAS.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.GREATWOOD_LEAVES.get(), RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SILVERWOOD_LEAVES.get(), RenderType.cutoutMipped());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.GREATWOOD_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SILVERWOOD_SAPLING.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SHIMMERLEAF.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ESSENTIA_JAR.get(), RenderType.translucent());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ARCANE_CANDLE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CRUCIBLE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.ALEMBIC.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.THAUMATORIUM.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> level != null && pos != null
                        ? BiomeColors.getAverageFoliageColor(level, pos) : 0x48B518,
                ModBlocks.GREATWOOD_LEAVES.get());
        event.register((state, level, pos, tint) -> 0x8899AA, ModBlocks.SILVERWOOD_LEAVES.get());
        event.register((state, level, pos, tint) -> tint == 0
                        ? ArcaneCandleBlock.COLORS[state.getValue(ArcaneCandleBlock.COLOR)] : 0xFFFFFF,
                ModBlocks.ARCANE_CANDLE.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> {
            if (layer == 0) return 0xFFFFFF;
            ResearchNoteData data = ResearchNoteData.read(stack);
            return data == null ? 0x999999 : data.color();
        }, ModItems.RESEARCH_NOTES.get());
        event.register((stack, layer) -> 0x48B518, ModItems.GREATWOOD_LEAVES.get());
        event.register((stack, layer) -> 0x8899AA, ModItems.SILVERWOOD_LEAVES.get());
        event.register((stack, layer) -> layer == 0
                        ? ArcaneCandleBlock.COLORS[ArcaneCandleItem.color(stack)] : 0xFFFFFF,
                ModItems.ARCANE_CANDLE.get());
    }
}
