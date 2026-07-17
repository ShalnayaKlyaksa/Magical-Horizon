package ru.magical_horizon.common.item;

import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraft.world.item.BlockItem;
import ru.magical_horizon.client.renderer.TableItemRenderer;

import java.util.function.Consumer;


public final class TableBlockItem extends BlockItem {
    private final boolean research;

    public TableBlockItem(Block block, Properties properties, boolean research) {
        super(block, properties);
        this.research = research;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private TableItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new TableItemRenderer(research);
                return renderer;
            }
        });
    }
}
