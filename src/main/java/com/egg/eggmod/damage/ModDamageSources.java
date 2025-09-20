package com.egg.eggmod.damage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ModDamageSources {
    public static DamageSource staff_explosion(Level level, Entity directEntity, Entity causeEntity) {
        var registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        return new DamageSource(registry.getHolderOrThrow(ModDamageTypes.STAFF_EXPLOSION), directEntity, causeEntity);
    }

    public static DamageSource staff_explosion(Level level, Entity causeEntity) {
        return staff_explosion(level, causeEntity, causeEntity);
    }
}
