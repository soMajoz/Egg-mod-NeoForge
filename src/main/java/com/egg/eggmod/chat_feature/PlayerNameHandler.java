package com.egg.eggmod.event;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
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

        // Стиль уровня: Темно-серые скобки, число цветом уровня
        ChatFormatting lvlColor = ChatFormatting.GRAY;
        if (level >= 10) lvlColor = ChatFormatting.WHITE;
        if (level >= 20) lvlColor = ChatFormatting.YELLOW;
        if (level >= 30) lvlColor = ChatFormatting.AQUA;
        if (level >= 40) lvlColor = ChatFormatting.DARK_GREEN;
        if (level >= 50) lvlColor = ChatFormatting.GOLD;

        // Формат: [12] (скобки темно-серые)
        Component levelPrefix = Component.empty()
                .append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(String.valueOf(level)).withStyle(lvlColor))
                .append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));

        // Ставим AQUA цвет самому нику, как ты просил
        Component coloredName = Component.literal(event.getDisplayname().getString())
                .withStyle(ChatFormatting.AQUA);

        event.setDisplayname(Component.empty()
                .append(levelPrefix)
                .append(coloredName));
    }
}
