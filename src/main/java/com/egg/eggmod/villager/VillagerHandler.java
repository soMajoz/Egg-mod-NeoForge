package com.egg.eggmod.villager;

import com.egg.eggmod.Eggaddons;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class VillagerHandler {
    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        event.getTrades().values().forEach(list -> list.replaceAll(VillagerTradeFilter::wrap));
    }
}
