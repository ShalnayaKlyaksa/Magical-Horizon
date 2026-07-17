package ru.magical_horizon.common.research;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import net.minecraft.util.RandomSource;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ResearchNoteDataTest {
    @Test
    void roundTripsTheTc4ResearchNoteNbtShape() {
        Map<ResearchHexGrid.Hex, ResearchHexGrid.HexEntry> grid = new LinkedHashMap<>();
        grid.put(new ResearchHexGrid.Hex(-2, 1), new ResearchHexGrid.HexEntry(id("aer"), 1));
        grid.put(new ResearchHexGrid.Hex(-1, 1), ResearchHexGrid.HexEntry.empty());
        ResearchNoteData original = new ResearchNoteData("ALUMENTUM", 0xFF5A01, false, 0, grid);
        CompoundTag tag = new CompoundTag();

        original.write(tag);
        ResearchNoteData decoded = ResearchNoteData.read(tag);

        assertEquals(original, decoded);
        assertEquals("ALUMENTUM", tag.getString("key"));
        assertFalse(tag.getBoolean("complete"));
        assertEquals(2, tag.getList("hexgrid", 10).size());
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("magical_horizon", path);
    }

    @Test
    void createsTheSameRadiusAndBlankCountAsTc4() {
        ResearchNoteData note = ResearchNoteData.create(
                "TEST", 0xFFFFFF, 2, java.util.List.of(id("aer"), id("ignis")), RandomSource.create(7)
        );

        assertEquals(33, note.grid().size()); 
        assertEquals(2, note.grid().values().stream().filter(entry -> entry.type() == 1).count());
    }
}
