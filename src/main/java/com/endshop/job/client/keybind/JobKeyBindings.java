package com.endshop.job.client.keybind;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.gui.JobSelectionScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/**
 * 职业选择界面按键绑定
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class JobKeyBindings {
    
    // 职业选择界面按键 - J键
    public static final KeyMapping OPEN_JOB_SCREEN = new KeyMapping(
        "key." + EndshopJob.MODID + ".open_job_screen",
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_J,
        "key.categories.endshopattribute"
    );
    
    /**
     * 注册按键映射
     */
    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_JOB_SCREEN);
        EndshopJob.LOGGER.info("[终末地职业] 职业选择界面按键已注册: J");
    }
    
    /**
     * 处理按键事件
     */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        
        // 检查是否按下了职业选择按键
        while (OPEN_JOB_SCREEN.consumeClick()) {
            if (mc.screen == null && mc.player != null) {
                // 打开职业选择界面
                mc.execute(() -> {
                    mc.setScreen(new JobSelectionScreen());
                });
            }
        }
    }
}
