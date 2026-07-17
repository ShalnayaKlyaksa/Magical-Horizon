package ru.magical_horizon.common.research;

import ru.magical_horizon.api.aspect.AspectList;

public record ScanTarget(Kind kind, String key, AspectList aspects) {
    public enum Kind {
        BLOCK,
        ENTITY,
        PHENOMENA
    }
}
