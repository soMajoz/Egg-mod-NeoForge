package com.egg.eggmod.commands.shop;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.commands.shop.config.PlayerShopData;
import com.egg.eggmod.commands.shop.config.ShopManager;
import com.egg.eggmod.commands.shop.config.ShopTrade;
import com.egg.eggmod.commands.shop.config.ShopConfigData;
import com.egg.eggmod.networking.shop.OpenShopScreenPacket;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@EventBusSubscriber(modid = Eggaddons.MODID)
public class ShopCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        // --- АДМИНСКИЕ КОМАНДЫ ЗОНЫ ---

        // /setShopCuboid x1 y1 z1 x2 y2 z2
        dispatcher.register(Commands.literal("setShopCuboid")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("x1", IntegerArgumentType.integer())
                        .then(Commands.argument("y1", IntegerArgumentType.integer())
                                .then(Commands.argument("z1", IntegerArgumentType.integer())
                                        .then(Commands.argument("x2", IntegerArgumentType.integer())
                                                .then(Commands.argument("y2", IntegerArgumentType.integer())
                                                        .then(Commands.argument("z2", IntegerArgumentType.integer())
                                                                .executes(ctx -> {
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

                                                                    ShopConfigData.get(ctx.getSource().getLevel()).setCuboid(p1, p2);
                                                                    ctx.getSource().sendSuccess(() -> Component.literal("Магазинная зона установлена!"), true);
                                                                    return 1;
                                                                }))))))));

        // /clearShopCuboid
        dispatcher.register(Commands.literal("clearShopCuboid")
                .requires(s -> s.hasPermission(2))
                .executes(ctx -> {
                    ShopConfigData.get(ctx.getSource().getLevel()).clear();
                    ctx.getSource().sendSuccess(() -> Component.literal("Магазинная зона удалена."), true);
                    return 1;
                }));


        // --- КОМАНДЫ УПРАВЛЕНИЯ МАГАЗИНАМИ ---

        // 1. Создание магазина (Админ) -> /shopCreate <player>
        dispatcher.register(Commands.literal("shopCreate")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                            PlayerShopData data = PlayerShopData.get(ctx.getSource().getLevel());

                            if (data.createShop(target.getUUID(), target.getGameProfile().getName()) != null) {
                                ctx.getSource().sendSuccess(() -> Component.literal("Магазин для " + target.getName().getString() + " создан!"), true);
                                target.sendSystemMessage(Component.literal("§aВам создан магазин! Используйте /shopCreateItem для добавления товаров."));
                            } else {
                                ctx.getSource().sendFailure(Component.literal("У игрока уже есть магазин."));
                            }
                            return 1;
                        })));

        // 2. Удаление магазина (Админ) -> /shopDelete <player>
        dispatcher.register(Commands.literal("shopDelete")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                            PlayerShopData.get(ctx.getSource().getLevel()).removeShop(target.getUUID());
                            ctx.getSource().sendSuccess(() -> Component.literal("Магазин игрока " + target.getName().getString() + " удален."), true);
                            return 1;
                        })));

        // 3. Создание лота (Игрок) -> /shopCreateItem <name> <price>
        dispatcher.register(Commands.literal("shopCreateItem")
                .then(Commands.argument("name", StringArgumentType.word())
                        .then(Commands.argument("price", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();

                                    // Проверка зоны
                                    if (!ShopConfigData.get(player.serverLevel()).isInCuboid(player.blockPosition())) {
                                        ctx.getSource().sendFailure(Component.literal("Вы должны быть в торговой зоне!"));
                                        return 0;
                                    }

                                    ItemStack held = player.getMainHandItem();
                                    if (held.isEmpty()) {
                                        ctx.getSource().sendFailure(Component.literal("Возьмите предмет в руку!"));
                                        return 0;
                                    }

                                    // ЗАПРЕТ ПРОДАЖИ ВАЛЮТЫ
                                    if (isCurrency(held)) {
                                        ctx.getSource().sendFailure(Component.literal("§cНельзя продавать валюту!"));
                                        return 0;
                                    }

                                    PlayerShopData data = PlayerShopData.get(player.serverLevel());
                                    PlayerShopData.PlayerShop shop = data.getShop(player.getUUID());
                                    if (shop == null) {
                                        ctx.getSource().sendFailure(Component.literal("У вас нет магазина! Попросите админа создать его."));
                                        return 0;
                                    }

                                    if (shop.lots.size() >= 10) {
                                        ctx.getSource().sendFailure(Component.literal("Максимум 10 лотов!"));
                                        return 0;
                                    }

                                    String name = StringArgumentType.getString(ctx, "name");
                                    if (shop.lots.containsKey(name)) {
                                        ctx.getSource().sendFailure(Component.literal("Лот с таким именем уже есть!"));
                                        return 0;
                                    }

                                    int price = IntegerArgumentType.getInteger(ctx, "price");

                                    // Создаем лот
                                    // Мы сохраняем held.copy() как образец (с текущим размером стака)
                                    PlayerShopData.ShopLot lot = new PlayerShopData.ShopLot(held, price);

                                    // Кладем предмет из руки в сток
                                    ItemStack stockItem = held.copy();
                                    lot.stock.add(stockItem);

                                    // Забираем из руки
                                    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);

                                    shop.lots.put(name, lot);
                                    data.setDirty();

                                    ctx.getSource().sendSuccess(() -> Component.literal("Лот '" + name + "' создан! Кол-во в лоте: " + held.getCount() + ", Цена: " + price), false);
                                    return 1;
                                }))));

        // 4. Пополнение лота (Игрок) -> /shopAdd <name>
        dispatcher.register(Commands.literal("shopAdd")
                .then(Commands.argument("name", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            try {
                                ServerPlayer p = ctx.getSource().getPlayerOrException();
                                PlayerShopData.PlayerShop s = PlayerShopData.get(p.serverLevel()).getShop(p.getUUID());
                                if (s != null) SharedSuggestionProvider.suggest(s.lots.keySet(), builder);
                            } catch (Exception ignored) {}
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            if (!ShopConfigData.get(player.serverLevel()).isInCuboid(player.blockPosition())) {
                                ctx.getSource().sendFailure(Component.literal("Вы должны быть в торговой зоне!"));
                                return 0;
                            }

                            String name = StringArgumentType.getString(ctx, "name");
                            PlayerShopData data = PlayerShopData.get(player.serverLevel());
                            PlayerShopData.PlayerShop shop = data.getShop(player.getUUID());

                            if (shop == null || !shop.lots.containsKey(name)) {
                                ctx.getSource().sendFailure(Component.literal("Лот не найден!"));
                                return 0;
                            }

                            PlayerShopData.ShopLot lot = shop.lots.get(name);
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
                            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                            data.setDirty();

                            ctx.getSource().sendSuccess(() -> Component.literal("Добавлено " + held.getCount() + " шт. в лот '" + name + "'"), false);
                            return 1;
                        })));

        // 5. Сбор выручки (Игрок) -> /shopCollect
        dispatcher.register(Commands.literal("shopCollect")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    if (!ShopConfigData.get(player.serverLevel()).isInCuboid(player.blockPosition())) {
                        ctx.getSource().sendFailure(Component.literal("Вы должны быть в торговой зоне!"));
                        return 0;
                    }

                    PlayerShopData data = PlayerShopData.get(player.serverLevel());
                    PlayerShopData.PlayerShop shop = data.getShop(player.getUUID());

                    if (shop != null && shop.collectedRevenue > 0) {
                        int amount = shop.collectedRevenue;
                        shop.collectedRevenue = 0;
                        data.setDirty();

                        giveMoney(player, amount);

                        ctx.getSource().sendSuccess(() -> Component.literal("Вы собрали " + amount + " серебра!"), false);
                    } else {
                        ctx.getSource().sendFailure(Component.literal("Нет выручки для сбора."));
                    }
                    return 1;
                }));

        // --- ГЛАВНАЯ КОМАНДА /shop ---

        dispatcher.register(Commands.literal("shop")
                .executes(ctx -> {
                    // Открытие Админского
                    if (!(ctx.getSource().getEntity() instanceof ServerPlayer player)) return 0;
                    if (!ShopConfigData.get(player.serverLevel()).isInCuboid(player.blockPosition())) {
                        ctx.getSource().sendFailure(Component.literal("Вы должны быть в торговой зоне!"));
                        return 0;
                    }

                    List<ShopTrade> trades = ShopManager.getTrades();
                    PacketDistributor.sendToPlayer(player, new OpenShopScreenPacket(trades, "")); // "" = admin
                    return 1;
                })
                .then(Commands.literal("reload")
                        .requires(s -> s.hasPermission(2))
                        .executes(ctx -> {
                            ShopManager.load();
                            ctx.getSource().sendSuccess(() -> Component.literal("Конфиг магазина перезагружен!"), true);
                            return 1;
                        }))
                .then(Commands.argument("targetName", StringArgumentType.word())
                        .executes(ctx -> {
                            // Открытие Магазина Игрока
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            String targetName = StringArgumentType.getString(ctx, "targetName");

                            if (!ShopConfigData.get(player.serverLevel()).isInCuboid(player.blockPosition())) {
                                ctx.getSource().sendFailure(Component.literal("Вы должны быть в торговой зоне!"));
                                return 0;
                            }

                            PlayerShopData data = PlayerShopData.get(player.serverLevel());
                            PlayerShopData.PlayerShop targetShop = data.getShopByName(targetName);

                            if (targetShop == null) {
                                ctx.getSource().sendFailure(Component.literal("Магазин игрока " + targetName + " не найден."));
                                return 0;
                            }

                            // Используем общий метод генерации списка
                            List<ShopTrade> clientTrades = getPlayerShopTrades(targetShop);

                            PacketDistributor.sendToPlayer(player, new OpenShopScreenPacket(clientTrades, targetName));
                            return 1;
                        })));
    }

    /**
     * Генерирует список товаров для клиента из магазина игрока.
     * Используется при открытии магазина и обновлении после покупки.
     */
    public static List<ShopTrade> getPlayerShopTrades(PlayerShopData.PlayerShop targetShop) {
        List<ShopTrade> clientTrades = new ArrayList<>();
        List<String> sortedKeys = new ArrayList<>(targetShop.lots.keySet());
        Collections.sort(sortedKeys);

        for (String key : sortedKeys) {
            PlayerShopData.ShopLot lot = targetShop.lots.get(key);
            int totalCount = lot.getStockCount();

            // Показываем предмет как есть (размер стака соответствует размеру лота)
            ItemStack displayItem = lot.sampleItem.copy();

            List<Component> desc = new ArrayList<>();
            desc.add(Component.literal("§7В наличии: " + totalCount + " шт."));
            desc.add(Component.literal("§8Лот: " + key));

            clientTrades.add(new ShopTrade(displayItem, lot.price, false, desc, key));
        }
        return clientTrades;
    }

    // Проверка на валюту
    private static boolean isCurrency(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.toString().equals("eggaddons:gold_coin") || id.toString().equals("eggaddons:iron_coin");
    }

    // Вспомогательный метод выдачи денег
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
