package ru.magical_horizon.common.research;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectRegistry;
import ru.magical_horizon.common.aspect.AspectComposition;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;


public final class ResearchHexGrid {
    private static final int[][] NEIGHBOURS = {
            {1, 0}, {1, -1}, {0, -1}, {-1, 0}, {-1, 1}, {0, 1}
    };

    private ResearchHexGrid() {
    }

    public static int distance(Hex first, Hex second) {
        return (Math.abs(first.q - second.q)
                + Math.abs(first.r - second.r)
                + Math.abs(first.q + first.r - second.q - second.r)) / 2;
    }

    public static List<Hex> ring(int radius) {
        if (radius < 0) throw new IllegalArgumentException("radius must be non-negative");
        Hex current = new Hex(0, 0);
        for (int index = 0; index < radius; index++) current = current.neighbour(4);
        List<Hex> result = new ArrayList<>(radius * 6);
        for (int side = 0; side < 6; side++) {
            for (int step = 0; step < radius; step++) {
                result.add(current);
                current = current.neighbour(side);
            }
        }
        return List.copyOf(result);
    }

    public static Map<Hex, HexEntry> emptyGrid(int radius) {
        Map<Hex, HexEntry> result = new LinkedHashMap<>();
        Hex current = new Hex(0, 0);
        result.put(current, HexEntry.empty());
        for (int layer = 0; layer < radius; layer++) {
            current = current.neighbour(4);
            Hex cursor = current;
            for (int side = 0; side < 6; side++) {
                for (int step = 0; step <= layer; step++) {
                    result.put(cursor, HexEntry.empty());
                    cursor = cursor.neighbour(side);
                }
            }
        }
        return Collections.unmodifiableMap(result);
    }

    



    public static CompletionResult checkCompletion(
            Map<Hex, HexEntry> grid,
            AspectRegistry aspects,
            Predicate<ResourceLocation> discovered
    ) {
        List<Hex> anchors = grid.entrySet().stream()
                .filter(entry -> entry.getValue().type == 1)
                .map(Map.Entry::getKey)
                .toList();
        if (anchors.isEmpty()) return new CompletionResult(false, Map.copyOf(grid));

        Set<Hex> reached = new HashSet<>();
        ArrayDeque<Hex> open = new ArrayDeque<>();
        reached.add(anchors.get(0));
        open.add(anchors.get(0));
        while (!open.isEmpty()) {
            Hex current = open.removeFirst();
            HexEntry currentEntry = grid.get(current);
            for (int direction = 0; direction < 6; direction++) {
                Hex target = current.neighbour(direction);
                HexEntry targetEntry = grid.get(target);
                if (targetEntry == null || targetEntry.type < 1 || reached.contains(target)) continue;
                if (AspectComposition.connects(currentEntry.aspect, targetEntry.aspect, aspects, discovered)) {
                    reached.add(target);
                    open.addLast(target);
                }
            }
        }

        if (!reached.containsAll(anchors)) return new CompletionResult(false, Map.copyOf(grid));
        Map<Hex, HexEntry> retained = new HashMap<>();
        grid.forEach((hex, entry) -> {
            if (entry.type == 1 || reached.contains(hex)) retained.put(hex, entry);
        });
        return new CompletionResult(true, Map.copyOf(retained));
    }

    public record Hex(int q, int r) {
        public Hex neighbour(int direction) {
            if (direction < 0 || direction >= NEIGHBOURS.length) {
                throw new IllegalArgumentException("direction must be between 0 and 5");
            }
            return new Hex(q + NEIGHBOURS[direction][0], r + NEIGHBOURS[direction][1]);
        }

        @Override
        public String toString() {
            return q + ":" + r;
        }
    }

    public record HexEntry(@Nullable ResourceLocation aspect, int type) {
        public HexEntry {
            if (type < 0) throw new IllegalArgumentException("type must be non-negative");
        }

        public static HexEntry empty() {
            return new HexEntry(null, 0);
        }
    }

    public record CompletionResult(boolean complete, Map<Hex, HexEntry> retained) {
        public CompletionResult {
            retained = Map.copyOf(retained);
        }
    }
}
