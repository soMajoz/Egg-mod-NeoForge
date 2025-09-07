package com.egg.eggmod.creativetab;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.items.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public class CreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Eggaddons.MODID);
    public static final Supplier<CreativeModeTab> EGG_TAB = CREATIVE_MODE_TABS.register("eggaddons", () -> CreativeModeTab.builder()
            //Set the title of the tab. Don't forget to add a translation!
            .title(Component.translatable("creativetabs." + Eggaddons.MODID + ".eggtab"))
            //Set the icon of the tab.
            .icon(() -> new ItemStack(Items.EVENT_COIN.get()))
            //Add your items to the tab.
            .displayItems((params, output) -> {
                Items.ITEMS.getEntries().forEach(item -> {
                    // 1. Добавляем предмет в креативную вкладку
                    output.accept(item.get());

                    // 2. Выполняем ваши дополнительные действия (например, печать в консоль)
                    Item registeredItem = item.get();
                    ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(registeredItem);
                    System.out.println(" - Добавлен предмет во вкладку: " + registryName);
                });
            })
            .build()
    );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
