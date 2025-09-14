package com.egg.eggmod.item.custom;

import com.egg.eggmod.Eggaddons;
import com.egg.eggmod.networking.TotemData;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

import java.util.List;

@EventBusSubscriber(modid= Eggaddons.MODID)
public class TrueTotem extends Item {
    public static final Logger LOGGER = LogUtils.getLogger();

    public TrueTotem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("tooltip.eggaddons.true_totem"));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    @SubscribeEvent
    public static final void LivingDeathEvent(LivingDeathEvent event) {
        LivingEntity ent = event.getEntity();
        if (ent.level().isClientSide()) return;

        if (!(ent instanceof ServerPlayer)) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        if (ent.getMainHandItem().getItem() instanceof TrueTotem
         || ent.getOffhandItem().getItem() instanceof TrueTotem) {
            event.setCanceled(true);

            ent.setHealth(1.0f);
            ent.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            ent.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            ent.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));

            ItemStack totemStack = ent.getMainHandItem().getItem() instanceof TrueTotem ? ent.getMainHandItem() : ent.getOffhandItem();
            ent.level().playSound(null, ent, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.0f);
            /*((ServerPlayer) ent).connection.send(new ClientboundEntityEventPacket(ent, (byte)35));
            MinecraftServer server = ((ServerPlayer) ent).getServer();
            if (server != null) {
                server.getPlayerList().broadcastAll(new ClientboundEntityEventPacket(ent, (byte) 35));
            }*/
            PacketDistributor.sendToAllPlayers(new TotemData(ent.getId(), "eggaddons", "true_totem"));

            totemStack.shrink(1);
        }
    }
}
