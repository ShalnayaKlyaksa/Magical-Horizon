package ru.magical_horizon.api;

import ru.magical_horizon.api.aspect.AspectRegistry;
import ru.magical_horizon.common.aspect.AspectRegistryManager;


public final class MagicalHorizonApi {
    private MagicalHorizonApi() {
    }

    public static AspectRegistry serverAspects() {
        return AspectRegistryManager.server();
    }

    public static AspectRegistry clientAspects() {
        return AspectRegistryManager.client();
    }
}
