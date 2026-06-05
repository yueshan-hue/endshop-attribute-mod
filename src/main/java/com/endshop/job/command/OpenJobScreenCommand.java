package com.endshop.job.command;

import com.endshop.job.EndshopJob;
import com.endshop.job.client.gui.JobSelectionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * 打开职业选择界面指令
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class OpenJobScreenCommand {
    
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        // 注册 /job 命令
        event.getDispatcher().register(
            Commands.literal("job")
                .executes(context -> {
                    Minecraft mc = Minecraft.getInstance();
                    
                    // 在客户端线程中打开 GUI
                    mc.execute(() -> {
                        mc.setScreen(new JobSelectionScreen());
                    });
                    
                    return 1;
                })
        );
        
        // 注册 /profession 命令（别名）
        event.getDispatcher().register(
            Commands.literal("profession")
                .executes(context -> {
                    Minecraft mc = Minecraft.getInstance();
                    
                    // 在客户端线程中打开 GUI
                    mc.execute(() -> {
                        mc.setScreen(new JobSelectionScreen());
                    });
                    
                    return 1;
                })
        );
    }
}
