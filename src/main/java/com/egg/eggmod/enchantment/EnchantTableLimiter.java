package com.egg.eggmod.enchantment;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.event.EnchantmentTableChangedEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.Map;

@EventBusSubscriber(modid = Eggaddons.MODID, bus = EventBusSubscriber.Bus.GAME)
public class EnchantTableLimiter {

    @SubscribeEvent
    public static void onStotChange(EnchantmentTableChangedEvent event) {
        Eggaddons.LOGGER.info("EnchantmentTableChangedEvent event");
        for (int i = 0; i < 3; i++) {
            var data = event.get(i);

            // Удалим запрещённые или скорректируем уровни через removeEnchantments
            data.removeEnchantments((holder, lvl) -> {
                var keyOpt = holder.unwrapKey();                 // Optional<ResourceKey<Enchantment>>[attached_file:10]
                if (keyOpt.isEmpty()) return false;
                var id = keyOpt.get().location();                // ResourceLocation[attached_file:10]

                Integer cap = EnchantLimits.LIMITS.get(id);      // null = явный запрет
                if (cap == null && EnchantLimits.LIMITS.containsKey(id)) {
                    data.setRequiredLevel(0);
                    return true;
                }
                if (cap != null && lvl >= cap) {
                    data.setRequiredLevel(0);
                    return true;
                }
                else {
                    return false;
                }
            });

            // Обновим подсказки у чар для этого слота
            data.randomClue();
        }
    }
}
