package com.egg.eggmod.item.custom.timestafftotem;

import com.egg.eggmod.damage.ModDamageSources;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static com.egg.eggmod.item.ModItems.TIME_STAFF;

public class TimeStaffEntity extends Entity {
    public static final EntityDataAccessor<Long> ANIM_TIMELEFT = SynchedEntityData.defineId(TimeStaffEntity.class, EntityDataSerializers.LONG);
//    public static final EntityDataAccessor<Boolean> ANIM_ACTIVATED = SynchedEntityData.defineId(TimeStaffEntity.class, EntityDataSerializers.BOOLEAN);

    public TimeStaffEntity(EntityType<? extends TimeStaffEntity> entityType, Level level) {
        super(entityType, level);
    }

    public void setTimeLeft(Long ticks) {
        this.getEntityData().set(ANIM_TIMELEFT, ticks);
    }

    public Long getTimeLeft() {
        return this.getEntityData().get(ANIM_TIMELEFT);
    }

//    public void activate() {
//        this.getEntityData().set(ANIM_ACTIVATED, true);
//    }
//
//    public boolean isActivated() {
//        return this.getEntityData().get(ANIM_ACTIVATED);
//    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ANIM_TIMELEFT, 0L);
        // builder.define(ANIM_ACTIVATED, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        this.getEntityData().set(ANIM_TIMELEFT, compoundTag.getLong("anim_timeleft"));
        // this.getEntityData().set(ANIM_ACTIVATED, compoundTag.getBoolean("anim_activated"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putLong("anim_timeleft", this.getEntityData().get(ANIM_TIMELEFT));
        // compoundTag.putBoolean("anim_activated", this.getEntityData().get(ANIM_ACTIVATED));
    }

    public ItemStack getItem() {
        return new ItemStack(TIME_STAFF.get());
    }

    @Override
    public void tick() {
        super.tick();

        this.move(MoverType.SELF, this.getDeltaMovement());

        if (!this.level().isClientSide && this.getEntityData().get(ANIM_TIMELEFT) > 0) {
            Long timeleft = getTimeLeft();
            setTimeLeft(timeleft - 1);

            if (timeleft == 1) {
                this.level().explode(null, ModDamageSources.staff_explosion(this.level(), null), new ExplosionDamageCalculator(), this.position(), 4.0f, false, Level.ExplosionInteraction.TNT);
                this.discard();
            }
        }
    }
}
