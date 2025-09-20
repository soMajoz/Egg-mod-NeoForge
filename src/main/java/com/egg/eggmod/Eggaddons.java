package com.egg.eggmod;

import com.egg.eggmod.attachments.ModAttachments;
import com.egg.eggmod.block.ModBlocksEntity;
import com.egg.eggmod.commands.dimension_lock.DimensionLockCommands;
import com.egg.eggmod.commands.dimension_lock.DimensionLockEvents;
import com.egg.eggmod.creativetab.ModCreativeTabs;
import com.egg.eggmod.damage.ModDamageTypes;
import com.egg.eggmod.enchantment.EnchantingTableLimitHandler;
import com.egg.eggmod.enchantment.EnchantmentLimitHandler;
import com.egg.eggmod.item.ModItems;
import com.egg.eggmod.block.ModBlocks;
import com.egg.eggmod.loot_table.ModLootModifiers;
import com.egg.eggmod.villager.VillagerTradeHandler;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Eggaddons.MODID)
public class Eggaddons {
    public static final String MODID = "eggaddons";

    public static final Logger LOGGER = LogUtils.getLogger();

    public Eggaddons(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlocksEntity.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModDamageTypes.register(modEventBus);

        NeoForge.EVENT_BUS.register(DimensionLockEvents.class);
        NeoForge.EVENT_BUS.register(DimensionLockCommands.class);
        NeoForge.EVENT_BUS.register(EnchantmentLimitHandler.class);
        NeoForge.EVENT_BUS.register(VillagerTradeHandler.class);
        NeoForge.EVENT_BUS.register(EnchantingTableLimitHandler.class);

        NeoForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::addCreative);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");

    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.SPECIAL_PAPER);
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
}
