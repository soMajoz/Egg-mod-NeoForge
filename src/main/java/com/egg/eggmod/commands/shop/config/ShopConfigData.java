package com.egg.eggmod.commands.shop.config;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ShopConfigData extends SavedData {

    private static final String DATA_NAME = "egg_shop_cuboids";

    /** Описание одного торгового дома (зоны) */
    public static class ShopCuboid {
        public String id;                 // уникальный айди торгового дома
        public BlockPos minPos;
        public BlockPos maxPos;
        public UUID owner;                // владелец дома
        public String ownerName;
        public List<UUID> allowedTraders = new ArrayList<>(); // кому разрешено иметь магазин в доме

        // новые поля
        public boolean active = true;     // дом включен
        public int taxPercent = 0;        // комиссия дома, 0..50
        public int houseRevenue = 0;      // накопленная комиссия
    }

    private final List<ShopCuboid> cuboids = new ArrayList<>();

    public static ShopConfigData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(ShopConfigData::new, ShopConfigData::load, null),
                DATA_NAME
        );
    }

    public ShopConfigData() {
    }

    /** Создать новый дом, вернуть его (ID можно показать админу в чате). Проверяет пересечения. */
    public ShopCuboid addCuboid(BlockPos p1, BlockPos p2, UUID owner, String ownerName) {
        int x1 = Math.min(p1.getX(), p2.getX());
        int y1 = Math.min(p1.getY(), p2.getY());
        int z1 = Math.min(p1.getZ(), p2.getZ());
        int x2 = Math.max(p1.getX(), p2.getX());
        int y2 = Math.max(p1.getY(), p2.getY());
        int z2 = Math.max(p1.getZ(), p2.getZ());

        BlockPos min = new BlockPos(x1, y1, z1);
        BlockPos max = new BlockPos(x2, y2, z2);

        AABB newBox = new AABB(
                min.getX(), min.getY(), min.getZ(),
                max.getX() + 1.0, max.getY() + 1.0, max.getZ() + 1.0
        );

        // защита: новый дом не должен пересекаться с существующими
        for (ShopCuboid ex : cuboids) {
            if (ex.minPos == null || ex.maxPos == null) continue;
            AABB box = new AABB(
                    ex.minPos.getX(), ex.minPos.getY(), ex.minPos.getZ(),
                    ex.maxPos.getX() + 1.0, ex.maxPos.getY() + 1.0, ex.maxPos.getZ() + 1.0
            );
            if (box.intersects(newBox)) {
                return null; // пересечение, дом не создаём
            }
        }

        ShopCuboid c = new ShopCuboid();
        c.id = UUID.randomUUID().toString().substring(0, 8);
        c.minPos = min;
        c.maxPos = max;
        c.owner = owner;
        c.ownerName = ownerName;
        c.active = true;
        c.taxPercent = 0;
        c.houseRevenue = 0;

        cuboids.add(c);
        setDirty();
        return c;
    }

    /** Удалить все дома, принадлежащие owner (забрать права у хозяина). */
    public void clearByOwner(UUID owner) {
        cuboids.removeIf(c -> c.owner != null && c.owner.equals(owner));
        setDirty();
    }

    /** Найти дом по ID. */
    public ShopCuboid getById(String id) {
        for (ShopCuboid c : cuboids) {
            if (c.id.equals(id)) return c;
        }
        return null;
    }

    /** Дом, в котором стоит pos, либо null. */
    public ShopCuboid getAt(BlockPos pos) {
        for (ShopCuboid c : cuboids) {
            if (isIn(c, pos)) return c;
        }
        return null;
    }

    /** Игрок имеет право иметь магазин в этом доме (владелец или добавленный торговец). */
    public boolean isTraderAllowed(UUID playerId, ShopCuboid cuboid) {
        if (cuboid == null) return false;
        if (cuboid.owner != null && cuboid.owner.equals(playerId)) return true;
        return cuboid.allowedTraders.contains(playerId);
    }

    /** Добавить торговца в дом. */
    public boolean addTrader(ShopCuboid cuboid, UUID trader) {
        if (cuboid == null) return false;
        if (!cuboid.allowedTraders.contains(trader)) {
            cuboid.allowedTraders.add(trader);
            setDirty();
            return true;
        }
        return false;
    }

    /** Удалить торговца из дома. */
    public boolean removeTrader(ShopCuboid cuboid, UUID trader) {
        if (cuboid == null) return false;
        boolean removed = cuboid.allowedTraders.remove(trader);
        if (removed) setDirty();
        return removed;
    }

    /** Включить/выключить дом. */
    public void setActive(ShopCuboid cuboid, boolean active) {
        if (cuboid == null) return;
        cuboid.active = active;
        setDirty();
    }

    private boolean isIn(ShopCuboid c, BlockPos pos) {
        if (c.minPos == null || c.maxPos == null) return false;
        AABB box = new AABB(
                c.minPos.getX(), c.minPos.getY(), c.minPos.getZ(),
                c.maxPos.getX() + 1.0, c.maxPos.getY() + 1.0, c.maxPos.getZ() + 1.0
        );
        return box.contains(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    // ================== SavedData ==================

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (ShopCuboid c : cuboids) {
            CompoundTag cTag = new CompoundTag();
            cTag.putString("id", c.id);
            if (c.minPos != null) cTag.putLong("min", c.minPos.asLong());
            if (c.maxPos != null) cTag.putLong("max", c.maxPos.asLong());
            if (c.owner != null) cTag.putUUID("owner", c.owner);
            if (c.ownerName != null) cTag.putString("ownerName", c.ownerName);

            ListTag traders = new ListTag();
            for (UUID u : c.allowedTraders) {
                CompoundTag uTag = new CompoundTag();
                uTag.putUUID("id", u);
                traders.add(uTag);
            }
            cTag.put("allowedTraders", traders);

            cTag.putBoolean("active", c.active);
            cTag.putInt("taxPercent", c.taxPercent);
            cTag.putInt("houseRevenue", c.houseRevenue);

            list.add(cTag);
        }
        tag.put("cuboids", list);
        return tag;
    }

    public static ShopConfigData load(CompoundTag tag, HolderLookup.Provider provider) {
        ShopConfigData data = new ShopConfigData();
        if (!tag.contains("cuboids", Tag.TAG_LIST)) {
            return data;
        }

        ListTag list = tag.getList("cuboids", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag cTag = list.getCompound(i);
            ShopCuboid c = new ShopCuboid();

            c.id = cTag.getString("id");
            if (cTag.contains("min")) c.minPos = BlockPos.of(cTag.getLong("min"));
            if (cTag.contains("max")) c.maxPos = BlockPos.of(cTag.getLong("max"));
            if (cTag.hasUUID("owner")) c.owner = cTag.getUUID("owner");
            c.ownerName = cTag.getString("ownerName");

            c.allowedTraders = new ArrayList<>();
            if (cTag.contains("allowedTraders", Tag.TAG_LIST)) {
                ListTag traders = cTag.getList("allowedTraders", Tag.TAG_COMPOUND);
                for (int j = 0; j < traders.size(); j++) {
                    CompoundTag uTag = traders.getCompound(j);
                    if (uTag.hasUUID("id")) {
                        c.allowedTraders.add(uTag.getUUID("id"));
                    }
                }
            }

            c.active = cTag.contains("active") && cTag.getBoolean("active");
            c.taxPercent = cTag.contains("taxPercent") ? cTag.getInt("taxPercent") : 0;
            c.houseRevenue = cTag.contains("houseRevenue") ? cTag.getInt("houseRevenue") : 0;

            data.cuboids.add(c);
        }

        return data;
    }

    public List<ShopCuboid> getCuboids() {
        return cuboids;
    }
}
