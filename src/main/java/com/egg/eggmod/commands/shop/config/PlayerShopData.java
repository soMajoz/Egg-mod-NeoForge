package com.egg.eggmod.commands.shop.config;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

public class PlayerShopData extends SavedData {
    private static final String DATA_NAME = "egg_player_shops";

    // Основное хранилище: UUID игрока -> Данные магазина
    private final Map<UUID, PlayerShop> shops = new HashMap<>();

    /**
     * Получение экземпляра данных для уровня.
     */
    public static PlayerShopData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(
                PlayerShopData::new, PlayerShopData::load, null), DATA_NAME);
    }

    /**
     * Получить магазин конкретного игрока по UUID.
     */
    public PlayerShop getShop(UUID playerUUID) {
        return shops.get(playerUUID);
    }

    /**
     * Найти магазин по имени владельца (для команды /shop <nick>).
     */
    public PlayerShop getShopByName(String name) {
        for (PlayerShop shop : shops.values()) {
            if (shop.ownerName.equalsIgnoreCase(name)) return shop;
        }
        return null;
    }

    /**
     * Создать новый магазин для игрока.
     */
    public PlayerShop createShop(UUID playerUUID, String ownerName) {
        if (shops.containsKey(playerUUID)) return null; // Магазин уже существует
        PlayerShop shop = new PlayerShop(playerUUID, ownerName);
        shops.put(playerUUID, shop);
        setDirty();
        return shop;
    }

    /**
     * Удалить магазин игрока целиком.
     */
    public void removeShop(UUID playerUUID) {
        shops.remove(playerUUID);
        setDirty();
    }

    /**
     * Удаляет лот из магазина игрока.
     * @return Удаленный лот (вместе со стоком) или null, если лот не найден.
     */
    public ShopLot removeLot(UUID playerUUID, String lotName) {
        PlayerShop shop = shops.get(playerUUID);
        if (shop != null) {
            ShopLot removedLot = shop.lots.remove(lotName);
            if (removedLot != null) {
                setDirty(); // Сохраняем изменения на диск
            }
            return removedLot;
        }
        return null;
    }

    // --- Внутренние классы ---

    public static class PlayerShop {
        public final UUID ownerId;
        public final String ownerName;
        public final Map<String, ShopLot> lots = new HashMap<>();
        public int collectedRevenue = 0; // Накопленная выручка

        public PlayerShop(UUID ownerId, String ownerName) {
            this.ownerId = ownerId;
            this.ownerName = ownerName;
        }
    }

    public static class ShopLot {
        public ItemStack sampleItem; // Образец товара (определяет цену и тип)
        public int price;
        public List<ItemStack> stock = new ArrayList<>(); // Список предметов на продажу

        public ShopLot(ItemStack sample, int price) {
            this.sampleItem = sample.copy();
            this.price = price;
        }

        // Посчитать общее количество предметов (сумма count всех стаков)
        public int getStockCount() {
            int count = 0;
            for (ItemStack s : stock) count += s.getCount();
            return count;
        }
    }

    // --- Сериализация (Сохранение) ---

    @Override
    public CompoundTag save(CompoundTag compound, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (PlayerShop shop : shops.values()) {
            CompoundTag shopTag = new CompoundTag();
            shopTag.putUUID("ownerId", shop.ownerId);
            shopTag.putString("ownerName", shop.ownerName);
            shopTag.putInt("revenue", shop.collectedRevenue);

            ListTag lotsTag = new ListTag();
            for (Map.Entry<String, ShopLot> entry : shop.lots.entrySet()) {
                CompoundTag lotTag = new CompoundTag();
                lotTag.putString("name", entry.getKey());
                lotTag.putInt("price", entry.getValue().price);

                // Сохраняем образец
                lotTag.put("sample", entry.getValue().sampleItem.save(provider, new CompoundTag()));

                // Сохраняем сток
                ListTag stockTag = new ListTag();
                for (ItemStack stack : entry.getValue().stock) {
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

    // --- Десериализация (Загрузка) ---

    public static PlayerShopData load(CompoundTag tag, HolderLookup.Provider provider) {
        PlayerShopData data = new PlayerShopData();
        ListTag list = tag.getList("shops", Tag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); i++) {
            CompoundTag shopTag = list.getCompound(i);

            // Защита от битых данных
            if (!shopTag.hasUUID("ownerId")) continue;

            UUID ownerId = shopTag.getUUID("ownerId");
            String ownerName = shopTag.getString("ownerName");
            PlayerShop shop = new PlayerShop(ownerId, ownerName);
            shop.collectedRevenue = shopTag.getInt("revenue");

            ListTag lotsTag = shopTag.getList("lots", Tag.TAG_COMPOUND);
            for (int j = 0; j < lotsTag.size(); j++) {
                CompoundTag lotTag = lotsTag.getCompound(j);
                String name = lotTag.getString("name");
                int price = lotTag.getInt("price");

                // Загружаем образец
                Optional<ItemStack> sampleOpt = ItemStack.parse(provider, lotTag.getCompound("sample"));
                if (sampleOpt.isPresent()) {
                    ShopLot lot = new ShopLot(sampleOpt.get(), price);

                    // Загружаем сток
                    ListTag stockTag = lotTag.getList("stock", Tag.TAG_COMPOUND);
                    for (int k = 0; k < stockTag.size(); k++) {
                        ItemStack.parse(provider, stockTag.getCompound(k)).ifPresent(lot.stock::add);
                    }
                    shop.lots.put(name, lot);
                }
            }
            data.shops.put(ownerId, shop);
        }
        return data;
    }
}
