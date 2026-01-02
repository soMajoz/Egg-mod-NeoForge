package com.egg.eggmod.item.custom.mjolnir;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class HammerEntityRenderer extends EntityRenderer<HammerEntity> {
    private final ItemRenderer itemRenderer;

    public HammerEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public ResourceLocation getTextureLocation(HammerEntity entity) {
        return null;
    }

    @Override
    public void render(HammerEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        // Позиционирование молота
        poseStack.translate(0.0F, 0.25F, 0.0F);
        poseStack.scale(1.0F, 1.0F, 1.0F);

        boolean inGround = entity.getEntityData().get(HammerEntity.IN_GROUND);
        if (inGround) {
            // В земле - вертикально, ударной частью вниз
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
        } else {
            // В полёте - поворачиваем по направлению движения
            Vec3 deltaMovement = entity.getDeltaMovement();
            if (deltaMovement.lengthSqr() > 0.001) {
                double horizontalDistance = Math.sqrt(deltaMovement.x * deltaMovement.x + deltaMovement.z * deltaMovement.z);
                // Вычисляем углы
                float yaw = (float)(Math.atan2(deltaMovement.x, deltaMovement.z) * (180.0 / Math.PI));
                float pitch = (float)(Math.atan2(deltaMovement.y, horizontalDistance) * (180.0 / Math.PI));
                
                // 1. Направляем ось X по горизонтальному курсу
                poseStack.mulPose(Axis.YP.rotationDegrees(yaw - 90.0f));
                
                // 2. Наклоняем ось X по вертикали (pitch)
                poseStack.mulPose(Axis.ZP.rotationDegrees(pitch));
                
                // 3. Кладем модель: направляем голову (+Y) вдоль оси X (по курсу)
                // Поворот на -90 вокруг Z переводит +Y в +X
                poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0f));
                
            } else {
                poseStack.mulPose(Axis.YP.rotationDegrees(entityYaw - 90.0f));
                poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getXRot()));
                poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0f));
            }
        }

        // Рендерим предмет
        itemRenderer.renderStatic(
                entity.getHammerItem(),
                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                entity.getId()
        );

        poseStack.popPose();
    }
}
