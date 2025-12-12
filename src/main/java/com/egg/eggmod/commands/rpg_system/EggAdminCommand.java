package com.egg.eggmod.commands.rpg_system;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.networking.rpg_system.SyncDataPayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class EggAdminCommand {

    private static final SuggestionProvider<CommandSourceStack> SKILL_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(new String[]{"mining", "combat", "fishing"}, builder);

    private static final SuggestionProvider<CommandSourceStack> MOB_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggestResource(
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.keySet(), builder);

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("eggadmin")
                .requires(source -> source.hasPermission(2))

                // --- GLOBAL XP ---
                .then(Commands.literal("xp")
                        .then(Commands.literal("add")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(ctx -> modifyGlobalXp(ctx, 1))
                                        )
                                )
                        )
                        .then(Commands.literal("remove")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                .executes(ctx -> modifyGlobalXp(ctx, -1))
                                        )
                                )
                        )
                )

                // --- SKILLS ---
                .then(Commands.literal("skill")
                        .then(Commands.literal("add")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("skill", StringArgumentType.word())
                                                .suggests(SKILL_SUGGESTIONS)
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifySkillXp(ctx, 1))
                                                )
                                        )
                                )
                        )
                        .then(Commands.literal("remove")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("skill", StringArgumentType.word())
                                                .suggests(SKILL_SUGGESTIONS)
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifySkillXp(ctx, -1))
                                                )
                                        )
                                )
                        )
                )

                // --- BESTIARY ---
                .then(Commands.literal("bestiary")
                        .then(Commands.literal("add")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("mobId", ResourceLocationArgument.id())
                                                .suggests(MOB_SUGGESTIONS)
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifyMobKills(ctx, 1))
                                                )
                                        )
                                )
                        )
                        .then(Commands.literal("remove")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("mobId", ResourceLocationArgument.id())
                                                .suggests(MOB_SUGGESTIONS)
                                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> modifyMobKills(ctx, -1))
                                                )
                                        )
                                )
                        )
                )
        );
    }

    // --- ЛОГИКА ---

    private static int modifyGlobalXp(CommandContext<CommandSourceStack> context, int multiplier) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        int amount = IntegerArgumentType.getInteger(context, "amount");
        int finalChange = amount * multiplier;

        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        long current = p.getEggXp();
        if (current + finalChange < 0) {
            p.addEggXp(-current);
        } else {
            p.addEggXp(finalChange);
        }

        updatePlayerState(player, p); // ОБНОВЛЕНИЕ ЗДЕСЬ

        String action = multiplier > 0 ? "§aВыдано" : "§cОтнято";
        context.getSource().sendSuccess(() -> Component.literal(action + " " + amount + " Global XP игроку " + player.getName().getString()), true);
        return 1;
    }

    private static int modifySkillXp(CommandContext<CommandSourceStack> context, int multiplier) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        String skill = StringArgumentType.getString(context, "skill");
        int amount = IntegerArgumentType.getInteger(context, "amount");
        int finalChange = amount * multiplier;

        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);

        long current = p.getSkillXpMap().getOrDefault(skill, 0L);
        if (current + finalChange < 0) {
            p.addSkillXp(skill, -current);
        } else {
            p.addSkillXp(skill, finalChange);
        }

        updatePlayerState(player, p); // ОБНОВЛЕНИЕ ЗДЕСЬ

        String action = multiplier > 0 ? "§aВыдано" : "§cОтнято";
        context.getSource().sendSuccess(() -> Component.literal(action + " " + amount + " XP навыку " + skill + " игроку " + player.getName().getString()), true);
        return 1;
    }

    private static int modifyMobKills(CommandContext<CommandSourceStack> context, int multiplier) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        ResourceLocation mobLoc = ResourceLocationArgument.getId(context, "mobId");
        int amount = IntegerArgumentType.getInteger(context, "amount");
        String mobId = mobLoc.toString();

        PlayerProgression p = player.getData(AttachmentRegistry.PLAYER_PROGRESSION);
        Map<String, Integer> killsMap = p.getMobKillsMap();

        if (multiplier > 0) {
            killsMap.merge(mobId, amount, Integer::sum);
        } else {
            int current = killsMap.getOrDefault(mobId, 0);
            int newValue = Math.max(0, current - amount);
            if (newValue == 0) {
                killsMap.remove(mobId);
            } else {
                killsMap.put(mobId, newValue);
            }
        }

        updatePlayerState(player, p); // ОБНОВЛЕНИЕ ЗДЕСЬ

        String action = multiplier > 0 ? "§aДобавлено" : "§cОтнято";
        context.getSource().sendSuccess(() -> Component.literal(action + " " + amount + " убийств моба " + mobId + " игроку " + player.getName().getString()), true);
        return 1;
    }

    /**
     * Синхронизирует данные с клиентом и обновляет отображаемое имя (префикс уровня)
     */
    private static void updatePlayerState(ServerPlayer player, PlayerProgression p) {
        // 1. Отправляем пакет данных на клиент (GUI, цифры)
        PacketDistributor.sendToPlayer(player, new SyncDataPayload(
                p.getEggXp(),
                p.getSkillXpMap() != null ? p.getSkillXpMap() : new HashMap<>(),
                p.getMobKillsMap() != null ? p.getMobKillsMap() : new HashMap<>()
        ));

        // 2. ВАЖНО: Заставляем сервер пересчитать имя (DisplayName), чтобы обновился уровень в Табе и Чате
        player.refreshDisplayName();
    }
}
