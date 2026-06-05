package com.endshop.job.keybind;

import com.endshop.job.client.gui.SkillEquipScreen;
import com.endshop.job.client.gui.EquipmentScreen;
import com.endshop.job.network.OperatorViewTogglePacket;
import com.endshop.job.network.ParryPacket;
import com.endshop.job.network.UltimateActivatePacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * 技能按键绑定 - 定义小键盘1/2/3/4四个技能键
 */
@EventBusSubscriber(modid = "endshopattribute", value = Dist.CLIENT)
public class ModKeyMappings {
    
    public static final String CATEGORY = "key.categories.endshopattribute.skills";
    
    // 六个技能按键
    public static KeyMapping KEY_SKILL_SLOT_1; // 小键盘 1
    public static KeyMapping KEY_SKILL_SLOT_2; // 小键盘 2
    public static KeyMapping KEY_SKILL_SLOT_3; // 小键盘 3
    public static KeyMapping KEY_SKILL_SLOT_4; // 小键盘 4
    public static KeyMapping KEY_SKILL_SLOT_5; // 小键盘 5
    public static KeyMapping KEY_SKILL_SLOT_6; // 小键盘 6
    
    // 打开技能装配界面
    public static KeyMapping KEY_OPEN_SKILL_SCREEN; // B 键
    
    // 打开工具召唤轮盘
    public static KeyMapping KEY_SUMMON_TOOL; // V 键
    
    // 打开装备界面
    public static KeyMapping KEY_OPEN_EQUIPMENT_SCREEN; // E 键
    
    // 闪避按键
    public static KeyMapping KEY_DODGE; // 左Shift
    
    // 冲刺按键
    public static KeyMapping KEY_DASH; // 左Control

    // 弹反按键
    public static KeyMapping KEY_PARRY; // Q 键

    // 终结技按键
    public static KeyMapping KEY_ULTIMATE; // R 键

    // 锁定按键
    public static KeyMapping KEY_LOCK_ON; // Tab 键

    // G 键：接管/切回干员视角
    public static KeyMapping KEY_TOGGLE_OPERATOR_VIEW;

    // 锁定状态
    public static boolean isLockOnActive = false;
    
    /**
     * 注册按键绑定
     */
    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        KEY_SKILL_SLOT_1 = new KeyMapping(
            "key.endshopattribute.skill_slot_1",
            GLFW.GLFW_KEY_KP_1,
            CATEGORY
        );
        
        KEY_SKILL_SLOT_2 = new KeyMapping(
            "key.endshopattribute.skill_slot_2",
            GLFW.GLFW_KEY_KP_2,
            CATEGORY
        );
        
        KEY_SKILL_SLOT_3 = new KeyMapping(
            "key.endshopattribute.skill_slot_3",
            GLFW.GLFW_KEY_KP_3,
            CATEGORY
        );
        
        KEY_SKILL_SLOT_4 = new KeyMapping(
            "key.endshopattribute.skill_slot_4",
            GLFW.GLFW_KEY_KP_4,
            CATEGORY
        );
        
        KEY_SKILL_SLOT_5 = new KeyMapping(
            "key.endshopattribute.skill_slot_5",
            GLFW.GLFW_KEY_KP_5,
            CATEGORY
        );
        
        KEY_SKILL_SLOT_6 = new KeyMapping(
            "key.endshopattribute.skill_slot_6",
            GLFW.GLFW_KEY_KP_6,
            CATEGORY
        );
        
        // 注册打开技能装配界面的按键（默认为 B 键）
        KEY_OPEN_SKILL_SCREEN = new KeyMapping(
            "key.endshopattribute.open_skill_screen",
            GLFW.GLFW_KEY_B,
            CATEGORY
        );
        
        // 注册打开工具召唤轮盘的按键（默认为 V 键）
        KEY_SUMMON_TOOL = new KeyMapping(
            "key.endshopattribute.summon_tool",
            GLFW.GLFW_KEY_V,
            CATEGORY
        );
        
        // 注册打开装备界面的按键（默认为 E 键）
        KEY_OPEN_EQUIPMENT_SCREEN = new KeyMapping(
            "key.endshopattribute.open_equipment_screen",
            GLFW.GLFW_KEY_E,
            CATEGORY
        );
        
        // 注册闪避按键（默认为左Shift）
        KEY_DODGE = new KeyMapping(
            "key.endshopattribute.dodge",
            GLFW.GLFW_KEY_LEFT_SHIFT,
            CATEGORY
        );
        
        // 注册冲刺按键（默认为左Control）
        KEY_DASH = new KeyMapping(
            "key.endshopattribute.dash",
            GLFW.GLFW_KEY_LEFT_CONTROL,
            CATEGORY
        );

        // 注册弹反按键（默认为Q键）
        KEY_PARRY = new KeyMapping(
            "key.endshopattribute.parry",
            GLFW.GLFW_KEY_Q,
            CATEGORY
        );

        // 注册终结技按键（默认为R键）
        KEY_ULTIMATE = new KeyMapping(
            "key.endshopattribute.ultimate",
            GLFW.GLFW_KEY_R,
            CATEGORY
        );

        // 注册锁定按键（默认为Tab键）
        KEY_LOCK_ON = new KeyMapping(
            "key.endshopattribute.lock_on",
            GLFW.GLFW_KEY_TAB,
            CATEGORY
        );

        KEY_TOGGLE_OPERATOR_VIEW = new KeyMapping(
            "key.endshopattribute.toggle_operator_view",
            GLFW.GLFW_KEY_G,
            CATEGORY
        );

        event.register(KEY_SKILL_SLOT_1);
        event.register(KEY_SKILL_SLOT_2);
        event.register(KEY_SKILL_SLOT_3);
        event.register(KEY_SKILL_SLOT_4);
        event.register(KEY_SKILL_SLOT_5);
        event.register(KEY_SKILL_SLOT_6);
        event.register(KEY_OPEN_SKILL_SCREEN);
        event.register(KEY_SUMMON_TOOL);
        event.register(KEY_OPEN_EQUIPMENT_SCREEN);
        event.register(KEY_DODGE);
        event.register(KEY_DASH);
        event.register(KEY_PARRY);
        event.register(KEY_ULTIMATE);
        event.register(KEY_LOCK_ON);
        event.register(KEY_TOGGLE_OPERATOR_VIEW);
    }
    
    /**
     * 客户端 tick 事件 - 监听按键按下
     */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        // 检查各个技能键是否被按下
        while (KEY_SKILL_SLOT_1.consumeClick()) {
            SkillExecutor.useSkill(0);
        }
        
        while (KEY_SKILL_SLOT_2.consumeClick()) {
            SkillExecutor.useSkill(1);
        }
        
        while (KEY_SKILL_SLOT_3.consumeClick()) {
            SkillExecutor.useSkill(2);
        }
        
        while (KEY_SKILL_SLOT_4.consumeClick()) {
            SkillExecutor.useSkill(3);
        }
        
        while (KEY_SKILL_SLOT_5.consumeClick()) {
            SkillExecutor.useSkill(4);
        }
        
        while (KEY_SKILL_SLOT_6.consumeClick()) {
            SkillExecutor.useSkill(5);
        }
        
        // 检查是否按下打开技能装配界面的按键
        while (KEY_OPEN_SKILL_SCREEN.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                // 打开技能装配界面
                mc.setScreen(new SkillEquipScreen());
            }
        }
        
        // 检查是否按下打开工具召唤轮盘的按键
        if (KEY_SUMMON_TOOL.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            com.endshop.job.EndshopJob.LOGGER.info("[终末地职业] V键被按下！screen={}, player={}, isLocal={}", 
                mc.screen, mc.player, mc.isLocalServer());
            if (mc.player != null && mc.screen == null) {
                com.endshop.job.EndshopJob.LOGGER.info("[终末地职业] 打开工具召唤轮盘");
                // 打开工具召唤轮盘
                com.endshop.job.client.gui.ToolWheelScreen wheelScreen = new com.endshop.job.client.gui.ToolWheelScreen();
                mc.setScreen(wheelScreen);
                com.endshop.job.EndshopJob.LOGGER.info("[终末地职业] 设置界面后 screen={}", mc.screen);
            } else {
                com.endshop.job.EndshopJob.LOGGER.info("[终末地职业] 条件不满足 - player={}, screen={}", mc.player, mc.screen);
            }
        }
        
        // 检查是否按下打开装备界面的按键
        while (KEY_OPEN_EQUIPMENT_SCREEN.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                // 打开装备界面
                mc.setScreen(new EquipmentScreen());
            }
        }
        
        // 检查闪避按键
        while (KEY_DODGE.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                com.endshop.job.combat.stamina.StaminaDataAttachment staminaData = 
                    com.endshop.job.combat.stamina.StaminaDataAttachment.get(mc.player);
                boolean success = com.endshop.job.combat.stamina.DodgeSystem.performDodge(
                    mc.player, staminaData.getStaminaSystem());
                
                if (!success) {
                    // 体力不足，播放失败音效
                    mc.player.level().playSound(
                        null,
                        mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                        net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(),
                        net.minecraft.sounds.SoundSource.PLAYERS,
                        0.5f,
                        0.8f
                    );
                }
            }
        }
        
        // 检查冲刺按键
        while (KEY_DASH.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                com.endshop.job.combat.stamina.StaminaDataAttachment staminaData = 
                    com.endshop.job.combat.stamina.StaminaDataAttachment.get(mc.player);
                boolean success = com.endshop.job.combat.stamina.DodgeSystem.performDash(
                    mc.player, staminaData.getStaminaSystem());
                
                if (!success) {
                    // 体力不足，播放失败音效
                    mc.player.level().playSound(
                        null,
                        mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                        net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(),
                        net.minecraft.sounds.SoundSource.PLAYERS,
                        0.5f,
                        0.8f
                    );
                }
            }
        }

        // 检查弹反按键 - 发送弹反数据包到服务器
        while (KEY_PARRY.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new ParryPacket(ParryPacket.ParryResult.PERFECT_PARRY));
            }
        }

        // 检查终结技按键 - 发送终结技激活数据包到服务器
        while (KEY_ULTIMATE.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new UltimateActivatePacket(0));
            }
        }

        // 检查锁定按键 - 切换锁定状态
        while (KEY_LOCK_ON.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                isLockOnActive = !isLockOnActive;
            }
        }

        // G 键：接管/切回干员视角
        while (KEY_TOGGLE_OPERATOR_VIEW.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null) {
                PacketDistributor.sendToServer(new OperatorViewTogglePacket());
            }
        }
    }
}
