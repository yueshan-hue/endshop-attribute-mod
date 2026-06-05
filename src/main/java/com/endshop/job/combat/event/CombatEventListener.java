package com.endshop.job.combat.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 战斗事件监听器接口
 * 用于订阅战斗事件系统的事件
 */
@FunctionalInterface
public interface CombatEventListener {
    
    /**
     * 当战斗事件触发时调用
     * @param event 战斗事件
     */
    void onCombatEvent(CombatEventSystem.CombatEvent event);
    
    /**
     * 当战斗事件触发时调用（旧版本兼容）
     * @param type 事件类型
     * @param player 玩家
     * @param target 目标实体（可为null）
     */
    default void onCombatEvent(CombatEventType type, Player player, LivingEntity target) {
        onCombatEvent(new CombatEventSystem.CombatEvent(type, player, target, null));
    }
    
    /**
     * 获取监听器名称（用于调试）
     */
    default String getName() {
        return getClass().getSimpleName();
    }
    
    /**
     * 获取监听器优先级
     * 数字越小，优先级越高
     */
    default int getPriority() {
        return 100;
    }
    
    /**
     * 是否接收指定类型的事件
     * @param type 事件类型
     * @return 是否接收
     */
    default boolean accepts(CombatEventType type) {
        return true;
    }
    
    /**
     * 监听器基类（提供常用功能）
     */
    abstract class Base implements CombatEventListener {
        protected final String name;
        
        protected Base(String name) {
            this.name = name;
        }
        
        @Override
        public String getName() {
            return name;
        }
        
        @Override
        public void onCombatEvent(CombatEventSystem.CombatEvent event) {
            if (accepts(event.type)) {
                handleEvent(event);
            }
        }
        
        /**
         * 处理事件（由子类实现）
         */
        protected abstract void handleEvent(CombatEventSystem.CombatEvent event);
    }
    
    /**
     * 适配器类（提供空实现，方便按需重写）
     */
    abstract class Adapter implements CombatEventListener {
        @Override
        public void onCombatEvent(CombatEventSystem.CombatEvent event) {
            // 空实现
        }
        
        @Override
        public void onCombatEvent(CombatEventType type, Player player, LivingEntity target) {
            // 空实现
        }
    }
}
