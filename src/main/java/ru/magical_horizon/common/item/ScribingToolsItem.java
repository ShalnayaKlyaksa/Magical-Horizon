package ru.magical_horizon.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import ru.magical_horizon.common.block.ResearchTableBlock;
import ru.magical_horizon.common.block.ResearchTablePart;
import ru.magical_horizon.common.block.entity.ResearchTableBlockEntity;
import ru.magical_horizon.common.registry.ModBlocks;


public final class ScribingToolsItem extends Item {
    public ScribingToolsItem(Properties properties) {
        super(properties.stacksTo(1).durability(100));
    }

    
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos mainPos = context.getClickedPos();
        if (!level.getBlockState(mainPos).is(ModBlocks.TABLE.get())) return InteractionResult.PASS;

        Direction partnerDirection = null;
        
        for (Direction direction : new Direction[]{
                Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
        }) {
            if (level.getBlockState(mainPos.relative(direction)).is(ModBlocks.TABLE.get())) {
                partnerDirection = direction;
                break;
            }
        }
        if (partnerDirection == null) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos partnerPos = mainPos.relative(partnerDirection);
        Direction facing = partnerDirection.getClockWise();
        var left = ModBlocks.RESEARCH_TABLE.get().defaultBlockState()
                .setValue(ResearchTableBlock.FACING, facing)
                .setValue(ResearchTableBlock.PART, ResearchTablePart.LEFT);
        var right = left.setValue(ResearchTableBlock.PART, ResearchTablePart.RIGHT);

        
        level.setBlock(mainPos, left, Block.UPDATE_CLIENTS);
        level.setBlock(partnerPos, right, Block.UPDATE_ALL);
        level.sendBlockUpdated(mainPos, left, left, Block.UPDATE_ALL);

        if (level.getBlockEntity(mainPos) instanceof ResearchTableBlockEntity table) {
            ItemStack installedTools = context.getItemInHand().copy();
            installedTools.setCount(1);
            table.setItem(0, installedTools);
        }
        Player player = context.getPlayer();
        if (player == null || !player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
