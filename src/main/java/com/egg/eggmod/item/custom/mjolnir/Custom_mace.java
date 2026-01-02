package com.egg.eggmod.item.custom.mjolnir;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.entities.ModEntities;
import com.egg.eggmod.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

import javax.annotation.ParametersAreNonnullByDefault;

import java.util.List;
import java.util.Optional;

import static com.egg.eggmod.attachments.ModAttachments.COOLDOWNS;

public class Custom_mace extends MaceItem {
    public static ItemAttributeModifiers createAttributes() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "base_attack_damage"), // Уникальный ID
                                9.0,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(
                                ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "base_attack_speed"),
                                -3.5,
                                AttributeModifier.Operation.ADD_VALUE
                        ),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    public Custom_mace(Properties properties) {
        super(properties
                .durability(900) // max_damage=900
                .rarity(Rarity.EPIC) // rarity=epic
                .fireResistant() // fire_resistant={}
                .component(DataComponents.ITEM_NAME, Component.translatable("item.eggaddons.custom_mace")
                        .withStyle(style -> style.withItalic(false))) // item_name
                .component(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.eggaddons.custom_mace.lore").withStyle(ChatFormatting.YELLOW).withStyle(s -> s.withItalic(false))
                )))
                // Атрибуты (Урон 9, Скорость -3.5)
                .attributes(createAttributes())
                .stacksTo(1)
        );
    }

    @Override
    @MethodsReturnNonnullByDefault
    @ParametersAreNonnullByDefault
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || hand == InteractionHand.OFF_HAND) {
            return super.use(level, player, hand);
        }

        ItemStack itemStack = player.getMainHandItem();

        // Проверка Shift + ПКМ для броска молота
        if (player.isCrouching()) {
            String cooldownKey = itemStack.getHoverName().getString() + "_throw_cooldown";
            Optional<Long> endCooldown = player.getData(COOLDOWNS).getValue(cooldownKey);
            
            // Проверяем перезарядку
            if (endCooldown.isPresent() && endCooldown.get() > level.getGameTime()) {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }

            // Создаем брошенный молот
            HammerEntity hammerEntity = new HammerEntity(level, player, itemStack);
            level.addFreshEntity(hammerEntity);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), 
                SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0f, 1.0f);

            // Устанавливаем перезарядку 10 секунд (200 тиков)
            player.getData(COOLDOWNS).setValue(cooldownKey, level.getGameTime() + 200);

            // Убираем молот из инвентаря (будет возвращён при подборе)
            itemStack.shrink(1);
            if (itemStack.isEmpty()) {
                player.setItemInHand(hand, ItemStack.EMPTY);
            }

            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        }

        // Обычное использование (без Shift)
        itemStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        player.getData(COOLDOWNS).setValue(itemStack.getHoverName().getString() + "_cooldown", level.getGameTime() + 150);

        usefulAction(level, player, hand);

        if (itemStack.getCount() == 0) {
            onBreak(level, player, hand, itemStack);
        }

        return new InteractionResultHolder<ItemStack>(InteractionResult.FAIL, itemStack);
    }

    public void usefulAction(Level level, Player player, InteractionHand hand) {
       var direction = player.getLookAngle();
       var velocity = direction.scale(2.0);

       player.setDeltaMovement(player.getDeltaMovement().add(velocity));
       player.hurtMarked = true;
       player.playNotifySound(SoundEvents.ENDER_DRAGON_FLAP, SoundSource.MASTER, 1, 1);
    }

    public void onBreak(Level level, Player player, InteractionHand hand, ItemStack item) {
        player.playNotifySound(SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.MASTER, 1.0f, 1.0f);
        level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BROKEN_MACE.get()));
        }));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide() || !(entity instanceof ServerPlayer)) {
            return;
        }

        Optional<Long> end_cooldown = entity.getData(COOLDOWNS).getValue(stack.getHoverName().getString() + "_cooldown");
        if (end_cooldown.isEmpty()) return;

        if (end_cooldown.get() < level.getGameTime()) {
            entity.getData(COOLDOWNS).remove(stack.getHoverName().getString() + "_cooldown");
            return;
        }

        if (((ServerPlayer)entity).getCooldowns().isOnCooldown(this)) return;

        ((ServerPlayer)entity).getCooldowns().addCooldown(this, (int)(end_cooldown.get() - level.getGameTime()));
    }
}
