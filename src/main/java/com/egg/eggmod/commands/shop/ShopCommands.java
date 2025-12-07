package com.egg.eggmod.commands.shop;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.commands.shop.config.ShopConfigData;
import com.egg.eggmod.networking.OpenShopScreenPacket;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// ВАЖНО: Этот класс должен быть зарегистрирован в шине событий.
// Либо добавьте сюда @net.neoforged.fml.common.EventBusSubscriber,
// либо зарегистрируйте его вручную в главном классе: NeoForge.EVENT_BUS.register(ShopCommands.class);
@EventBusSubscriber(modid = Eggaddons.MODID)
public class ShopCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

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
        // /shop
        dispatcher.register(Commands.literal("shop")
                .executes(ctx -> {
                    // Проверяем, что команду вызвал игрок, а не консоль
                    if (!(ctx.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer player)) {
                        ctx.getSource().sendFailure(Component.literal("Команду может использовать только игрок!"));
                        return 0;
                    }

                    // Получаем данные о магазине
                    ShopConfigData shopData = ShopConfigData.get(player.serverLevel());

                    // Проверяем, находится ли игрок внутри кубоида
                    if (shopData.isInCuboid(player.blockPosition())) {
                        // Игрок в зоне магазина!

                        // Вариант 1: Если вы используете меню (MenuType/Container), вызываем openMenu
                        // player.openMenu(...)

                        // Вариант 2: Так как у нас Screen без контейнера, отправляем кастомный пакет открытия
                        // Вам нужно создать простой пакет OpenShopScreenPacket (см. ниже)
                        PacketDistributor.sendToPlayer(player, new OpenShopScreenPacket());

                        return 1;
                    } else {
                        // Игрок вне зоны
                        ctx.getSource().sendFailure(Component.literal("§cВы должны находиться в торговой зоне, чтобы открыть магазин!"));
                        return 0;
                    }
                }));
    }
}
