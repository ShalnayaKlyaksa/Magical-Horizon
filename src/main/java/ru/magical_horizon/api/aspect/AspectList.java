package ru.magical_horizon.api.aspect;

import net.minecraft.resources.ResourceLocation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;




public final class AspectList {
    private static final AspectList EMPTY = new AspectList(Map.of());

    private final Map<ResourceLocation, Integer> amounts;

    private AspectList(Map<ResourceLocation, Integer> amounts) {
        this.amounts = amounts;
    }

    public static AspectList empty() {
        return EMPTY;
    }

    public static AspectList of(ResourceLocation aspect, int amount) {
        return builder().add(aspect, amount).build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public int get(ResourceLocation aspect) {
        return amounts.getOrDefault(aspect, 0);
    }

    public boolean contains(ResourceLocation aspect) {
        return amounts.containsKey(aspect);
    }

    public boolean isEmpty() {
        return amounts.isEmpty();
    }

    public int size() {
        return amounts.size();
    }

    public int totalAmount() {
        int total = 0;
        for (int amount : amounts.values()) {
            total = Math.addExact(total, amount);
        }
        return total;
    }

    public Map<ResourceLocation, Integer> asMap() {
        return amounts;
    }

    public AspectList plus(AspectList other) {
        Objects.requireNonNull(other, "other");
        if (other.isEmpty()) {
            return this;
        }
        if (isEmpty()) {
            return other;
        }

        Builder builder = builder();
        amounts.forEach(builder::add);
        other.amounts.forEach(builder::add);
        return builder.build();
    }

    public AspectList scaled(int multiplier) {
        if (multiplier <= 0) {
            throw new IllegalArgumentException("Aspect multiplier must be positive");
        }
        if (multiplier == 1 || isEmpty()) {
            return this;
        }

        Builder builder = builder();
        amounts.forEach((aspect, amount) -> builder.add(aspect, Math.multiplyExact(amount, multiplier)));
        return builder.build();
    }

    public AspectList withAmount(ResourceLocation aspect, int amount) {
        Objects.requireNonNull(aspect, "aspect");
        if (amount < 0) {
            throw new IllegalArgumentException("Aspect amount cannot be negative: " + aspect);
        }
        if (get(aspect) == amount) {
            return this;
        }

        Builder builder = builder();
        amounts.forEach((id, current) -> {
            if (!id.equals(aspect)) {
                builder.add(id, current);
            }
        });
        if (amount > 0) {
            builder.add(aspect, amount);
        }
        return builder.build();
    }

    public AspectList minus(ResourceLocation aspect, int amount) {
        Objects.requireNonNull(aspect, "aspect");
        if (amount <= 0) {
            throw new IllegalArgumentException("Reduction must be positive");
        }
        int current = get(aspect);
        if (current < amount) {
            throw new IllegalArgumentException("Not enough " + aspect + ": " + current + " < " + amount);
        }
        return withAmount(aspect, current - amount);
    }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof AspectList other && amounts.equals(other.amounts);
    }

    @Override
    public int hashCode() {
        return amounts.hashCode();
    }

    @Override
    public String toString() {
        return amounts.toString();
    }

    public static final class Builder {
        private final Map<ResourceLocation, Integer> amounts = new TreeMap<>();

        private Builder() {
        }

        public Builder add(ResourceLocation aspect, int amount) {
            Objects.requireNonNull(aspect, "aspect");
            if (amount <= 0) {
                throw new IllegalArgumentException("Aspect amount must be positive: " + aspect);
            }
            amounts.merge(aspect, amount, Math::addExact);
            return this;
        }

        public AspectList build() {
            if (amounts.isEmpty()) {
                return EMPTY;
            }
            return new AspectList(Collections.unmodifiableMap(new LinkedHashMap<>(amounts)));
        }
    }
}
