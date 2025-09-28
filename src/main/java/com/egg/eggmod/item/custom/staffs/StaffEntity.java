package com.egg.eggmod.item.custom.staffs;

import com.egg.eggmod.damage.ModDamageSources;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;

public class StaffEntity extends Entity {
    public static final EntityDataAccessor<Long> ANIM_TOTALTIME = SynchedEntityData.defineId(StaffEntity.class, EntityDataSerializers.LONG);
    public static final EntityDataAccessor<Long> ANIM_TIMER = SynchedEntityData.defineId(StaffEntity.class, EntityDataSerializers.LONG);
    public Item item;

    public StaffEntity(EntityType<? extends StaffEntity> entityType, Level level) {
        super(entityType, level);
    }

    public void setTotalTime(Long ticks) {
        this.getEntityData().set(ANIM_TOTALTIME, ticks);
    }

    public Long getTotalTime() {
        return this.getEntityData().get(ANIM_TOTALTIME);
    }

    public void setTimer(Long ticks) {
        this.getEntityData().set(ANIM_TIMER, ticks);
    }

    public Long getTimer() {
        return this.getEntityData().get(ANIM_TIMER);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ANIM_TOTALTIME, 0L);
        builder.define(ANIM_TIMER, 0L);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        this.getEntityData().set(ANIM_TOTALTIME, compoundTag.getLong("anim_totaltime"));
        this.getEntityData().set(ANIM_TIMER, compoundTag.getLong("anim_timer"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putLong("anim_totaltime", this.getEntityData().get(ANIM_TOTALTIME));
        compoundTag.putLong("anim_timer", this.getEntityData().get(ANIM_TIMER));
    }

    public ItemStack getItem() {
        return new ItemStack(item);
    }

    @Override
    public void tick() {
        super.tick();

        this.move(MoverType.SELF, this.getDeltaMovement());

        try {
            if (!this.level().isClientSide && getTotalTime() > 0) {
                ServerLevel server = (ServerLevel)this.level();

                Long timer = getTimer();
                setTimer(timer + 1);

                if (timer == getTotalTime()) {
                    server.explode(null, ModDamageSources.staff_explosion(this.level(), null), new ExplosionDamageCalculator(), getX(), getY(), getZ(), 4.0f, false, Level.ExplosionInteraction.TNT, false, ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE);
                    server.sendParticles(ParticleTypes.ENCHANT, getX(), getY(), getZ(), 40, 2, 2, 2, 0.25);
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 70, 3, 3, 3, 0.5);
                    server.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.MASTER, 1.0f, 1.0f);

                    server.getChunkAt(blockPosition()).setUnsaved(true);
                    this.discard();
                }
            }
        } catch (Exception ignored) {} // TODO: Properly handle the error
    }
}
