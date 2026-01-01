package com.egg.eggmod.commands.privates;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.commands.privates.config.Claim;
import com.egg.eggmod.commands.privates.config.ClaimsManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

// WorldEdit импорты
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.neoforge.NeoForgeAdapter;

import java.util.List;
import java.util.stream.Collectors;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class RegionCommandHandler {

    // Подсказка для имен регионов (показывает все, но фильтрация прав происходит при выполнении)
    private static final SuggestionProvider<CommandSourceStack> ALL_REGIONS =
            (context, builder) -> SharedSuggestionProvider.suggest(
                    ClaimsManager.getAllClaims().stream().map(c -> c.name).collect(Collectors.toList()),
                    builder
            );

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("region")
                .requires(source -> source.isPlayer())

                // --- CLAIM (Создание) ---
                .then(Commands.literal("claim")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String name = StringArgumentType.getString(ctx, "name");
                                    String playerUUID = player.getStringUUID().toLowerCase();

                                    // 1. Нельзя создать приват с именем, которое уже существует (у этого игрока)
                                    if (ClaimsManager.claimNameExists(name, playerUUID)) {
                                        ctx.getSource().sendSuccess(() ->
                                                Component.literal("§cУ вас уже есть приват с именем \"" + name + "\"!"), false);
                                        return 0;
                                    }

                                    // Логика получения координат (WorldEdit или 5x5)
                                    int minX, minY, minZ, maxX, maxY, maxZ;
                                    if (ModList.get().isLoaded("worldedit")) {
                                        try {
                                            com.sk89q.worldedit.entity.Player wePlayer = NeoForgeAdapter.adaptPlayer(player);
                                            Region selection = WorldEdit.getInstance().getSessionManager().get(wePlayer).getSelection(wePlayer.getWorld());

                                            if (selection == null) throw new IncompleteRegionException();

                                            BlockVector3 min = selection.getMinimumPoint();
                                            BlockVector3 max = selection.getMaximumPoint();
                                            minX = min.x(); minY = min.y(); minZ = min.z();
                                            maxX = max.x(); maxY = max.y(); maxZ = max.z();
                                        } catch (IncompleteRegionException e) {
                                            ctx.getSource().sendSuccess(() -> Component.literal("§cНет выделения WorldEdit!"), false);
                                            return 0;
                                        } catch (Exception e) {
                                            ctx.getSource().sendSuccess(() -> Component.literal("§cОшибка WorldEdit: " + e.getMessage()), false);
                                            return 0;
                                        }
                                    } else {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§eWorldEdit не найден. Создан стандартный приват 5x5."), false);
                                        BlockPos pos = player.blockPosition();
                                        minX = pos.getX() - 5; minY = pos.getY() - 5; minZ = pos.getZ() - 5;
                                        maxX = pos.getX() + 5; maxY = pos.getY() + 5; maxZ = pos.getZ() + 5;
                                    }

                                    Claim newClaim = ClaimsManager.createClaim(
                                            minX, minY, minZ, maxX, maxY, maxZ,
                                            name, playerUUID, player.getName().getString()
                                    );

                                    // 2. Проверка пересечения с ЧУЖИМИ приватами
                                    // Ищем любой приват, который пересекается И владелец не мы
                                    boolean intersectsOthers = ClaimsManager.getAllClaims().stream()
                                            .anyMatch(existing ->
                                                    !existing.ownerId.equals(playerUUID) && // Не наш
                                                            aabbIntersects(newClaim, existing)      // Пересекается
                                            );

                                    if (intersectsOthers) {
                                        ctx.getSource().sendSuccess(() ->
                                                Component.literal("§cЭта область пересекается с чужим приватом!"), false);
                                        return 0;
                                    }

                                    ClaimsManager.addClaim(newClaim);
                                    ClaimsManager.saveClaims();

                                    // Триггер достижения
                                    int claimCount = (int) ClaimsManager.getAllClaims().stream()
                                            .filter(c -> c.ownerId.equals(playerUUID))
                                            .count();
                                    EggCriteriaTriggers.CREATE_CLAIM.get().trigger(player, claimCount);

                                    ctx.getSource().sendSuccess(() ->
                                            Component.literal("§aПриват \"" + name + "\" успешно создан!"), false);
                                    return 1;
                                })
                        )
                )

                // --- REMOVE (Владелец или Админ) ---
                .then(Commands.literal("remove")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests(ALL_REGIONS)
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String name = StringArgumentType.getString(ctx, "name");

                                    // Ищем приват (сначала свой, если нет - ищем глобально для админа)
                                    Claim claim = findClaimForManagement(player, name);

                                    if (claim == null) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав."), false);
                                        return 0;
                                    }

                                    ClaimsManager.removeClaim(claim);
                                    ClaimsManager.saveClaims();
                                    ctx.getSource().sendSuccess(() -> Component.literal("§aПриват \"" + claim.name + "\" удалён."), false);
                                    return 1;
                                })
                        )
                )

                // --- ADDMEMBER (Владелец или Админ) ---
                .then(Commands.literal("addmember")
                        .then(Commands.argument("region", StringArgumentType.word())
                                .suggests(ALL_REGIONS)
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String rName = StringArgumentType.getString(ctx, "region");
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

                                            Claim claim = findClaimForManagement(player, rName);
                                            if (claim == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав."), false);
                                                return 0;
                                            }

                                            if (claim.isMember(target.getStringUUID().toLowerCase())) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§eИгрок уже участник."), false);
                                                return 0;
                                            }

                                            claim.addMember(target.getStringUUID().toLowerCase(), target.getName().getString());
                                            ClaimsManager.saveClaims();
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aИгрок " + target.getName().getString() + " добавлен."), false);
                                            return 1;
                                        })
                                )
                        )
                )

                // --- REMOVEMEMBER (Владелец или Админ) ---
                .then(Commands.literal("removemember")
                        .then(Commands.argument("region", StringArgumentType.word())
                                .suggests(ALL_REGIONS)
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String rName = StringArgumentType.getString(ctx, "region");
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

                                            Claim claim = findClaimForManagement(player, rName);
                                            if (claim == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав."), false);
                                                return 0;
                                            }

                                            if (!claim.removeMember(target.getStringUUID().toLowerCase())) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§eЭтот игрок не участник."), false);
                                                return 0;
                                            }

                                            ClaimsManager.saveClaims();
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aИгрок " + target.getName().getString() + " удален."), false);
                                            return 1;
                                        })
                                )
                        )
                )

                // --- TRANSFER (Владелец или Админ) ---
                .then(Commands.literal("transfer")
                        .then(Commands.argument("region", StringArgumentType.word())
                                .suggests(ALL_REGIONS)
                                .then(Commands.argument("new_owner", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String rName = StringArgumentType.getString(ctx, "region");
                                            ServerPlayer newOwner = EntityArgument.getPlayer(ctx, "new_owner");

                                            Claim claim = findClaimForManagement(player, rName);
                                            if (claim == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав."), false);
                                                return 0;
                                            }

                                            claim.ownerId = newOwner.getStringUUID().toLowerCase();
                                            claim.ownerName = newOwner.getName().getString();
                                            claim.removeMember(claim.ownerId); // Удаляем нового владельца из участников

                                            ClaimsManager.saveClaims();
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aПриват передан игроку " + newOwner.getName().getString()), false);
                                            return 1;
                                        })
                                )
                        )
                )

                // --- INFO (Умная проверка) ---
                .then(Commands.literal("info")
                        // Без аргумента: о регионе, где стоишь
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            boolean isOp = player.hasPermissions(2);
                            BlockPos pos = player.blockPosition();

                            // 4. Получаем все приваты в точке
                            List<Claim> claimsAtPos = ClaimsManager.getClaimsAt(pos.getX(), pos.getY(), pos.getZ());

                            // Если не админ, фильтруем: оставляем только СВОИ
                            if (!isOp) {
                                String uuid = player.getStringUUID().toLowerCase();
                                claimsAtPos.removeIf(c -> !c.ownerId.equals(uuid));
                            }

                            if (claimsAtPos.isEmpty()) {
                                ctx.getSource().sendSuccess(() -> Component.literal("§eЗдесь нет доступных вам приватов."), false);
                                return 0;
                            }

                            // 5. Если больше одного — просим уточнить
                            if (claimsAtPos.size() > 1) {
                                String names = claimsAtPos.stream().map(c -> c.name).collect(Collectors.joining(", "));
                                ctx.getSource().sendSuccess(() -> Component.literal("§eВы находитесь в нескольких приватах (" + names + "). Используйте /region info <name>"), false);
                                return 0;
                            }

                            // Если один — показываем
                            sendClaimInfo(ctx.getSource(), claimsAtPos.get(0));
                            return 1;
                        })
                        // С аргументом: конкретный регион
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String name = StringArgumentType.getString(ctx, "name");

                                    // Ищем приват. Если не админ — ищем только среди своих.
                                    Claim claim = findClaimForManagement(player, name); // Используем ту же логику прав

                                    if (claim == null) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав на просмотр."), false);
                                        return 0;
                                    }

                                    sendClaimInfo(ctx.getSource(), claim);
                                    return 1;
                                })
                        )
                )

                // --- SELECTION (Только OP) ---
                .then(Commands.literal("selection")
                        .requires(source -> source.hasPermission(2)) // 6. Только оператор
                        // Без аргумента
                        .executes(ctx -> {
                            if (!ModList.get().isLoaded("worldedit")) {
                                ctx.getSource().sendSuccess(() -> Component.literal("§cWorldEdit не установлен."), false);
                                return 0;
                            }

                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            BlockPos pos = player.blockPosition();
                            List<Claim> claimsAtPos = ClaimsManager.getClaimsAt(pos.getX(), pos.getY(), pos.getZ());

                            if (claimsAtPos.isEmpty()) {
                                ctx.getSource().sendSuccess(() -> Component.literal("§eЗдесь нет приватов."), false);
                                return 0;
                            }

                            // 6. Если приватов несколько
                            if (claimsAtPos.size() > 1) {
                                String names = claimsAtPos.stream().map(c -> c.name).collect(Collectors.joining(", "));
                                ctx.getSource().sendSuccess(() -> Component.literal("§eЗдесь несколько приватов (" + names + "). Укажите имя: /region selection <name>"), false);
                                return 0;
                            }

                            selectClaim(ctx.getSource(), player, claimsAtPos.get(0));
                            return 1;
                        })
                        // С аргументом
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests(ALL_REGIONS)
                                .executes(ctx -> {
                                    if (!ModList.get().isLoaded("worldedit")) return 0;
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String name = StringArgumentType.getString(ctx, "name");

                                    // Админ может выделять любой приват
                                    Claim claim = ClaimsManager.getAllClaims().stream()
                                            .filter(c -> c.name.equalsIgnoreCase(name))
                                            .findFirst().orElse(null);

                                    if (claim == null) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден."), false);
                                        return 0;
                                    }

                                    selectClaim(ctx.getSource(), player, claim);
                                    return 1;
                                })
                        )
                )

                // --- LIST ---
                .then(Commands.literal("list")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            List<Claim> claims = ClaimsManager.getPlayerClaims(player.getStringUUID().toLowerCase());
                            if (claims.isEmpty()) ctx.getSource().sendSuccess(() -> Component.literal("§eУ вас нет приватов."), false);
                            else {
                                ctx.getSource().sendSuccess(() -> Component.literal("§bВаши приваты:"), false);
                                claims.forEach(c -> ctx.getSource().sendSuccess(() -> Component.literal("§6- " + c.name), false));
                            }
                            return 1;
                        })
                )
        );
        
        // ========== УНИФИЦИРОВАННЫЕ КОМАНДЫ /egg и /eggadmin ==========
        registerUnifiedCommands(dispatcher);
    }

    // ========== РЕГИСТРАЦИЯ УНИФИЦИРОВАННЫХ КОМАНД ==========
    
    private static void registerUnifiedCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        // /egg region - пользовательские команды приватов
        dispatcher.register(Commands.literal("egg")
                .requires(source -> source.isPlayer())
                .then(Commands.literal("region")
                        .then(Commands.literal("claim")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String name = StringArgumentType.getString(ctx, "name");
                                            String playerUUID = player.getStringUUID().toLowerCase();
                                            if (ClaimsManager.claimNameExists(name, playerUUID)) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cУ вас уже есть приват с именем \"" + name + "\"!"), false);
                                                return 0;
                                            }
                                            int minX, minY, minZ, maxX, maxY, maxZ;
                                            if (net.neoforged.fml.ModList.get().isLoaded("worldedit")) {
                                                try {
                                                    com.sk89q.worldedit.entity.Player wePlayer = NeoForgeAdapter.adaptPlayer(player);
                                                    Region selection = WorldEdit.getInstance().getSessionManager().get(wePlayer).getSelection(wePlayer.getWorld());
                                                    if (selection == null) throw new IncompleteRegionException();
                                                    BlockVector3 min = selection.getMinimumPoint();
                                                    BlockVector3 max = selection.getMaximumPoint();
                                                    minX = min.x(); minY = min.y(); minZ = min.z();
                                                    maxX = max.x(); maxY = max.y(); maxZ = max.z();
                                                } catch (IncompleteRegionException e) {
                                                    ctx.getSource().sendSuccess(() -> Component.literal("§cНет выделения WorldEdit!"), false);
                                                    return 0;
                                                } catch (Exception e) {
                                                    ctx.getSource().sendSuccess(() -> Component.literal("§cОшибка WorldEdit: " + e.getMessage()), false);
                                                    return 0;
                                                }
                                            } else {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§eWorldEdit не найден. Создан стандартный приват 5x5."), false);
                                                BlockPos pos = player.blockPosition();
                                                minX = pos.getX() - 5; minY = pos.getY() - 5; minZ = pos.getZ() - 5;
                                                maxX = pos.getX() + 5; maxY = pos.getY() + 5; maxZ = pos.getZ() + 5;
                                            }
                                            Claim newClaim = ClaimsManager.createClaim(minX, minY, minZ, maxX, maxY, maxZ, name, playerUUID, player.getName().getString());
                                            boolean intersectsOthers = ClaimsManager.getAllClaims().stream()
                                                    .anyMatch(existing -> !existing.ownerId.equals(playerUUID) && aabbIntersects(newClaim, existing));
                                            if (intersectsOthers) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cЭта область пересекается с чужим приватом!"), false);
                                                return 0;
                                            }
                                            ClaimsManager.addClaim(newClaim);
                                            ClaimsManager.saveClaims();
                                            int claimCount = (int) ClaimsManager.getAllClaims().stream().filter(c -> c.ownerId.equals(playerUUID)).count();
                                            com.egg.eggmod.advancements.EggCriteriaTriggers.CREATE_CLAIM.get().trigger(player, claimCount);
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aПриват \"" + name + "\" успешно создан!"), false);
                                            return 1;
                                        }))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests(ALL_REGIONS)
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String name = StringArgumentType.getString(ctx, "name");
                                            Claim claim = findClaimForManagement(player, name);
                                            if (claim == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав."), false);
                                                return 0;
                                            }
                                            ClaimsManager.removeClaim(claim);
                                            ClaimsManager.saveClaims();
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aПриват \"" + claim.name + "\" удалён."), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("addmember")
                                .then(Commands.argument("region", StringArgumentType.word())
                                        .suggests(ALL_REGIONS)
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                    String rName = StringArgumentType.getString(ctx, "region");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                                    Claim claim = findClaimForManagement(player, rName);
                                                    if (claim == null) {
                                                        ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав."), false);
                                                        return 0;
                                                    }
                                                    if (claim.isMember(target.getStringUUID().toLowerCase())) {
                                                        ctx.getSource().sendSuccess(() -> Component.literal("§eИгрок уже участник."), false);
                                                        return 0;
                                                    }
                                                    claim.addMember(target.getStringUUID().toLowerCase(), target.getName().getString());
                                                    ClaimsManager.saveClaims();
                                                    ctx.getSource().sendSuccess(() -> Component.literal("§aИгрок " + target.getName().getString() + " добавлен."), false);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("removemember")
                                .then(Commands.argument("region", StringArgumentType.word())
                                        .suggests(ALL_REGIONS)
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                    String rName = StringArgumentType.getString(ctx, "region");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                                    Claim claim = findClaimForManagement(player, rName);
                                                    if (claim == null) {
                                                        ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав."), false);
                                                        return 0;
                                                    }
                                                    if (!claim.removeMember(target.getStringUUID().toLowerCase())) {
                                                        ctx.getSource().sendSuccess(() -> Component.literal("§eЭтот игрок не участник."), false);
                                                        return 0;
                                                    }
                                                    ClaimsManager.saveClaims();
                                                    ctx.getSource().sendSuccess(() -> Component.literal("§aИгрок " + target.getName().getString() + " удален."), false);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("transfer")
                                .then(Commands.argument("region", StringArgumentType.word())
                                        .suggests(ALL_REGIONS)
                                        .then(Commands.argument("new_owner", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                    String rName = StringArgumentType.getString(ctx, "region");
                                                    ServerPlayer newOwner = EntityArgument.getPlayer(ctx, "new_owner");
                                                    Claim claim = findClaimForManagement(player, rName);
                                                    if (claim == null) {
                                                        ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав."), false);
                                                        return 0;
                                                    }
                                                    claim.ownerId = newOwner.getStringUUID().toLowerCase();
                                                    claim.ownerName = newOwner.getName().getString();
                                                    claim.removeMember(claim.ownerId);
                                                    ClaimsManager.saveClaims();
                                                    ctx.getSource().sendSuccess(() -> Component.literal("§aПриват передан игроку " + newOwner.getName().getString()), false);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("info")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    boolean isOp = player.hasPermissions(2);
                                    BlockPos pos = player.blockPosition();
                                    List<Claim> claimsAtPos = ClaimsManager.getClaimsAt(pos.getX(), pos.getY(), pos.getZ());
                                    if (!isOp) {
                                        String uuid = player.getStringUUID().toLowerCase();
                                        claimsAtPos.removeIf(c -> !c.ownerId.equals(uuid));
                                    }
                                    if (claimsAtPos.isEmpty()) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§eЗдесь нет доступных вам приватов."), false);
                                        return 0;
                                    }
                                    if (claimsAtPos.size() > 1) {
                                        String names = claimsAtPos.stream().map(c -> c.name).collect(Collectors.joining(", "));
                                        ctx.getSource().sendSuccess(() -> Component.literal("§eВы находитесь в нескольких приватах (" + names + "). Используйте /egg region info <name>"), false);
                                        return 0;
                                    }
                                    sendClaimInfo(ctx.getSource(), claimsAtPos.get(0));
                                    return 1;
                                })
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String name = StringArgumentType.getString(ctx, "name");
                                            Claim claim = findClaimForManagement(player, name);
                                            if (claim == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или у вас нет прав на просмотр."), false);
                                                return 0;
                                            }
                                            sendClaimInfo(ctx.getSource(), claim);
                                            return 1;
                                        })))
                        .then(Commands.literal("list")
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    List<Claim> claims = ClaimsManager.getPlayerClaims(player.getStringUUID().toLowerCase());
                                    if (claims.isEmpty()) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§eУ вас нет приватов."), false);
                                    } else {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§bВаши приваты:"), false);
                                        for (Claim c : claims) {
                                            ctx.getSource().sendSuccess(() -> Component.literal("§6- " + c.name), false);
                                        }
                                    }
                                    return 1;
                                }))
                )
        ));
        
        // /eggadmin region - админские команды приватов
        dispatcher.register(Commands.literal("eggadmin")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("region")
                        .then(Commands.literal("selection")
                                .executes(ctx -> {
                                    if (!net.neoforged.fml.ModList.get().isLoaded("worldedit")) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§cWorldEdit не установлен."), false);
                                        return 0;
                                    }
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    BlockPos pos = player.blockPosition();
                                    List<Claim> claimsAtPos = ClaimsManager.getClaimsAt(pos.getX(), pos.getY(), pos.getZ());
                                    if (claimsAtPos.isEmpty()) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§eЗдесь нет приватов."), false);
                                        return 0;
                                    }
                                    if (claimsAtPos.size() > 1) {
                                        String names = claimsAtPos.stream().map(c -> c.name).collect(Collectors.joining(", "));
                                        ctx.getSource().sendSuccess(() -> Component.literal("§eЗдесь несколько приватов (" + names + "). Укажите имя: /eggadmin region selection <name>"), false);
                                        return 0;
                                    }
                                    selectClaim(ctx.getSource(), player, claimsAtPos.get(0));
                                    return 1;
                                })
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests(ALL_REGIONS)
                                        .executes(ctx -> {
                                            if (!net.neoforged.fml.ModList.get().isLoaded("worldedit")) return 0;
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String name = StringArgumentType.getString(ctx, "name");
                                            Claim claim = ClaimsManager.getAllClaims().stream()
                                                    .filter(c -> c.name.equalsIgnoreCase(name))
                                                    .findFirst().orElse(null);
                                            if (claim == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден."), false);
                                                return 0;
                                            }
                                            selectClaim(ctx.getSource(), player, claim);
                                            return 1;
                                        })))
                )
        );
    }

    // --- ХЕЛПЕРЫ ---

    /**
     * Ищет приват, которым игрок имеет право управлять (удалять, передавать, менять участников).
     * Правило: Или ты Владелец, или ты Оператор (level 2+).
     */
    private static Claim findClaimForManagement(ServerPlayer player, String claimName) {
        String uuid = player.getStringUUID().toLowerCase();
        boolean isOp = player.hasPermissions(2);

        // Ищем среди всех приватов
        for (Claim claim : ClaimsManager.getAllClaims()) {
            if (claim.name.equalsIgnoreCase(claimName)) {
                // Если нашли по имени, проверяем права
                if (claim.ownerId.equals(uuid) || isOp) {
                    return claim;
                }
            }
        }
        return null; // Либо не нашли, либо нет прав
    }

    private static boolean aabbIntersects(Claim c1, Claim c2) {
        return Math.max(c1.minX, c2.minX) <= Math.min(c1.maxX, c2.maxX) &&
                Math.max(c1.minY, c2.minY) <= Math.min(c1.maxY, c2.maxY) &&
                Math.max(c1.minZ, c2.minZ) <= Math.min(c1.maxZ, c2.maxZ);
    }

    private static void sendClaimInfo(CommandSourceStack source, Claim claim) {
        source.sendSuccess(() -> Component.literal("§8========================="), false);
        source.sendSuccess(() -> Component.literal("§b Регион: §f" + claim.name), false);
        source.sendSuccess(() -> Component.literal("§b Владелец: §f" + claim.ownerName), false);
        source.sendSuccess(() -> Component.literal(String.format("§b Координаты: §7[%d, %d, %d] -> [%d, %d, %d]",
                claim.minX, claim.minY, claim.minZ, claim.maxX, claim.maxY, claim.maxZ)), false);

        if (!claim.members.isEmpty()) {
            String members = claim.members.stream().map(m -> m.name).collect(Collectors.joining(", "));
            source.sendSuccess(() -> Component.literal("§b Участники: §f" + members), false);
        }
        source.sendSuccess(() -> Component.literal("§8========================="), false);
    }

    private static void selectClaim(CommandSourceStack source, ServerPlayer player, Claim c) {
        try {
            com.sk89q.worldedit.entity.Player wePlayer = NeoForgeAdapter.adaptPlayer(player);
            BlockVector3 min = BlockVector3.at(c.minX, c.minY, c.minZ);
            BlockVector3 max = BlockVector3.at(c.maxX, c.maxY, c.maxZ);
            CuboidRegion region = new CuboidRegion(wePlayer.getWorld(), min, max);
            com.sk89q.worldedit.regions.selector.CuboidRegionSelector selector =
                    new com.sk89q.worldedit.regions.selector.CuboidRegionSelector(wePlayer.getWorld(), min, max);

            WorldEdit.getInstance().getSessionManager().get(wePlayer).setRegionSelector(wePlayer.getWorld(), selector);
            WorldEdit.getInstance().getSessionManager().get(wePlayer).dispatchCUISelection(wePlayer);

            source.sendSuccess(() -> Component.literal("§aПриват \"" + c.name + "\" выделен в WorldEdit!"), false);
        } catch (Exception e) {
            source.sendSuccess(() -> Component.literal("§cОшибка выделения: " + e.getMessage()), false);
        }
    }
}
