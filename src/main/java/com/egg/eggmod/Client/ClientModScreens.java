package com.egg.eggmod.Client;

import com.egg.eggmod.Client.gui.BlessingTableScreen;
import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.block.ModMenus;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Eggaddons.MODID, value = Dist.CLIENT)
public class ClientModScreens {

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.BLESSING_TABLE_MENU.get(), BlessingTableScreen::new);
    }
}
