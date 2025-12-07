package com.egg.eggmod.commands.shop.config;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

public class ShopConfigData extends SavedData {
    private static final String DATA_NAME = "egg_shop_cuboid";

    // Координаты кубоида
    public BlockPos minPos;
    public BlockPos maxPos;
    public boolean isSet = false;

    public static ShopConfigData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(
                ShopConfigData::new, ShopConfigData::load, null), DATA_NAME);
    }

    public ShopConfigData() {}

    public void setCuboid(BlockPos p1, BlockPos p2) {
        // Вычисляем реальный минимум и максимум
        int x1 = Math.min(p1.getX(), p2.getX());
        int y1 = Math.min(p1.getY(), p2.getY());
        int z1 = Math.min(p1.getZ(), p2.getZ());
        int x2 = Math.max(p1.getX(), p2.getX());
        int y2 = Math.max(p1.getY(), p2.getY());
        int z2 = Math.max(p1.getZ(), p2.getZ());

        this.minPos = new BlockPos(x1, y1, z1);
        this.maxPos = new BlockPos(x2, y2, z2);
        this.isSet = true;
        this.setDirty(); // Помечаем для сохранения
    }

    public void clear() {
        this.isSet = false;
        this.setDirty();
    }

    public boolean isInCuboid(BlockPos pos) {
        if (!isSet) return false;

        // Создаем AABB вручную, используя координаты minPos и maxPos.
        // Важно: для maxPos нужно добавить +1 к каждой координате, чтобы включить весь блок целиком.
        // Например, если кубоид от (0,0,0) до (0,0,0), AABB должен быть от (0,0,0) до (1,1,1).

        AABB box = new AABB(
                minPos.getX(), minPos.getY(), minPos.getZ(),
                maxPos.getX() + 1.0, maxPos.getY() + 1.0, maxPos.getZ() + 1.0
        );

        // Проверяем, попадает ли центр блока игрока в этот AABB
        return box.contains(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    // Сохранение в NBT
    @Override
    public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        if (isSet) {
            tag.putLong("min", minPos.asLong());
            tag.putLong("max", maxPos.asLong());
            tag.putBoolean("set", true);
        }
        return tag;
    }

    // Загрузка из NBT
    public static ShopConfigData load(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        ShopConfigData data = new ShopConfigData();
        if (tag.contains("set") && tag.getBoolean("set")) {
            data.minPos = BlockPos.of(tag.getLong("min"));
            data.maxPos = BlockPos.of(tag.getLong("max"));
            data.isSet = true;
        }
        return data;
    }
}
