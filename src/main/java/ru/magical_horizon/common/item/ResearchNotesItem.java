package ru.magical_horizon.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import ru.magical_horizon.common.research.ResearchManager;
import ru.magical_horizon.common.research.ResearchNoteData;

import java.util.List;


public final class ResearchNotesItem extends Item {
    public ResearchNotesItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ResearchNoteData note = ResearchNoteData.read(stack);
        if (note == null || !note.complete()) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (!ResearchManager.completeFromDiscovery(serverPlayer, stack)) {
                player.displayClientMessage(Component.translatable("tc.researcherror"), true);
                return InteractionResultHolder.fail(stack);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Component getName(ItemStack stack) {
        ResearchNoteData note = ResearchNoteData.read(stack);
        return Component.translatable(note != null && note.complete()
                ? "item.magical_horizon.discovery"
                : "item.magical_horizon.research_notes");
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        ResearchNoteData note = ResearchNoteData.read(stack);
        if (note != null && !note.key().isBlank()) {
            tooltip.add(Component.translatable("tc.research_name." + note.key()).withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("tc.research_text." + note.key()).withStyle(ChatFormatting.ITALIC));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
