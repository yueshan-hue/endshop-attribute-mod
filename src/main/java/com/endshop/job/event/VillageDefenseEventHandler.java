package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.villager.VillageDefenseManager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 村庄防御事件处理器 - 检测玩家进入村庄并触发铁傀儡防御
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class VillageDefenseEventHandler {
    
    // 记录玩家上次检查的位置(用于检测是否移动到新区域)
    private static final Map<UUID, LastCheckData> lastCheckMap = new HashMap<>();
    
    /**
     * 玩家Tick事件 - 检测是否进入村庄
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        // 只在服务端处理
        if (player.level().isClientSide) return;
        
        UUID playerId = player.getUUID();
        LastCheckData lastCheck = lastCheckMap.get(playerId);
        
        // 每20 tick (1秒) 检查一次
        if (lastCheck != null && player.tickCount - lastCheck.lastCheckTick < 20) {
            return;
        }
        
        // 获取当前位置
        int currentX = (int)player.getX() >> 4; // 转换为区块坐标
        int currentZ = (int)player.getZ() >> 4;
        
        // 如果位置没有变化,不重复检查
        if (lastCheck != null && 
            lastCheck.chunkX == currentX && 
            lastCheck.chunkZ == currentZ) {
            return;
        }
        
        // 更新最后检查数据
        lastCheckMap.put(playerId, new LastCheckData(currentX, currentZ, player.tickCount));
        
        // 检查是否进入村庄
        try {
            VillageDefenseManager.checkVillageEntry(player.level(), player);
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[村庄防御] 检查村庄时发生错误: {}", e.getMessage());
        }
    }
    
    /**
     * 最后检查数据结构
     */
    private static class LastCheckData {
        public final int chunkX;
        public final int chunkZ;
        public final int lastCheckTick;
        
        public LastCheckData(int chunkX, int chunkZ, int lastCheckTick) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.lastCheckTick = lastCheckTick;
        }
    }
}
