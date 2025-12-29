package com.egg.eggmod.chat_feature;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import com.egg.eggmod.networking.rpg_system.SyncEggLevelPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class PlayerNameHandler {

    // 1. Форматирование имени над головой и в чате
    @SubscribeEvent
    public static void onNameFormat(PlayerEvent.NameFormat event) {
        if (!(event.getEntity() instanceof Player player)) return;

        // Получаем уровень
        PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        int level = ProgressionMath.getEggLevel(progression.getEggXp());
        ChatFormatting color = getLevelColor(level);

        // Формируем префикс: [Lvl 5] (цветной)
        MutableComponent levelPrefix = Component.literal("[")
                .withStyle(color)
                .append(Component.literal(String.valueOf(level)).withStyle(color))
                .append(Component.literal("] ").withStyle(color));

        // Имя игрока (голубое)
        Component coloredName = Component.literal(event.getDisplayname().getString())
                .withStyle(ChatFormatting.AQUA);

        // Устанавливаем итоговое имя
        event.setDisplayname(levelPrefix.append(coloredName));
    }

    // 2. Форматирование имени в Таб-листе (Специальное событие NeoForge)
    @SubscribeEvent
    public static void onTabListNameFormat(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof Player player)) return;

        PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        int level = ProgressionMath.getEggLevel(progression.getEggXp());
        ChatFormatting color = getLevelColor(level);

        // Формируем имя для таба
        MutableComponent tabName = Component.literal("[")
                .withStyle(color)
                .append(Component.literal(String.valueOf(level)).withStyle(color))
                .append(Component.literal("] ").withStyle(color))
                .append(Component.literal(player.getGameProfile().getName()).withStyle(ChatFormatting.AQUA));

        // Устанавливаем имя для таба
        event.setDisplayName(tabName);
    }

    // 3. Автоматическое обновление каждые 5 секунд (100 тиков)
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // Раз в 5 секунд
            if (player.level().getGameTime() % 100 == 0) {

                // Получаем данные
                PlayerProgression data = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

                // Отправляем пакет ВСЕМ игрокам вокруг (чтобы другие видели уровень над головой)
                // PacketDistributor помогает отправить пакет
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new SyncEggLevelPacket(player.getId(), data.getEggXp()));
            }
        }
    }


    /**
     * Вызывайте этот метод при повышении уровня!
     * Он принудительно обновляет данные на клиентах.
     */
    public static void refreshPlayer(ServerPlayer player) {
        // Обновляет имя над головой/в чате
        player.refreshDisplayName();
        // Обновляет имя в табе (метод добавлен NeoForge)
        player.refreshTabListName();
    }

    public static ChatFormatting getLevelColor(int level) {
        if (level < 40) return ChatFormatting.GRAY;
        if (level < 80) return ChatFormatting.WHITE;
        if (level < 120) return ChatFormatting.GREEN;
        if (level < 160) return ChatFormatting.AQUA;
        if (level < 200) return ChatFormatting.DARK_BLUE;
        if (level < 240) return ChatFormatting.LIGHT_PURPLE;
        if (level < 280) return ChatFormatting.GOLD;
        if (level < 320) return ChatFormatting.RED;
        if (level < 360) return ChatFormatting.DARK_RED;
        if (level < 400) return ChatFormatting.DARK_GRAY;
        if (level < 440) return ChatFormatting.DARK_PURPLE;
        if (level < 480) return ChatFormatting.BLUE;
        return ChatFormatting.YELLOW;
    }
}
