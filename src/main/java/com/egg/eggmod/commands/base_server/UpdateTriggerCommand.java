package com.egg.eggmod.commands.base_server;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.utils.UpdateChecker;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class UpdateTriggerCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("updatetrigger")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    CommandSourceStack source = context.getSource();
                    
                    // Показываем нативное окно подтверждения только на клиенте
                    // На сервере просто запускаем проверку обновлений
                    if (FMLEnvironment.dist.isClient()) {
                        showUpdateConfirmationDialog(source);
                    } else {
                        // На сервере просто запускаем проверку обновлений
                        source.sendSystemMessage(Component.literal("Starting update check..."));
                        UpdateChecker.manualCheck(source);
                    }
                    return 1;
                })
        );
    }
    
    /**
     * Показывает нативное окно подтверждения для обновления/перезагрузки
     * Точно такое же, как при проверке во время включения Minecraft
     */
    private static void showUpdateConfirmationDialog(CommandSourceStack source) {
        String currentVersion = UpdateChecker.getCurrentVersion();
        String message = String.format(
            "Проверка обновлений мода\n\n" +
            "Текущая версия: v%s\n\n" +
            "Нажмите OK, чтобы проверить обновления и закрыть игру для перезагрузки.\n" +
            "Нажмите Отмена, чтобы продолжить игру.",
            currentVersion
        );

        try {
            Eggaddons.LOGGER.info("Attempting to show native update confirmation dialog...");
            boolean userClickedOk = TinyFileDialogs.tinyfd_messageBox(
                "EggAddons - Проверка обновлений",
                message,
                "okcancel",
                "question",
                true // default to OK
            );
            
            if (userClickedOk) {
                Eggaddons.LOGGER.info("User accepted update check. Starting update check and closing game.");
                source.sendSystemMessage(Component.literal("Проверка обновлений... Закрытие игры для перезагрузки."));
                // Запускаем проверку обновлений в отдельном потоке
                new Thread(() -> {
                    try {
                        // Проверяем обновления без показа окна (так как мы уже показали его)
                        UpdateChecker.manualCheck(null);
                        // Даем немного времени на скачивание, если нужно
                        Thread.sleep(2000);
                        // Закрываем игру
                        System.exit(0);
                    } catch (Exception e) {
                        Eggaddons.LOGGER.error("Failed to check for updates", e);
                        System.exit(0); // Все равно закрываем
                    }
                }).start();
            } else {
                Eggaddons.LOGGER.info("User chose to continue playing.");
                source.sendSystemMessage(Component.literal("Проверка обновлений отменена."));
            }
        } catch (Throwable e) {
            Eggaddons.LOGGER.error("Failed to show native update confirmation dialog", e);
            source.sendSystemMessage(Component.literal("Ошибка при показе окна подтверждения. Запускаю проверку обновлений..."));
            UpdateChecker.manualCheck(source);
        }
    }
}



