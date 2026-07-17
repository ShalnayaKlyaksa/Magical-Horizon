package ru.magical_horizon.common.research;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.magical_horizon.api.aspect.AspectList;
import ru.magical_horizon.api.aspect.BuiltInAspects;







public final class ObjectAspectTags {
    private ObjectAspectTags() {
    }

    public static AspectList forBlock(BlockState state) {
        AspectList exact = Tc4ObjectAspectTags.exactForBlock(state);
        if (!exact.isEmpty()) return exact;
        if (state.is(BlockTags.LOGS)) return aspects(BuiltInAspects.ARBOR, 4);
        if (state.is(BlockTags.PLANKS)) return aspects(BuiltInAspects.ARBOR, 1);
        if (state.is(BlockTags.LEAVES)) return aspects(BuiltInAspects.HERBA, 1);
        if (state.is(BlockTags.SAPLINGS)) {
            return AspectList.builder().add(BuiltInAspects.ARBOR, 1).add(BuiltInAspects.HERBA, 2).build();
        }
        if (state.is(Blocks.STONE)) return aspects(BuiltInAspects.TERRA, 2);
        if (state.is(Blocks.COBBLESTONE)) {
            return AspectList.builder().add(BuiltInAspects.TERRA, 1).add(BuiltInAspects.PERDITIO, 1).build();
        }
        if (state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)) return aspects(BuiltInAspects.TERRA, 2);
        if (state.is(Blocks.PODZOL) || state.is(Blocks.GRASS_BLOCK)) {
            return AspectList.builder().add(BuiltInAspects.TERRA, 1).add(BuiltInAspects.HERBA, 1).build();
        }
        if (state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)) {
            return AspectList.builder().add(BuiltInAspects.TERRA, 1).add(BuiltInAspects.PERDITIO, 1).build();
        }
        if (state.is(Blocks.GRAVEL)) return aspects(BuiltInAspects.TERRA, 2);
        if (state.is(Blocks.WATER)) return aspects(BuiltInAspects.AQUA, 4);
        if (state.is(Blocks.LAVA)) {
            return AspectList.builder().add(BuiltInAspects.IGNIS, 3).add(BuiltInAspects.TERRA, 1).build();
        }
        if (state.is(Blocks.OBSIDIAN)) {
            return AspectList.builder()
                    .add(BuiltInAspects.VACUOS, 16)
                    .add(BuiltInAspects.PERDITIO, 16)
                    .add(BuiltInAspects.TERRA, 16)
                    .add(BuiltInAspects.TENEBRAE, 16)
                    .build();
        }
        if (state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE)) return aspects(BuiltInAspects.VITREUS, 1);
        if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)) return aspects(BuiltInAspects.LUX, 1);
        if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) return aspects(BuiltInAspects.IGNIS, 4);
        return AspectList.empty();
    }

    private static AspectList aspects(net.minecraft.resources.ResourceLocation aspect, int amount) {
        return AspectList.of(aspect, amount);
    }
}
