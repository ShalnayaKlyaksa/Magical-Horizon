package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.block.entity.ResearchTableBlockEntity;
import ru.magical_horizon.common.network.ModNetwork;

public final class ResearchTableBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<ResearchTablePart> PART =
            EnumProperty.create("part", ResearchTablePart.class);

    public ResearchTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(PART, ResearchTablePart.LEFT));
    }

    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == ResearchTablePart.LEFT
                ? new ResearchTableBlockEntity(pos, state)
                : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || state.getValue(PART) != ResearchTablePart.LEFT ? null : createTickerHelper(
                type,
                ru.magical_horizon.common.registry.ModBlockEntities.RESEARCH_TABLE.get(),
                ResearchTableBlockEntity::serverTick
        );
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos mainPos = mainPos(state, pos);
        if (!level.isClientSide && hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer serverPlayer) {
            MenuProvider provider = level.getBlockEntity(mainPos) instanceof MenuProvider menuProvider ? menuProvider : null;
            if (provider != null) {
                ModNetwork.sendAspectRegistry(serverPlayer);
                ModNetwork.sendKnowledge(serverPlayer);
                NetworkHooks.openScreen(serverPlayer, provider, mainPos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos partnerPos = context.getClickedPos().relative(partnerDirection(facing));
        if (!context.getLevel().getBlockState(partnerPos).canBeReplaced(context)
                || !context.getLevel().getWorldBorder().isWithinBounds(partnerPos)) return null;
        return defaultBlockState().setValue(FACING, facing).setValue(PART, ResearchTablePart.LEFT);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            BlockPos partnerPos = pos.relative(partnerDirection(state.getValue(FACING)));
            level.setBlock(partnerPos, state.setValue(PART, ResearchTablePart.RIGHT), Block.UPDATE_ALL);
            level.blockUpdated(pos, this);
            state.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighbour,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighbourPos
    ) {
        Direction expected = state.getValue(PART) == ResearchTablePart.LEFT
                ? partnerDirection(state.getValue(FACING))
                : partnerDirection(state.getValue(FACING)).getOpposite();
        if (direction == expected && (!neighbour.is(this)
                || neighbour.getValue(FACING) != state.getValue(FACING)
                || neighbour.getValue(PART) == state.getValue(PART))) {
            
            return ru.magical_horizon.common.registry.ModBlocks.TABLE.get().defaultBlockState();
        }
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!oldState.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ResearchTableBlockEntity table) {
            Containers.dropContents(level, pos, table);
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(oldState, level, pos, newState, moving);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    private static Direction partnerDirection(Direction facing) {
        return facing.getCounterClockWise();
    }

    private static BlockPos otherPos(BlockState state, BlockPos pos) {
        Direction direction = partnerDirection(state.getValue(FACING));
        return state.getValue(PART) == ResearchTablePart.LEFT
                ? pos.relative(direction)
                : pos.relative(direction.getOpposite());
    }

    private static BlockPos mainPos(BlockState state, BlockPos pos) {
        return state.getValue(PART) == ResearchTablePart.LEFT ? pos : otherPos(state, pos);
    }
}
