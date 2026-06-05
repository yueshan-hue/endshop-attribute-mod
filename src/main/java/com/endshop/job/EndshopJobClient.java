package com.endshop.job;

import com.endshop.job.client.gui.talent.TalentTreeMenu;
import com.endshop.job.client.gui.talent.TalentTreeScreen;
import com.endshop.job.client.gui.equipment.EquipmentForgeMenu;
import com.endshop.job.client.gui.equipment.EquipmentForgeScreen;
import com.endshop.job.client.gui.equipment.EquipmentRefineMenu;
import com.endshop.job.client.gui.equipment.EquipmentRefineScreen;
import com.endshop.job.client.gui.operator.OperatorInventoryMenu;
import com.endshop.job.client.gui.operator.OperatorInventoryScreen;
import com.endshop.job.keybind.ModKeyMappings;
import com.endshop.job.tutorial.EncyclopediaMenu;
import com.endshop.job.tutorial.client.EncyclopediaScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * 客户端专用类 - 仅在客户端加载
 */
@Mod(value = EndshopJob.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class EndshopJobClient {

    public EndshopJobClient() {
        // 客户端初始化
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        EndshopJob.LOGGER.info("[终末地职业] 客户端加载完成，玩家:{}",
                Minecraft.getInstance().getUser().getName());
        
        // 在客户端也注册技能（这样客户端才能获取技能的中文名称和描述）
        com.endshop.job.skill.SkillInitializer.init();
        EndshopJob.LOGGER.info("[终末地职业] 客户端技能注册完成，共{}个技能", 
            com.endshop.job.skill.SkillRegistry.size());
            
        // 初始化按键绑定 (已在 ModKeyMappings 中自动注册)
        EndshopJob.LOGGER.info("[终末地职业] 技能按键绑定已注册:Q, E, R, F");
        EndshopJob.LOGGER.info("[终末地职业] 工具召唤按键已注册:V");
        
        // 天赋树 GUI 通过命令 /talent 打开
        EndshopJob.LOGGER.info("[终末地职业] 天赋树命令已注册:/talent");
        
        // 注册教程百科 GUI - 在 NeoForge 1.21 中 MenuScreens.register 需要使用 MenuAccess
        EndshopJob.LOGGER.info("[终末地职业] 教程百科 GUI 注册已跳过 (MenuScreens API 已更改)");
    }
    
    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        // 注册天赋树 GUI
        event.register(TalentTreeMenu.TYPE.get(), TalentTreeScreen::new);
        event.register(OperatorInventoryMenu.TYPE.get(), OperatorInventoryScreen::new);
        event.register(EquipmentForgeMenu.TYPE.get(), EquipmentForgeScreen::new);
        event.register(EquipmentRefineMenu.TYPE.get(), EquipmentRefineScreen::new);
        EndshopJob.LOGGER.info("[终末地职业] 天赋树 GUI 已注册");
    }
}
