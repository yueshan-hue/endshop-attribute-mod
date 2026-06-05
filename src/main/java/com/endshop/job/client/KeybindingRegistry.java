package com.endshop.job.client;

import com.endshop.job.client.OperatorControlClientState;
import com.endshop.job.EndshopJob;
import com.endshop.job.network.ChainAttackPacket;
import com.endshop.job.network.ComboAttackPacket;
import com.endshop.job.network.DodgePacket;
import com.endshop.job.client.ZhuangFangyiClientHelper;
import com.endshop.job.network.RangedAttackPacket;
import com.endshop.job.network.SwitchMemberPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义按键绑定注册器
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class KeybindingRegistry {
    
    // 自定义按键
    public static final List<KeyMapping> KEY_MAPPINGS = new ArrayList<>();
    
    // 普攻键（使用Minecraft原有攻击键，无需额外注册）
    
    // 闪避键
    public static KeyMapping DODGE_KEY;
    
    // 战技键
    public static KeyMapping SKILL_KEY;
    
    // 连携键
    public static KeyMapping CHAIN_ATTACK_KEY;
    
    // 切换队员键（1-4）
    public static KeyMapping SWITCH_MEMBER_1;
    public static KeyMapping SWITCH_MEMBER_2;
    public static KeyMapping SWITCH_MEMBER_3;
    public static KeyMapping SWITCH_MEMBER_4;
    
    /**
     * 注册按键绑定
     */
    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        // 闪避键（空格）
        DODGE_KEY = new KeyMapping(
            "key.endswith.job.dodge",
            GLFW.GLFW_KEY_SPACE,
            "category.endswith.job.combat"
        );
        event.register(DODGE_KEY);
        KEY_MAPPINGS.add(DODGE_KEY);
        
        // 战技键（R）
        SKILL_KEY = new KeyMapping(
            "key.endswith.job.skill",
            GLFW.GLFW_KEY_R,
            "category.endswith.job.combat"
        );
        event.register(SKILL_KEY);
        KEY_MAPPINGS.add(SKILL_KEY);
        
        // 连携键（Q）
        CHAIN_ATTACK_KEY = new KeyMapping(
            "key.endswith.job.chain_attack",
            GLFW.GLFW_KEY_Q,
            "category.endswith.job.combat"
        );
        event.register(CHAIN_ATTACK_KEY);
        KEY_MAPPINGS.add(CHAIN_ATTACK_KEY);
        
        // 切换队员键（1-4）
        SWITCH_MEMBER_1 = new KeyMapping(
            "key.endswith.job.switch_member.1",
            GLFW.GLFW_KEY_1,
            "category.endswith.job.combat"
        );
        event.register(SWITCH_MEMBER_1);
        KEY_MAPPINGS.add(SWITCH_MEMBER_1);
        
        SWITCH_MEMBER_2 = new KeyMapping(
            "key.endswith.job.switch_member.2",
            GLFW.GLFW_KEY_2,
            "category.endswith.job.combat"
        );
        event.register(SWITCH_MEMBER_2);
        KEY_MAPPINGS.add(SWITCH_MEMBER_2);
        
        SWITCH_MEMBER_3 = new KeyMapping(
            "key.endswith.job.switch_member.3",
            GLFW.GLFW_KEY_3,
            "category.endswith.job.combat"
        );
        event.register(SWITCH_MEMBER_3);
        KEY_MAPPINGS.add(SWITCH_MEMBER_3);
        
        SWITCH_MEMBER_4 = new KeyMapping(
            "key.endswith.job.switch_member.4",
            GLFW.GLFW_KEY_4,
            "category.endswith.job.combat"
        );
        event.register(SWITCH_MEMBER_4);
        KEY_MAPPINGS.add(SWITCH_MEMBER_4);
    }
    
    /**
     * 处理按键输入
     */
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        
        if (event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }

        // 处理闪避键
        if (DODGE_KEY.isDown()) {
            // 发送闪避数据包到服务端
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new DodgePacket(false));
        }
        
        // 处理战技键
        if (SKILL_KEY.consumeClick()) {
            // 检查是否有足够能量释放战技
            // TODO: 实现战技释放逻辑
        }
        
        // 处理连携键
        if (CHAIN_ATTACK_KEY.consumeClick()) {
            // 检查是否满足连携条件
            // TODO: 实现连携攻击检测
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new ChainAttackPacket());
        }
        
        // 处理切换队员键
        if (SWITCH_MEMBER_1.consumeClick()) {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new SwitchMemberPacket(0));
        }
        if (SWITCH_MEMBER_2.consumeClick()) {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new SwitchMemberPacket(1));
        }
        if (SWITCH_MEMBER_3.consumeClick()) {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new SwitchMemberPacket(2));
        }
        if (SWITCH_MEMBER_4.consumeClick()) {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new SwitchMemberPacket(3));
        }
    }
    
    /**
     * 处理鼠标输入：接管干员时左键近战、右键远程；潜行时走原版方块交互。
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onMouseInput(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }

        if (event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }

        boolean isAttackButton = mc.options.keyAttack.matchesMouse(event.getButton());
        boolean isUseButton = mc.options.keyUse.matchesMouse(event.getButton());
        if (!isAttackButton && !isUseButton) {
            return;
        }

        boolean operatorCombat = OperatorControlClientState.isControlling()
            || com.endshop.job.client.ZhuangFangyiUltimateClientState.canControl();

        if (operatorCombat && OperatorVanillaInteractionClientEvents.shouldRouteToVanillaInteraction(mc, isAttackButton)) {
            return;
        }

        if (isAttackButton) {
            if (operatorCombat) {
                Entity camera = mc.getCameraEntity();
                float yRot = camera != null ? camera.getYRot() : mc.player.getYRot();
                float xRot = camera != null ? camera.getXRot() : mc.player.getXRot();
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new ComboAttackPacket(yRot, xRot));
                event.setCanceled(true);
            }
            return;
        }

        if (isUseButton) {
            if (ZhuangFangyiClientHelper.canUseElectricBolt(mc)
                && !(OperatorVanillaInteractionClientEvents.shouldHandleVanillaInteraction(mc)
                    && OperatorVanillaInteractionClientEvents.isBlockInteractionMode(mc))) {
                Entity camera = mc.getCameraEntity();
                float yRot = camera != null ? camera.getYRot() : mc.player.getYRot();
                float xRot = camera != null ? camera.getXRot() : mc.player.getXRot();
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new RangedAttackPacket(yRot, xRot));
                event.setCanceled(true);
                return;
            }

            if (operatorCombat) {
                if (!OperatorVanillaInteractionClientEvents.shouldHandleVanillaInteraction(mc)) {
                    Entity camera = mc.getCameraEntity();
                    float yRot = camera != null ? camera.getYRot() : mc.player.getYRot();
                    float xRot = camera != null ? camera.getXRot() : mc.player.getXRot();
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new RangedAttackPacket(yRot, xRot));
                }
                event.setCanceled(true);
                return;
            }
            if (mc.hitResult instanceof BlockHitResult) {
                return;
            }
            var mainHandItem = mc.player.getMainHandItem();
            if (mainHandItem.getItem() instanceof com.endshop.job.item.weapon.WeaponItem) {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                    new com.endshop.job.network.HeavyAttackPacket());
                event.setCanceled(true);
            }
        }
    }
}
