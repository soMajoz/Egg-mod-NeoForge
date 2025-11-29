package com.egg.eggmod.commands.privates.utils;

import com.egg.eggmod.commands.privates.events.PrivatesEventListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.ArmorStand;

public class PrivateWarningDisplay {

    public static void showPrivateWarning(ServerLevel level, double x, double y, double z, String ownerName) {
        try {
            // Воспроизводим звук
            level.playSound(null, x, y, z, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.0f);

            // Создаём ArmorStand
            double displayY = y + 1.5;
            ArmorStand armorStand = new ArmorStand(level, x, displayY, z);

            armorStand.setCustomName(Component.literal("§cЭто территория игрока " + ownerName + "!"));
            armorStand.setCustomNameVisible(true);
            armorStand.setInvisible(true);
            armorStand.setNoGravity(true);
            armorStand.setInvulnerable(true);

            // ИСПРАВЛЕНИЕ: Задаем NBT тэг Marker вручную, так как setMarker приватный
            CompoundTag nbt = new CompoundTag();
            armorStand.addAdditionalSaveData(nbt); // Считываем текущие данные
            nbt.putBoolean("Marker", true);        // Ставим флаг маркера
            armorStand.readAdditionalSaveData(nbt); // Записываем обратно

            level.addFreshEntity(armorStand);

            // Удаление через планировщик (3 сек)
            PrivatesEventListener.schedule(60, () -> {
                if (armorStand.isAlive()) {
                    armorStand.discard();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showPrivateWarningCommand(ServerLevel level, int blockX, int blockY, int blockZ, String ownerName) {
        showPrivateWarning(level, blockX + 0.5, blockY + 1.1, blockZ + 0.5, ownerName);
    }
}
