package com.egg.eggmod.chat_feature;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.chat_feature.persistant.MsgSavedData;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.UUID;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class PrivateMessageCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // Логика для /msg и /m одинаковая
        var msgCommand = Commands.argument("target", EntityArgument.player())
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(PrivateMessageCommands::sendPrivateMessage));

        dispatcher.register(Commands.literal("msg").then(msgCommand));
        dispatcher.register(Commands.literal("m").then(msgCommand));

        // Логика для /r
        dispatcher.register(Commands.literal("r")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(PrivateMessageCommands::replyMessage)));
    }

    // Логика отправки (/msg)
    private static int sendPrivateMessage(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
        String message = StringArgumentType.getString(ctx, "message");
        ServerPlayer sender = ctx.getSource().getPlayerOrException();

        executeMessageLogic(sender, target, message);
        return Command.SINGLE_SUCCESS;
    }

    // Логика ответа (/r)
    private static int replyMessage(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer sender = ctx.getSource().getPlayerOrException();
        String message = StringArgumentType.getString(ctx, "message");

        // Получаем данные
        MsgSavedData data = MsgSavedData.get(sender.serverLevel());
        UUID lastSenderUUID = data.getLastMessager(sender.getUUID());

        if (lastSenderUUID == null) {
            sender.sendSystemMessage(Component.literal("Никто вам не писал недавно.")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }

        ServerPlayer target = ctx.getSource().getServer().getPlayerList().getPlayer(lastSenderUUID);

        if (target == null) {
            sender.sendSystemMessage(Component.literal("Игрок не найден или оффлайн.")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }

        executeMessageLogic(sender, target, message);
        return Command.SINGLE_SUCCESS;
    }

    // Общая функция отправки и сохранения
    private static void executeMessageLogic(ServerPlayer sender, ServerPlayer target, String message) {
        // Формирование сообщений (Желтый цвет)
        // Я -> Nick: message
        Component senderMsg = Component.literal("Я -> " + target.getGameProfile().getName() + ": " + message)
                .withStyle(ChatFormatting.YELLOW);

        // Я <- Nick: message
        Component targetMsg = Component.literal("Я <- " + sender.getGameProfile().getName() + ": " + message)
                .withStyle(ChatFormatting.YELLOW);

        sender.sendSystemMessage(senderMsg);
        target.sendSystemMessage(targetMsg);

        // Сохранение данных для /r
        MsgSavedData data = MsgSavedData.get(sender.serverLevel());

        // Записываем получателю, что последний, кто ему писал - это отправитель
        data.setLastMessager(target.getUUID(), sender.getUUID());

        // (Опционально) В KubeJS вы выводили лог
        System.out.println("Сохранен lastMessager для " + target.getGameProfile().getName() + ": " + sender.getUUID());
    }
}
