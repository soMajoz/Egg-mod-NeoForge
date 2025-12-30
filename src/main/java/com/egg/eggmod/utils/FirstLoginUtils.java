package com.egg.eggmod.utils;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

/**
 * Утилита для выдачи предметов игроку при первом входе на сервер.
 */
public class FirstLoginUtils {
    private static final Logger LOGGER = Eggaddons.LOGGER;
    private static final String HAS_RECEIVED_CODEX_KEY = "hasReceivedCodex";

    /**
     * Выдает кодекс игроку при первом входе, если он еще не получал его.
     *
     * @param player Игрок, которому нужно выдать кодекс
     * @return true, если кодекс был выдан, false если игрок уже получал его ранее
     */
    public static boolean giveCodexOnFirstLogin(ServerPlayer player) {
        // Получаем persistentData игрока
        var persistentData = player.getPersistentData();

        // Проверяем, получал ли игрок кодекс ранее
        if (persistentData.getBoolean(HAS_RECEIVED_CODEX_KEY)) {
            LOGGER.debug("Игрок {} уже получал egg_codex ранее.", player.getName().getString());
            return false;
        }

        // Создаем предмет кодекса
        ItemStack codex = new ItemStack(ModItems.EGG_CODEX.get(), 1);

        // Выдаем предмет игроку
        boolean added = player.getInventory().add(codex);
        if (!added) {
            // Если инвентарь полон, выкидываем предмет в мир
            player.drop(codex, false);
        }

        // Устанавливаем флаг, что игрок получил кодекс
        persistentData.putBoolean(HAS_RECEIVED_CODEX_KEY, true);

        // Отправляем сообщение игроку
        player.sendSystemMessage(Component.literal("§eДобро пожаловать! Вы получили Кодекс Сервера. Щёлкните правой кнопкой мыши, чтобы открыть его!"));

        LOGGER.info("Игрок {} получил egg_codex при первом входе.", player.getName().getString());
        return true;
    }
}

