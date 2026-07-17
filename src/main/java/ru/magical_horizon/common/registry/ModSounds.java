package ru.magical_horizon.common.registry;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;

public final class ModSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MagicalHorizon.MOD_ID);

    public static final RegistryObject<SoundEvent> CAMERA_TICKS = register("cameraticks");
    public static final RegistryObject<SoundEvent> CAMERA_CLACK = register("cameraclack");
    public static final RegistryObject<SoundEvent> PAGE = register("page");
    public static final RegistryObject<SoundEvent> LEARN = register("learn");
    public static final RegistryObject<SoundEvent> HHOFF = register("hhoff");
    public static final RegistryObject<SoundEvent> HHON = register("hhon");
    public static final RegistryObject<SoundEvent> WRITE = register("write");
    public static final RegistryObject<SoundEvent> ERASE = register("erase");
    public static final RegistryObject<SoundEvent> KEY = register("key");
    public static final RegistryObject<SoundEvent> BUBBLE = register("bubble");

    private ModSounds() {
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(MagicalHorizon.id(name)));
    }

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
