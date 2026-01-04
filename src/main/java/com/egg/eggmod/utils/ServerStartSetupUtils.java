package com.egg.eggmod.utils;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.base_server.WorldSetupData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class ServerStartSetupUtils {

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        MinecraftServer server = event.getServer();
        ServerLevel overworld = server.overworld();

        // Получаем данные нашего мира
        WorldSetupData setupData = WorldSetupData.get(overworld);

        // Если настройка УЖЕ была выполнена — выходим
        if (setupData.isSetupDone()) {
            return;
        }

        // --- НАЧАЛО ПЕРВОНАЧАЛЬНОЙ НАСТРОЙКИ ---

        GameRules rules = server.getGameRules();

        // 1. Gamerules
        rules.getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(true, server);
        rules.getRule(GameRules.RULE_SPAWN_RADIUS).set(0, server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(true, server);
        rules.getRule(GameRules.RULE_DAYLIGHT).set(true, server);
        rules.getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(false, server);
        rules.getRule(GameRules.RULE_KEEPINVENTORY).set(false, server);
        rules.getRule(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE).set(30, server);

        CommandSourceStack source = server.createCommandSourceStack();

        // 2. World Border (Применяем всегда при старте через команду для синхронизации с клиентами)
        // Используем команды вместо прямого вызова методов для правильной работы в мультиплеере
        server.getCommands().performPrefixedCommand(source, "worldborder set 5000");
        server.getCommands().performPrefixedCommand(source, "worldborder center 0 0");
        server.getCommands().performPrefixedCommand(source, "worldborder damage amount 5");
        server.getCommands().performPrefixedCommand(source, "worldborder damage buffer 3");

        // 3. Dimension Lock
        server.getCommands().performPrefixedCommand(source, "dimensionlock lock nether 3d");
        server.getCommands().performPrefixedCommand(source, "dimensionlock lock end 7d");

        // --- КОНЕЦ НАСТРОЙКИ ---

        // Ставим метку, что настройка завершена, и сохраняем
        setupData.setSetupDone(true);

        // Логируем для проверки
        Eggaddons.LOGGER.info("Initial world setup completed successfully!");
    }


}
