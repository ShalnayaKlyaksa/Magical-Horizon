package ru.magical_horizon.common.research;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectDefinition;
import ru.magical_horizon.api.aspect.BuiltInAspects;
import ru.magical_horizon.common.aspect.AspectRegistryManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;


public final class PlayerKnowledgeSavedData extends SavedData {
    private static final String DATA_NAME = MagicalHorizon.MOD_ID + "_player_knowledge";
    private static final List<ResourceLocation> PRIMALS = List.of(
            BuiltInAspects.AER, BuiltInAspects.TERRA, BuiltInAspects.IGNIS,
            BuiltInAspects.AQUA, BuiltInAspects.ORDO, BuiltInAspects.PERDITIO
    );

    private final Map<UUID, PlayerKnowledge> players = new HashMap<>();

    public static PlayerKnowledgeSavedData get(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        ServerLevel storageLevel = server == null ? player.serverLevel() : server.getLevel(Level.OVERWORLD);
        if (storageLevel == null) {
            storageLevel = player.serverLevel();
        }
        return storageLevel.getDataStorage().computeIfAbsent(
                PlayerKnowledgeSavedData::load,
                PlayerKnowledgeSavedData::new,
                DATA_NAME
        );
    }

    public PlayerKnowledge knowledge(ServerPlayer player) {
        return players.computeIfAbsent(player.getUUID(), ignored -> new PlayerKnowledge());
    }

    public static PlayerKnowledgeSavedData load(CompoundTag root) {
        PlayerKnowledgeSavedData data = new PlayerKnowledgeSavedData();
        ListTag entries = root.getList("players", Tag.TAG_COMPOUND);
        for (int index = 0; index < entries.size(); index++) {
            CompoundTag entry = entries.getCompound(index);
            if (entry.hasUUID("uuid")) {
                data.players.put(entry.getUUID("uuid"), data.loadKnowledge(entry));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root) {
        ListTag entries = new ListTag();
        players.forEach((uuid, knowledge) -> {
            CompoundTag entry = knowledge.save();
            entry.putUUID("uuid", uuid);
            entries.add(entry);
        });
        root.put("players", entries);
        return root;
    }

    public final class PlayerKnowledge {
        private final Map<ResourceLocation, Integer> aspectPools = new HashMap<>();
        private final Set<String> scannedObjects = new HashSet<>();
        private final Set<String> scannedEntities = new HashSet<>();
        private final Set<String> scannedPhenomena = new HashSet<>();
        private final Set<String> completedResearch = new HashSet<>();
        private int temporaryWarp;
        private int stickyWarp;

        private PlayerKnowledge() {
            PRIMALS.forEach(aspect -> aspectPools.put(aspect, 0));
        }

        public boolean hasDiscovered(ResourceLocation aspect) {
            return aspectPools.containsKey(aspect);
        }

        public boolean hasDiscoveredParents(ResourceLocation aspect) {
            AspectDefinition definition = AspectRegistryManager.server().get(aspect).orElse(null);
            return definition != null && definition.components().stream().allMatch(this::hasDiscovered);
        }

        public int aspectPool(ResourceLocation aspect) {
            return aspectPools.getOrDefault(aspect, 0);
        }

        public int addAspectPool(ResourceLocation aspect, int amount) {
            aspectPools.putIfAbsent(aspect, 0);
            aspectPools.compute(aspect, (ignored, old) -> Math.max(0, old + amount));
            PlayerKnowledgeSavedData.this.setDirty();
            return aspectPools.get(aspect);
        }

        public boolean isScanned(ScanTarget.Kind kind, String key) {
            return scannedSet(kind).contains(key);
        }

        public boolean markScanned(ScanTarget.Kind kind, String key) {
            boolean added = scannedSet(kind).add(key);
            if (added) PlayerKnowledgeSavedData.this.setDirty();
            return added;
        }

        public Set<String> completedResearch() {
            return completedResearch;
        }

        public Set<String> scanned(ScanTarget.Kind kind) {
            return Set.copyOf(scannedSet(kind));
        }

        public Map<ResourceLocation, Integer> aspectPools() {
            return Map.copyOf(aspectPools);
        }

        public int temporaryWarp() { return temporaryWarp; }
        public int stickyWarp() { return stickyWarp; }

        public void addTemporaryWarp(int amount) {
            temporaryWarp = Math.max(0, temporaryWarp + amount);
            PlayerKnowledgeSavedData.this.setDirty();
        }

        public void addStickyWarp(int amount) {
            stickyWarp = Math.max(0, stickyWarp + amount);
            PlayerKnowledgeSavedData.this.setDirty();
        }

        private Set<String> scannedSet(ScanTarget.Kind kind) {
            return switch (kind) {
                case BLOCK -> scannedObjects;
                case ENTITY -> scannedEntities;
                case PHENOMENA -> scannedPhenomena;
            };
        }

        private CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            ListTag aspects = new ListTag();
            aspectPools.forEach((id, amount) -> {
                CompoundTag aspect = new CompoundTag();
                aspect.putString("key", id.toString());
                aspect.putInt("amount", amount);
                aspects.add(aspect);
            });
            tag.put("aspects", aspects);
            tag.put("objects", writeStrings(scannedObjects));
            tag.put("entities", writeStrings(scannedEntities));
            tag.put("phenomena", writeStrings(scannedPhenomena));
            tag.put("research", writeStrings(completedResearch));
            tag.putInt("temporaryWarp", temporaryWarp);
            tag.putInt("stickyWarp", stickyWarp);
            return tag;
        }

    }

    private PlayerKnowledge loadKnowledge(CompoundTag tag) {
        PlayerKnowledge knowledge = new PlayerKnowledge();
        knowledge.aspectPools.clear();
        ListTag aspects = tag.getList("aspects", Tag.TAG_COMPOUND);
        for (int index = 0; index < aspects.size(); index++) {
            CompoundTag entry = aspects.getCompound(index);
            ResourceLocation id = ResourceLocation.tryParse(entry.getString("key"));
            if (id != null) knowledge.aspectPools.put(id, Math.max(0, entry.getInt("amount")));
        }
        PRIMALS.forEach(aspect -> knowledge.aspectPools.putIfAbsent(aspect, 0));
        readStrings(tag, "objects", knowledge.scannedObjects);
        readStrings(tag, "entities", knowledge.scannedEntities);
        readStrings(tag, "phenomena", knowledge.scannedPhenomena);
        readStrings(tag, "research", knowledge.completedResearch);
        knowledge.temporaryWarp = Math.max(0, tag.getInt("temporaryWarp"));
        knowledge.stickyWarp = Math.max(0, tag.getInt("stickyWarp"));
        return knowledge;
    }

    private static ListTag writeStrings(Set<String> values) {
        ListTag list = new ListTag();
        values.stream().sorted().map(StringTag::valueOf).forEach(list::add);
        return list;
    }

    private static void readStrings(CompoundTag owner, String key, Set<String> destination) {
        ListTag list = owner.getList(key, Tag.TAG_STRING);
        for (Tag entry : list) destination.add(entry.getAsString());
    }
}
