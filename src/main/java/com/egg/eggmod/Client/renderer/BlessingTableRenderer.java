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
        ItemStack centerStack = entity.getItem(0);

        // Рендер центрального предмета
        if (!centerStack.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5, 1.0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees((entity.getLevel().getGameTime() + partialTick) * 2));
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
                
                // 5 предметов -> 72 градуса
                double angle = Math.toRadians((i - 1) * 72); 
                double radius = 0.35;
                double xOffset = Math.sin(angle) * radius;
                double zOffset = Math.cos(angle) * radius;

                poseStack.translate(0.5 + xOffset, 1.0, 0.5 + zOffset);
                poseStack.scale(0.5f, 0.5f, 0.5f);
                
                poseStack.mulPose(Axis.XP.rotationDegrees(90));
                poseStack.mulPose(Axis.ZP.rotationDegrees((entity.getLevel().getGameTime() + partialTick) * 1));

                itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, 
                        combinedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.getLevel(), 0);
                poseStack.popPose();
            }
        }
    }
}
