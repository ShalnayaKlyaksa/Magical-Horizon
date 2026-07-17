package ru.magical_horizon.client;

import net.minecraft.client.Minecraft;
import ru.magical_horizon.client.screen.ThaumonomiconScreen;

public final class ClientScreenHooks {
    private ClientScreenHooks() {
    }

    public static void openThaumonomicon() {
        Minecraft.getInstance().setScreen(new ThaumonomiconScreen());
    }

}
