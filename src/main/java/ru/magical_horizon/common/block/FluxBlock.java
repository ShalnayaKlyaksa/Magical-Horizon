package ru.magical_horizon.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.magical_horizon.common.registry.ModMobEffects;

public final class FluxBlock extends Block {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 7);
    private final boolean gas;

    public FluxBlock(Properties properties, boolean gas) {
        super(properties);
        this.gas = gas;
        registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (gas) return Shapes.empty();
        return Block.box(0, 0, 0, 16, Math.max(2, (state.getValue(LEVEL) + 1) * 2), 16);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        int amount = state.getValue(LEVEL);
        if (gas) {
            if (!level.isClientSide && level.random.nextInt(10) == 0 && entity instanceof LivingEntity living
                    && living.getMobType() != net.minecraft.world.entity.MobType.UNDEAD
                    && !living.hasEffect(ModMobEffects.VIS_EXHAUST.get()) && !living.hasEffect(MobEffects.CONFUSION)) {
                if (level.random.nextBoolean()) {
                    living.addEffect(new MobEffectInstance(ModMobEffects.VIS_EXHAUST.get(), 1200, amount / 3, true, true));
                } else {
                    living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80 + amount * 20));
                }
                level.setBlock(pos, amount > 0 ? state.setValue(LEVEL, amount - 1) : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
            return;
        }

        double viscosity = 1.0D - (amount + 1) / 8.0D;
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(viscosity, 1.0D, viscosity));
        if (!level.isClientSide && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(ModMobEffects.VIS_EXHAUST.get(), 600, amount / 3, true, true));
        }
    }
}
