package com.egg.eggmod.Client.renderer;

import com.egg.eggmod.block.custom.BlessingTableBlockEntity;
import com.egg.eggmod.block.menu.BlessingTableMenu;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class BlessingTableRenderer implements BlockEntityRenderer<BlessingTableBlockEntity> {
    
    private static final ResourceLocation TEMPLATE_V = ResourceLocation.fromNamespaceAndPath("eggaddons", "custom_sample_5");
    
    public BlessingTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BlessingTableBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int combinedLight, int combinedOverlay) {
        
        long gameTime = entity.getLevel().getGameTime();
        float time = gameTime + partialTick;
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        
        // Свет для шаблонов (яркое свечение)
        int light = 0xF000F0;
        
        // Создаем ItemStack для каждого шаблона (1-5 уровень)
        ItemStack[] templates = {
            new ItemStack(BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_I)),
            new ItemStack(BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_II)),
            new ItemStack(BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_III)),
            new ItemStack(BuiltInRegistries.ITEM.get(BlessingTableMenu.TEMPLATE_IV)),
            new ItemStack(BuiltInRegistries.ITEM.get(TEMPLATE_V))
        };
        
        // === РЕНДЕР ЛЕТАЮЩИХ ШАБЛОНОВ (1-5 уровень) ===
        // Пульсация эллипса (расширение и уменьшение)
        double pulseFactor = 1.0 + Mth.sin(time * 0.05F) * 0.15; // От 0.85 до 1.15
        
        // Базовые размеры эллипса
        double baseRadiusX = 0.35; // Радиус по X
        double baseRadiusZ = 0.45; // Радиус по Z (больше для эллипса)
        
        // Применяем пульсацию к радиусам
        double radiusX = baseRadiusX * pulseFactor;
        double radiusZ = baseRadiusZ * pulseFactor;
        
        for (int i = 0; i < 5; i++) {
            ItemStack template = templates[i];
            poseStack.pushPose();
            
            // Расположение по эллипсу: 5 шаблонов -> 72 градуса между ними
            // Уменьшенная скорость вращения
            double angle = Math.toRadians((i * 72) + (time * 8)); // Медленное вращение вокруг центра
            double xOffset = Math.sin(angle) * radiusX;
            double zOffset = Math.cos(angle) * radiusZ;
            
            // Вертикальное положение с плавным парением
            double baseHeight = 1.1;
            double floatOffset = Mth.sin((time * 0.1F) + (i * 0.5F)) * 0.05;
            double yPos = baseHeight + floatOffset;
            
            // Перемещение в позицию
            poseStack.translate(0.5 + xOffset, yPos, 0.5 + zOffset);
            
            // Маленький размер для красоты
            float scale = 0.35f;
            poseStack.scale(scale, scale, scale);
            
            // Вращение вокруг своей оси (уменьшенная скорость)
            poseStack.mulPose(Axis.YP.rotationDegrees(time * 30 + (i * 72)));
            poseStack.mulPose(Axis.ZP.rotationDegrees(15)); // Наклон для красоты
            
            // Рендеринг шаблона
            itemRenderer.renderStatic(template, ItemDisplayContext.FIXED, 
                    light, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.getLevel(), 0);
            poseStack.popPose();
        }
    }
}
