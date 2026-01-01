package com.egg.eggmod;

import com.egg.eggmod.advancements.EggCriteriaTriggers;
import com.egg.eggmod.attachments.ModAttachments;
import com.egg.eggmod.attachments.rpg_system.AttachmentRegistry;
import com.egg.eggmod.block.ModBlocksEntity;
import com.egg.eggmod.block.ModMenus;
import com.egg.eggmod.recipe.ModRecipes;
import com.egg.eggmod.commands.dimension_lock.DimensionLockCommands;
import com.egg.eggmod.commands.dimension_lock.DimensionLockEvents;
import com.egg.eggmod.commands.privates.config.ClaimsManager;
import com.egg.eggmod.commands.shop.config.ShopManager;
import com.egg.eggmod.creativetab.ModCreativeTabs;
import com.egg.eggmod.damage.ModDamageTypes;
import com.egg.eggmod.enchantment.AnvilEnchantmentLimitHandler;
import com.egg.eggmod.entities.ModEntities;
import com.egg.eggmod.item.ModItems;
import com.egg.eggmod.block.ModBlocks;
import com.egg.eggmod.loot_table.ModLootModifiers;
import com.egg.eggmod.utils.DebugUtils;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Eggaddons.MODID)
public class Eggaddons {
    public static final String MODID = "eggaddons";

    public static final Logger LOGGER = LogUtils.getLogger();

    public Eggaddons(IEventBus modEventBus, ModContainer modContainer) {
        // Не используем дебаг здесь, так как конфиг еще не загружен
        modEventBus.addListener(this::commonSetup);

        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlocksEntity.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModDamageTypes.register(modEventBus);
        ModEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);

        AttachmentRegistry.ATTACHMENT_TYPES.register(modEventBus);
        NeoForge.EVENT_BUS.register(DimensionLockEvents.class);
        NeoForge.EVENT_BUS.register(DimensionLockCommands.class);
        NeoForge.EVENT_BUS.register(AnvilEnchantmentLimitHandler.class);
        EggCriteriaTriggers.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::addCreative);

        // Регистрируем конфиги ПЕРЕД использованием дебага
        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC, "eggaddons/eggaddons-server.toml");
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC, "eggaddons/eggaddons-client.toml");
        modEventBus.addListener(ServerConfig::onLoad);
        modEventBus.addListener(ServerConfig::onReload);
        
        // Теперь можно использовать дебаг, но только после регистрации конфигов
        // Конфиг загрузится позже, поэтому используем обычный логгер
        LOGGER.info("Eggaddons mod initialized");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        DebugUtils.serverDebug("Starting common setup");
        event.enqueueWork(() -> {
            // Загружаем shop только на сервере (не на клиенте), так как он использует серверные компоненты
            // Проверяем, что мы НЕ на клиенте (т.е. на сервере или в integrated server)
            if (!FMLEnvironment.dist.isClient()) {
                DebugUtils.serverDebug("Loading shop manager");
                ShopManager.load();
            }
            DebugUtils.serverDebug("Common setup completed");
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.SPECIAL_PAPER);
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        DebugUtils.serverDebugInfo("Server starting, loading claims");
        // Загружаем приваты при старте сервера
        ClaimsManager.loadClaims();
        LOGGER.info("Приваты успешно загружены!");
        DebugUtils.serverDebugInfo("Claims loaded successfully");
    }


}
