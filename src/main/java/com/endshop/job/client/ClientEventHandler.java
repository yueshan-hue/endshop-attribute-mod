package com.endshop.job.client;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.score.CombatScoreOverlay;
import com.endshop.job.combat.weakpoint.WeakPointOverlay;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 客户端事件处理器
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class ClientEventHandler {
    
    /**
     * 注册GUI层
     */
    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        // 注册战斗评分HUD
        CombatScoreOverlay.register(event);
        
        // 注册弱点提示HUD
        WeakPointOverlay.register(event);
    }
}
