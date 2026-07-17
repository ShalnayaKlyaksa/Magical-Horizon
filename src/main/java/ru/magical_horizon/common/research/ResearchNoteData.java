package ru.magical_horizon.common.research;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.MagicalHorizon;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;


public record ResearchNoteData(
        String key,
        int color,
        boolean complete,
        int copies,
        Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> grid
) {
    public ResearchNoteData {
        grid = Map.copyOf(grid);
    }

    @Nullable
    public static ResearchNoteData read(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? null : read(tag);
    }

    @Nullable
    public static ResearchNoteData read(CompoundTag tag) {
        if (!tag.contains("key", Tag.TAG_STRING) || !tag.contains("hexgrid", Tag.TAG_LIST)) {
            return null;
        }
        Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> grid = new LinkedHashMap<>();
        ListTag encoded = tag.getList("hexgrid", Tag.TAG_COMPOUND);
        for (int index = 0; index < encoded.size(); index++) {
            CompoundTag entry = encoded.getCompound(index);
            ResearchHexGrid.Hex hex = new ResearchHexGrid.Hex(entry.getByte("hexq"), entry.getByte("hexr"));
            ResourceLocation aspect = decodeAspect(entry.getString("aspect"));
            grid.put(hex, new ResearchHexGrid.HexEntry(aspect, Byte.toUnsignedInt(entry.getByte("type"))));
        }
        return new ResearchNoteData(
                tag.getString("key"), tag.getInt("color"), tag.getBoolean("complete"),
                tag.getInt("copies"), grid
        );
    }

    public void write(ItemStack stack) {
        write(stack.getOrCreateTag());
    }

    public void write(CompoundTag tag) {
        tag.putString("key", key);
        tag.putInt("color", color);
        tag.putBoolean("complete", complete);
        tag.putInt("copies", copies);
        ListTag encoded = new ListTag();
        grid.forEach((hex, value) -> {
            CompoundTag entry = new CompoundTag();
            entry.putByte("hexq", (byte) hex.q());
            entry.putByte("hexr", (byte) hex.r());
            entry.putByte("type", (byte) value.type());
            if (value.aspect() != null) entry.putString("aspect", encodeAspect(value.aspect()));
            encoded.add(entry);
        });
        tag.put("hexgrid", encoded);
    }

    public ResearchNoteData withGrid(Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> newGrid) {
        return new ResearchNoteData(key, color, complete, copies, newGrid);
    }

    public ResearchNoteData completed(Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> retained) {
        return new ResearchNoteData(key, color, true, copies, retained);
    }

    
    public static ResearchNoteData create(
            String key,
            int color,
            int complexity,
            List<ResourceLocation> researchAspects,
            RandomSource random
    ) {
        if (researchAspects.isEmpty()) throw new IllegalArgumentException("Research note requires at least one aspect");
        int radius = 1 + Math.min(3, complexity);
        Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> grid =
                new LinkedHashMap<>(ResearchHexGrid.emptyGrid(radius));
        List<ResearchHexGrid.Hex> ring = ResearchHexGrid.ring(radius);
        float spacing = ring.size() / (float) researchAspects.size();
        random.nextInt(ring.size()); 
        float ringPosition = 0.0F;
        for (ResourceLocation aspect : researchAspects) {
            ResearchHexGrid.Hex hex = ring.get(Math.round(ringPosition));
            grid.put(hex, new ResearchHexGrid.HexEntry(aspect, 1));
            ringPosition += spacing;
        }

        if (complexity > 1) {
            int blanks = complexity * 2;
            int attempts = 0;
            while (blanks > 0 && attempts++ < 100_000) {
                List<ResearchHexGrid.Hex> candidates = new ArrayList<>(grid.keySet());
                ResearchHexGrid.Hex candidate = candidates.get(random.nextInt(candidates.size()));
                ResearchHexGrid.HexEntry entry = grid.get(candidate);
                if (entry == null || entry.type() != 0) continue;
                boolean removable = true;
                for (int direction = 0; direction < 6 && removable; direction++) {
                    ResearchHexGrid.Hex neighbour = candidate.neighbour(direction);
                    ResearchHexGrid.HexEntry neighbourEntry = grid.get(neighbour);
                    if (neighbourEntry != null && neighbourEntry.type() == 1) {
                        int remainingNeighbours = 0;
                        for (int adjacent = 0; adjacent < 6; adjacent++) {
                            if (grid.containsKey(neighbour.neighbour(adjacent))) remainingNeighbours++;
                            if (remainingNeighbours >= 2) break;
                        }
                        if (remainingNeighbours < 2) removable = false;
                    }
                }
                if (removable) {
                    grid.remove(candidate);
                    blanks--;
                }
            }
            if (blanks > 0) throw new IllegalStateException("Unable to carve TC4 research grid");
        }
        return new ResearchNoteData(key, color, false, 0, grid);
    }

    private static String encodeAspect(ResourceLocation aspect) {
        return aspect.getNamespace().equals(MagicalHorizon.MOD_ID) ? aspect.getPath() : aspect.toString();
    }

    @Nullable
    private static ResourceLocation decodeAspect(String value) {
        if (value == null || value.isBlank()) return null;
        return value.indexOf(':') >= 0 ? ResourceLocation.tryParse(value) : MagicalHorizon.id(value);
    }
}
