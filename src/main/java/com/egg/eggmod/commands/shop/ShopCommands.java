package com.egg.eggmod.commands.shop;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.attachments.rpg_system.PlayerProgression;
import com.egg.eggmod.commands.rpg_system.utils.ProgressionMath;
import com.egg.eggmod.commands.shop.config.PlayerShopData;
import com.egg.eggmod.commands.shop.config.PlayerShopData.ShopLot;
import com.egg.eggmod.commands.shop.config.ShopConfigData;
import com.egg.eggmod.commands.shop.config.ShopConfigData.ShopCuboid;
import com.egg.eggmod.commands.shop.config.ShopManager;
import com.egg.eggmod.commands.shop.config.ShopTrade;
import com.egg.eggmod.networking.shop.OpenShopScreenPacket;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// Импорты WorldEdit (NeoForge версия)
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.neoforge.NeoForgeAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;

import java.util.*;
import java.util.stream.Collectors;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class ShopCommands {

    // ========== ПРОВАЙДЕРЫ ПОДСКАЗОК ==========

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_ALL_CUBOIDS = (ctx, builder) -> {
        try {
            ServerLevel level = ctx.getSource().getLevel();
            return SharedSuggestionProvider.suggest(
                    ShopConfigData.get(level).getCuboids().stream().map(c -> c.id),
                    builder
            );
        } catch (Exception e) {
            return builder.buildFuture();
        }
    };

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_MY_CUBOIDS = (ctx, builder) -> {
        try {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            return SharedSuggestionProvider.suggest(
                    ShopConfigData.get(player.serverLevel()).getCuboids().stream()
                            .filter(c -> c.owner != null && c.owner.equals(player.getUUID()))
                            .map(c -> c.id),
                    builder
            );
        } catch (Exception e) {
            return builder.buildFuture();
        }
    };

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_MY_LOTS_HERE = (ctx, builder) -> {
        try {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            ServerLevel level = player.serverLevel();
            ShopConfigData cfg = ShopConfigData.get(level);
            ShopCuboid c = cfg.getAt(player.blockPosition());
            
            if (c != null && c.active) {
                PlayerShopData.PlayerShop shop = PlayerShopData.get(level).getShopInCuboid(player.getUUID(), c.id);
                if (shop != null) {
                    return SharedSuggestionProvider.suggest(shop.lots.keySet(), builder);
                }
            }
        } catch (Exception ignored) {}
        return builder.buildFuture();
    };

    private static final SuggestionProvider<CommandSourceStack> SUGGEST_SHOP_OWNERS_HERE = (ctx, builder) -> {
        try {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            ShopCuboid c = ShopConfigData.get(player.serverLevel()).getAt(player.blockPosition());
            if (c != null) {
                PlayerShopData data = PlayerShopData.get(player.serverLevel());
                List<String> owners = data.getAllShops().stream()
                        .filter(s -> s.cuboidId.equals(c.id))
                        .map(s -> s.ownerName)
                        .collect(Collectors.toList());
                return SharedSuggestionProvider.suggest(owners, builder);
            }
        } catch (Exception ignored) {}
        return builder.buildFuture();
    };

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        // ========== АДМИН: СОЗДАНИЕ / УПРАВЛЕНИЕ ДОМАМИ ==========

        // /setShopCuboid
        dispatcher.register(Commands.literal("setShopCuboid")
                .requires(s -> s.hasPermission(2))
                // Вариант 1: Координаты вручную (как было)
                .then(Commands.argument("x1", IntegerArgumentType.integer())
                        .then(Commands.argument("y1", IntegerArgumentType.integer())
                                .then(Commands.argument("z1", IntegerArgumentType.integer())
                                        .then(Commands.argument("x2", IntegerArgumentType.integer())
                                                .then(Commands.argument("y2", IntegerArgumentType.integer())
                                                        .then(Commands.argument("z2", IntegerArgumentType.integer())
                                                                .then(Commands.argument("owner", EntityArgument.player())
                                                                        .executes(ctx -> {
                                                                            ServerPlayer owner = EntityArgument.getPlayer(ctx, "owner");
                                                                            BlockPos p1 = new BlockPos(
                                                                                    IntegerArgumentType.getInteger(ctx, "x1"),
                                                                                    IntegerArgumentType.getInteger(ctx, "y1"),
                                                                                    IntegerArgumentType.getInteger(ctx, "z1")
                                                                            );
                                                                            BlockPos p2 = new BlockPos(
                                                                                    IntegerArgumentType.getInteger(ctx, "x2"),
                                                                                    IntegerArgumentType.getInteger(ctx, "y2"),
                                                                                    IntegerArgumentType.getInteger(ctx, "z2")
                                                                            );
                                                                            return createShopCuboid(ctx.getSource(), p1, p2, owner);
                                                                        }))))))))
                // Вариант 2: Выделение WorldEdit (НОВЫЙ)
                .then(Commands.argument("owner", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer admin = ctx.getSource().getPlayerOrException();
                            ServerPlayer owner = EntityArgument.getPlayer(ctx, "owner");

                            BlockPos[] sel = getWorldEditSelection(admin);
                            if (sel == null) {
                                ctx.getSource().sendSystemMessage(Component.literal(
                                        "§cСначала выделите регион WorldEdit (//wand, ЛКМ/ПКМ), затем: /setShopCuboid <игрок>"
                                ));
                                return 0;
                            }

                            return createShopCuboid(ctx.getSource(), sel[0], sel[1], owner);
                        }))
        );

        // /shopHouseAddTrader <cuboidId> <player>
        dispatcher.register(Commands.literal("shopHouseAddTrader")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_ALL_CUBOIDS)
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                    ShopCuboid c = cfg.getById(cuboidId);
                                    if (c == null) {
                                        ctx.getSource().sendSystemMessage(Component.literal("Кубоид с таким ID не найден."));
                                        return 0;
                                    }
                                    if (cfg.addTrader(c, target.getUUID())) {
                                        ctx.getSource().sendSystemMessage(
                                                Component.literal("Игрок " + target.getName().getString() +
                                                        " допущен к дому " + cuboidId)
                                        );
                                    } else {
                                        ctx.getSource().sendSystemMessage(Component.literal("Игрок уже имеет доступ к этому дому."));
                                    }
                                    return 1;
                                }))));

        // /shopHouseClear <owner>
        dispatcher.register(Commands.literal("shopHouseClear")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("owner", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer owner = EntityArgument.getPlayer(ctx, "owner");
                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                            cfg.clearByOwner(owner.getUUID());
                            ctx.getSource().sendSystemMessage(
                                    Component.literal("Все торговые дома игрока " + owner.getName().getString() + " удалены.")
                            );
                            return 1;
                        })));

        // Регистрация shopHouseList (Обновленная версия)
        dispatcher.register(Commands.literal("shopHouseList")
                .requires(s -> s.hasPermission(2))
                .executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    ShopConfigData cfg = ShopConfigData.get(level);
                    List<ShopCuboid> list = cfg.getCuboids();

                    if (list.isEmpty()) {
                        // Используем sendSystemMessage, чтобы игнорировать gamerule sendCommandFeedback
                        ctx.getSource().sendSystemMessage(Component.literal("Нет ни одного торгового дома."));
                        return 1;
                    }

                    int i = 1;
                    for (ShopCuboid c : list) {
                        Component line = Component.literal("#" + i + " ")
                                .append(Component.literal("[" + c.id + "] ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal("Владелец: " + c.ownerName + " ").withStyle(ChatFormatting.GOLD))
                                .append(Component.literal(c.active ? "АКТИВЕН " : "ВЫКЛЮЧЕН ").withStyle(c.active ? ChatFormatting.GREEN : ChatFormatting.RED))
                                .append(Component.literal("Налог: " + c.taxPercent + "%").withStyle(ChatFormatting.AQUA));

                        // Отправляем как системное сообщение
                        ctx.getSource().sendSystemMessage(line);
                        i++;
                    }
                    return 1;
                }));

        // /shopHouseInfo <cuboidId>
        dispatcher.register(Commands.literal("shopHouseInfo")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_ALL_CUBOIDS)
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "cuboidId");
                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                            ShopCuboid c = cfg.getById(id);

                            if (c == null) {
                                ctx.getSource().sendSystemMessage(Component.literal("Дом с таким ID не найден."));
                                return 0;
                            }

                            ctx.getSource().sendSystemMessage(Component.literal("Дом [" + c.id + "]")
                                    .withStyle(ChatFormatting.GOLD));
                            ctx.getSource().sendSystemMessage(Component.literal("Владелец: " + c.ownerName)
                                    .withStyle(ChatFormatting.YELLOW));
                            ctx.getSource().sendSystemMessage(Component.literal("Координаты: min " + c.minPos.getX() + " " +
                                    c.minPos.getY() + " " + c.minPos.getZ() + " | max " +
                                    c.maxPos.getX() + " " + c.maxPos.getY() + " " + c.maxPos.getZ()));
                            ctx.getSource().sendSystemMessage(Component.literal("Статус: " + (c.active ? "АКТИВЕН" : "ВЫКЛЮЧЕН") +
                                    ", налог: " + c.taxPercent + "%, накоплено: " + c.houseRevenue + " серебра"));

                            if (!c.allowedTraders.isEmpty()) {
                                ctx.getSource().sendSystemMessage(Component.literal("Допущенные торговцы: " + c.allowedTraders.size()));
                            } else {
                                ctx.getSource().sendSystemMessage(Component.literal("Допущенных торговцев нет."));
                            }
                            return 1;
                        })));

        // /shopHouseEnable <cuboidId>
        dispatcher.register(Commands.literal("shopHouseEnable")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_ALL_CUBOIDS)
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "cuboidId");
                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                            ShopCuboid c = cfg.getById(id);

                            if (c == null) {
                                ctx.getSource().sendSystemMessage(Component.literal("Дом не найден."));
                                return 0;
                            }
                            cfg.setActive(c, true);

                            ctx.getSource().sendSystemMessage(Component.literal("Дом " + id + " включен."));
                            return 1;
                        })));

        // /shopHouseDisable <cuboidId>
        dispatcher.register(Commands.literal("shopHouseDisable")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_ALL_CUBOIDS)
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "cuboidId");
                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                            ShopCuboid c = cfg.getById(id);

                            if (c == null) {
                                ctx.getSource().sendSystemMessage(Component.literal("Дом не найден."));
                                return 0;
                            }
                            cfg.setActive(c, false);

                            ctx.getSource().sendSystemMessage(Component.literal("Дом " + id + " выключен."));
                            return 1;
                        })));



        // /shopHouseSetTax <cuboidId> <percent> — задаёт комиссию дома (только владелец)
        dispatcher.register(Commands.literal("shopHouseSetTax")
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_MY_CUBOIDS)
                        .then(Commands.argument("percent", IntegerArgumentType.integer(0, 50))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String id = StringArgumentType.getString(ctx, "cuboidId");
                                    int percent = IntegerArgumentType.getInteger(ctx, "percent");
                                    ShopConfigData cfg = ShopConfigData.get(player.serverLevel());
                                    ShopCuboid c = cfg.getById(id);
                                    if (c == null) {
                                        player.sendSystemMessage(Component.literal("Дом не найден."));
                                        return 0;
                                    }
                                    if (c.owner == null || !c.owner.equals(player.getUUID())) {
                                        player.sendSystemMessage(Component.literal("Вы не владелец этого дома."));
                                        return 0;
                                    }
                                    c.taxPercent = percent;
                                    cfg.setDirty();
                                    player.sendSystemMessage(
                                            Component.literal("Комиссия дома " + id + " установлена: " + percent + "%")
                                    );
                                    return 1;
                                }))));

        // /shopHouseCollect <cuboidId> — собрать комиссию дома (houseRevenue)
        dispatcher.register(Commands.literal("shopHouseCollect")
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_MY_CUBOIDS)
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String id = StringArgumentType.getString(ctx, "cuboidId");
                            ShopConfigData cfg = ShopConfigData.get(player.serverLevel());
                            ShopCuboid c = cfg.getById(id);
                            if (c == null) {
                                player.sendSystemMessage(Component.literal("Дом не найден."));
                                return 0;
                            }
                            if (c.owner == null || !c.owner.equals(player.getUUID())) {
                                player.sendSystemMessage(Component.literal("Вы не владелец этого дома."));
                                return 0;
                            }
                            if (c.houseRevenue <= 0) {
                                player.sendSystemMessage(Component.literal("Комиссия для сбора отсутствует."));
                                return 0;
                            }
                            int amount = c.houseRevenue;
                            c.houseRevenue = 0;
                            cfg.setDirty();
                            giveMoney(player, amount);
                            player.sendSystemMessage(
                                    Component.literal("Вы собрали " + amount + " серебра комиссии из дома " + id + ".")
                            );
                            return 1;
                        })));


        // ========== АДМИН: МАГАЗИНЫ В ДОМАХ ==========

        // /shopCreate <cuboidId> <target>
        dispatcher.register(Commands.literal("shopCreate")
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_ALL_CUBOIDS)
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException(); // Тот кто вызывает
                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");

                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                    ShopCuboid c = cfg.getById(cuboidId);
                                    if (c == null) {
                                        ctx.getSource().sendSystemMessage(Component.literal("Торговый дом не найден."));
                                        return 0;
                                    }

                                    // ПРОВЕРКА ПРАВ: Админ (ур 2) ИЛИ Владелец дома
                                    boolean isAdmin = ctx.getSource().hasPermission(2);
                                    boolean isOwner = c.owner != null && c.owner.equals(player.getUUID());

                                    if (!isAdmin && !isOwner) {
                                        ctx.getSource().sendSystemMessage(Component.literal("§cВы не владелец этого торгового дома!"));
                                        return 0;
                                    }

                                    PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());
                                    PlayerShopData.PlayerShop shop = data.createShop(target.getUUID(), target.getGameProfile().getName(), cuboidId);
                                    if (shop != null) {
                                        ctx.getSource().sendSystemMessage(
                                                Component.literal("Магазин для " + target.getName().getString()
                                                        + " создан в доме " + cuboidId + "!")
                                        );
                                        target.sendSystemMessage(Component.literal("§aВам создан магазин в доме " + cuboidId +
                                                "! Используйте /shopCreateItem для добавления товаров."));
                                    } else {
                                        ctx.getSource().sendSystemMessage(Component.literal("У игрока уже есть магазин в этом доме."));
                                    }
                                    return 1;
                                }))));

        // /shopDelete <cuboidId> <player>
        dispatcher.register(Commands.literal("shopDelete")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_ALL_CUBOIDS)
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                    PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());
                                    data.removeShop(target.getUUID(), cuboidId);
                                    ctx.getSource().sendSystemMessage(
                                            Component.literal("Магазин игрока " + target.getName().getString()
                                                    + " в доме " + cuboidId + " удален.")
                                    );
                                    return 1;
                                }))));

        // /shopAdminRemoveItem <cuboidId> <target> <lotId>
        dispatcher.register(Commands.literal("shopAdminRemoveItem")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_ALL_CUBOIDS)
                        .then(Commands.argument("target", EntityArgument.player())
                                .then(Commands.argument("lotId", StringArgumentType.word())
                                        .suggests((ctx, builder) -> {
                                            try {
                                                String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                                ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                PlayerShopData.PlayerShop s = PlayerShopData.get(target.serverLevel())
                                                        .getShopInCuboid(target.getUUID(), cuboidId);
                                                if (s != null) {
                                                    SharedSuggestionProvider.suggest(s.lots.keySet(), builder);
                                                }
                                            } catch (Exception ignored) {
                                            }
                                            return builder.buildFuture();
                                        })
                                        .executes(ctx -> {
                                            String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                            String lotId = StringArgumentType.getString(ctx, "lotId");

                                            PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());
                                            ShopLot removed = data.removeLot(target.getUUID(), lotId, cuboidId);

                                            if (removed != null) {
                                                ctx.getSource().sendSystemMessage(
                                                        Component.literal("Лот '" + lotId + "' удален у игрока "
                                                                + target.getName().getString() + " в доме " + cuboidId)
                                                );
                                                target.sendSystemMessage(Component.literal("§cАдминистратор удалил ваш лот '" + lotId +
                                                        "' в доме " + cuboidId + "."));
                                            } else {
                                                ctx.getSource().sendSystemMessage(Component.literal("Лот не найден."));
                                            }
                                            return 1;
                                        })))));


        // ========== ИГРОК: ИНФО О СВОИХ ДОМАХ ==========

        // Регистрация shopMyHouses (Исправленная логика)
        dispatcher.register(Commands.literal("shopMyHouses")
                .executes(ctx -> {
                    // Получаем игрока. Если команду пишет консоль — выбросит исключение (это нормально для команд "Мои...")
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    String playerName = player.getName().getString(); // Получаем имя игрока

                    ServerLevel level = ctx.getSource().getLevel();
                    ShopConfigData cfg = ShopConfigData.get(level);
                    List<ShopCuboid> list = cfg.getCuboids();

                    boolean foundAny = false;
                    int i = 1;

                    // Заголовок (опционально)
                    ctx.getSource().sendSystemMessage(Component.literal("--- Ваши торговые дома ---").withStyle(ChatFormatting.YELLOW));

                    for (ShopCuboid c : list) {
                        // ВАЖНО: Используем .equals() для строк.
                        boolean isOwner = c.ownerName != null && c.ownerName.equals(playerName);
                        // Проверяем UUID игрока в списке торговцев. allowedTraders хранит UUID
                        boolean isMember = c.allowedTraders.contains(player.getUUID());

                        if (isOwner || isMember) {

                            Component line = Component.literal("#" + i + " ")
                                    .append(Component.literal("[" + c.id + "] ").withStyle(ChatFormatting.GRAY))
                                    .append(Component.literal(c.active ? "АКТИВЕН " : "ВЫКЛЮЧЕН ").withStyle(c.active ? ChatFormatting.GREEN : ChatFormatting.RED))
                                    .append(Component.literal("Налог: " + c.taxPercent + "% ").withStyle(ChatFormatting.AQUA))
                                    .append(Component.literal(isOwner ? "(Владелец)" : "(Участник)").withStyle(isOwner ? ChatFormatting.GOLD : ChatFormatting.BLUE));

                            ctx.getSource().sendSystemMessage(line);
                            foundAny = true;
                            i++;
                        }
                    }

                    if (!foundAny) {
                        ctx.getSource().sendSystemMessage(Component.literal("У вас нет торговых домов (и вы не состоите в них).").withStyle(ChatFormatting.RED));
                    }

                    return 1;
                }));

        // /shopCollectAll — собрать выручку со всех домов
        dispatcher.register(Commands.literal("shopCollectAll")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ServerLevel level = player.serverLevel();
                    PlayerShopData data = PlayerShopData.get(level);

                    int total = 0;
                    Map<String, Integer> byHouse = new HashMap<>();

                    for (PlayerShopData.PlayerShop s : data.getAllShops()) {
                        if (!s.ownerId.equals(player.getUUID())) continue;
                        if (s.collectedRevenue <= 0) continue;
                        total += s.collectedRevenue;
                        byHouse.merge(s.cuboidId, s.collectedRevenue, Integer::sum);
                        s.collectedRevenue = 0;
                    }

                    if (total <= 0) {
                        // Было sendFailure(...) → завязано на gamerule
                        player.sendSystemMessage(Component.literal("Нет выручки для сбора."));
                        return 0;
                    }

                    data.setDirty();
                    giveMoney(player, total);

                    final int totalFinal = total;
                    // Было sendSuccess(...) → заменяем на прямое сообщение игроку
                    player.sendSystemMessage(
                            Component.literal("Вы собрали всего " + totalFinal + " серебра со всех домов:")
                    );

                    final Map<String, Integer> byHouseFinal = new HashMap<>(byHouse);
                    for (Map.Entry<String, Integer> e : byHouseFinal.entrySet()) {
                        final String houseId = e.getKey();
                        final int amount = e.getValue();
                        player.sendSystemMessage(
                                Component.literal("- Дом " + houseId + ": " + amount + " серебра")
                        );
                    }
                    return 1;
                }));


        // ========== ИГРОК: УПРАВЛЕНИЕ СВОИМ МАГАЗИНОМ В ТЕКУЩЕМ ДОМЕ ==========

        // /shopCreateItem <name> <price>
        dispatcher.register(Commands.literal("shopCreateItem")
                .then(Commands.argument("name", StringArgumentType.word())
                        .then(Commands.argument("price", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    ServerLevel level = player.serverLevel();
                                    ShopConfigData cfg = ShopConfigData.get(level);
                                    ShopCuboid c = cfg.getAt(player.blockPosition());
                                    if (c == null || !c.active) {
                                        // Было sendFailure → заменяем на sendSystemMessage
                                        player.sendSystemMessage(Component.literal("Вы должны быть в активной торговой зоне!... "));
                                        return 0;
                                    }

                                    PlayerShopData data = PlayerShopData.get(level);
                                    PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                                    if (shop == null) {
                                        player.sendSystemMessage(Component.literal("У вас нет магазина в этом доме!"));
                                        return 0;
                                    }

                                    ItemStack held = player.getMainHandItem();
                                    if (held.isEmpty()) {
                                        player.sendSystemMessage(Component.literal("Возьмите предмет в руку!"));
                                        return 0;
                                    }
                                    if (isCurrency(held)) {
                                        player.sendSystemMessage(Component.literal("§cНельзя продавать валюту!"));
                                        return 0;
                                    }

                                    // лимит слотов по навыку Торговли
                                    PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION.get());
                                    long tradingXp = progression.getSkillXpMap().getOrDefault("trading", 0L);
                                    int tradingLevel = ProgressionMath.getTradingLevel(tradingXp);
                                    int maxSlots = ProgressionMath.getTradingSlots(tradingLevel);

                                    if (shop.lots.size() >= maxSlots) {
                                        Component msg = Component.literal("Вы достигли лимита слотов магазина: ")
                                                .append(Component.literal(String.valueOf(maxSlots)).withStyle(ChatFormatting.GOLD))
                                                .append(Component.literal(". Прокачайте навык Торговля для увеличения лимита.")
                                                        .withStyle(ChatFormatting.GRAY));
                                        player.sendSystemMessage(msg);
                                        return 0;
                                    }

                                    String name = StringArgumentType.getString(ctx, "name");
                                    if (shop.lots.containsKey(name)) {
                                        player.sendSystemMessage(Component.literal("Лот с таким именем уже есть!"));
                                        return 0;
                                    }

                                    int price = IntegerArgumentType.getInteger(ctx, "price");
                                    ShopLot lot = new ShopLot(held, price);
                                    lot.stock.add(held.copy());
                                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

                                    shop.lots.put(name, lot);
                                    data.setDirty();

                                    // Было sendSuccess → заменяем на sendSystemMessage
                                    player.sendSystemMessage(
                                            Component.literal("Лот '" + name + "' создан! Цена: " + price)
                                    );
                                    return 1;
                                }))));

        // /shopAdd <lotId>
        dispatcher.register(Commands.literal("shopAdd")
                .then(Commands.argument("lotId", StringArgumentType.word())
                        .suggests(SUGGEST_MY_LOTS_HERE)
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            ShopConfigData cfg = ShopConfigData.get(level);
                            ShopCuboid c = cfg.getAt(player.blockPosition());
                            if (c == null || !c.active) {
                                player.sendSystemMessage(Component.literal("Вы должны быть в активной торговой зоне!... "));
                                return 0;
                            }

                            PlayerShopData data = PlayerShopData.get(level);
                            PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                            if (shop == null) {
                                player.sendSystemMessage(Component.literal("У вас нет магазина в этом доме!"));
                                return 0;
                            }

                            String lotId = StringArgumentType.getString(ctx, "lotId");
                            if (!shop.lots.containsKey(lotId)) {
                                player.sendSystemMessage(Component.literal("Лот не найден!"));
                                return 0;
                            }

                            ShopLot lot = shop.lots.get(lotId);
                            ItemStack held = player.getMainHandItem();

                            if (isCurrency(held)) {
                                player.sendSystemMessage(Component.literal("§cНельзя продавать валюту!"));
                                return 0;
                            }

                            if (held.isEmpty() || !ItemStack.isSameItemSameComponents(held, lot.sampleItem)) {
                                player.sendSystemMessage(Component.literal("Предмет в руке не совпадает с лотом!"));
                                return 0;
                            }

                            lot.stock.add(held.copy());
                            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                            data.setDirty();

                            player.sendSystemMessage(
                                    Component.literal("Добавлено " + held.getCount() +
                                            " шт. в лот '" + lotId + "'")
                            );
                            return 1;
                        })));

        // /shopRemoveItem <lotId> — удалить лот из своего магазина
        dispatcher.register(Commands.literal("shopRemoveItem")
                .then(Commands.argument("lotId", StringArgumentType.word())
                        .suggests(SUGGEST_MY_LOTS_HERE)
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            ShopConfigData cfg = ShopConfigData.get(level);
                            ShopCuboid c = cfg.getAt(player.blockPosition());
                            if (c == null || !c.active) {
                                player.sendSystemMessage(Component.literal("Вы должны быть в активной торговой зоне!"));
                                return 0;
                            }

                            PlayerShopData data = PlayerShopData.get(level);
                            // Ищем магазин игрока в текущем кубоиде
                            PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                            
                            if (shop == null) {
                                player.sendSystemMessage(Component.literal("У вас нет магазина в этом доме!"));
                                return 0;
                            }

                            String lotId = StringArgumentType.getString(ctx, "lotId");
                            
                            ShopLot removed = data.removeLot(player.getUUID(), lotId, c.id);
                            if (removed != null) {
                                player.sendSystemMessage(
                                        Component.literal("Лот '" + lotId + "' успешно удален.")
                                );
                                // Возвращаем предметы игроку (опционально, но логично)
                                // removeLot не возвращает предметы автоматически, он просто удаляет.
                                // Если нужно вернуть:
                                for (ItemStack stack : removed.stock) {
                                    if (!player.getInventory().add(stack)) {
                                        player.drop(stack, false);
                                    }
                                }
                                // И сэмпл тоже вернем, если он не был в стоке (он просто образец)
                                // Обычно sampleItem берется из стока, но в ShopLot он хранится отдельно как образец.
                                // Но раз мы удалили лот, то "товар" из стока мы вернули.
                            } else {
                                player.sendSystemMessage(Component.literal("Лот не найден."));
                            }
                            return 1;
                        })));

        // /shopCollect <cuboidId> — выручка конкретного магазина в доме
        dispatcher.register(Commands.literal("shopCollect")
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .suggests(SUGGEST_MY_CUBOIDS)
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                            ServerLevel level = player.serverLevel();
                            ShopConfigData cfg = ShopConfigData.get(level);
                            ShopCuboid c = cfg.getById(cuboidId);
                            if (c == null || !c.active) {
                                player.sendSystemMessage(Component.literal("Торговый дом не найден или выключен."));
                                return 0;
                            }

                            PlayerShopData data = PlayerShopData.get(level);
                            PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), cuboidId);
                            if (shop != null && shop.collectedRevenue > 0) {
                                int amount = shop.collectedRevenue;
                                shop.collectedRevenue = 0;
                                data.setDirty();
                                giveMoney(player, amount);
                                player.sendSystemMessage(
                                        Component.literal("Вы собрали " + amount + " серебра из дома " + cuboidId + "!")
                                );
                                return 1;
                            } else {
                                player.sendSystemMessage(Component.literal("Нет выручки для сбора."));
                                return 0;
                            }
                        })));


        // ========== ГЛАВНАЯ КОМАНДА /shop ==========

        dispatcher.register(Commands.literal("shop")
                // админский магазин
                .executes(ctx -> {
                    if (!(ctx.getSource().getEntity() instanceof ServerPlayer player)) return 0;
                    List<ShopTrade> trades = ShopManager.getTrades();
                    PacketDistributor.sendToPlayer(player, new OpenShopScreenPacket(trades, ""));
                    return 1;
                })
                .then(Commands.literal("reload")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            ShopManager.load();
                            // Правильный способ для админской команды
                            if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
                                player.sendSystemMessage(Component.literal("Конфиг магазина перезагружен!"));
                            } else {
                                // Для консоли используем sendSuccess (админам обычно нужно видеть)
                                ctx.getSource().sendSuccess(
                                        () -> Component.literal("Конфиг магазина перезагружен!... "),
                                        false
                                );
                            }
                            return 1;
                        }))
                // /shop <targetName> — открыть личный магазин игрока в доме, где ты стоишь
                .then(Commands.argument("targetName", StringArgumentType.word())
                        .suggests(SUGGEST_SHOP_OWNERS_HERE)
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String targetName = StringArgumentType.getString(ctx, "targetName");

                            ServerLevel level = player.serverLevel();
                            ShopConfigData cfg = ShopConfigData.get(level);
                            ShopCuboid c = cfg.getAt(player.blockPosition());
                            if (c == null || !c.active) {
                                player.sendSystemMessage(Component.literal("Вы должны быть в активной торговой зоне!"));
                                return 0;
                            }

                            PlayerShopData data = PlayerShopData.get(level);
                            PlayerShopData.PlayerShop targetShop = null;
                            for (PlayerShopData.PlayerShop s : data.getAllShops()) {
                                if (s.cuboidId.equals(c.id) && s.ownerName.equalsIgnoreCase(targetName)) {
                                    targetShop = s;
                                    break;
                                }
                            }

                            if (targetShop == null) {
                                player.sendSystemMessage(Component.literal("Магазин игрока " + targetName +
                                        " в этом доме не найден."));
                            } else {
                                List<ShopTrade> clientTrades = getPlayerShopTrades(targetShop);
                                PacketDistributor.sendToPlayer(player, new OpenShopScreenPacket(clientTrades, targetName));
                            }
                            return 1;
                        })));

        // ========== УНИФИЦИРОВАННЫЕ КОМАНДЫ /egg и /eggadmin ==========
        registerUnifiedCommands(dispatcher);

    }

    // ========== РЕГИСТРАЦИЯ УНИФИЦИРОВАННЫХ КОМАНД ==========
    
    private static void registerUnifiedCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        // ========== ПОЛЬЗОВАТЕЛЬСКИЕ КОМАНДЫ /egg ==========
        
        // /egg shop - открыть магазин
        dispatcher.register(Commands.literal("egg")
                .then(Commands.literal("shop")
                        // /egg shop - админский магазин
                        .executes(ctx -> {
                            if (!(ctx.getSource().getEntity() instanceof ServerPlayer player)) return 0;
                            List<ShopTrade> trades = ShopManager.getTrades();
                            PacketDistributor.sendToPlayer(player, new OpenShopScreenPacket(trades, ""));
                            return 1;
                        })
                        // /egg shop <targetName> - магазин игрока
                        .then(Commands.argument("targetName", StringArgumentType.word())
                                .suggests(SUGGEST_SHOP_OWNERS_HERE)
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String targetName = StringArgumentType.getString(ctx, "targetName");

                                    ServerLevel level = player.serverLevel();
                                    ShopConfigData cfg = ShopConfigData.get(level);
                                    ShopCuboid c = cfg.getAt(player.blockPosition());
                                    if (c == null || !c.active) {
                                        player.sendSystemMessage(Component.literal("Вы должны быть в активной торговой зоне!"));
                                        return 0;
                                    }

                                    PlayerShopData data = PlayerShopData.get(level);
                                    PlayerShopData.PlayerShop targetShop = null;
                                    for (PlayerShopData.PlayerShop s : data.getAllShops()) {
                                        if (s.cuboidId.equals(c.id) && s.ownerName.equalsIgnoreCase(targetName)) {
                                            targetShop = s;
                                            break;
                                        }
                                    }

                                    if (targetShop == null) {
                                        player.sendSystemMessage(Component.literal("Магазин игрока " + targetName +
                                                " в этом доме не найден."));
                                    } else {
                                        List<ShopTrade> clientTrades = getPlayerShopTrades(targetShop);
                                        PacketDistributor.sendToPlayer(player, new OpenShopScreenPacket(clientTrades, targetName));
                                    }
                                    return 1;
                                }))
                        // /egg shop house list - список моих домов
                        .then(Commands.literal("house")
                                .then(Commands.literal("list")
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            String playerName = player.getName().getString();
                                            ServerLevel level = ctx.getSource().getLevel();
                                            ShopConfigData cfg = ShopConfigData.get(level);
                                            List<ShopCuboid> list = cfg.getCuboids();
                                            boolean foundAny = false;
                                            int i = 1;
                                            ctx.getSource().sendSystemMessage(Component.literal("--- Ваши торговые дома ---").withStyle(ChatFormatting.YELLOW));
                                            for (ShopCuboid c : list) {
                                                boolean isOwner = c.ownerName != null && c.ownerName.equals(playerName);
                                                boolean isMember = c.allowedTraders.contains(player.getUUID());
                                                
                                                if (isOwner || isMember) {
                                                    Component line = Component.literal("#" + i + " ")
                                                            .append(Component.literal("[" + c.id + "] ").withStyle(ChatFormatting.GRAY))
                                                            .append(Component.literal(c.active ? "АКТИВЕН " : "ВЫКЛЮЧЕН ").withStyle(c.active ? ChatFormatting.GREEN : ChatFormatting.RED))
                                                            .append(Component.literal("Налог: " + c.taxPercent + "% ").withStyle(ChatFormatting.AQUA))
                                                            .append(Component.literal(isOwner ? "(Владелец)" : "(Участник)").withStyle(isOwner ? ChatFormatting.GOLD : ChatFormatting.BLUE));
                                                    ctx.getSource().sendSystemMessage(line);
                                                    foundAny = true;
                                                    i++;
                                                }
                                            }
                                            if (!foundAny) {
                                                ctx.getSource().sendSystemMessage(Component.literal("У вас нет торговых домов (и вы не состоите в них).").withStyle(ChatFormatting.RED));
                                            }
                                            return 1;
                                        }))
                                // /egg shop house tax <cuboidId> <percent>
                                .then(Commands.literal("tax")
                                        .then(Commands.argument("cuboidId", StringArgumentType.word())
                                                .suggests(SUGGEST_MY_CUBOIDS)
                                                .then(Commands.argument("percent", IntegerArgumentType.integer(0, 50))
                                                        .executes(ctx -> {
                                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                            String id = StringArgumentType.getString(ctx, "cuboidId");
                                                            int percent = IntegerArgumentType.getInteger(ctx, "percent");
                                                            ShopConfigData cfg = ShopConfigData.get(player.serverLevel());
                                                            ShopCuboid c = cfg.getById(id);
                                                            if (c == null) {
                                                                player.sendSystemMessage(Component.literal("Дом не найден."));
                                                                return 0;
                                                            }
                                                            if (c.owner == null || !c.owner.equals(player.getUUID())) {
                                                                player.sendSystemMessage(Component.literal("Вы не владелец этого дома."));
                                                                return 0;
                                                            }
                                                            c.taxPercent = percent;
                                                            cfg.setDirty();
                                                            player.sendSystemMessage(Component.literal("Комиссия дома " + id + " установлена: " + percent + "%"));
                                                            return 1;
                                                        }))))
                                // /egg shop house collect <cuboidId>
                                .then(Commands.literal("collect")
                                        .then(Commands.argument("cuboidId", StringArgumentType.word())
                                                .suggests(SUGGEST_MY_CUBOIDS)
                                                .executes(ctx -> {
                                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                    String id = StringArgumentType.getString(ctx, "cuboidId");
                                                    ShopConfigData cfg = ShopConfigData.get(player.serverLevel());
                                                    ShopCuboid c = cfg.getById(id);
                                                    if (c == null) {
                                                        player.sendSystemMessage(Component.literal("Дом не найден."));
                                                        return 0;
                                                    }
                                                    if (c.owner == null || !c.owner.equals(player.getUUID())) {
                                                        player.sendSystemMessage(Component.literal("Вы не владелец этого дома."));
                                                        return 0;
                                                    }
                                                    if (c.houseRevenue <= 0) {
                                                        player.sendSystemMessage(Component.literal("Комиссия для сбора отсутствует."));
                                                        return 0;
                                                    }
                                                    int amount = c.houseRevenue;
                                                    c.houseRevenue = 0;
                                                    cfg.setDirty();
                                                    giveMoney(player, amount);
                                                    player.sendSystemMessage(Component.literal("Вы собрали " + amount + " серебра комиссии из дома " + id + "."));
                                                    return 1;
                                                })))
                                // /egg shop house collectall
                                .then(Commands.literal("collectall")
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            ServerLevel level = player.serverLevel();
                                            PlayerShopData data = PlayerShopData.get(level);
                                            int total = 0;
                                            Map<String, Integer> byHouse = new HashMap<>();
                                            for (PlayerShopData.PlayerShop s : data.getAllShops()) {
                                                if (!s.ownerId.equals(player.getUUID())) continue;
                                                if (s.collectedRevenue <= 0) continue;
                                                total += s.collectedRevenue;
                                                byHouse.merge(s.cuboidId, s.collectedRevenue, Integer::sum);
                                                s.collectedRevenue = 0;
                                            }
                                            if (total <= 0) {
                                                player.sendSystemMessage(Component.literal("Нет выручки для сбора."));
                                                return 0;
                                            }
                                            data.setDirty();
                                            giveMoney(player, total);
                                            player.sendSystemMessage(Component.literal("Вы собрали всего " + total + " серебра со всех домов:"));
                                            for (Map.Entry<String, Integer> e : byHouse.entrySet()) {
                                                player.sendSystemMessage(Component.literal("- Дом " + e.getKey() + ": " + e.getValue() + " серебра"));
                                            }
                                            return 1;
                                        }))
                                // /egg shop house addtrader <cuboidId> <target>
                                .then(Commands.literal("addtrader")
                                        .then(Commands.argument("cuboidId", StringArgumentType.word())
                                                .suggests(SUGGEST_MY_CUBOIDS)
                                                .then(Commands.argument("target", EntityArgument.player())
                                                        .executes(ctx -> {
                                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                            String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                                            ShopCuboid c = cfg.getById(cuboidId);
                                                            if (c == null) {
                                                                player.sendSystemMessage(Component.literal("Дом не найден."));
                                                                return 0;
                                                            }
                                                            if (c.owner == null || !c.owner.equals(player.getUUID())) {
                                                                player.sendSystemMessage(Component.literal("Вы не владелец этого дома."));
                                                                return 0;
                                                            }
                                                            if (cfg.addTrader(c, target.getUUID())) {
                                                                player.sendSystemMessage(Component.literal("Игрок " + target.getName().getString() + " допущен к дому " + cuboidId));
                                                            } else {
                                                                player.sendSystemMessage(Component.literal("Игрок уже имеет доступ к этому дому."));
                                                            }
                                                            return 1;
                                                        }))))
                        )
                        // /egg shop item create <name> <price>
                        .then(Commands.literal("item")
                                .then(Commands.literal("create")
                                        .then(Commands.argument("name", StringArgumentType.word())
                                                .then(Commands.argument("price", IntegerArgumentType.integer(1))
                                                        .executes(ctx -> {
                                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                            ServerLevel level = player.serverLevel();
                                                            ShopConfigData cfg = ShopConfigData.get(level);
                                                            ShopCuboid c = cfg.getAt(player.blockPosition());
                                                            if (c == null || !c.active) {
                                                                player.sendSystemMessage(Component.literal("Вы должны быть в активной торговой зоне!"));
                                                                return 0;
                                                            }
                                                            PlayerShopData data = PlayerShopData.get(level);
                                                            PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                                                            if (shop == null) {
                                                                player.sendSystemMessage(Component.literal("У вас нет магазина в этом доме!"));
                                                                return 0;
                                                            }
                                                            ItemStack held = player.getMainHandItem();
                                                            if (held.isEmpty()) {
                                                                player.sendSystemMessage(Component.literal("Возьмите предмет в руку!"));
                                                                return 0;
                                                            }
                                                            if (isCurrency(held)) {
                                                                player.sendSystemMessage(Component.literal("§cНельзя продавать валюту!"));
                                                                return 0;
                                                            }
                                                            PlayerProgression progression = player.getData(AttachmentRegistry.PLAYER_PROGRESSION.get());
                                                            long tradingXp = progression.getSkillXpMap().getOrDefault("trading", 0L);
                                                            int tradingLevel = ProgressionMath.getTradingLevel(tradingXp);
                                                            int maxSlots = ProgressionMath.getTradingSlots(tradingLevel);
                                                            if (shop.lots.size() >= maxSlots) {
                                                                Component msg = Component.literal("Вы достигли лимита слотов магазина: ")
                                                                        .append(Component.literal(String.valueOf(maxSlots)).withStyle(ChatFormatting.GOLD))
                                                                        .append(Component.literal(". Прокачайте навык Торговля для увеличения лимита.").withStyle(ChatFormatting.GRAY));
                                                                player.sendSystemMessage(msg);
                                                                return 0;
                                                            }
                                                            String name = StringArgumentType.getString(ctx, "name");
                                                            if (shop.lots.containsKey(name)) {
                                                                player.sendSystemMessage(Component.literal("Лот с таким именем уже есть!"));
                                                                return 0;
                                                            }
                                                            int price = IntegerArgumentType.getInteger(ctx, "price");
                                                            ShopLot lot = new ShopLot(held, price);
                                                            lot.stock.add(held.copy());
                                                            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                                                            shop.lots.put(name, lot);
                                                            data.setDirty();
                                                            player.sendSystemMessage(Component.literal("Лот '" + name + "' создан! Цена: " + price));
                                                            return 1;
                                                        }))))
                                // /egg shop item add <lotId>
                                .then(Commands.literal("add")
                                        .then(Commands.argument("lotId", StringArgumentType.word())
                                                .suggests(SUGGEST_MY_LOTS_HERE)
                                                .executes(ctx -> {
                                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                    ServerLevel level = player.serverLevel();
                                                    ShopConfigData cfg = ShopConfigData.get(level);
                                                    ShopCuboid c = cfg.getAt(player.blockPosition());
                                                    if (c == null || !c.active) {
                                                        player.sendSystemMessage(Component.literal("Вы должны быть в активной торговой зоне!"));
                                                        return 0;
                                                    }
                                                    PlayerShopData data = PlayerShopData.get(level);
                                                    PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                                                    if (shop == null) {
                                                        player.sendSystemMessage(Component.literal("У вас нет магазина в этом доме!"));
                                                        return 0;
                                                    }
                                                    String lotId = StringArgumentType.getString(ctx, "lotId");
                                                    if (!shop.lots.containsKey(lotId)) {
                                                        player.sendSystemMessage(Component.literal("Лот не найден!"));
                                                        return 0;
                                                    }
                                                    ShopLot lot = shop.lots.get(lotId);
                                                    ItemStack held = player.getMainHandItem();
                                                    if (isCurrency(held)) {
                                                        player.sendSystemMessage(Component.literal("§cНельзя продавать валюту!"));
                                                        return 0;
                                                    }
                                                    if (held.isEmpty() || !ItemStack.isSameItemSameComponents(held, lot.sampleItem)) {
                                                        player.sendSystemMessage(Component.literal("Предмет в руке не совпадает с лотом!"));
                                                        return 0;
                                                    }
                                                    lot.stock.add(held.copy());
                                                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                                                    data.setDirty();
                                                    player.sendSystemMessage(Component.literal("Добавлено " + held.getCount() + " шт. в лот '" + lotId + "'"));
                                                    return 1;
                                                })))
                                // /egg shop item remove <lotId>
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("lotId", StringArgumentType.word())
                                                .suggests(SUGGEST_MY_LOTS_HERE)
                                                .executes(ctx -> {
                                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                    ServerLevel level = player.serverLevel();
                                                    ShopConfigData cfg = ShopConfigData.get(level);
                                                    ShopCuboid c = cfg.getAt(player.blockPosition());
                                                    if (c == null || !c.active) {
                                                        player.sendSystemMessage(Component.literal("Вы должны быть в активной торговой зоне!"));
                                                        return 0;
                                                    }
                                                    PlayerShopData data = PlayerShopData.get(level);
                                                    PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                                                    if (shop == null) {
                                                        player.sendSystemMessage(Component.literal("У вас нет магазина в этом доме!"));
                                                        return 0;
                                                    }
                                                    String lotId = StringArgumentType.getString(ctx, "lotId");
                                                    ShopLot removed = data.removeLot(player.getUUID(), lotId, c.id);
                                                    if (removed != null) {
                                                        player.sendSystemMessage(Component.literal("Лот '" + lotId + "' удален."));
                                                        for (ItemStack stack : removed.stock) {
                                                            if (!player.getInventory().add(stack)) {
                                                                player.drop(stack, false);
                                                            }
                                                        }
                                                    } else {
                                                        player.sendSystemMessage(Component.literal("Лот не найден."));
                                                    }
                                                    return 1;
                                                })))
                                // /egg shop item collect <cuboidId>
                                .then(Commands.literal("collect")
                                        .then(Commands.argument("cuboidId", StringArgumentType.word())
                                                .suggests(SUGGEST_MY_CUBOIDS)
                                                .executes(ctx -> {
                                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                                    ServerLevel level = player.serverLevel();
                                                    ShopConfigData cfg = ShopConfigData.get(level);
                                                    ShopCuboid c = cfg.getById(cuboidId);
                                                    if (c == null || !c.active) {
                                                        player.sendSystemMessage(Component.literal("Торговый дом не найден или выключен."));
                                                        return 0;
                                                    }
                                                    PlayerShopData data = PlayerShopData.get(level);
                                                    PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), cuboidId);
                                                    if (shop != null && shop.collectedRevenue > 0) {
                                                        int amount = shop.collectedRevenue;
                                                        shop.collectedRevenue = 0;
                                                        data.setDirty();
                                                        giveMoney(player, amount);
                                                        player.sendSystemMessage(Component.literal("Вы собрали " + amount + " серебра из дома " + cuboidId + "!"));
                                                        return 1;
                                                    } else {
                                                        player.sendSystemMessage(Component.literal("Нет выручки для сбора."));
                                                        return 0;
                                                    }
                                                })))
                        )
                )
        );

        // ========== АДМИНСКИЕ КОМАНДЫ /eggadmin ==========
        
        dispatcher.register(Commands.literal("eggadmin")
                .requires(s -> s.hasPermission(2))
                // /eggadmin shop reload
                .then(Commands.literal("shop")
                        .then(Commands.literal("reload")
                                .executes(ctx -> {
                                    ShopManager.load();
                                    if (ctx.getSource().getEntity() instanceof ServerPlayer player) {
                                        player.sendSystemMessage(Component.literal("Конфиг магазина перезагружен!"));
                                    } else {
                                        ctx.getSource().sendSuccess(() -> Component.literal("Конфиг магазина перезагружен!"), false);
                                    }
                                    return 1;
                                }))
                        // /eggadmin shop create <cuboidId> <target>
                        .then(Commands.literal("create")
                                .then(Commands.argument("cuboidId", StringArgumentType.word())
                                        .suggests(SUGGEST_ALL_CUBOIDS)
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> {
                                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                                    ShopCuboid c = cfg.getById(cuboidId);
                                                    if (c == null) {
                                                        ctx.getSource().sendSystemMessage(Component.literal("Торговый дом не найден."));
                                                        return 0;
                                                    }
                                                    PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());
                                                    PlayerShopData.PlayerShop shop = data.createShop(target.getUUID(), target.getGameProfile().getName(), cuboidId);
                                                    if (shop != null) {
                                                        ctx.getSource().sendSystemMessage(Component.literal("Магазин для " + target.getName().getString() + " создан в доме " + cuboidId + "!"));
                                                        target.sendSystemMessage(Component.literal("§aВам создан магазин в доме " + cuboidId + "! Используйте /egg shop item create для добавления товаров."));
                                                    } else {
                                                        ctx.getSource().sendSystemMessage(Component.literal("У игрока уже есть магазин в этом доме."));
                                                    }
                                                    return 1;
                                                }))))
                        // /eggadmin shop delete <cuboidId> <target>
                        .then(Commands.literal("delete")
                                .then(Commands.argument("cuboidId", StringArgumentType.word())
                                        .suggests(SUGGEST_ALL_CUBOIDS)
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .executes(ctx -> {
                                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                    PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());
                                                    data.removeShop(target.getUUID(), cuboidId);
                                                    ctx.getSource().sendSystemMessage(Component.literal("Магазин игрока " + target.getName().getString() + " в доме " + cuboidId + " удален."));
                                                    return 1;
                                                }))))
                        // /eggadmin shop removeitem <cuboidId> <target> <lotId>
                        .then(Commands.literal("removeitem")
                                .then(Commands.argument("cuboidId", StringArgumentType.word())
                                        .suggests(SUGGEST_ALL_CUBOIDS)
                                        .then(Commands.argument("target", EntityArgument.player())
                                                .then(Commands.argument("lotId", StringArgumentType.word())
                                                        .suggests((ctx, builder) -> {
                                                            try {
                                                                String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                                                ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                                PlayerShopData.PlayerShop s = PlayerShopData.get(target.serverLevel()).getShopInCuboid(target.getUUID(), cuboidId);
                                                                if (s != null) {
                                                                    SharedSuggestionProvider.suggest(s.lots.keySet(), builder);
                                                                }
                                                            } catch (Exception ignored) {}
                                                            return builder.buildFuture();
                                                        })
                                                        .executes(ctx -> {
                                                            String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                            String lotId = StringArgumentType.getString(ctx, "lotId");
                                                            PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());
                                                            ShopLot removed = data.removeLot(target.getUUID(), lotId, cuboidId);
                                                            if (removed != null) {
                                                                ctx.getSource().sendSystemMessage(Component.literal("Лот '" + lotId + "' удален у игрока " + target.getName().getString() + " в доме " + cuboidId));
                                                                target.sendSystemMessage(Component.literal("§cАдминистратор удалил ваш лот '" + lotId + "' в доме " + cuboidId + "."));
                                                            } else {
                                                                ctx.getSource().sendSystemMessage(Component.literal("Лот не найден."));
                                                            }
                                                            return 1;
                                                        })))))
                        // /eggadmin shop house create <owner>
                        .then(Commands.literal("house")
                                .then(Commands.literal("create")
                                        .then(Commands.argument("owner", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer admin = ctx.getSource().getPlayerOrException();
                                                    ServerPlayer owner = EntityArgument.getPlayer(ctx, "owner");
                                                    BlockPos[] sel = getWorldEditSelection(admin);
                                                    if (sel == null) {
                                                        ctx.getSource().sendSystemMessage(Component.literal("§cСначала выделите регион WorldEdit (//wand, ЛКМ/ПКМ), затем: /eggadmin shop house create <игрок>"));
                                                        return 0;
                                                    }
                                                    return createShopCuboid(ctx.getSource(), sel[0], sel[1], owner);
                                                })))
                                // /eggadmin shop house list
                                .then(Commands.literal("list")
                                        .executes(ctx -> {
                                            ServerLevel level = ctx.getSource().getLevel();
                                            ShopConfigData cfg = ShopConfigData.get(level);
                                            List<ShopCuboid> list = cfg.getCuboids();
                                            if (list.isEmpty()) {
                                                ctx.getSource().sendSystemMessage(Component.literal("Нет ни одного торгового дома."));
                                                return 1;
                                            }
                                            int i = 1;
                                            for (ShopCuboid c : list) {
                                                Component line = Component.literal("#" + i + " ")
                                                        .append(Component.literal("[" + c.id + "] ").withStyle(ChatFormatting.GRAY))
                                                        .append(Component.literal("Владелец: " + c.ownerName + " ").withStyle(ChatFormatting.GOLD))
                                                        .append(Component.literal(c.active ? "АКТИВЕН " : "ВЫКЛЮЧЕН ").withStyle(c.active ? ChatFormatting.GREEN : ChatFormatting.RED))
                                                        .append(Component.literal("Налог: " + c.taxPercent + "%").withStyle(ChatFormatting.AQUA));
                                                ctx.getSource().sendSystemMessage(line);
                                                i++;
                                            }
                                            return 1;
                                        }))
                                // /eggadmin shop house info <cuboidId>
                                .then(Commands.literal("info")
                                        .then(Commands.argument("cuboidId", StringArgumentType.word())
                                                .suggests(SUGGEST_ALL_CUBOIDS)
                                                .executes(ctx -> {
                                                    String id = StringArgumentType.getString(ctx, "cuboidId");
                                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                                    ShopCuboid c = cfg.getById(id);
                                                    if (c == null) {
                                                        ctx.getSource().sendSystemMessage(Component.literal("Дом с таким ID не найден."));
                                                        return 0;
                                                    }
                                                    ctx.getSource().sendSystemMessage(Component.literal("Дом [" + c.id + "]").withStyle(ChatFormatting.GOLD));
                                                    ctx.getSource().sendSystemMessage(Component.literal("Владелец: " + c.ownerName).withStyle(ChatFormatting.YELLOW));
                                                    ctx.getSource().sendSystemMessage(Component.literal("Координаты: min " + c.minPos.getX() + " " + c.minPos.getY() + " " + c.minPos.getZ() + " | max " + c.maxPos.getX() + " " + c.maxPos.getY() + " " + c.maxPos.getZ()));
                                                    ctx.getSource().sendSystemMessage(Component.literal("Статус: " + (c.active ? "АКТИВЕН" : "ВЫКЛЮЧЕН") + ", налог: " + c.taxPercent + "%, накоплено: " + c.houseRevenue + " серебра"));
                                                    if (!c.allowedTraders.isEmpty()) {
                                                        ctx.getSource().sendSystemMessage(Component.literal("Допущенные торговцы: " + c.allowedTraders.size()));
                                                    } else {
                                                        ctx.getSource().sendSystemMessage(Component.literal("Допущенных торговцев нет."));
                                                    }
                                                    return 1;
                                                })))
                                // /eggadmin shop house enable <cuboidId>
                                .then(Commands.literal("enable")
                                        .then(Commands.argument("cuboidId", StringArgumentType.word())
                                                .suggests(SUGGEST_ALL_CUBOIDS)
                                                .executes(ctx -> {
                                                    String id = StringArgumentType.getString(ctx, "cuboidId");
                                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                                    ShopCuboid c = cfg.getById(id);
                                                    if (c == null) {
                                                        ctx.getSource().sendSystemMessage(Component.literal("Дом не найден."));
                                                        return 0;
                                                    }
                                                    cfg.setActive(c, true);
                                                    ctx.getSource().sendSystemMessage(Component.literal("Дом " + id + " включен."));
                                                    return 1;
                                                })))
                                // /eggadmin shop house disable <cuboidId>
                                .then(Commands.literal("disable")
                                        .then(Commands.argument("cuboidId", StringArgumentType.word())
                                                .suggests(SUGGEST_ALL_CUBOIDS)
                                                .executes(ctx -> {
                                                    String id = StringArgumentType.getString(ctx, "cuboidId");
                                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                                    ShopCuboid c = cfg.getById(id);
                                                    if (c == null) {
                                                        ctx.getSource().sendSystemMessage(Component.literal("Дом не найден."));
                                                        return 0;
                                                    }
                                                    cfg.setActive(c, false);
                                                    ctx.getSource().sendSystemMessage(Component.literal("Дом " + id + " выключен."));
                                                    return 1;
                                                })))
                                // /eggadmin shop house clear <owner>
                                .then(Commands.literal("clear")
                                        .then(Commands.argument("owner", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer owner = EntityArgument.getPlayer(ctx, "owner");
                                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                                    cfg.clearByOwner(owner.getUUID());
                                                    ctx.getSource().sendSystemMessage(Component.literal("Все торговые дома игрока " + owner.getName().getString() + " удалены."));
                                                    return 1;
                                                })))
                                // /eggadmin shop house addtrader <cuboidId> <target>
                                .then(Commands.literal("addtrader")
                                        .then(Commands.argument("cuboidId", StringArgumentType.word())
                                                .suggests(SUGGEST_ALL_CUBOIDS)
                                                .then(Commands.argument("target", EntityArgument.player())
                                                        .executes(ctx -> {
                                                            String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                                            ShopCuboid c = cfg.getById(cuboidId);
                                                            if (c == null) {
                                                                ctx.getSource().sendSystemMessage(Component.literal("Кубоид с таким ID не найден."));
                                                                return 0;
                                                            }
                                                            if (cfg.addTrader(c, target.getUUID())) {
                                                                ctx.getSource().sendSystemMessage(Component.literal("Игрок " + target.getName().getString() + " допущен к дому " + cuboidId));
                                                            } else {
                                                                ctx.getSource().sendSystemMessage(Component.literal("Игрок уже имеет доступ к этому дому."));
                                                            }
                                                            return 1;
                                                        }))))
                        )
                )
        );
    }

    // ================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ==================

    // Интеграция WorldEdit: Получение выделения
    private static BlockPos[] getWorldEditSelection(ServerPlayer player) {
        try {
            // В NeoForge используем NeoForgeAdapter
            LocalSession session = WorldEdit.getInstance()
                    .getSessionManager()
                    .get(NeoForgeAdapter.adaptPlayer(player));

            Region region = session.getSelection(NeoForgeAdapter.adapt(player.serverLevel()));
            BlockVector3 min = region.getMinimumPoint();
            BlockVector3 max = region.getMaximumPoint();

            return new BlockPos[]{
                    new BlockPos(min.getX(), min.getY(), min.getZ()),
                    new BlockPos(max.getX(), max.getY(), max.getZ())
            };
        } catch (IncompleteRegionException e) {
            return null;
        }
    }

    // Общая логика создания кубоида (для разных вариантов команды)
    private static int createShopCuboid(CommandSourceStack source, BlockPos p1, BlockPos p2, ServerPlayer owner) {
        ServerLevel level = source.getLevel();
        ShopConfigData cfg = ShopConfigData.get(level);
        ShopCuboid c = cfg.addCuboid(p1, p2, owner.getUUID(), owner.getName().getString());

        if (c == null) {
            source.sendSystemMessage(Component.literal("Новый дом пересекается с существующим. Создание отменено."));
            return 0;
        }

        source.sendSystemMessage(
                Component.literal("Торговый дом создан. ID: " + c.id +
                        ", владелец: " + c.ownerName)
        );
        owner.sendSystemMessage(Component.literal("§aВам выдан торговый дом с ID: " + c.id));

        // Триггер достижения
        EggCriteriaTriggers.CREATE_TRADE_HOUSE.get().trigger(owner);

        return 1;
    }

    public static List<ShopTrade> getPlayerShopTrades(PlayerShopData.PlayerShop targetShop) {
        List<ShopTrade> clientTrades = new ArrayList<>();
        List<String> sortedKeys = new ArrayList<>(targetShop.lots.keySet());
        Collections.sort(sortedKeys);

        for (String key : sortedKeys) {
            ShopLot lot = targetShop.lots.get(key);
            int totalCount = lot.getStockCount();

            ItemStack displayItem = lot.sampleItem.copy();

            List<Component> desc = new ArrayList<>();
            if (totalCount <= 0) {
                desc.add(Component.literal("§cНет товара"));
            } else {
                desc.add(Component.literal("§7В наличии: " + totalCount + " шт."));
            }
            desc.add(Component.literal("§8Лот: " + key));
            desc.add(Component.literal("§7Цена: §f" + lot.price + " серебра"));

            var enchantments = displayItem.getEnchantments();
            if (!enchantments.isEmpty()) {
                desc.add(Component.empty());
                desc.add(Component.literal("§dЗачарования:"));
                enchantments.entrySet().forEach(entry -> {
                    Component enchName = Enchantment.getFullname(entry.getKey(), entry.getIntValue());
                    desc.add(enchName);
                });
            }

            clientTrades.add(new ShopTrade(displayItem, lot.price, false, desc, key));
        }
        return clientTrades;
    }

    private static boolean isCurrency(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.toString().equals("eggaddons:gold_coin") || id.toString().equals("eggaddons:iron_coin");
    }

    private static void giveMoney(ServerPlayer player, int amount) {
        int gold = amount / 10;
        int silver = amount % 10;

        if (gold > 0) {
            ItemStack g = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("eggaddons:gold_coin")), gold);
            if (!player.getInventory().add(g)) player.drop(g, false);
            
            // Триггер достижения для золотых монет
            int totalGoldCoins = countGoldCoins(player);
            EggCriteriaTriggers.GOLD_COINS.get().trigger(player, totalGoldCoins);
        }
        if (silver > 0) {
            ItemStack s = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("eggaddons:iron_coin")), silver);
            if (!player.getInventory().add(s)) player.drop(s, false);
        }
    }

    private static int countGoldCoins(ServerPlayer player) {
        int total = 0;
        ResourceLocation goldCoinId = ResourceLocation.parse("eggaddons:gold_coin");
        for (ItemStack stack : player.getInventory().items) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (id.equals(goldCoinId)) {
                total += stack.getCount();
            }
        }
        ItemStack offhand = player.getOffhandItem();
        ResourceLocation offhandId = BuiltInRegistries.ITEM.getKey(offhand.getItem());
        if (offhandId.equals(goldCoinId)) {
            total += offhand.getCount();
        }
        return total;
    }
}
