package ru.magical_horizon.common.aspect;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.api.aspect.AspectList;

public final class AspectListNbt {
    private static final String ASPECT_ID = "id";
    private static final String AMOUNT = "amount";

    private AspectListNbt() {
    }

    public static ListTag write(AspectList aspects) {
        ListTag result = new ListTag();
        aspects.asMap().forEach((id, amount) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString(ASPECT_ID, id.toString());
            entry.putInt(AMOUNT, amount);
            result.add(entry);
        });
        return result;
    }

    public static AspectList read(ListTag tag) {
        AspectList.Builder result = AspectList.builder();
        for (int index = 0; index < tag.size(); index++) {
            CompoundTag entry = tag.getCompound(index);
            ResourceLocation id = ResourceLocation.tryParse(entry.getString(ASPECT_ID));
            int amount = entry.getInt(AMOUNT);
            if (id == null || amount <= 0) {
                MagicalHorizon.LOGGER.warn("Ignoring invalid aspect NBT entry at index {}: {}", index, entry);
                continue;
            }
            result.add(id, amount);
        }
        return result.build();
    }

    public static AspectList read(CompoundTag owner, String key) {
        return owner.contains(key, Tag.TAG_LIST)
                ? read(owner.getList(key, Tag.TAG_COMPOUND))
                : AspectList.empty();
    }

    public static ListTag writeTc4(AspectList aspects) {
        ListTag result = new ListTag();
        aspects.asMap().forEach((id, amount) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("key", id.getNamespace().equals(MagicalHorizon.MOD_ID) ? id.getPath() : id.toString());
            entry.putInt(AMOUNT, amount);
            result.add(entry);
        });
        return result;
    }

    public static AspectList readTc4(CompoundTag owner, String key) {
        if (!owner.contains(key, Tag.TAG_LIST)) {
            return AspectList.empty();
        }
        AspectList.Builder result = AspectList.builder();
        ListTag list = owner.getList(key, Tag.TAG_COMPOUND);
        for (int index = 0; index < list.size(); index++) {
            CompoundTag entry = list.getCompound(index);
            String value = entry.getString("key");
            ResourceLocation id = value.contains(":")
                    ? ResourceLocation.tryParse(value)
                    : MagicalHorizon.id(value);
            int amount = entry.getInt(AMOUNT);
            if (id != null && amount > 0) {
                result.add(id, amount);
            }
        }
        return result.build();
    }
}
