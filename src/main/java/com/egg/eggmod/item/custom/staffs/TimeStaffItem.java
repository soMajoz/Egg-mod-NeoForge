package com.egg.eggmod.item.custom.staffs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class TimeStaffItem extends StaffItem {
    public Long delayBeforeExplosion = 80L;

    public TimeStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public void usefulAction(Level level, Player player, InteractionHand hand) {
        if (level.isDay()) {
            for (ServerLevel serverlevel : level.getServer().getAllLevels()) {
                serverlevel.setDayTime((long)13000);
            }
        } else {
            for (ServerLevel serverlevel : level.getServer().getAllLevels()) {
                serverlevel.setDayTime((long)1000);
            }
        }
    }
}
