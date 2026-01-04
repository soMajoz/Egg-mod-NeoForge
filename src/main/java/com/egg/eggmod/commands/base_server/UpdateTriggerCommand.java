package com.egg.eggmod.commands.base_server;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.utils.UpdateChecker;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class UpdateTriggerCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("updatetrigger")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    context.getSource().sendSystemMessage(Component.literal("Starting update check..."));
                    UpdateChecker.manualCheck(context.getSource());
                    return 1;
                })
        );
    }
}



