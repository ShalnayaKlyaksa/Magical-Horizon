package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuraNodeBlockEntityTest {
    @Test
    void initialVisIsStableForWorldPosition() {
        BlockPos pos = new BlockPos(128, 72, -45);

        assertEquals(
                AuraNodeBlockEntity.createInitialVis(pos),
                AuraNodeBlockEntity.createInitialVis(pos)
        );
    }

    @Test
    void initialVisContainsAUsefulPrimalSelection() {
        AspectList vis = AuraNodeBlockEntity.createInitialVis(BlockPos.ZERO);

        assertFalse(vis.isEmpty());
        assertTrue(vis.size() >= 2 && vis.size() <= 5);
        assertTrue(vis.totalAmount() >= 20);
    }
}
