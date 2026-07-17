package ru.magical_horizon.common.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.common.block.EssentiaLampBlock;
import ru.magical_horizon.common.essentia.EssentiaHelper;
import ru.magical_horizon.common.essentia.EssentiaTransport;
import ru.magical_horizon.common.registry.ModBlockEntities;

import java.util.Collections;
import java.util.List;

public final class EssentiaLampBlockEntity extends BlockEntity implements EssentiaTransport {
    public enum Kind { GROWTH, FERTILITY }
    private final Kind kind;
    private int charges;
    private boolean reserve;
    private int ticks;
    private int drawDelay;

    public EssentiaLampBlockEntity(BlockPos pos, BlockState state) { this(pos, state, kindFor(state)); }
    public EssentiaLampBlockEntity(BlockPos pos, BlockState state, Kind kind) {
        super(ModBlockEntities.ESSENTIA_LAMP.get(), pos, state);
        this.kind = kind;
        this.charges = kind == Kind.GROWTH ? -1 : 0;
    }
    private static Kind kindFor(BlockState state) {
        return state.is(ru.magical_horizon.common.registry.ModBlocks.LAMP_OF_FERTILITY.get()) ? Kind.FERTILITY : Kind.GROWTH;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EssentiaLampBlockEntity lamp) {
        lamp.ticks++;
        if (lamp.kind == Kind.GROWTH) lamp.tickGrowth((ServerLevel) level);
        else lamp.tickFertility((ServerLevel) level);
        boolean lit = lamp.kind == Kind.GROWTH ? lamp.charges > 0 : lamp.charges > 1;
        if (state.getValue(EssentiaLampBlock.LIT) != lit)
            level.setBlock(pos, state.setValue(EssentiaLampBlock.LIT, lit), 3);
    }

    private void tickGrowth(ServerLevel level) {
        if (charges <= 0) {
            if (reserve) { charges = 100; reserve = false; sync(); }
            else if (drawEssentia(level)) { charges = 100; sync(); }
        }
        if (!reserve && drawEssentia(level)) { reserve = true; sync(); }
        if (charges == 0) { charges = -1; sync(); }
        if (charges <= 0) return;
        int radius = 6;
        int x = worldPosition.getX() + level.random.nextInt(radius * 2 + 1) - radius;
        int z = worldPosition.getZ() + level.random.nextInt(radius * 2 + 1) - radius;
        for (int y = worldPosition.getY() + radius; y >= worldPosition.getY() - radius; y--) {
            BlockPos target = new BlockPos(x, y, z);
            if (target.distSqr(worldPosition) >= radius * radius) continue;
            BlockState plant = level.getBlockState(target);
            if (!(plant.getBlock() instanceof BonemealableBlock growable)
                    || !growable.isValidBonemealTarget(level, target, plant, false)) continue;
            if (growable.isBonemealSuccess(level, level.random, target, plant)) {
                growable.performBonemeal(level, level.random, target, plant);
                charges--;
                sync();
            }
            return;
        }
    }

    private void tickFertility(ServerLevel level) {
        if (charges < 4 && drawEssentia(level)) { charges++; sync(); }
        if (charges <= 1 || ticks % 300 != 0) return;
        List<Animal> animals = level.getEntitiesOfClass(Animal.class, new AABB(worldPosition).inflate(7),
                animal -> animal.getAge() == 0 && !animal.isInLove());
        Collections.shuffle(animals, new java.util.Random(level.random.nextLong()));
        for (Animal first : animals) {
            long sameSpecies = animals.stream().filter(other -> other.getClass() == first.getClass()).count();
            if (sameSpecies > 7) continue;
            Animal partner = animals.stream().filter(other -> other != first && other.getClass() == first.getClass()).findFirst().orElse(null);
            if (partner != null) {
                first.setInLove(null); partner.setInLove(null);
                charges -= 2; sync();
                return;
            }
        }
    }

    private boolean drawEssentia(ServerLevel level) {
        if (++drawDelay % 5 != 0) return false;
        Direction connection = getBlockState().getValue(EssentiaLampBlock.FACING);
        EssentiaTransport source = EssentiaHelper.transportAt(level, worldPosition, connection);
        if (source == null || !source.canOutputTo(connection.getOpposite())) return false;
        ResourceLocation wanted = wantedAspect();
        if (source.getSuctionAmount(connection.getOpposite()) >= getSuctionAmount(connection)) return false;
        return source.takeEssentia(wanted, 1, connection.getOpposite()) == 1;
    }

    private ResourceLocation wantedAspect() { return kind == Kind.GROWTH ? BuiltInAspects.HERBA : BuiltInAspects.VICTUS; }
    private Direction connectionFace() { return getBlockState().getValue(EssentiaLampBlock.FACING); }
    @Override public boolean isConnectable(Direction face) { return face == connectionFace(); }
    @Override public boolean canInputFrom(Direction face) { return face == connectionFace(); }
    @Override public boolean canOutputTo(Direction face) { return false; }
    @Override public void setSuction(@Nullable ResourceLocation aspect, int amount) {}
    @Override public @Nullable ResourceLocation getSuctionType(Direction face) { return wantedAspect(); }
    @Override public int getSuctionAmount(Direction face) {
        if (face != connectionFace()) return 0;
        return kind == Kind.GROWTH ? ((!reserve || charges <= 0) ? 128 : 0) : 128 - charges * 10;
    }
    @Override public @Nullable ResourceLocation getEssentiaType(Direction face) { return null; }
    @Override public int getEssentiaAmount(Direction face) { return 0; }
    @Override public int takeEssentia(ResourceLocation aspect, int amount, Direction face) { return 0; }
    @Override public int addEssentia(ResourceLocation aspect, int amount, Direction face) { return 0; }
    @Override public int getMinimumSuction() { return 0; }

    private void sync() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag); tag.putString("Kind", kind.name()); tag.putInt("Charges", charges); tag.putBoolean("Reserve", reserve);
    }
    @Override public void load(CompoundTag tag) { super.load(tag); charges = tag.getInt("Charges"); reserve = tag.getBoolean("Reserve"); }
}
