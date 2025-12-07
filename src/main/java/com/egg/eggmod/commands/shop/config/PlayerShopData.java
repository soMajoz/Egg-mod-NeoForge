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

    // UUID игрока -> Магазин
    private final Map<UUID, PlayerShop> shops = new HashMap<>();

    public static PlayerShopData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(
                PlayerShopData::new, PlayerShopData::load, null), DATA_NAME);
    }

    public PlayerShop getShop(UUID playerUUID) {
        return shops.get(playerUUID);
    }

    // Найти магазин по нику (для команды /shop <nick>)
    // Это не очень эффективно при миллионах игроков, но для сервера сойдет
    public PlayerShop getShopByName(String name) {
        for (PlayerShop shop : shops.values()) {
            if (shop.ownerName.equalsIgnoreCase(name)) return shop;
        }
        return null;
    }

    public PlayerShop createShop(UUID playerUUID, String ownerName) {
        if (shops.containsKey(playerUUID)) return null;
        PlayerShop shop = new PlayerShop(playerUUID, ownerName);
        shops.put(playerUUID, shop);
        setDirty();
        return shop;
    }

    public void removeShop(UUID playerUUID) {
        shops.remove(playerUUID);
        setDirty();
    }

    public static class PlayerShop {
        public final UUID ownerId;
        public final String ownerName;
        public final Map<String, ShopLot> lots = new HashMap<>();
        public int collectedRevenue = 0;

        public PlayerShop(UUID ownerId, String ownerName) {
            this.ownerId = ownerId;
            this.ownerName = ownerName;
        }
    }

    public static class ShopLot {
        public ItemStack sampleItem; // Образец
        public int price;
        public List<ItemStack> stock = new ArrayList<>(); // Запасы

        public ShopLot(ItemStack sample, int price) {
            this.sampleItem = sample.copy();
            this.price = price;
        }

        // Посчитать общее количество предметов в стоке
        public int getStockCount() {
            int count = 0;
            for (ItemStack s : stock) count += s.getCount();
            return count;
        }
    }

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
                lotTag.put("sample", entry.getValue().sampleItem.save(provider, new CompoundTag()));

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

    public static PlayerShopData load(CompoundTag tag, HolderLookup.Provider provider) {
        PlayerShopData data = new PlayerShopData();
        ListTag list = tag.getList("shops", Tag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); i++) {
            CompoundTag shopTag = list.getCompound(i);
            UUID ownerId = shopTag.getUUID("ownerId");
            String ownerName = shopTag.getString("ownerName");
            PlayerShop shop = new PlayerShop(ownerId, ownerName);
            shop.collectedRevenue = shopTag.getInt("revenue");

            ListTag lotsTag = shopTag.getList("lots", Tag.TAG_COMPOUND);
            for (int j = 0; j < lotsTag.size(); j++) {
                CompoundTag lotTag = lotsTag.getCompound(j);
                String name = lotTag.getString("name");
                int price = lotTag.getInt("price");

                Optional<ItemStack> sampleOpt = ItemStack.parse(provider, lotTag.getCompound("sample"));
                if (sampleOpt.isPresent()) {
                    ShopLot lot = new ShopLot(sampleOpt.get(), price);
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
