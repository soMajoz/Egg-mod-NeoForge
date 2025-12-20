package com.egg.eggmod.commands.shop.config;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

/**
 * Хранит все пользовательские магазины.
 * Один игрок может иметь по одному магазину в каждом торговом доме (cuboidId).
 */
public class PlayerShopData extends SavedData {

    private static final String DATA_NAME = "egg_player_shops";

    private final List<PlayerShop> shops = new ArrayList<>();

    public static PlayerShopData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(PlayerShopData::new, PlayerShopData::load, null),
                DATA_NAME
        );
    }

    public PlayerShopData() {
    }

    // ================== API ==================

    /** Вернуть магазин игрока в конкретном доме или null. */
    public PlayerShop getShopInCuboid(UUID playerUUID, String cuboidId) {
        for (PlayerShop s : shops) {
            if (s.ownerId.equals(playerUUID) && Objects.equals(s.cuboidId, cuboidId)) {
                return s;
            }
        }
        return null;
    }

    /** По имени владельца — магазины во всех домах. */
    public List<PlayerShop> getShopsByName(String ownerName) {
        List<PlayerShop> result = new ArrayList<>();
        for (PlayerShop s : shops) {
            if (s.ownerName.equalsIgnoreCase(ownerName)) {
                result.add(s);
            }
        }
        return result;
    }

    /** Создать магазин игроку в указанном доме. Возвращает магазин или null, если уже есть. */
    public PlayerShop createShop(UUID playerUUID, String ownerName, String cuboidId) {
        if (getShopInCuboid(playerUUID, cuboidId) != null) {
            return null; // уже есть магазин в этом доме
        }
        PlayerShop shop = new PlayerShop(playerUUID, ownerName, cuboidId);
        shops.add(shop);
        setDirty();
        return shop;
    }

    /** Удалить магазин игрока в конкретном доме. */
    public void removeShop(UUID playerUUID, String cuboidId) {
        shops.removeIf(s -> s.ownerId.equals(playerUUID) && Objects.equals(s.cuboidId, cuboidId));
        setDirty();
    }

    /** Удалить лот по названию, вернуть удалённый. */
    public ShopLot removeLot(UUID playerUUID, String lotName, String cuboidId) {
        PlayerShop shop = getShopInCuboid(playerUUID, cuboidId);
        if (shop == null) return null;
        ShopLot removed = shop.lots.remove(lotName);
        if (removed != null) setDirty();
        return removed;
    }

    public List<PlayerShop> getAllShops() {
        return shops;
    }

    // ================== Внутренние классы ==================

    public static class PlayerShop {
        public final UUID ownerId;
        public final String ownerName;
        public final String cuboidId;                 // ID торгового дома
        public final Map<String, ShopLot> lots = new HashMap<>();
        public int collectedRevenue = 0;

        public PlayerShop(UUID ownerId, String ownerName, String cuboidId) {
            this.ownerId = ownerId;
            this.ownerName = ownerName;
            this.cuboidId = cuboidId;
        }
    }

    public static class ShopLot {
        public ItemStack sampleItem;
        public int price;
        public List<ItemStack> stock = new ArrayList<>();

        public ShopLot(ItemStack sample, int price) {
            this.sampleItem = sample.copy();
            this.price = price;
        }

        public int getStockCount() {
            int count = 0;
            for (ItemStack s : stock) {
                count += s.getCount();
            }
            return count;
        }

        public boolean isEmpty() {
            return getStockCount() <= 0;
        }
    }

    // ================== SavedData ==================

    @Override
    public CompoundTag save(CompoundTag compound, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (PlayerShop shop : shops) {
            CompoundTag shopTag = new CompoundTag();
            shopTag.putUUID("ownerId", shop.ownerId);
            shopTag.putString("ownerName", shop.ownerName);
            shopTag.putString("cuboidId", shop.cuboidId);
            shopTag.putInt("revenue", shop.collectedRevenue);

            ListTag lotsTag = new ListTag();
            for (Map.Entry<String, ShopLot> entry : shop.lots.entrySet()) {
                String name = entry.getKey();
                ShopLot lot = entry.getValue();

                CompoundTag lotTag = new CompoundTag();
                lotTag.putString("name", name);
                lotTag.putInt("price", lot.price);
                lotTag.put("sample", lot.sampleItem.save(provider, new CompoundTag()));

                ListTag stockTag = new ListTag();
                for (ItemStack stack : lot.stock) {
                    stockTag.add(stack.save(provider, new CompoundTag()));
                }
                lotTag.put("stock", stockTag);

                lotsTag.add(lotTag);
            }

            shopTag.put("lots", lotsTag);
            list.add(shopTag);
        }
        compound.put("shops", list);
        return compound;
    }

    public static PlayerShopData load(CompoundTag tag, HolderLookup.Provider provider) {
        PlayerShopData data = new PlayerShopData();
        if (!tag.contains("shops", Tag.TAG_LIST)) {
            return data;
        }

        ListTag list = tag.getList("shops", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag shopTag = list.getCompound(i);
            if (!shopTag.hasUUID("ownerId")) continue;

            UUID ownerId = shopTag.getUUID("ownerId");
            String ownerName = shopTag.getString("ownerName");
            String cuboidId = shopTag.getString("cuboidId");
            PlayerShop shop = new PlayerShop(ownerId, ownerName, cuboidId);
            shop.collectedRevenue = shopTag.getInt("revenue");

            ListTag lotsTag = shopTag.getList("lots", Tag.TAG_COMPOUND);
            for (int j = 0; j < lotsTag.size(); j++) {
                CompoundTag lotTag = lotsTag.getCompound(j);
                String name = lotTag.getString("name");
                int price = lotTag.getInt("price");

                ItemStack sample = ItemStack.parse(provider, lotTag.getCompound("sample")).orElse(ItemStack.EMPTY);
                if (sample.isEmpty()) continue;

                ShopLot lot = new ShopLot(sample, price);

                ListTag stockTag = lotTag.getList("stock", Tag.TAG_COMPOUND);
                for (int k = 0; k < stockTag.size(); k++) {
                    ItemStack.parse(provider, stockTag.getCompound(k)).ifPresent(lot.stock::add);
                }

                shop.lots.put(name, lot);
            }

            data.shops.add(shop);
        }

        return data;
    }
}
