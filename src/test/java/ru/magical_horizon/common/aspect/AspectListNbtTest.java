package ru.magical_horizon.common.aspect;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import ru.magical_horizon.api.aspect.AspectList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AspectListNbtTest {
    @Test
    void roundTripsAspectAmounts() {
        AspectList original = AspectList.builder()
                .add(ResourceLocation.fromNamespaceAndPath("magical_horizon", "aer"), 17)
                .add(ResourceLocation.fromNamespaceAndPath("addon", "custom"), 4)
                .build();

        assertEquals(original, AspectListNbt.read(AspectListNbt.write(original)));
    }

    @Test
    void ignoresMalformedEntries() {
        ListTag list = new ListTag();
        CompoundTag malformed = new CompoundTag();
        malformed.putString("id", "not a valid id");
        malformed.putInt("amount", -3);
        list.add(malformed);

        assertEquals(AspectList.empty(), AspectListNbt.read(list));
    }

    @Test
    void readsAndWritesTc4NodeAspectShape() {
        AspectList original = AspectList.builder()
                .add(ResourceLocation.fromNamespaceAndPath("magical_horizon", "aer"), 12)
                .add(ResourceLocation.fromNamespaceAndPath("addon", "custom"), 3)
                .build();
        CompoundTag owner = new CompoundTag();
        owner.put("Aspects", AspectListNbt.writeTc4(original));

        ListTag encoded = owner.getList("Aspects", CompoundTag.TAG_COMPOUND);
        assertEquals("aer", encoded.getCompound(0).getString("key"));
        assertEquals(12, encoded.getCompound(0).getInt("amount"));
        assertEquals(original, AspectListNbt.readTc4(owner, "Aspects"));
    }
}
