package com.egg.eggmod.item.custom.staffs;

import com.egg.eggmod.item.ModItems;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.ParametersAreNonnullByDefault;

import java.util.Optional;

import static com.egg.eggmod.attachments.ModAttachments.COOLDOWNS;
import static com.egg.eggmod.entities.ModEntities.STAFF_ENTITY;
import static com.egg.eggmod.item.ModItems.TIME_STAFF;

public class StaffItem extends ModItems.GlowingItem {
    public Long delayBeforeExplosion = 80L;

    public StaffItem(Properties properties) {
        super(properties);
    }

    @Override
    @MethodsReturnNonnullByDefault
    @ParametersAreNonnullByDefault
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return super.use(level, player, hand);
        }

        ItemStack itemStack = hand == InteractionHand.MAIN_HAND ? player.getMainHandItem() : player.getOffhandItem();
        itemStack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        player.getData(COOLDOWNS).setValue(getName(itemStack).getString() + "_cooldown", level.getGameTime() + 18000);

        usefulAction(level, player, hand);

        if (itemStack.getCount() == 0) {
            onBreak(level, player, hand);
        }

        return new InteractionResultHolder<ItemStack>(InteractionResult.FAIL, itemStack);
    }

    public Item getItem() {
        return TIME_STAFF.get();
    }

    public void onBreak(Level level, Player player, InteractionHand hand) {
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.MASTER, 1.0f, 1.0f);
        StaffEntity ent = new StaffEntity(STAFF_ENTITY.get(), level);
        ent.item = getItem();
        ent.setTotalTime(delayBeforeExplosion);
        Vec3 pos = player.position();
        pos.add(0, 0.5f, 0);
        ent.setPos(pos);
        ent.setDeltaMovement(new Vec3(0.0, 0.05f, 0.0f));
        level.addFreshEntity(ent);
    }

    public void usefulAction(Level level, Player player, InteractionHand hand) {
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide() || !(entity instanceof ServerPlayer)) {
            return;
        }

        Optional<Long> end_cooldown = entity.getData(COOLDOWNS).getValue(getName(stack).getString() + "_cooldown");
        if (end_cooldown.isEmpty()) return;

        if (end_cooldown.get() < level.getGameTime()) {
            entity.getData(COOLDOWNS).remove(getName(stack).getString() + "_cooldown");
            return;
        }

        if (((ServerPlayer)entity).getCooldowns().isOnCooldown(this)) return;

        ((ServerPlayer)entity).getCooldowns().addCooldown(this, (int)(end_cooldown.get() - level.getGameTime()));
    }
}
