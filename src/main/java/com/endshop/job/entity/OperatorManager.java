package com.endshop.job.entity;

import com.endshop.job.EndshopJob;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.util.UUID;

/**
 * 干员管理器 - 管理干员的召唤、加载和持久化
 */
public class OperatorManager {
    
    /**
     * 获取或创建持久化数据
     */
    public static OperatorSaveData getSaveData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            new net.minecraft.world.level.saveddata.SavedData.Factory<>(
                OperatorSaveData::new,
                OperatorSaveData::load
            ),
            "endshopattribute_operators"
        );
    }
    
    /**
     * 检查干员是否已存在（从持久化数据检查）
     */
    public static boolean isOperatorSpawned(ServerLevel level, String operatorId) {
        OperatorSaveData saveData = getSaveData(level);
        return saveData.hasOperator(operatorId);
    }
    
    /**
     * 注册干员（召唤时调用）
     */
    public static void registerOperator(ServerLevel level, String operatorId, UUID entityUUID) {
        OperatorSaveData saveData = getSaveData(level);
        saveData.addOperator(operatorId, entityUUID);
        EndshopJob.LOGGER.info("[干员管理] 注册干员: {} -> {}", operatorId, entityUUID);
    }
    
    /**
     * 取消注册干员（干员死亡或移除时调用）
     */
    public static void unregisterOperator(ServerLevel level, String operatorId) {
        OperatorSaveData saveData = getSaveData(level);
        saveData.removeOperator(operatorId);
        EndshopJob.LOGGER.info("[干员管理] 注销干员: {}", operatorId);
    }
    
    /**
     * 获取干员的实体UUID
     */
    public static UUID getOperatorUUID(ServerLevel level, String operatorId) {
        OperatorSaveData saveData = getSaveData(level);
        return saveData.getOperatorUUID(operatorId);
    }
    
    /**
     * 获取已召唤的干员数量
     */
    public static int getSpawnedCount(ServerLevel level) {
        OperatorSaveData saveData = getSaveData(level);
        return saveData.getOperatorCount();
    }
    
    /**
     * 清理无效的干员数据
     */
    public static void cleanupInvalidData(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            OperatorSaveData saveData = getSaveData(level);
            saveData.cleanupInvalidData(server);
        }
    }
}
