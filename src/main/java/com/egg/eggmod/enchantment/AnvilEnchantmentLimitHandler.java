package com.egg.eggmod.enchantment;

import com.egg.eggmod.Eggaddons;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import org.slf4j.Logger;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AnvilEnchantmentLimitHandler {
    private static final Logger LOG = Eggaddons.LOGGER;

    // Берём актуальный вид ограничений из EnchantLimits (ключи — ResourceLocation, значение — первый запрещённый уровень)
    private static Map<ResourceLocation, Integer> limits() {
        return EnchantLimits.FORBIDDEN_IDS;
    }

    // Получение зачарований с предмета или книги (1.21+ компоненты данных)
    public static ItemEnchantments getEnchantments(ItemStack stack) {
        if (stack.is(Items.ENCHANTED_BOOK)) {
            return stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        }
        return stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    // Запрещаем только склеивание равных уровней, если результат (lvl+1) ≥ порога firstDisallowed
    private static boolean isCombinationForbidden(int leftLevel, int rightLevel, int firstDisallowed) {
        if (leftLevel == 0) return false;
        if (leftLevel == rightLevel) {
            int resultLevel = leftLevel + 1;
            return resultLevel >= firstDisallowed;
        }
        return false;
    }

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || right.isEmpty()) return;

        ItemEnchantments leftEnchants = getEnchantments(left);
        ItemEnchantments rightEnchants = getEnchantments(right);

        // Собираем карты id → уровень для обеих сторон, используя ResourceLocation из ключей реестра
        Map<ResourceLocation, Integer> leftMap = new HashMap<>();
        Map<ResourceLocation, Integer> rightMap = new HashMap<>();

        leftEnchants.entrySet().forEach(entry -> {
            idOf(entry.getKey()).ifPresent(id -> leftMap.put(id, entry.getIntValue()));
        });

        rightEnchants.entrySet().forEach(entry -> {
            idOf(entry.getKey()).ifPresent(id -> rightMap.put(id, entry.getIntValue()));
        });

        boolean forbidden = false;

        for (var e : rightMap.entrySet()) {
            ResourceLocation id = e.getKey();
            int rightLevel = e.getValue();
            int leftLevel = leftMap.getOrDefault(id, 0);

            Integer firstDisallowed = limits().get(id);
            LOG.debug("Anvil check: id={}, left={}, right={}, firstDisallowed={}", id, leftLevel, rightLevel, firstDisallowed);

            if (firstDisallowed != null && isCombinationForbidden(leftLevel, rightLevel, firstDisallowed)) {
                LOG.info("Anvil: forbid equal-level combine {} (L={}, R={}, result={} >= {})",
                        id, leftLevel, rightLevel, leftLevel + 1, firstDisallowed);
                forbidden = true;
                break;
            }
        }

        if (forbidden) {
            event.setCanceled(true);
        }
    }

    // Вытаскиваем ResourceLocation из Holder<Enchantment> через unwrapKey().location()
    private static java.util.Optional<ResourceLocation> idOf(Holder<Enchantment> holder) {
        return holder.unwrapKey().map(ResourceKey::location);
    }
}
