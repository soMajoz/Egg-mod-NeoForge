package com.egg.eggmod.item.custom.mjolnir;

import com.egg.eggmod.entities.ModEntities;
import com.egg.eggmod.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class HammerEntity extends Entity {
    public static final EntityDataAccessor<Boolean> IN_GROUND = SynchedEntityData.defineId(HammerEntity.class, EntityDataSerializers.BOOLEAN);
    private ItemStack hammerItem;
    private boolean hasStruckLightning = false;
    private int inGroundTime = 0;
    private Entity owner;

    public HammerEntity(EntityType<? extends HammerEntity> entityType, Level level) {
        super(entityType, level);
        this.hammerItem = new ItemStack(ModItems.CUSTOM_MACE.get());
        this.setBoundingBox(this.getBoundingBox().inflate(0.25, 0.25, 0.25));
    }

    public HammerEntity(Level level, Player player, ItemStack itemStack) {
        this(ModEntities.HAMMER_ENTITY.get(), level);
        this.hammerItem = itemStack.copy();
        this.owner = player;
        // Позиция на уровне груди игрока
        this.setPos(player.getX(), player.getY() + player.getBbHeight() * 0.6, player.getZ());
        
        Vec3 look = player.getLookAngle();
        // Баллистический бросок - добавляем вертикальную составляющую для возможности броска над собой
        double speed = 1.5;
        this.setDeltaMovement(look.x * speed, look.y * speed, look.z * speed);
    }

    public Entity getOwner() {
        return owner;
    }

    public void setOwner(Entity owner) {
        this.owner = owner;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IN_GROUND, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("HammerItem", 10)) {
            this.hammerItem = ItemStack.parse(this.level().registryAccess(), tag.getCompound("HammerItem")).orElse(new ItemStack(ModItems.CUSTOM_MACE.get()));
        }
        this.getEntityData().set(IN_GROUND, tag.getBoolean("InGround"));
        if (tag.contains("OwnerUUID")) {
            java.util.UUID uuid = tag.getUUID("OwnerUUID");
            if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                this.owner = serverLevel.getEntity(uuid);
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (!this.hammerItem.isEmpty()) {
            tag.put("HammerItem", this.hammerItem.save(this.level().registryAccess()));
        }
        tag.putBoolean("InGround", this.getEntityData().get(IN_GROUND));
        if (this.owner != null) {
            tag.putUUID("OwnerUUID", this.owner.getUUID());
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getEntityData().get(IN_GROUND)) {
            this.inGroundTime++;
            return;
        }

        // Проверка столкновения с сущностями перед движением
        if (!this.level().isClientSide) {
            Vec3 nextPos = this.position().add(this.getDeltaMovement());
            AABB nextBoundingBox = this.getBoundingBox().move(this.getDeltaMovement()).inflate(0.3);
            
            for (Entity entity : this.level().getEntities(this, nextBoundingBox, this::canHitEntity)) {
                if (entity instanceof LivingEntity livingEntity) {
                    this.move(MoverType.SELF, this.getDeltaMovement());
                    this.strikeLightning();
                    livingEntity.hurt(this.damageSources().thrown(this, this.getOwner()), 8.0f);
                    this.setInGround(true);
                    this.setDeltaMovement(Vec3.ZERO);
                    return;
                }
            }
        }

        this.move(MoverType.SELF, this.getDeltaMovement());

        // Проверка столкновения с блоками
        if (!this.level().isClientSide) {
            // Проверяем все блоки в области молота
            AABB boundingBox = this.getBoundingBox();
            BlockPos minPos = BlockPos.containing(boundingBox.minX - 0.1, boundingBox.minY - 0.1, boundingBox.minZ - 0.1);
            BlockPos maxPos = BlockPos.containing(boundingBox.maxX + 0.1, boundingBox.maxY + 0.1, boundingBox.maxZ + 0.1);
            
            boolean hitBlock = false;
            for (int x = minPos.getX(); x <= maxPos.getX() && !hitBlock; x++) {
                for (int y = minPos.getY(); y <= maxPos.getY() && !hitBlock; y++) {
                    for (int z = minPos.getZ(); z <= maxPos.getZ() && !hitBlock; z++) {
                        BlockPos blockPos = new BlockPos(x, y, z);
                        BlockState blockState = this.level().getBlockState(blockPos);
                        
                        if (!blockState.isAir()) {
                            var shape = blockState.getCollisionShape(this.level(), blockPos);
                            if (!shape.isEmpty()) {
                                AABB blockShape = shape.bounds().move(blockPos);
                                if (boundingBox.intersects(blockShape)) {
                                    hitBlock = true;
                                }
                            }
                        }
                    }
                }
            }
            
            if (hitBlock || this.onGround()) {
                this.setInGround(true);
                this.setDeltaMovement(Vec3.ZERO);
                this.strikeLightning();
                return;
            }
        }

        // Применяем гравитацию
        if (!this.isNoGravity()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
        }

        // Замедление
        this.setDeltaMovement(this.getDeltaMovement().scale(0.99));
        
        // Обновляем поворот чтобы ударная часть (голова) была направлена по траектории
        this.updateRotation();
    }
    
    private void updateRotation() {
        Vec3 deltaMovement = this.getDeltaMovement();
        if (deltaMovement.lengthSqr() > 0.001) {
            // Вычисляем углы поворота на основе направления движения
            double horizontalDistance = Math.sqrt(deltaMovement.x * deltaMovement.x + deltaMovement.z * deltaMovement.z);
            float yaw = (float)(Math.atan2(deltaMovement.x, deltaMovement.z) * (180.0 / Math.PI));
            float pitch = (float)(Math.atan2(deltaMovement.y, horizontalDistance) * (180.0 / Math.PI));
            
            this.setYRot(yaw);
            this.setXRot(pitch);
        }
    }

    private void setInGround(boolean inGround) {
        this.getEntityData().set(IN_GROUND, inGround);
    }

    private void strikeLightning() {
        if (!this.hasStruckLightning && !this.level().isClientSide) {
            this.hasStruckLightning = true;
            ServerLevel serverLevel = (ServerLevel) this.level();
            LightningBolt lightning = new LightningBolt(EntityType.LIGHTNING_BOLT, serverLevel);
            lightning.setPos(this.getX(), this.getY(), this.getZ());
            serverLevel.addFreshEntity(lightning);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), 
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 5.0f, 1.0f);
        }
    }

    public ItemStack getHammerItem() {
        return this.hammerItem;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public void playerTouch(Player player) {
        if (!this.level().isClientSide && this.getEntityData().get(IN_GROUND)) {
            ItemStack item = this.getHammerItem();
            if (player.getInventory().add(item)) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), 
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 
                    ((this.random.nextFloat() - this.random.nextFloat()) * 0.7f + 1.0f) * 2.0f);
                this.discard();
            }
        }
        super.playerTouch(player);
    }

    protected boolean canHitEntity(Entity entity) {
        return !entity.isSpectator() && entity.isAlive() && entity.isPickable() && !entity.is(this.getOwner());
    }
}
