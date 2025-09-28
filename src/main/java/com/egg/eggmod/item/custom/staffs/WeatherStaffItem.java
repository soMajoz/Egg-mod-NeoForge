package com.egg.eggmod.item.custom.staffs;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ServerLevelData;
import org.apache.logging.log4j.core.jmx.Server;

import java.util.Random;

import static com.egg.eggmod.item.ModItems.TIME_STAFF;
import static com.egg.eggmod.item.ModItems.WEATHER_STAFF;

public class WeatherStaffItem extends StaffItem {
    public Long delayBeforeExplosion = 80L;
    public static final Random RAND = new Random();

    public WeatherStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public void usefulAction(Level level, Player player, InteractionHand hand) {
        ServerLevel serverLevel = (ServerLevel)level;
        MinecraftServer server = serverLevel.getServer();

        ServerLevel overworld = server.overworld();
        boolean raining = overworld.getLevelData().isRaining();
        if (raining) {
            overworld.setWeatherParameters(12000, 0, false, false);
        } else {
            overworld.setWeatherParameters(0, 12000, true, RAND.nextBoolean());
        }
    }

    @Override
    public Item getItem() {
        return WEATHER_STAFF.get();
    }
}
