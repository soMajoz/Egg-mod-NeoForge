package com.egg.eggmod.damage;

import com.egg.eggmod.Eggaddons;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDamageTypes {
    public static final DeferredRegister<DamageType> DAMAGE_TYPES =
            DeferredRegister.create(Registries.DAMAGE_TYPE, Eggaddons.MODID);

    public static final ResourceKey<DamageType> STAFF_EXPLOSION =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "staff_explosion"));

    public static void register(IEventBus eventBus) {
        DAMAGE_TYPES.register(eventBus);
    }
}
