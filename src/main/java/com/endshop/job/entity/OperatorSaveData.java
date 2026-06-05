package com.endshop.job.entity;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 干员数据持久化 - 保存玩家召唤的干员信息到世界存档
 * 确保服务器重启后干员数据不会丢失
 */
public class OperatorSaveData extends SavedData {
    
    private static final String DATA_NAME = "endshopattribute_operators";
    
    // 存储干员数据：operatorId -> entityUUID
    private final java.util.Map<String, String> operatorData = new java.util.HashMap<>();
    
    public OperatorSaveData() {
        super();
    }
    
    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        CompoundTag operatorsTag = new CompoundTag();
        
        for (var entry : operatorData.entrySet()) {
            operatorsTag.putString(entry.getKey(), entry.getValue());
        }
        
        tag.put("operators", operatorsTag);
        EndshopJob.LOGGER.info("[持久化] 保存了 {} 个干员数据", operatorData.size());
        
        return tag;
    }
    
    /**
     * 从NBT加载数据
     */
    public static OperatorSaveData load(CompoundTag tag, HolderLookup.Provider registries) {
        OperatorSaveData data = new OperatorSaveData();
        
        if (tag.contains("operators")) {
            CompoundTag operatorsTag = tag.getCompound("operators");
            for (String key : operatorsTag.getAllKeys()) {
                data.operatorData.put(key, operatorsTag.getString(key));
            }
            EndshopJob.LOGGER.info("[持久化] 加载了 {} 个干员数据", data.operatorData.size());
        }
        
        return data;
    }
    
    /**
     * 添加干员数据
     */
    public void addOperator(String operatorId, UUID entityUUID) {
        operatorData.put(operatorId, entityUUID.toString());
        setDirty(); // 标记数据已修改，需要保存
    }
    
    /**
     * 移除干员数据
     */
    public void removeOperator(String operatorId) {
        operatorData.remove(operatorId);
        setDirty();
    }
    
    /**
     * 获取干员的实体UUID
     */
    public UUID getOperatorUUID(String operatorId) {
        String uuidStr = operatorData.get(operatorId);
        if (uuidStr != null) {
            try {
                return UUID.fromString(uuidStr);
            } catch (IllegalArgumentException e) {
                EndshopJob.LOGGER.error("[持久化] 无效的UUID: {}", uuidStr);
            }
        }
        return null;
    }
    
    /**
     * 检查干员是否已存在
     */
    public boolean hasOperator(String operatorId) {
        return operatorData.containsKey(operatorId);
    }
    
    /**
     * 获取所有干员ID
     */
    public Set<String> getAllOperatorIds() {
        return new HashSet<>(operatorData.keySet());
    }
    
    /**
     * 获取干员数量
     */
    public int getOperatorCount() {
        return operatorData.size();
    }
    
    /**
     * 清理无效数据（实体已不存在）
     */
    public void cleanupInvalidData(net.minecraft.server.MinecraftServer server) {
        if (server == null) return;
        
        Set<String> toRemove = new HashSet<>();
        
        for (var entry : operatorData.entrySet()) {
            try {
                UUID entityUUID = UUID.fromString(entry.getValue());
                // 检查所有维度中的实体
                boolean found = false;
                for (var level : server.getAllLevels()) {
                    if (level.getEntity(entityUUID) != null) {
                        found = true;
                        break;
                    }
                }
                
                if (!found) {
                    toRemove.add(entry.getKey());
                    EndshopJob.LOGGER.info("[持久化] 清理无效干员数据: {}", entry.getKey());
                }
            } catch (Exception e) {
                EndshopJob.LOGGER.error("[持久化] 清理数据时出错: {}", entry.getKey(), e);
                toRemove.add(entry.getKey());
            }
        }
        
        // 移除无效数据
        for (String operatorId : toRemove) {
            operatorData.remove(operatorId);
        }
        
        if (!toRemove.isEmpty()) {
            setDirty();
            EndshopJob.LOGGER.info("[持久化] 清理了 {} 个无效的干员数据", toRemove.size());
        }
    }
}
