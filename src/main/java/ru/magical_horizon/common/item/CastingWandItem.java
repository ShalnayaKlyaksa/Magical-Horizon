package ru.magical_horizon.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.api.wand.WandCapMaterial;
import ru.magical_horizon.api.wand.WandRodMaterial;
import ru.magical_horizon.api.wand.VisDiscountGear;
import ru.magical_horizon.client.renderer.WandItemRenderer;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.block.entity.AuraNodeBlockEntity;
import ru.magical_horizon.common.block.entity.ArcaneWorkbenchBlockEntity;
import ru.magical_horizon.common.block.entity.CrucibleBlockEntity;
import ru.magical_horizon.common.block.TableBlock;
import ru.magical_horizon.common.block.ArcaneWorkbenchBlock;
import ru.magical_horizon.common.registry.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import ru.magical_horizon.common.research.PlayerKnowledgeSavedData;
import ru.magical_horizon.common.block.entity.InfusionMatrixBlockEntity;

import java.text.DecimalFormat;
import java.util.List;
import java.util.function.Consumer;


public final class CastingWandItem extends Item {
    private static final String TAG_ROD = "rod";
    private static final String TAG_CAP = "cap";
    private static final String TAG_NODE = "mhDrainNode";
    private static final DecimalFormat VIS_FORMAT = new DecimalFormat("0.##");
    public static final List<ResourceLocation> PRIMALS = List.of(
            BuiltInAspects.AER, BuiltInAspects.TERRA, BuiltInAspects.IGNIS,
            BuiltInAspects.AQUA, BuiltInAspects.ORDO, BuiltInAspects.PERDITIO
    );

    public CastingWandItem(Properties properties) {
        super(properties);
    }

    public static ItemStack create(WandRodMaterial rod, WandCapMaterial cap) {
        ItemStack stack = new ItemStack(ru.magical_horizon.common.registry.ModItems.CASTING_WAND.get());
        setRod(stack, rod);
        setCap(stack, cap);
        return stack;
    }

    public static ItemStack createFull(WandRodMaterial rod, WandCapMaterial cap) {
        ItemStack stack = create(rod, cap);
        for (ResourceLocation aspect : PRIMALS) addVis(stack, aspect, rod.capacity(), true);
        return stack;
    }

    public static WandRodMaterial getRod(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? WandRodMaterial.WOOD : WandRodMaterial.byTag(tag.getString(TAG_ROD));
    }

    public static void setRod(ItemStack stack, WandRodMaterial rod) {
        stack.getOrCreateTag().putString(TAG_ROD, rod.tag());
    }

    public static WandCapMaterial getCap(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? WandCapMaterial.IRON : WandCapMaterial.byTag(tag.getString(TAG_CAP));
    }

    public static void setCap(ItemStack stack, WandCapMaterial cap) {
        stack.getOrCreateTag().putString(TAG_CAP, cap.tag());
    }

    
    public static int getMaxVis(ItemStack stack) {
        return getRod(stack).capacity() * 100;
    }

    public static int getVis(ItemStack stack, ResourceLocation aspect) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : Math.max(0, tag.getInt(visKey(aspect)));
    }

    public static void setVis(ItemStack stack, ResourceLocation aspect, int centivis) {
        stack.getOrCreateTag().putInt(visKey(aspect), Math.max(0, Math.min(centivis, getMaxVis(stack))));
    }

    
    public static int addVis(ItemStack stack, ResourceLocation aspect, int amount, boolean apply) {
        if (!PRIMALS.contains(aspect) || amount <= 0) return amount;
        int stored = getVis(stack, aspect) + amount * 100;
        int leftover = Math.max(stored - getMaxVis(stack), 0);
        if (apply) setVis(stack, aspect, Math.min(stored, getMaxVis(stack)));
        return leftover / 100;
    }

    public static float consumptionModifier(ItemStack stack, ResourceLocation aspect) {
        return consumptionModifier(stack, aspect, null);
    }

    public static float consumptionModifier(ItemStack stack, ResourceLocation aspect, @Nullable LivingEntity wearer) {
        int discount = 0;
        if (wearer != null) {
            for (ItemStack armor : wearer.getArmorSlots()) {
                if (armor.getItem() instanceof VisDiscountGear gear) {
                    discount += gear.getVisDiscount(armor, wearer, aspect);
                }
            }
        }
        
        return Math.max(0.1F, getCap(stack).costModifier(aspect) - discount / 100.0F);
    }

    public static boolean consumeVis(ItemStack stack, ResourceLocation aspect, int centivis, boolean apply) {
        return consumeVis(stack, null, aspect, centivis, apply);
    }

    public static boolean consumeVis(ItemStack stack, @Nullable LivingEntity wearer,
                                     ResourceLocation aspect, int centivis, boolean apply) {
        int cost = (int) (centivis * consumptionModifier(stack, aspect, wearer));
        if (getVis(stack, aspect) < cost) return false;
        if (apply) setVis(stack, aspect, getVis(stack, aspect) - cost);
        return true;
    }

    @Override
    public Component getName(ItemStack stack) {
        WandCapMaterial cap = getCap(stack);
        WandRodMaterial rod = getRod(stack);
        return Component.translatable("item.magical_horizon.casting_wand.composed",
                Component.translatable("item.Wand." + cap.tag() + ".cap"),
                Component.translatable("item.Wand." + rod.tag() + ".rod"),
                Component.translatable("item.Wand.wand.obj"));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int averageCost = Math.round(PRIMALS.stream()
                .map(getCap(stack)::costModifier)
                .reduce(0.0F, Float::sum) / PRIMALS.size() * 100.0F);
        tooltip.add(Component.translatable("item.capacity.text")
                .append(" " + getRod(stack).capacity())
                .append(Component.literal(" (" + averageCost + "% ")
                        .append(Component.translatable("tc.vis.costavg"))
                        .append(")"))
                .withStyle(ChatFormatting.GOLD));

        for (ResourceLocation aspect : PRIMALS) {
            AspectDefinition definition = AspectRegistryManager.client().get(aspect).orElse(null);
            Component name = Component.translatable("aspect." + aspect.getNamespace() + "." + aspect.getPath());
            if (definition != null) name = name.copy().withStyle(style -> style.withColor(definition.color()));
            tooltip.add(Component.literal(" ").append(name).append(" x ")
                    .append(VIS_FORMAT.format(getVis(stack, aspect) / 100.0F))
                    .append(Component.literal(" (" + Math.round(consumptionModifier(stack, aspect) * 100.0F) + "%)")));
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        
        
        return UseAnim.NONE;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        if (level.getBlockEntity(pos) instanceof InfusionMatrixBlockEntity matrix) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) matrix.onWandRightClick(serverPlayer);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (level.getBlockEntity(pos) instanceof CrucibleBlockEntity crucible && player.isShiftKeyDown()) {
            if (!level.isClientSide) crucible.spillRemnants();
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        var state = level.getBlockState(pos);
        if (state.is(ModBlocks.TABLE.get())) {
            if (!level.isClientSide) {
                var replacement = ModBlocks.ARCANE_WORKBENCH.get().defaultBlockState()
                        .setValue(ArcaneWorkbenchBlock.AXIS, state.getValue(TableBlock.AXIS));
                level.setBlock(pos, replacement, net.minecraft.world.level.block.Block.UPDATE_ALL);
                if (level.getBlockEntity(pos) instanceof ArcaneWorkbenchBlockEntity table) {
                    table.setItem(ArcaneWorkbenchBlockEntity.WAND_SLOT, context.getItemInHand().copy());
                    player.setItemInHand(context.getHand(), ItemStack.EMPTY);
                }
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (state.is(Blocks.CAULDRON) || state.is(Blocks.WATER_CAULDRON)) {
            if (!level.isClientSide) {
                int water = 0;
                if (state.hasProperty(LayeredCauldronBlock.LEVEL)) {
                    water = Math.round(state.getValue(LayeredCauldronBlock.LEVEL) / 3.0F * CrucibleBlockEntity.CAPACITY);
                }
                level.setBlock(pos, ModBlocks.CRUCIBLE.get().defaultBlockState(),
                        net.minecraft.world.level.block.Block.UPDATE_ALL);
                if (level.getBlockEntity(pos) instanceof CrucibleBlockEntity crucible) crucible.setWater(water);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!(level.getBlockEntity(pos) instanceof AuraNodeBlockEntity)) return InteractionResult.PASS;
        context.getItemInHand().getOrCreateTag().putLong(TAG_NODE, context.getClickedPos().asLong());
        player.startUsingItem(context.getHand());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseTicks) {
        if (level.isClientSide || !(living instanceof ServerPlayer player)) return;
        int elapsed = getUseDuration(stack) - remainingUseTicks;
        if (elapsed % 5 != 0) return;
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_NODE)) {
            player.stopUsingItem();
            return;
        }
        BlockPos nodePos = BlockPos.of(tag.getLong(TAG_NODE));
        HitResult target = player.pick(6.0D, 0.0F, false);
        if (!(target instanceof BlockHitResult blockHit) || !blockHit.getBlockPos().equals(nodePos)
                || !(level.getBlockEntity(nodePos) instanceof AuraNodeBlockEntity node)) {
            player.stopUsingItem();
            return;
        }
        if (!drainNode(player, stack, node)) {
            
            
            player.stopUsingItem();
        }
    }

    private static boolean drainNode(ServerPlayer player, ItemStack stack, AuraNodeBlockEntity node) {
        var research = PlayerKnowledgeSavedData.get(player).knowledge(player).completedResearch();
        boolean preserve = !player.isShiftKeyDown()
                && research.contains("NODEPRESERVE")
                && getRod(stack) != WandRodMaterial.WOOD
                && getCap(stack) != WandCapMaterial.IRON;
        ResourceLocation aspect = WandVisSelection.select(
                node.vis(), PRIMALS, candidate -> getVis(stack, candidate), getMaxVis(stack), preserve
        );
        if (aspect == null) return false;

        int tap = 1 + (research.contains("NODETAPPER1") ? 1 : 0) + (research.contains("NODETAPPER2") ? 1 : 0);
        int nodeAmount = node.vis().get(aspect);
        tap = Math.min(tap, nodeAmount);
        if (preserve && tap == nodeAmount) tap--;
        if (tap <= 0) return false;

        
        
        int remainder = addVis(stack, aspect, tap, true);
        int transferred = tap - remainder;
        if (transferred <= 0) return false;

        node.setDrainColor(AspectRegistryManager.server().get(aspect)
                .map(AspectDefinition::color).orElse(0xFFFFFF));
        return node.takeFromContainer(aspect, transferred);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeCharged) {
        CompoundTag tag = stack.getTag();
        if (tag != null) tag.remove(TAG_NODE);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player) || player.tickCount % 200 != 0) return;
        ResourceLocation aspect = getRod(stack).regenerationAspect();
        if (aspect != null && getVis(stack, aspect) < getMaxVis(stack) / 10) {
            addVis(stack, aspect, 1, true);
        }
    }

    private static String visKey(ResourceLocation aspect) {
        return aspect.getPath();
    }

    @Nullable
    public static BlockPos getDrainNode(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAG_NODE) ? BlockPos.of(tag.getLong(TAG_NODE)) : null;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private WandItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new WandItemRenderer();
                return renderer;
            }
        });
    }
}
