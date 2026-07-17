package ru.magical_horizon.common.item;

import net.minecraft.world.item.Item;

public final class AspectShardItem extends Item {
    private final int color;

    public AspectShardItem(Properties properties, int color) {
        super(properties);
        this.color = color;
    }

    public int color() {
        return color;
    }
}
