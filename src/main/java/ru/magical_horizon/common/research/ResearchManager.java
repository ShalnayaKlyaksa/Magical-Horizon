package ru.magical_horizon.common.research;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ru.magical_horizon.client.research.Tc4ResearchCatalog;
import ru.magical_horizon.common.aspect.AspectRegistryManager;
import ru.magical_horizon.common.item.ResearchNotesItem;
import ru.magical_horizon.common.item.ScribingToolsItem;
import ru.magical_horizon.common.network.ModNetwork;
import ru.magical_horizon.common.registry.ModItems;
import ru.magical_horizon.common.registry.ModSounds;


public final class ResearchManager {
    private ResearchManager() {
    }

    public static boolean isComplete(PlayerKnowledgeSavedData.PlayerKnowledge knowledge, String key) {
        Tc4ResearchCatalog.Entry entry = Tc4ResearchCatalog.entry(key);
        return entry != null && entry.automatic() || knowledge.completedResearch().contains(key);
    }

    public static boolean hasRequisites(PlayerKnowledgeSavedData.PlayerKnowledge knowledge,
                                        Tc4ResearchCatalog.Entry entry) {
        return entry.parents().stream().allMatch(parent -> isComplete(knowledge, parent));
    }

    public static boolean hasNote(ServerPlayer player, String key) {
        return findNote(player, key) >= 0;
    }

    public static int findNote(ServerPlayer player, String key) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            ResearchNoteData data = ResearchNoteData.read(stack);
            if (stack.getItem() instanceof ResearchNotesItem && data != null && data.key().equals(key)) return slot;
        }
        return -1;
    }

    public static boolean createNoteForPlayer(ServerPlayer player, String key) {
        Tc4ResearchCatalog.Entry entry = Tc4ResearchCatalog.entry(key);
        Tc4ResearchCatalog.ResearchData research = Tc4ResearchCatalog.researchData(key);
        PlayerKnowledgeSavedData data = PlayerKnowledgeSavedData.get(player);
        PlayerKnowledgeSavedData.PlayerKnowledge knowledge = data.knowledge(player);
        if (entry == null || research == null || research.aspects().isEmpty()
                || isComplete(knowledge, key) || !hasRequisites(knowledge, entry) || hasNote(player, key)) {
            return false;
        }

        int paperSlot = findPaper(player);
        int inkSlot = findInk(player);
        if (paperSlot < 0 || inkSlot < 0) return false;

        ItemStack paper = player.getInventory().getItem(paperSlot);
        paper.shrink(1);
        ItemStack tools = player.getInventory().getItem(inkSlot);
        damageInk(tools);

        ResourceLocation primary = research.primaryAspect();
        int color = primary == null ? 0x999999
                : AspectRegistryManager.server().get(primary).map(definition -> definition.color()).orElse(0x999999);
        ItemStack note = new ItemStack(ModItems.RESEARCH_NOTES.get());
        ResearchNoteData.create(
                key,
                color,
                research.complexity(),
                research.aspects().keySet().stream().toList(),
                player.getRandom()
        ).write(note);
        if (!player.getInventory().add(note)) player.drop(note, false);
        player.containerMenu.broadcastChanges();
        player.level().playSound(null, player.blockPosition(), ModSounds.WRITE.get(),
                SoundSource.PLAYERS, 0.75F, 1.0F);
        return true;
    }

    public static boolean completeFromDiscovery(ServerPlayer player, ItemStack stack) {
        ResearchNoteData note = ResearchNoteData.read(stack);
        if (note == null || !note.complete()) return false;
        Tc4ResearchCatalog.Entry entry = Tc4ResearchCatalog.entry(note.key());
        if (entry == null) return false;

        PlayerKnowledgeSavedData saved = PlayerKnowledgeSavedData.get(player);
        PlayerKnowledgeSavedData.PlayerKnowledge knowledge = saved.knowledge(player);
        if (isComplete(knowledge, note.key()) || !hasRequisites(knowledge, entry)) return false;

        knowledge.completedResearch().add(note.key());
        Tc4ResearchCatalog.ResearchData research = Tc4ResearchCatalog.researchData(note.key());
        if (research != null) {
            for (String sibling : research.siblings()) {
                Tc4ResearchCatalog.Entry siblingEntry = Tc4ResearchCatalog.entry(sibling);
                if (siblingEntry != null && hasRequisites(knowledge, siblingEntry)) {
                    knowledge.completedResearch().add(sibling);
                }
            }
        }
        saved.setDirty();
        stack.shrink(1);
        player.level().playSound(null, player.blockPosition(), ModSounds.LEARN.get(),
                SoundSource.PLAYERS, 0.75F, 1.0F);
        ModNetwork.sendKnowledge(player);
        return true;
    }

    private static int findPaper(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(Items.PAPER)) return slot;
        }
        return -1;
    }

    private static int findInk(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.getItem() instanceof ScribingToolsItem && stack.getDamageValue() < stack.getMaxDamage()) return slot;
        }
        return -1;
    }

    private static void damageInk(ItemStack tools) {
        int damage = tools.getDamageValue() + 1;
        if (damage >= tools.getMaxDamage()) tools.shrink(1);
        else tools.setDamageValue(damage);
    }
}
