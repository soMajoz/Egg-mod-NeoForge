package com.egg.eggmod.enchantment;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.event.EnchantmentTableChangedEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Map;

import static com.egg.eggmod.enchantment.EnchantLimits.FORBIDDEN_IDS;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class EnchantTableLimiter {

    @SubscribeEvent
    public static void onStotChange(EnchantmentTableChangedEvent event) {
        Eggaddons.LOGGER.info("EnchantmentTableChangedEvent event");
        for (int i = 0; i < 3; i++) {
            var data = event.get(i);

            // Удалим запрещённые или скорректируем уровни через removeEnchantments
            data.removeOrClampForbidden(FORBIDDEN_IDS);

        }
    }
}
