package ru.magical_horizon.common.registry;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.magical_horizon.MagicalHorizon;
import ru.magical_horizon.common.menu.ResearchTableMenu;
import ru.magical_horizon.common.menu.ArcaneWorkbenchMenu;
import ru.magical_horizon.common.menu.AlchemyFurnaceMenu;

public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, MagicalHorizon.MOD_ID);

    public static final RegistryObject<MenuType<ResearchTableMenu>> RESEARCH_TABLE = MENUS.register(
            "research_table", () -> IForgeMenuType.create(ResearchTableMenu::new)
    );
    public static final RegistryObject<MenuType<ArcaneWorkbenchMenu>> ARCANE_WORKBENCH = MENUS.register(
            "arcane_workbench", () -> IForgeMenuType.create(ArcaneWorkbenchMenu::new)
    );
    public static final RegistryObject<MenuType<AlchemyFurnaceMenu>> ALCHEMY_FURNACE = MENUS.register(
            "alchemy_furnace", () -> IForgeMenuType.create(AlchemyFurnaceMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
