package ru.magical_horizon.api.node;

public enum AuraNodeModifier {
    BRIGHT(400),
    PALE(900),
    FADING(0);

    private final int rechargeInterval;

    AuraNodeModifier(int rechargeInterval) {
        this.rechargeInterval = rechargeInterval;
    }

    public int rechargeInterval() {
        return rechargeInterval;
    }
}
