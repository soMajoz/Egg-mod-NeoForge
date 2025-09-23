package com.egg.eggmod.villager;

import com.egg.eggmod.Eggaddons;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class VillagerHandler {
    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.LIBRARIAN) {
            event.getTrades().values().forEach(list -> list.replaceAll(VillagerTradesWithEnchantsFilter::wrap));
        }
        if (event.getType() == VillagerProfession.WEAPONSMITH) {
            event.getTrades().values().forEach(list -> list.replaceAll(VillagerTradeItemFilter::wrap));
        }
        if (event.getType() == VillagerProfession.TOOLSMITH) {
            event.getTrades().values().forEach(list -> list.replaceAll(VillagerTradeItemFilter::wrap));
        }
        if (event.getType() == VillagerProfession.FARMER) {
            event.getTrades().values().forEach(list -> list.replaceAll(VillagerTradeItemFilter::wrap));
        }
        if (event.getType() == VillagerProfession.ARMORER) {
            event.getTrades().values().forEach(list -> list.replaceAll(VillagerTradeItemFilter::wrap));
        }
    }
}
