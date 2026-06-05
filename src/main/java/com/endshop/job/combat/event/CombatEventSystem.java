package com.endshop.job.combat.event;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 战斗事件系统 - 管理战斗事件和监听器
 * 支持事件触发、监听器注册和事件历史记录
 */
public class CombatEventSystem {
    
    private static final CombatEventSystem INSTANCE = new CombatEventSystem();
    
    // 事件监听器列表
    private final List<CombatEventListener> listeners = new ArrayList<>();
    
    // 事件历史记录（用于调试和回放）
    private final List<CombatEvent> eventHistory = new ArrayList<>();
    private static final int MAX_HISTORY_SIZE = 100;
    
    // 事件处理器映射
    private final Map<CombatEventType, List<Consumer<CombatEvent>>> eventHandlers = new HashMap<>();
    
    public static CombatEventSystem getInstance() {
        return INSTANCE;
    }
    
    private CombatEventSystem() {}
    
    /**
     * 触发事件
     * @param type 事件类型
     * @param player 玩家
     * @param target 目标实体（可为null）
     */
    public void triggerEvent(CombatEventType type, Player player, LivingEntity target) {
        triggerEvent(type, player, target, null);
    }
    
    /**
     * 触发事件（带额外数据）
     * @param type 事件类型
     * @param player 玩家
     * @param target 目标实体（可为null）
     * @param data 额外数据（可为null）
     */
    public void triggerEvent(CombatEventType type, Player player, LivingEntity target, Object data) {
        CombatEvent event = new CombatEvent(type, player, target, data);
        
        EndshopJob.LOGGER.debug("[战斗事件] 触发: {} | 玩家: {} | 目标: {}", 
            type.name(),
            player != null ? player.getName().getString() : "null",
            target != null ? target.getName().getString() : "null"
        );
        
        // 记录到历史
        addToHistory(event);
        
        // 通知所有监听器
        for (CombatEventListener listener : listeners) {
            try {
                listener.onCombatEvent(event);
            } catch (Exception e) {
                EndshopJob.LOGGER.error("[战斗事件] 监听器异常: {}", e.getMessage());
            }
        }
        
        // 调用事件处理器
        List<Consumer<CombatEvent>> handlers = eventHandlers.get(type);
        if (handlers != null) {
            for (Consumer<CombatEvent> handler : handlers) {
                try {
                    handler.accept(event);
                } catch (Exception e) {
                    EndshopJob.LOGGER.error("[战斗事件] 事件处理器异常: {}", e.getMessage());
                }
            }
        }
    }
    
    /**
     * 注册事件监听器
     * @param listener 监听器
     */
    public void registerListener(CombatEventListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
            EndshopJob.LOGGER.debug("[战斗事件] 注册监听器: {}", listener.getClass().getSimpleName());
        }
    }
    
    /**
     * 取消注册事件监听器
     * @param listener 监听器
     */
    public void unregisterListener(CombatEventListener listener) {
        if (listeners.remove(listener)) {
            EndshopJob.LOGGER.debug("[战斗事件] 取消注册监听器: {}", listener.getClass().getSimpleName());
        }
    }
    
    /**
     * 注册特定类型的事件处理器
     * @param type 事件类型
     * @param handler 事件处理函数
     */
    public void registerHandler(CombatEventType type, Consumer<CombatEvent> handler) {
        eventHandlers.computeIfAbsent(type, k -> new ArrayList<>()).add(handler);
        EndshopJob.LOGGER.debug("[战斗事件] 注册处理器: {} -> {}", type.name(), handler.getClass().getSimpleName());
    }
    
    /**
     * 取消注册特定类型的事件处理器
     * @param type 事件类型
     * @param handler 事件处理函数
     */
    public void unregisterHandler(CombatEventType type, Consumer<CombatEvent> handler) {
        List<Consumer<CombatEvent>> handlers = eventHandlers.get(type);
        if (handlers != null) {
            handlers.remove(handler);
        }
    }
    
    /**
     * 添加到历史记录
     */
    private void addToHistory(CombatEvent event) {
        eventHistory.add(event);
        if (eventHistory.size() > MAX_HISTORY_SIZE) {
            eventHistory.remove(0);
        }
    }
    
    /**
     * 获取事件历史
     * @param limit 最大数量
     */
    public List<CombatEvent> getEventHistory(int limit) {
        int size = Math.min(limit, eventHistory.size());
        return new ArrayList<>(eventHistory.subList(eventHistory.size() - size, eventHistory.size()));
    }
    
    /**
     * 清空事件历史
     */
    public void clearHistory() {
        eventHistory.clear();
    }
    
    /**
     * 清空所有监听器
     */
    public void clearListeners() {
        listeners.clear();
        EndshopJob.LOGGER.debug("[战斗事件] 清空所有监听器");
    }
    
    /**
     * 获取监听器数量
     */
    public int getListenerCount() {
        return listeners.size();
    }
    
    /**
     * 战斗事件数据
     */
    public static class CombatEvent {
        public final CombatEventType type;
        public final Player player;
        public final LivingEntity target;
        public final Object data;
        public final long timestamp;
        
        public CombatEvent(CombatEventType type, Player player, LivingEntity target, Object data) {
            this.type = type;
            this.player = player;
            this.target = target;
            this.data = data;
            this.timestamp = System.currentTimeMillis();
        }
        
        /**
         * 获取玩家名称
         */
        public String getPlayerName() {
            return player != null ? player.getName().getString() : "null";
        }
        
        /**
         * 获取目标名称
         */
        public String getTargetName() {
            return target != null ? target.getName().getString() : "null";
        }
        
        /**
         * 获取事件描述
         */
        public String getDescription() {
            return String.format("[%s] %s -> %s", type.name(), getPlayerName(), getTargetName());
        }
        
        /**
         * 保存到NBT
         */
        public CompoundTag saveToNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putString("type", type.name());
            tag.putLong("timestamp", timestamp);
            // 注意：player和target是运行时引用，不保存
            return tag;
        }
    }
}
