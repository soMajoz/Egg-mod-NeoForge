package com.egg.eggmod.commands.dimension_lock;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.time.LocalDateTime;

public class DimensionLockCommands {

    private static final SuggestionProvider<CommandSourceStack> DIMENSION_SUGGESTIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(new String[]{"nether", "end"}, builder);

    private static final SuggestionProvider<CommandSourceStack> TIME_SUGGESTIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(new String[]{"1d", "1h", "1m"}, builder);

    private static final SuggestionProvider<CommandSourceStack> UNLOCK_SUGGESTIONS =
            (context, builder) -> {
                DimensionLockConfig config = DimensionLockConfig.load();
                if (config.wasNetherLocked) {
                    builder.suggest("nether");
                }
                if (config.wasEndLocked) {
                    builder.suggest("end");
                }
                return builder.buildFuture();
            };

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("dimensionlock")
                .requires(source -> source.hasPermission(4))
                .then(Commands.literal("lock")
                        .then(Commands.argument("dimension", StringArgumentType.string())
                                .suggests(DIMENSION_SUGGESTIONS)
                                .then(Commands.argument("time", StringArgumentType.string())
                                        .suggests(TIME_SUGGESTIONS)
                                        .executes(context -> {
                                            String dimension = StringArgumentType.getString(context, "dimension").toLowerCase();
                                            String timeStr = StringArgumentType.getString(context, "time");

                                            if (!dimension.equals("nether") && !dimension.equals("end")) {
                                                context.getSource().sendSuccess(() ->
                                                        Component.literal("Неизвестное измерение. Используйте 'nether' или 'end'."), false);
                                                return 0;
                                            }

                                            LocalDateTime unlockTime = DimensionLockConfig.parseTime(timeStr);
                                            if (unlockTime == null) {
                                                context.getSource().sendSuccess(() ->
                                                        Component.literal("Неверный формат времени. Используйте, например, 1d, 2h, 30m."), false);
                                                return 0;
                                            }

                                            DimensionLockConfig config = DimensionLockConfig.load();
                                            String dimName;

                                            if (dimension.equals("nether")) {
                                                config.setNetherLockedUntil(unlockTime);
                                                config.wasNetherLocked = true;
                                                dimName = "Незер";
                                            } else {
                                                config.setEndLockedUntil(unlockTime);
                                                config.wasEndLocked = true;
                                                dimName = "Край";
                                            }

                                            config.save();

                                            String message = dimName + " заблокирован до " + DimensionLockConfig.formatDate(unlockTime);
                                            DimensionLockEvents.broadcastMessage(context.getSource().getServer(), message);

                                            return 1;
                                        })
                                )
                        )
                )
                .then(Commands.literal("unlock")
                        .then(Commands.argument("dimension", StringArgumentType.string())
                                .suggests(UNLOCK_SUGGESTIONS)
                                .executes(context -> {
                                    String dimension = StringArgumentType.getString(context, "dimension").toLowerCase();

                                    if (!dimension.equals("nether") && !dimension.equals("end")) {
                                        context.getSource().sendSuccess(() ->
                                                Component.literal("Неизвестное измерение. Используйте 'nether' или 'end'."), false);
                                        return 0;
                                    }

                                    DimensionLockConfig config = DimensionLockConfig.load();
                                    String dimName;

                                    if (dimension.equals("nether")) {
                                        config.setNetherLockedUntil(null);
                                        config.wasNetherLocked = false;
                                        dimName = "Незер";
                                    } else {
                                        config.setEndLockedUntil(null);
                                        config.wasEndLocked = false;
                                        dimName = "Край";
                                    }

                                    config.save();

                                    String message = "Измерение " + dimName + " разблокировано досрочно!";
                                    DimensionLockEvents.broadcastActionBar(context.getSource().getServer(), message, "green");
                                    DimensionLockEvents.broadcastTitle(context.getSource().getServer(), dimName + " теперь разблокирован!");

                                    context.getSource().sendSuccess(() ->
                                            Component.literal(dimName + " разблокирован"), false);

                                    return 1;
                                })
                        )
                )
                .then(Commands.literal("status")
                        .executes(context -> {
                            DimensionLockConfig config = DimensionLockConfig.load();
                            LocalDateTime now = LocalDateTime.now();

                            LocalDateTime netherLocked = config.getNetherLockedUntil();
                            LocalDateTime endLocked = config.getEndLockedUntil();

                            String netherStatus = (netherLocked != null && now.isBefore(netherLocked))
                                    ? "заблокирован до " + DimensionLockConfig.formatDate(netherLocked)
                                    : "разблокирован";

                            String endStatus = (endLocked != null && now.isBefore(endLocked))
                                    ? "заблокирован до " + DimensionLockConfig.formatDate(endLocked)
                                    : "разблокирован";

                            context.getSource().sendSuccess(() ->
                                    Component.literal("Незер: " + netherStatus + "\nКрай: " + endStatus), false);

                            return 1;
                        })
                )
        );
        
        // ========== УНИФИЦИРОВАННЫЕ КОМАНДЫ /eggadmin ==========
        registerUnifiedCommands(dispatcher);
    }
    
    // ========== РЕГИСТРАЦИЯ УНИФИЦИРОВАННЫХ КОМАНД ==========
    
    private static void registerUnifiedCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        // /eggadmin dimension - блокировка измерений
        dispatcher.register(Commands.literal("eggadmin")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("dimension")
                        .requires(source -> source.hasPermission(4))
                        .then(Commands.literal("lock")
                                .then(Commands.argument("dimension", StringArgumentType.string())
                                        .suggests(DIMENSION_SUGGESTIONS)
                                        .then(Commands.argument("time", StringArgumentType.string())
                                                .suggests(TIME_SUGGESTIONS)
                                                .executes(context -> {
                                                    String dimension = StringArgumentType.getString(context, "dimension").toLowerCase();
                                                    String timeStr = StringArgumentType.getString(context, "time");
                                                    if (!dimension.equals("nether") && !dimension.equals("end")) {
                                                        context.getSource().sendSuccess(() -> Component.literal("Неизвестное измерение. Используйте 'nether' или 'end'."), false);
                                                        return 0;
                                                    }
                                                    LocalDateTime unlockTime = DimensionLockConfig.parseTime(timeStr);
                                                    if (unlockTime == null) {
                                                        context.getSource().sendSuccess(() -> Component.literal("Неверный формат времени. Используйте, например, 1d, 2h, 30m."), false);
                                                        return 0;
                                                    }
                                                    DimensionLockConfig config = DimensionLockConfig.load();
                                                    String dimName;
                                                    if (dimension.equals("nether")) {
                                                        config.setNetherLockedUntil(unlockTime);
                                                        config.wasNetherLocked = true;
                                                        dimName = "Незер";
                                                    } else {
                                                        config.setEndLockedUntil(unlockTime);
                                                        config.wasEndLocked = true;
                                                        dimName = "Край";
                                                    }
                                                    config.save();
                                                    String message = dimName + " заблокирован до " + DimensionLockConfig.formatDate(unlockTime);
                                                    DimensionLockEvents.broadcastMessage(context.getSource().getServer(), message);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("unlock")
                                .then(Commands.argument("dimension", StringArgumentType.string())
                                        .suggests(UNLOCK_SUGGESTIONS)
                                        .executes(context -> {
                                            String dimension = StringArgumentType.getString(context, "dimension").toLowerCase();
                                            if (!dimension.equals("nether") && !dimension.equals("end")) {
                                                context.getSource().sendSuccess(() -> Component.literal("Неизвестное измерение. Используйте 'nether' или 'end'."), false);
                                                return 0;
                                            }
                                            DimensionLockConfig config = DimensionLockConfig.load();
                                            String dimName;
                                            if (dimension.equals("nether")) {
                                                config.setNetherLockedUntil(null);
                                                config.wasNetherLocked = false;
                                                dimName = "Незер";
                                            } else {
                                                config.setEndLockedUntil(null);
                                                config.wasEndLocked = false;
                                                dimName = "Край";
                                            }
                                            config.save();
                                            String message = "Измерение " + dimName + " разблокировано досрочно!";
                                            DimensionLockEvents.broadcastActionBar(context.getSource().getServer(), message, "green");
                                            DimensionLockEvents.broadcastTitle(context.getSource().getServer(), dimName + " теперь разблокирован!");
                                            context.getSource().sendSuccess(() -> Component.literal(dimName + " разблокирован"), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("status")
                                .executes(context -> {
                                    DimensionLockConfig config = DimensionLockConfig.load();
                                    LocalDateTime now = LocalDateTime.now();
                                    LocalDateTime netherLocked = config.getNetherLockedUntil();
                                    LocalDateTime endLocked = config.getEndLockedUntil();
                                    String netherStatus = (netherLocked != null && now.isBefore(netherLocked))
                                            ? "заблокирован до " + DimensionLockConfig.formatDate(netherLocked)
                                            : "разблокирован";
                                    String endStatus = (endLocked != null && now.isBefore(endLocked))
                                            ? "заблокирован до " + DimensionLockConfig.formatDate(endLocked)
                                            : "разблокирован";
                                    context.getSource().sendSuccess(() -> Component.literal("Незер: " + netherStatus + "\nКрай: " + endStatus), false);
                                    return 1;
                                }))
                )
        );
    }
}
