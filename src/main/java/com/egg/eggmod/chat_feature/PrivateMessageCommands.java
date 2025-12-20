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
import net.minecraft.network.chat.MutableComponent;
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
        var msgCommand = Commands.argument("target", EntityArgument.player())
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(PrivateMessageCommands::sendPrivateMessage));

        dispatcher.register(Commands.literal("msg").then(msgCommand));
        dispatcher.register(Commands.literal("m").then(msgCommand));

        dispatcher.register(Commands.literal("r")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(PrivateMessageCommands::replyMessage)));
    }

    private static int sendPrivateMessage(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
        String message = StringArgumentType.getString(ctx, "message");
        ServerPlayer sender = ctx.getSource().getPlayerOrException();

        executeMessageLogic(sender, target, message);
        return Command.SINGLE_SUCCESS;
    }

    private static int replyMessage(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer sender = ctx.getSource().getPlayerOrException();
        String message = StringArgumentType.getString(ctx, "message");

        MsgSavedData data = MsgSavedData.get(sender.serverLevel());
        UUID lastSenderUUID = data.getLastMessager(sender.getUUID());

        if (lastSenderUUID == null) {
            sender.sendSystemMessage(
                    Component.literal("Никто вам не писал недавно.")
                            .withStyle(ChatFormatting.RED)
            );
            return 0;
        }

        ServerPlayer target = ctx.getSource().getServer().getPlayerList().getPlayer(lastSenderUUID);

        if (target == null) {
            sender.sendSystemMessage(
                    Component.literal("Игрок не найден или оффлайн.")
                            .withStyle(ChatFormatting.RED)
            );
            return 0;
        }

        executeMessageLogic(sender, target, message);
        return Command.SINGLE_SUCCESS;
    }

    private static void executeMessageLogic(ServerPlayer sender, ServerPlayer target, String message) {
        String senderName = sender.getGameProfile().getName();
        String targetName = target.getGameProfile().getName();

        // [ЛС] Я -> Nick: msg
        MutableComponent toPrefix = Component.literal("[ЛС] ")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal("Я").withStyle(ChatFormatting.GOLD))
                .append(Component.literal(" -> ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(targetName).withStyle(ChatFormatting.GOLD))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY));

        Component senderMsg = toPrefix
                .append(Component.literal(message).withStyle(ChatFormatting.WHITE));

        // [ЛС] Nick -> Я: msg
        MutableComponent fromPrefix = Component.literal("[ЛС] ")
                .withStyle(ChatFormatting.GRAY)
                .append(Component.literal(senderName).withStyle(ChatFormatting.GOLD))
                .append(Component.literal(" -> ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal("Я").withStyle(ChatFormatting.GOLD))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY));

        Component targetMsg = fromPrefix
                .append(Component.literal(message).withStyle(ChatFormatting.WHITE));

        sender.sendSystemMessage(senderMsg);
        target.sendSystemMessage(targetMsg);

        MsgSavedData data = MsgSavedData.get(sender.serverLevel());
        data.setLastMessager(target.getUUID(), sender.getUUID());
    }
}
