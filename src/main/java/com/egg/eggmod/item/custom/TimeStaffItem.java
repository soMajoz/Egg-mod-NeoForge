package com.egg.eggmod.item.custom;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.damage.ModDamageSources;
import com.egg.eggmod.item.ModItems;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.neoforged.fml.common.EventBusSubscriber;
import org.apache.logging.log4j.core.jmx.Server;

import javax.annotation.ParametersAreNonnullByDefault;

import java.util.Optional;

import static com.egg.eggmod.attachments.ModAttachments.COOLDOWNS;

public class TimeStaffItem extends ModItems.GlowingItem {
    public TimeStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    @MethodsReturnNonnullByDefault
    @ParametersAreNonnullByDefault
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return super.use(level, player, hand);
        }

        player.getData(COOLDOWNS).setValue("time_staff_cooldown", level.getGameTime() + 200);

        ItemStack itemStack = hand == InteractionHand.MAIN_HAND ? player.getMainHandItem() : player.getOffhandItem();
        itemStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);

        if (level.isDay()) {
            for (ServerLevel serverlevel : level.getServer().getAllLevels()) {
                serverlevel.setDayTime((long)13000);
            }
        } else {
            for (ServerLevel serverlevel : level.getServer().getAllLevels()) {
                serverlevel.setDayTime((long)1000);
            }
        }

        if (itemStack.getCount() == 0) {
            level.explode(null, ModDamageSources.staff_explosion(level, player), new ExplosionDamageCalculator(), player.position(), 4.0f, false, Level.ExplosionInteraction.TNT);
        }

        return new InteractionResultHolder<ItemStack>(InteractionResult.FAIL, itemStack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide() || !(entity instanceof ServerPlayer)) {
            return;
        }

        Optional<Long> end_cooldown = entity.getData(COOLDOWNS).getValue("time_staff_cooldown");
        if (end_cooldown.isEmpty()) return;

        if (end_cooldown.get() < level.getGameTime()) {
            entity.getData(COOLDOWNS).remove("time_staff_cooldown");
            return;
        }

        if (((ServerPlayer)entity).getCooldowns().isOnCooldown(this)) return;

        ((ServerPlayer)entity).getCooldowns().addCooldown(this, (int)(end_cooldown.get() - level.getGameTime()));
    }
}
