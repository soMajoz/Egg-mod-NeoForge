package com.egg.eggmod.commands.base_server;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class AdvancementCommand {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("egg")
                .then(Commands.literal("advancements")
                        .then(Commands.literal("disable")
                                .executes(ctx -> setAdvancements(ctx, false))
                        )
                        .then(Commands.literal("enable")
                                .executes(ctx -> setAdvancements(ctx, true))
                        )
                )
        );
    }

    private static int setAdvancements(CommandContext<CommandSourceStack> ctx, boolean enable) {
        try {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

            progression.setShowAdvancements(enable);

            String status = enable ? "§aВКЛЮЧЕНО" : "§cВЫКЛЮЧЕНО";
            player.sendSystemMessage(Component.literal("§7Отображение достижений других игроков: " + status));

            return 1;
        } catch (Exception e) {
            return 0;
        }
    }
}
