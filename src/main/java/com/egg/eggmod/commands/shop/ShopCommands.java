package com.egg.eggmod.commands.shop;

import com.egg.eggmod.Eggaddons;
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

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class ShopCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        // ========== АДМИН: СОЗДАНИЕ / УПРАВЛЕНИЕ ДОМАМИ ==========

        // /setShopCuboid x1 y1 z1 x2 y2 z2 <owner>
        dispatcher.register(Commands.literal("setShopCuboid")
                .requires(s -> s.hasPermission(2))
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
                                                                            ServerLevel level = ctx.getSource().getLevel();
                                                                            ShopConfigData cfg = ShopConfigData.get(level);
                                                                            ShopCuboid c = cfg.addCuboid(p1, p2, owner.getUUID(), owner.getName().getString());
                                                                            if (c == null) {
                                                                                ctx.getSource().sendFailure(Component.literal("Новый дом пересекается с существующим. Создание отменено."));
                                                                                return 0;
                                                                            }
                                                                            ctx.getSource().sendSuccess(
                                                                                    () -> Component.literal("Торговый дом создан. ID: " + c.id +
                                                                                            ", владелец: " + c.ownerName),
                                                                                    true
                                                                            );
                                                                            owner.sendSystemMessage(Component.literal("§aВам выдан торговый дом с ID: " + c.id));
                                                                            return 1;
                                                                        })))))))));

        // /shopHouseAddTrader <cuboidId> <player>
        dispatcher.register(Commands.literal("shopHouseAddTrader")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                    ShopCuboid c = cfg.getById(cuboidId);
                                    if (c == null) {
                                        ctx.getSource().sendFailure(Component.literal("Кубоид с таким ID не найден."));
                                        return 0;
                                    }
                                    if (cfg.addTrader(c, target.getUUID())) {
                                        ctx.getSource().sendSuccess(
                                                () -> Component.literal("Игрок " + target.getName().getString() +
                                                        " допущен к дому " + cuboidId),
                                                true
                                        );
                                    } else {
                                        ctx.getSource().sendFailure(Component.literal("Игрок уже имеет доступ к этому дому."));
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
                            ctx.getSource().sendSuccess(
                                    () -> Component.literal("Все торговые дома игрока " + owner.getName().getString() + " удалены."),
                                    true
                            );
                            return 1;
                        })));

        // /shopHouseList
        dispatcher.register(Commands.literal("shopHouseList")
                .requires(s -> s.hasPermission(2))
                .executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    ShopConfigData cfg = ShopConfigData.get(level);
                    List<ShopCuboid> list = cfg.getCuboids();

                    if (list.isEmpty()) {
                        ctx.getSource().sendSuccess(() -> Component.literal("Нет ни одного торгового дома."), false);
                        return 1;
                    }

                    int i = 1;
                    for (ShopCuboid c : list) {
                        Component line = Component.literal("#" + i + " ")
                                .append(Component.literal("[" + c.id + "] ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal("Владелец: " + c.ownerName + " ").withStyle(ChatFormatting.GOLD))
                                .append(Component.literal(c.active ? "АКТИВЕН " : "ВЫКЛЮЧЕН ").withStyle(c.active ? ChatFormatting.GREEN : ChatFormatting.RED))
                                .append(Component.literal("Налог: " + c.taxPercent + "%").withStyle(ChatFormatting.AQUA));
                        ctx.getSource().sendSuccess(() -> line, false);
                        i++;
                    }
                    return 1;
                }));

        // /shopHouseInfo <cuboidId>
        dispatcher.register(Commands.literal("shopHouseInfo")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "cuboidId");
                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                            ShopCuboid c = cfg.getById(id);
                            if (c == null) {
                                ctx.getSource().sendFailure(Component.literal("Дом с таким ID не найден."));
                                return 0;
                            }

                            ctx.getSource().sendSuccess(() ->
                                            Component.literal("Дом [" + c.id + "]")
                                                    .withStyle(ChatFormatting.GOLD),
                                    false);
                            ctx.getSource().sendSuccess(() ->
                                            Component.literal("Владелец: " + c.ownerName)
                                                    .withStyle(ChatFormatting.YELLOW),
                                    false);
                            ctx.getSource().sendSuccess(() ->
                                            Component.literal("Координаты: min " + c.minPos.getX() + " " + c.minPos.getY() + " " + c.minPos.getZ()
                                                    + " | max " + c.maxPos.getX() + " " + c.maxPos.getY() + " " + c.maxPos.getZ()),
                                    false);
                            ctx.getSource().sendSuccess(() ->
                                            Component.literal("Статус: " + (c.active ? "АКТИВЕН" : "ВЫКЛЮЧЕН") +
                                                    ", налог: " + c.taxPercent + "%, накоплено: " + c.houseRevenue + " серебра"),
                                    false);

                            if (!c.allowedTraders.isEmpty()) {
                                ctx.getSource().sendSuccess(() ->
                                                Component.literal("Допущенные торговцы: " + c.allowedTraders.size()),
                                        false);
                            } else {
                                ctx.getSource().sendSuccess(() ->
                                                Component.literal("Допущенных торговцев нет."),
                                        false);
                            }
                            return 1;
                        })));

        // /shopHouseEnable <cuboidId>
        dispatcher.register(Commands.literal("shopHouseEnable")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "cuboidId");
                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                            ShopCuboid c = cfg.getById(id);
                            if (c == null) {
                                ctx.getSource().sendFailure(Component.literal("Дом не найден."));
                                return 0;
                            }
                            cfg.setActive(c, true);
                            ctx.getSource().sendSuccess(() ->
                                    Component.literal("Дом " + id + " включен."), true);
                            return 1;
                        })));

        // /shopHouseDisable <cuboidId>
        dispatcher.register(Commands.literal("shopHouseDisable")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = StringArgumentType.getString(ctx, "cuboidId");
                            ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                            ShopCuboid c = cfg.getById(id);
                            if (c == null) {
                                ctx.getSource().sendFailure(Component.literal("Дом не найден."));
                                return 0;
                            }
                            cfg.setActive(c, false);
                            ctx.getSource().sendSuccess(() ->
                                    Component.literal("Дом " + id + " выключен."), true);
                            return 1;
                        })));

        // /shopHouseSetTax <cuboidId> <percent> — задаёт комиссию дома (только владелец)
        dispatcher.register(Commands.literal("shopHouseSetTax")
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .then(Commands.argument("percent", IntegerArgumentType.integer(0, 50))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String id = StringArgumentType.getString(ctx, "cuboidId");
                                    int percent = IntegerArgumentType.getInteger(ctx, "percent");
                                    ShopConfigData cfg = ShopConfigData.get(player.serverLevel());
                                    ShopCuboid c = cfg.getById(id);
                                    if (c == null) {
                                        ctx.getSource().sendFailure(Component.literal("Дом не найден."));
                                        return 0;
                                    }
                                    if (c.owner == null || !c.owner.equals(player.getUUID())) {
                                        ctx.getSource().sendFailure(Component.literal("Вы не владелец этого дома."));
                                        return 0;
                                    }
                                    c.taxPercent = percent;
                                    cfg.setDirty();
                                    ctx.getSource().sendSuccess(() ->
                                                    Component.literal("Комиссия дома " + id + " установлена: " + percent + "%"),
                                            false);
                                    return 1;
                                }))));

        // /shopHouseCollect <cuboidId> — собрать комиссию дома (houseRevenue)
        dispatcher.register(Commands.literal("shopHouseCollect")
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String id = StringArgumentType.getString(ctx, "cuboidId");
                            ShopConfigData cfg = ShopConfigData.get(player.serverLevel());
                            ShopCuboid c = cfg.getById(id);
                            if (c == null) {
                                ctx.getSource().sendFailure(Component.literal("Дом не найден."));
                                return 0;
                            }
                            if (c.owner == null || !c.owner.equals(player.getUUID())) {
                                ctx.getSource().sendFailure(Component.literal("Вы не владелец этого дома."));
                                return 0;
                            }
                            if (c.houseRevenue <= 0) {
                                ctx.getSource().sendFailure(Component.literal("Комиссия для сбора отсутствует."));
                                return 0;
                            }
                            int amount = c.houseRevenue;
                            c.houseRevenue = 0;
                            cfg.setDirty();
                            giveMoney(player, amount);
                            ctx.getSource().sendSuccess(() ->
                                            Component.literal("Вы собрали " + amount + " серебра комиссии из дома " + id + "."),
                                    false);
                            return 1;
                        })));

        // ========== АДМИН: МАГАЗИНЫ В ДОМАХ ==========

        // /shopCreate <cuboidId> <target>
        dispatcher.register(Commands.literal("shopCreate")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");

                                    ShopConfigData cfg = ShopConfigData.get(ctx.getSource().getLevel());
                                    ShopCuboid c = cfg.getById(cuboidId);
                                    if (c == null) {
                                        ctx.getSource().sendFailure(Component.literal("Торговый дом не найден."));
                                        return 0;
                                    }

                                    PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());
                                    PlayerShopData.PlayerShop shop = data.createShop(target.getUUID(), target.getGameProfile().getName(), cuboidId);
                                    if (shop != null) {
                                        ctx.getSource().sendSuccess(
                                                () -> Component.literal("Магазин для " + target.getName().getString()
                                                        + " создан в доме " + cuboidId + "!"),
                                                true
                                        );
                                        target.sendSystemMessage(Component.literal("§aВам создан магазин в доме " + cuboidId +
                                                "! Используйте /shopCreateItem для добавления товаров."));
                                    } else {
                                        ctx.getSource().sendFailure(Component.literal("У игрока уже есть магазин в этом доме."));
                                    }
                                    return 1;
                                }))));

        // /shopDelete <cuboidId> <player>
        dispatcher.register(Commands.literal("shopDelete")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> {
                                    String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                    PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());
                                    data.removeShop(target.getUUID(), cuboidId);
                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal("Магазин игрока " + target.getName().getString()
                                                    + " в доме " + cuboidId + " удален."),
                                            true
                                    );
                                    return 1;
                                }))));

        // /shopAdminRemoveItem <cuboidId> <target> <lotId>
        dispatcher.register(Commands.literal("shopAdminRemoveItem")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("cuboidId", StringArgumentType.word())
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
                                                ctx.getSource().sendSuccess(
                                                        () -> Component.literal("Лот '" + lotId + "' удален у игрока "
                                                                + target.getName().getString() + " в доме " + cuboidId),
                                                        true
                                                );
                                                target.sendSystemMessage(Component.literal("§cАдминистратор удалил ваш лот '" + lotId +
                                                        "' в доме " + cuboidId + "."));
                                            } else {
                                                ctx.getSource().sendFailure(Component.literal("Лот не найден."));
                                            }
                                            return 1;
                                        })))));

        // ========== ИГРОК: ИНФО О СВОИХ ДОМАХ ==========

        // /shopMyHouses
        dispatcher.register(Commands.literal("shopMyHouses")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    ServerLevel level = player.serverLevel();
                    PlayerShopData data = PlayerShopData.get(level);
                    ShopConfigData cfg = ShopConfigData.get(level);

                    List<PlayerShopData.PlayerShop> all = data.getAllShops();
                    List<PlayerShopData.PlayerShop> mine = new ArrayList<>();
                    for (PlayerShopData.PlayerShop s : all) {
                        if (s.ownerId.equals(player.getUUID())) {
                            mine.add(s);
                        }
                    }
                    if (mine.isEmpty()) {
                        ctx.getSource().sendSuccess(() ->
                                Component.literal("У вас нет магазинов ни в одном доме."), false);
                        return 1;
                    }

                    ctx.getSource().sendSuccess(() ->
                            Component.literal("Ваши торговые дома:"), false);
                    for (PlayerShopData.PlayerShop s : mine) {
                        ShopCuboid c = cfg.getById(s.cuboidId);
                        String ownerInfo = (c != null ? c.ownerName : "неизвестно");
                        Component line = Component.literal("- Дом ")
                                .append(Component.literal("[" + s.cuboidId + "] ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal("владелец: " + ownerInfo));
                        ctx.getSource().sendSuccess(() -> line, false);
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
                        ctx.getSource().sendFailure(Component.literal("Нет выручки для сбора."));
                        return 0;
                    }

                    data.setDirty();
                    giveMoney(player, total);

                    final int totalFinal = total;
                    ctx.getSource().sendSuccess(() ->
                            Component.literal("Вы собрали всего " + totalFinal + " серебра со всех домов:"), false);

                    final Map<String, Integer> byHouseFinal = new HashMap<>(byHouse);
                    for (Map.Entry<String, Integer> e : byHouseFinal.entrySet()) {
                        final String houseId = e.getKey();
                        final int amount = e.getValue();
                        ctx.getSource().sendSuccess(() ->
                                Component.literal("- Дом " + houseId + ": " + amount + " серебра"), false);
                    }
                    return 1;
                }));

        // ========== ИГРОК: УПРАВЛЕНИЕ СВОИМ МАГАЗИНОМ В ТЕКУЩЕМ ДОМЕ ==========

        // /shopRemoveItem <lotId>
        dispatcher.register(Commands.literal("shopRemoveItem")
                .then(Commands.argument("lotId", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            try {
                                ServerPlayer p = ctx.getSource().getPlayerOrException();
                                ServerLevel level = p.serverLevel();
                                ShopConfigData cfg = ShopConfigData.get(level);
                                ShopCuboid c = cfg.getAt(p.blockPosition());
                                if (c != null && c.active) {
                                    PlayerShopData.PlayerShop s = PlayerShopData.get(level)
                                            .getShopInCuboid(p.getUUID(), c.id);
                                    if (s != null) {
                                        SharedSuggestionProvider.suggest(s.lots.keySet(), builder);
                                    }
                                }
                            } catch (Exception ignored) {
                            }
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            ShopConfigData cfg = ShopConfigData.get(level);
                            ShopCuboid c = cfg.getAt(player.blockPosition());
                            if (c == null || !c.active) {
                                ctx.getSource().sendFailure(Component.literal("Вы должны быть в активной торговой зоне!"));
                                return 0;
                            }

                            PlayerShopData data = PlayerShopData.get(level);
                            PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                            if (shop == null) {
                                ctx.getSource().sendFailure(Component.literal("У вас нет магазина в этом доме."));
                                return 0;
                            }

                            String lotId = StringArgumentType.getString(ctx, "lotId");
                            ShopLot removedLot = data.removeLot(player.getUUID(), lotId, c.id);

                            if (removedLot != null) {
                                AtomicInteger itemsReturned = new AtomicInteger(0);
                                for (ItemStack stack : removedLot.stock) {
                                    if (!stack.isEmpty()) {
                                        itemsReturned.addAndGet(stack.getCount());
                                        if (!player.getInventory().add(stack)) {
                                            player.drop(stack, false);
                                        }
                                    }
                                }
                                ctx.getSource().sendSuccess(
                                        () -> Component.literal("Лот '" + lotId + "' удален! Возвращено " +
                                                itemsReturned.get() + " предметов."),
                                        false
                                );
                            } else {
                                ctx.getSource().sendFailure(Component.literal("Лот с таким названием не найден."));
                            }
                            return 1;
                        })));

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
                                        ctx.getSource().sendFailure(Component.literal("Вы должны быть в активной торговой зоне!"));
                                        return 0;
                                    }

                                    PlayerShopData data = PlayerShopData.get(level);
                                    PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                                    if (shop == null) {
                                        ctx.getSource().sendFailure(Component.literal("У вас нет магазина в этом доме!"));
                                        return 0;
                                    }

                                    ItemStack held = player.getMainHandItem();
                                    if (held.isEmpty()) {
                                        ctx.getSource().sendFailure(Component.literal("Возьмите предмет в руку!"));
                                        return 0;
                                    }
                                    if (isCurrency(held)) {
                                        ctx.getSource().sendFailure(Component.literal("§cНельзя продавать валюту!"));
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
                                        ctx.getSource().sendFailure(msg);
                                        return 0;
                                    }

                                    String name = StringArgumentType.getString(ctx, "name");
                                    if (shop.lots.containsKey(name)) {
                                        ctx.getSource().sendFailure(Component.literal("Лот с таким именем уже есть!"));
                                        return 0;
                                    }

                                    int price = IntegerArgumentType.getInteger(ctx, "price");
                                    ShopLot lot = new ShopLot(held, price);
                                    lot.stock.add(held.copy());
                                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

                                    shop.lots.put(name, lot);
                                    data.setDirty();

                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal("Лот '" + name + "' создан! Цена: " + price),
                                            false
                                    );
                                    return 1;
                                }))));

        // /shopAdd <lotId>
        dispatcher.register(Commands.literal("shopAdd")
                .then(Commands.argument("lotId", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            try {
                                ServerPlayer p = ctx.getSource().getPlayerOrException();
                                ServerLevel level = p.serverLevel();
                                ShopConfigData cfg = ShopConfigData.get(level);
                                ShopCuboid c = cfg.getAt(p.blockPosition());
                                if (c != null && c.active) {
                                    PlayerShopData.PlayerShop s = PlayerShopData.get(level)
                                            .getShopInCuboid(p.getUUID(), c.id);
                                    if (s != null) {
                                        SharedSuggestionProvider.suggest(s.lots.keySet(), builder);
                                    }
                                }
                            } catch (Exception ignored) {
                            }
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ServerLevel level = player.serverLevel();
                            ShopConfigData cfg = ShopConfigData.get(level);
                            ShopCuboid c = cfg.getAt(player.blockPosition());
                            if (c == null || !c.active) {
                                ctx.getSource().sendFailure(Component.literal("Вы должны быть в активной торговой зоне!"));
                                return 0;
                            }

                            PlayerShopData data = PlayerShopData.get(level);
                            PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), c.id);
                            if (shop == null) {
                                ctx.getSource().sendFailure(Component.literal("У вас нет магазина в этом доме!"));
                                return 0;
                            }

                            String lotId = StringArgumentType.getString(ctx, "lotId");
                            if (!shop.lots.containsKey(lotId)) {
                                ctx.getSource().sendFailure(Component.literal("Лот не найден!"));
                                return 0;
                            }

                            ShopLot lot = shop.lots.get(lotId);
                            ItemStack held = player.getMainHandItem();

                            if (isCurrency(held)) {
                                ctx.getSource().sendFailure(Component.literal("§cНельзя продавать валюту!"));
                                return 0;
                            }

                            if (held.isEmpty() || !ItemStack.isSameItemSameComponents(held, lot.sampleItem)) {
                                ctx.getSource().sendFailure(Component.literal("Предмет в руке не совпадает с лотом!"));
                                return 0;
                            }

                            lot.stock.add(held.copy());
                            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                            data.setDirty();

                            ctx.getSource().sendSuccess(
                                    () -> Component.literal("Добавлено " + held.getCount() +
                                            " шт. в лот '" + lotId + "'"),
                                    false
                            );
                            return 1;
                        })));

        // /shopCollect <cuboidId> — выручка конкретного магазина в доме
        dispatcher.register(Commands.literal("shopCollect")
                .then(Commands.argument("cuboidId", StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String cuboidId = StringArgumentType.getString(ctx, "cuboidId");
                            ServerLevel level = player.serverLevel();
                            ShopConfigData cfg = ShopConfigData.get(level);
                            ShopCuboid c = cfg.getById(cuboidId);
                            if (c == null || !c.active) {
                                ctx.getSource().sendFailure(Component.literal("Торговый дом не найден или выключен."));
                                return 0;
                            }

                            PlayerShopData data = PlayerShopData.get(level);
                            PlayerShopData.PlayerShop shop = data.getShopInCuboid(player.getUUID(), cuboidId);
                            if (shop != null && shop.collectedRevenue > 0) {
                                int amount = shop.collectedRevenue;
                                shop.collectedRevenue = 0;
                                data.setDirty();
                                giveMoney(player, amount);
                                ctx.getSource().sendSuccess(
                                        () -> Component.literal("Вы собрали " + amount + " серебра из дома " + cuboidId + "!"),
                                        false
                                );
                            } else {
                                ctx.getSource().sendFailure(Component.literal("Нет выручки для сбора."));
                            }
                            return 1;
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
                            ctx.getSource().sendSuccess(
                                    () -> Component.literal("Конфиг магазина перезагружен!"),
                                    true
                            );
                            return 1;
                        }))
                // /shop <targetName> — открыть личный магазин игрока в доме, где ты стоишь
                .then(Commands.argument("targetName", StringArgumentType.word())
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String targetName = StringArgumentType.getString(ctx, "targetName");

                            ServerLevel level = player.serverLevel();
                            ShopConfigData cfg = ShopConfigData.get(level);
                            ShopCuboid c = cfg.getAt(player.blockPosition());
                            if (c == null || !c.active) {
                                ctx.getSource().sendFailure(Component.literal("Вы должны быть в активной торговой зоне!"));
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
                                ctx.getSource().sendFailure(Component.literal("Магазин игрока " + targetName +
                                        " в этом доме не найден."));
                            } else {
                                List<ShopTrade> clientTrades = getPlayerShopTrades(targetShop);
                                PacketDistributor.sendToPlayer(player, new OpenShopScreenPacket(clientTrades, targetName));
                            }
                            return 1;
                        })));
    }

    // ================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ==================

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
        }
        if (silver > 0) {
            ItemStack s = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("eggaddons:iron_coin")), silver);
            if (!player.getInventory().add(s)) player.drop(s, false);
        }
    }
}
