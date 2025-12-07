package com.egg.eggmod.commands.rpg_system;

import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException; // ВАЖНЫЙ ИМПОРТ
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class EggAdminCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("eggadmin")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("addxp")
                        .then(Commands.argument("target", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(EggAdminCommand::addXp)
                                )
                        )
                )
        );
    }

    // Изменили throws Exception на throws CommandSyntaxException
    private static int addXp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        int amount = IntegerArgumentType.getInteger(context, "amount");

        var progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        progression.addEggXp(amount);

        context.getSource().sendSuccess(() -> Component.literal("Выдано " + amount + " XP"), true);
        return 1;
    }
}
