package com.egg.eggmod.block;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.block.menu.BlessingTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Eggaddons.MODID);

    public static final Supplier<MenuType<BlessingTableMenu>> BLESSING_TABLE_MENU =
            MENUS.register("blessing_table",
                    () -> new MenuType<>((id, inv) -> {
                        // На клиенте создаем меню с ZERO, но BlockPos можно получить из BlockEntity
                        // через container, если он BlessingTableBlockEntity
                        return new BlessingTableMenu(id, inv);
                    }, FeatureFlags.VANILLA_SET));

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
