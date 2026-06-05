package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.VillagerDataAttachment;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.Villager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;

/**
 * 村民等级渲染事件处理器 - 在村民头顶显示等级和稀有度
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class VillagerLevelRenderHandler {
    
    /**
     * 渲染名称牌事件 - 在村民名称上方添加等级信息
     */
    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (event.getEntity() instanceof Villager villager) {
            // 检查是否启用等级系统
            boolean enableLevelSystem = com.endshop.job.config.VillagerTradeConfig.INSTANCE.isVillagerLevelSystemEnabled();
            
            if (!enableLevelSystem) {
                return; // 如果禁用等级系统，不显示等级信息
            }
            
            var villagerData = VillagerDataAttachment.get(villager);
            int level = villagerData.getLevel();
            String rarityLabel = villagerData.getRarityLabel();
            
            // 获取当前的名称文本
            Component originalContent = event.getContent();
            
            // 创建新的名称，包含等级和稀有度
            String levelText = String.format(" §7[§fLv.%d§7] %s", level, rarityLabel);
            Component newContent = Component.literal(originalContent.getString() + levelText);
            
            // 更新显示内容
            event.setContent(newContent);
            
            // 根据稀有度调整颜色（可选）- 1.21+ API已变更
            // int rarity = villagerData.getRarity();
            // if (rarity >= 3) {
            //     // 史诗和传说村民添加发光效果
            //     event.setBackGroundColor(0x40FFD700); // 金色半透明背景
            // }
        }
    }
}
