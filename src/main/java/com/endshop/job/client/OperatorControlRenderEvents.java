package com.endshop.job.client;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/**
 * 接管干员时的模型显示：第一人称隐藏玩家与干员（避免贴脸挡视野），第三人称显示干员。
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public final class OperatorControlRenderEvents {

    private OperatorControlRenderEvents() {}

    @SubscribeEvent
    public static void onRenderPlayer(RenderLivingEvent.Pre<?, ?> event) {
        boolean hidePlayer = OperatorControlClientState.isControlling()
            || ZhuangFangyiUltimateClientState.isActive();
        if (!hidePlayer) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && event.getEntity() == mc.player) {
            event.setCanceled(true);
        }
    }

    /** 天理合真期间隐藏原庄方宜干员模型，只显示 GeckoLib 变身外观 */
    @SubscribeEvent
    public static void onRenderOperator(RenderLivingEvent.Pre<?, ?> event) {
        if (!(event.getEntity() instanceof EndshopEntity endshopEntity)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();

        if (endshopEntity.isTianliHezhenForm()
            && ZhuangFangyiUltimateClientState.isActive()) {
            event.setCanceled(true);
            return;
        }

        if (OperatorControlClientState.isControlling()
            && endshopEntity.getId() == OperatorControlClientState.getControlledEntityId()
            && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            event.setCanceled(true);
        }
    }
}
