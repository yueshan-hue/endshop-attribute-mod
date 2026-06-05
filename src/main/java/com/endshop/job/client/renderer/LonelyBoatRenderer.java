package com.endshop.job.client.renderer;

import com.endshop.job.item.weapon.LonelyBoatFangzhuangyiItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoItemRenderer;

/**
 * 孤舟·方庄宜专武 - GeckoLib武器渲染器
 */
public class LonelyBoatRenderer extends GeoItemRenderer<LonelyBoatFangzhuangyiItem> {
    
    public LonelyBoatRenderer() {
        super(new LonelyBoatModel());
    }
    
    @Override
    public ResourceLocation getTextureLocation(LonelyBoatFangzhuangyiItem item) {
        return ResourceLocation.fromNamespaceAndPath("endshopattribute", 
            "textures/item/weapon/lonely_boat_fangzhuangyi.png");
    }
    
    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, 
                            PoseStack poseStack, MultiBufferSource bufferSource, 
                            int packedLight, int packedOverlay) {
        // 根据显示上下文调整渲染
        if (displayContext == ItemDisplayContext.GUI || 
            displayContext == ItemDisplayContext.GROUND ||
            displayContext == ItemDisplayContext.FIXED) {
            // 在GUI、地面和固定位置时缩小模型
            poseStack.scale(0.6f, 0.6f, 0.6f);
        } else if (displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND ||
                   displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            // 第一人称视角调整
            poseStack.scale(0.8f, 0.8f, 0.8f);
            poseStack.translate(0.0, -0.2, 0.0);
        } else if (displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND ||
                   displayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            // 第三人称视角调整
            poseStack.scale(0.7f, 0.7f, 0.7f);
        }
        
        super.renderByItem(stack, displayContext, poseStack, bufferSource, packedLight, packedOverlay);
    }
}
