package com.egg.eggmod.commands.privates;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.commands.privates.config.Claim;
import com.egg.eggmod.commands.privates.config.ClaimsManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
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

    // Подсказка: Приваты, которыми владеет игрок
    private static final SuggestionProvider<CommandSourceStack> OWNED_REGIONS =
            (context, builder) -> {
                if (context.getSource().getEntity() instanceof ServerPlayer player) {
                    List<String> names = ClaimsManager.getPlayerClaims(player.getStringUUID().toLowerCase())
                            .stream().map(c -> c.name).collect(Collectors.toList());
                    return SharedSuggestionProvider.suggest(names, builder);
                }
                return builder.buildFuture();
            };

    // Подсказка: Все приваты (для info/selection)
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

                // --- CLAIM ---
                // /region claim <name>
                .then(Commands.literal("claim")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String name = StringArgumentType.getString(ctx, "name");
                                    String playerUUID = player.getStringUUID().toLowerCase();

                                    if (ClaimsManager.claimNameExists(name, playerUUID)) {
                                        ctx.getSource().sendSuccess(() ->
                                                Component.literal("§cПриват с именем \"" + name + "\" уже существует!"), false);
                                        return 0;
                                    }

                                    // --- ЛОГИКА ПОЛУЧЕНИЯ КООРДИНАТ ---
                                    int minX, minY, minZ, maxX, maxY, maxZ;

                                    // Проверяем наличие WorldEdit
                                    if (ModList.get().isLoaded("worldedit")) {
                                        try {
                                            // WorldEdit API (Используем adaptPlayer)
                                            com.sk89q.worldedit.entity.Player wePlayer = NeoForgeAdapter.adaptPlayer(player);
                                            Region selection = WorldEdit.getInstance().getSessionManager().get(wePlayer).getSelection(wePlayer.getWorld());

                                            if (selection == null) {
                                                throw new IncompleteRegionException();
                                            }

                                            BlockVector3 min = selection.getMinimumPoint();
                                            BlockVector3 max = selection.getMaximumPoint();

                                            minX = min.x(); minY = min.y(); minZ = min.z();
                                            maxX = max.x(); maxY = max.y(); maxZ = max.z();

                                        } catch (IncompleteRegionException e) {
                                            ctx.getSource().sendSuccess(() ->
                                                    Component.literal("§cНет выделения WorldEdit! Выделите территорию топориком."), false);
                                            return 0;
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                            ctx.getSource().sendSuccess(() ->
                                                    Component.literal("§cОшибка WorldEdit: " + e.getMessage()), false);
                                            return 0;
                                        }
                                    } else {
                                        // ФОЛЛБЕК: Если нет WorldEdit, делаем 5x5 вокруг игрока
                                        ctx.getSource().sendSuccess(() ->
                                                Component.literal("§eWorldEdit не найден. Создан стандартный приват 5x5."), false);

                                        // Используем blockPosition() для точности
                                        var pos = player.blockPosition();
                                        int px = pos.getX();
                                        int py = pos.getY();
                                        int pz = pos.getZ();

                                        minX = px - 5; minY = py - 5; minZ = pz - 5;
                                        maxX = px + 5; maxY = py + 5; maxZ = pz + 5;
                                    }
                                    // -----------------------------------

                                    Claim claim = ClaimsManager.createClaim(
                                            minX, minY, minZ,
                                            maxX, maxY, maxZ,
                                            name, playerUUID, player.getName().getString()
                                    );

                                    if (ClaimsManager.intersectsWithOtherClaim(claim, playerUUID)) {
                                        ctx.getSource().sendSuccess(() ->
                                                Component.literal("§cОбласть пересекается с чужим приватом!"), false);
                                        return 0;
                                    }

                                    ClaimsManager.addClaim(claim);
                                    ClaimsManager.saveClaims();

                                    ctx.getSource().sendSuccess(() ->
                                            Component.literal(String.format("§aПриват \"%s\" создан! (%d, %d, %d) -> (%d, %d, %d)",
                                                    name, minX, minY, minZ, maxX, maxY, maxZ)), false);
                                    return 1;
                                })
                        )
                )


                // --- REMOVE ---
                .then(Commands.literal("remove")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests(OWNED_REGIONS)
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String name = StringArgumentType.getString(ctx, "name");
                                    String uuid = player.getStringUUID().toLowerCase();

                                    Claim claim = ClaimsManager.findClaimByName(name, uuid);
                                    if (claim == null) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден или вы не владелец."), false);
                                        return 0;
                                    }

                                    ClaimsManager.removeClaim(claim);
                                    ClaimsManager.saveClaims();
                                    ctx.getSource().sendSuccess(() -> Component.literal("§aПриват \"" + name + "\" удалён."), false);
                                    return 1;
                                })
                        )
                )

                // --- ADD MEMBER ---
                .then(Commands.literal("addmember")
                        .then(Commands.argument("region", StringArgumentType.word())
                                .suggests(OWNED_REGIONS)
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer owner = ctx.getSource().getPlayerOrException();
                                            String rName = StringArgumentType.getString(ctx, "region");
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

                                            Claim c = ClaimsManager.findClaimByName(rName, owner.getStringUUID().toLowerCase());
                                            if (c == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден."), false);
                                                return 0;
                                            }

                                            String targetUUID = target.getStringUUID().toLowerCase();
                                            if (c.ownerId.equals(targetUUID)) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§eВы не можете добавить себя."), false);
                                                return 0;
                                            }

                                            if (c.isMember(targetUUID)) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§eИгрок уже участник."), false);
                                                return 0;
                                            }

                                            c.addMember(targetUUID, target.getName().getString());
                                            ClaimsManager.saveClaims();
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aИгрок " + target.getName().getString() + " добавлен в " + rName), false);
                                            return 1;
                                        })
                                )
                        )
                )

                // --- REMOVE MEMBER ---
                .then(Commands.literal("removemember")
                        .then(Commands.argument("region", StringArgumentType.word())
                                .suggests(OWNED_REGIONS)
                                .then(Commands.argument("player", EntityArgument.player()) // Или string, если игрок оффлайн
                                        .executes(ctx -> {
                                            ServerPlayer owner = ctx.getSource().getPlayerOrException();
                                            String rName = StringArgumentType.getString(ctx, "region");
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");

                                            Claim c = ClaimsManager.findClaimByName(rName, owner.getStringUUID().toLowerCase());
                                            if (c == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден."), false);
                                                return 0;
                                            }

                                            String targetUUID = target.getStringUUID().toLowerCase();
                                            if (!c.isMember(targetUUID)) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§eИгрок не является участником."), false);
                                                return 0;
                                            }

                                            c.removeMember(targetUUID);
                                            ClaimsManager.saveClaims();
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aИгрок " + target.getName().getString() + " удален из " + rName), false);
                                            return 1;
                                        })
                                )
                        )
                )

                // --- TRANSFER ---
                .then(Commands.literal("transfer")
                        .then(Commands.argument("region", StringArgumentType.word())
                                .suggests(OWNED_REGIONS)
                                .then(Commands.argument("new_owner", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer currentOwner = ctx.getSource().getPlayerOrException();
                                            String rName = StringArgumentType.getString(ctx, "region");
                                            ServerPlayer newOwner = EntityArgument.getPlayer(ctx, "new_owner");

                                            Claim c = ClaimsManager.findClaimByName(rName, currentOwner.getStringUUID().toLowerCase());
                                            if (c == null) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден."), false);
                                                return 0;
                                            }

                                            if (currentOwner.getUUID().equals(newOwner.getUUID())) {
                                                ctx.getSource().sendSuccess(() -> Component.literal("§eВы уже владелец."), false);
                                                return 0;
                                            }

                                            // Передача прав
                                            String oldOwnerUUID = c.ownerId;
                                            String oldOwnerName = c.ownerName;

                                            c.ownerId = newOwner.getStringUUID().toLowerCase();
                                            c.ownerName = newOwner.getName().getString();

                                            // Добавляем старого владельца в мемберы (опционально)
                                            // c.addMember(oldOwnerUUID, oldOwnerName);
                                            // Удаляем нового владельца из мемберов, если он там был
                                            c.removeMember(c.ownerId);

                                            ClaimsManager.saveClaims();

                                            ctx.getSource().sendSuccess(() -> Component.literal("§aПриват \"" + rName + "\" передан игроку " + newOwner.getName().getString()), false);
                                            return 1;
                                        })
                                )
                        )
                )

                // --- SELECTION ---
                .then(Commands.literal("selection")
                        .then(Commands.argument("region", StringArgumentType.word())
                                .suggests(ALL_REGIONS)
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String rName = StringArgumentType.getString(ctx, "region");

                                    // Ищем приват (сначала свой, потом любой)
                                    Claim c = ClaimsManager.getAllClaims().stream()
                                            .filter(cl -> cl.name.equalsIgnoreCase(rName))
                                            .findFirst().orElse(null);

                                    if (c == null) {
                                        ctx.getSource().sendSuccess(() -> Component.literal("§cПриват не найден."), false);
                                        return 0;
                                    }

                                    // Если есть WorldEdit - ставим выделение
                                    // Если есть WorldEdit - ставим выделение
                                    if (ModList.get().isLoaded("worldedit")) {
                                        try {
                                            com.sk89q.worldedit.entity.Player wePlayer = NeoForgeAdapter.adaptPlayer(player);

                                            BlockVector3 min = BlockVector3.at(c.minX, c.minY, c.minZ);
                                            BlockVector3 max = BlockVector3.at(c.maxX, c.maxY, c.maxZ);

                                            // Создаем регион
                                            CuboidRegion region = new CuboidRegion(wePlayer.getWorld(), min, max);

                                            // Создаем селектор для этого региона
                                            com.sk89q.worldedit.regions.selector.CuboidRegionSelector selector =
                                                    new com.sk89q.worldedit.regions.selector.CuboidRegionSelector(wePlayer.getWorld(), min, max);

                                            // Устанавливаем селектор в сессию
                                            WorldEdit.getInstance().getSessionManager().get(wePlayer).setRegionSelector(wePlayer.getWorld(), selector);

                                            // Отправляем сообщение CUI (чтобы сетка обновилась на клиенте)
                                            WorldEdit.getInstance().getSessionManager().get(wePlayer).dispatchCUISelection(wePlayer);

                                            ctx.getSource().sendSuccess(() -> Component.literal("§aПриват \"" + c.name + "\" выделен в WorldEdit!"), false);
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                            ctx.getSource().sendSuccess(() -> Component.literal("§cОшибка WorldEdit выделения."), false);
                                        }
                                    } else {
                                        // Если нет WE - просто пишем координаты
                                        ctx.getSource().sendSuccess(() -> Component.literal(String.format("§eКоординаты привата: [%d,%d,%d] -> [%d,%d,%d]", c.minX, c.minY, c.minZ, c.maxX, c.maxY, c.maxZ)), false);
                                    }

                                    return 1;
                                })
                        )
                )

                // --- LIST & INFO (уже были) ---
                .then(Commands.literal("info")
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            // ИСПРАВЛЕНИЕ: Используем blockPosition() вместо (int)cast для корректного округления
                            net.minecraft.core.BlockPos pos = p.blockPosition();
                            Claim c = ClaimsManager.getClaimAt(pos.getX(), pos.getY(), pos.getZ());

                            if (c == null) {
                                ctx.getSource().sendSuccess(() -> Component.literal("§eЗдесь чисто."), false);
                            } else {
                                ctx.getSource().sendSuccess(() -> Component.literal("§bПриват: " + c.name + " (Владелец: " + c.ownerName + ")"), false);
                            }
                            return 1;
                        })
                )
                .then(Commands.literal("list")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            List<Claim> claims = ClaimsManager.getPlayerClaims(player.getStringUUID().toLowerCase());
                            if (claims.isEmpty()) {
                                ctx.getSource().sendSuccess(() -> Component.literal("§eНет приватов."), false);
                            } else {
                                ctx.getSource().sendSuccess(() -> Component.literal("§bВаши приваты:"), false);
                                claims.forEach(c -> ctx.getSource().sendSuccess(() -> Component.literal("§6- " + c.name), false));
                            }
                            return 1;
                        })
                )
        );
    }
}

