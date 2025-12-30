package com.egg.eggmod.Client.renderer;

import com.egg.eggmod.block.custom.BlessingTableBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class BlessingTableRenderer implements BlockEntityRenderer<BlessingTableBlockEntity> {
    
    public BlessingTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BlessingTableBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int combinedLight, int combinedOverlay) {
        
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        ItemStack centerStack = entity.getItem(0); // Центральный предмет

        // Рендер центрального предмета
        if (!centerStack.isEmpty()) {
            poseStack.pushPose();
            // Смещаем в центр блока и чуть вверх (0.5, 1.0, 0.5)
            // Высоту можно подстроить под модель стола
            poseStack.translate(0.5, 1.0, 0.5);
            
            // Медленное вращение
            long time = entity.getLevel().getGameTime();
            poseStack.mulPose(Axis.YP.rotationDegrees((time + partialTick) * 2));
            
            // Масштабируем
            poseStack.scale(0.8f, 0.8f, 0.8f);

            itemRenderer.renderStatic(centerStack, ItemDisplayContext.GROUND, 
                    combinedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.getLevel(), 0);
            poseStack.popPose();
        }

        // Рендер остальных предметов (1-5) вокруг
        for (int i = 1; i <= 5; i++) {
            ItemStack stack = entity.getItem(i);
            if (!stack.isEmpty()) {
                poseStack.pushPose();
                
                // Вычисляем угол для 5 предметов (72 градуса между ними)
                // Сдвигаем на 0.35 блока от центра
                double angle = Math.toRadians((i - 1) * 72); 
                double radius = 0.35;
                double xOffset = Math.sin(angle) * radius;
                double zOffset = Math.cos(angle) * radius;

                poseStack.translate(0.5 + xOffset, 1.0, 0.5 + zOffset);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                
                // Предметы лежат плашмя и вращаются или просто лежат
                poseStack.mulPose(Axis.XP.rotationDegrees(90));
                // Можно добавить вращение вокруг своей оси, если хочется
                 poseStack.mulPose(Axis.ZP.rotationDegrees((entity.getLevel().getGameTime() + partialTick) * 1));

                itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, 
                        combinedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.getLevel(), 0);
                poseStack.popPose();
            }
        }
    }
}

