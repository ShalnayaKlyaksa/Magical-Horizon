package ru.magical_horizon.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import ru.magical_horizon.client.renderer.ArcaneWorkbenchItemRenderer;

import java.util.function.Consumer;

public final class ArcaneWorkbenchBlockItem extends BlockItem {
    public ArcaneWorkbenchBlockItem(Block block, Properties properties) { super(block, properties); }

    @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ArcaneWorkbenchItemRenderer renderer;
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new ArcaneWorkbenchItemRenderer();
                return renderer;
            }
        });
    }
}
