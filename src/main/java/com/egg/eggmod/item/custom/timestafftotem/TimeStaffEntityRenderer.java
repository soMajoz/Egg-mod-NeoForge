package com.egg.eggmod.item.custom.timestafftotem;

import com.egg.eggmod.Eggaddons;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import static com.egg.eggmod.item.ModItems.TIME_STAFF;

public class TimeStaffEntityRenderer extends EntityRenderer<TimeStaffEntity> {
    /*private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Eggaddons.MODID, "time_staff");*/
    private static final ItemStack item = new ItemStack(TIME_STAFF.get());
    private final ItemRenderer itemRenderer;

    // In our constructor, we just forward to super.
    public TimeStaffEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public ResourceLocation getTextureLocation(TimeStaffEntity entity) {
        return null;
    }

    @Override
    public void render(TimeStaffEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        poseStack.pushPose();

        // Adjust position and scale
        poseStack.translate(0.0F, 0.25F, 0.0F);
        poseStack.scale(1.0F, 1.0F, 1.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(45.0f));

        // Optional: Add rotation animation
        if (entity.tickCount > 0) {
            float rotation = (entity.tickCount + partialTicks) * 3.0F;
            poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        }

        // Render the item
        itemRenderer.renderStatic(
                item,
                ItemDisplayContext.GROUND,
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
