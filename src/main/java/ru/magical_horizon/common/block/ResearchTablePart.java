package ru.magical_horizon.common.block;

import net.minecraft.util.StringRepresentable;

public enum ResearchTablePart implements StringRepresentable {
    LEFT("left"),
    RIGHT("right");

    private final String serializedName;

    ResearchTablePart(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}
