package com.egg.eggmod.chat_feature;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class PlayerNameHandler {

    @SubscribeEvent
    public static void onNameFormat(PlayerEvent.NameFormat event) {
        if (!(event.getEntity() instanceof Player player)) return;

        PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        int level = ProgressionMath.getEggLevel(progression.getEggXp());

        ChatFormatting color = getLevelColor(level);

        // Формат: [Lvl] Nickname
        // [Lvl] берет цвет из палитры Hypixel
        MutableComponent levelPrefix = Component.literal("[")
                .withStyle(color)
                .append(Component.literal(String.valueOf(level)).withStyle(color))
                .append(Component.literal("] ").withStyle(color));

        // Ник остается AQUA (стандартный для твоего мода)
        Component coloredName = Component.literal(event.getDisplayname().getString())
                .withStyle(ChatFormatting.AQUA);

        event.setDisplayname(levelPrefix.append(coloredName));
    }

    private static ChatFormatting getLevelColor(int level) {
        if (level < 40) return ChatFormatting.GRAY;          // 0-39
        if (level < 80) return ChatFormatting.WHITE;         // 40-79
        if (level < 120) return ChatFormatting.GREEN;        // 80-119 (Lime)
        if (level < 160) return ChatFormatting.AQUA;         // 120-159 (Light Blue)
        if (level < 200) return ChatFormatting.DARK_BLUE;    // 160-199
        if (level < 240) return ChatFormatting.LIGHT_PURPLE; // 200-239 (Pink)
        if (level < 280) return ChatFormatting.GOLD;         // 240-279
        if (level < 320) return ChatFormatting.RED;          // 280-319
        if (level < 360) return ChatFormatting.DARK_RED;     // 320-359
        if (level < 400) return ChatFormatting.DARK_GRAY;    // 360-399 (Silver)
        if (level < 440) return ChatFormatting.DARK_PURPLE;  // 400-439
        if (level < 480) return ChatFormatting.BLUE;         // 440-479
        return ChatFormatting.YELLOW;                        // 480+ (Exotic)
    }
}
