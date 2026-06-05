package com.endshop.job.villager;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.VillagerDataAttachment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;

import java.util.*;

/**
 * 村庄防御管理器 - 管理村庄平均等级和铁傀儡防御机制
 */
public class VillageDefenseManager {
    
    // 缓存村庄数据 (村庄中心位置 -> 村庄数据)
    private static final Map<BlockPos, VillageData> villageCache = new HashMap<>();
    
    /**
     * 村庄数据结构
     */
    public static class VillageData {
        public BlockPos center;           // 村庄中心
        public int radius;                // 村庄半径
        public List<Villager> villagers;  // 村民列表
        public double averageLevel;       // 平均等级
        public long lastUpdateTime;       // 最后更新时间
        
        public VillageData(BlockPos center, int radius) {
            this.center = center;
            this.radius = radius;
            this.villagers = new ArrayList<>();
            this.averageLevel = 0;
            this.lastUpdateTime = 0;
        }
    }
    
    /**
     * 检查玩家是否进入村庄,如果等级低于平均等级则触发铁傀儡攻击
     */
    public static void checkVillageEntry(Level level, net.minecraft.world.entity.player.Player player) {
        BlockPos playerPos = player.blockPosition();
        
        // 查找附近的村庄
        VillageData nearestVillage = findNearestVillage(level, playerPos);
        
        if (nearestVillage != null) {
            // 获取玩家等级(从干员系统或职业系统)
            int playerLevel = getPlayerLevel(player);
            
            EndshopJob.LOGGER.debug("[村庄防御] 玩家 {} 进入村庄,玩家等级: {}, 村庄平均等级: {}", 
                player.getName().getString(),
                playerLevel,
                nearestVillage.averageLevel);
            
            // 如果玩家等级低于村庄平均等级,触发防御
            if (playerLevel < nearestVillage.averageLevel) {
                triggerVillageDefense(level, nearestVillage, player);
            }
        }
    }
    
    /**
     * 查找最近的村庄
     */
    private static VillageData findNearestVillage(Level level, BlockPos pos) {
        // 清理过期缓存(超过5分钟未更新)
        long currentTime = System.currentTimeMillis();
        villageCache.entrySet().removeIf(entry -> 
            currentTime - entry.getValue().lastUpdateTime > 300000);
        
        // 搜索范围内的村庄(以64格为半径)
        for (int x = -64; x <= 64; x += 16) {
            for (int z = -64; z <= 64; z += 16) {
                BlockPos checkPos = pos.offset(x, 0, z);
                
                // 检查是否有村民
                var searchBox = net.minecraft.world.phys.AABB.ofSize(
                    checkPos.getCenter(), 
                    64, 64, 64
                );
                List<Villager> nearbyVillagers = level.getEntitiesOfClass(
                    Villager.class,
                    searchBox
                );
                
                if (!nearbyVillagers.isEmpty()) {
                    BlockPos villageCenter = calculateVillageCenter(nearbyVillagers);
                    
                    // 如果缓存中已有,直接返回
                    if (villageCache.containsKey(villageCenter)) {
                        VillageData cached = villageCache.get(villageCenter);
                        cached.lastUpdateTime = currentTime;
                        return cached;
                    }
                    
                    // 创建新的村庄数据
                    VillageData village = createVillageData(level, villageCenter, nearbyVillagers);
                    villageCache.put(villageCenter, village);
                    
                    return village;
                }
            }
        }
        
        return null;
    }
    
    /**
     * 计算村庄中心
     */
    private static BlockPos calculateVillageCenter(List<Villager> villagers) {
        double sumX = 0, sumY = 0, sumZ = 0;
        
        for (Villager villager : villagers) {
            sumX += villager.getX();
            sumY += villager.getY();
            sumZ += villager.getZ();
        }
        
        int count = villagers.size();
        return new BlockPos((int)(sumX / count), (int)(sumY / count), (int)(sumZ / count));
    }
    
    /**
     * 创建村庄数据
     */
    private static VillageData createVillageData(Level level, BlockPos center, List<Villager> villagers) {
        VillageData village = new VillageData(center, 32);
        village.villagers = new ArrayList<>(villagers);
        village.lastUpdateTime = System.currentTimeMillis();
        
        // 计算平均等级
        double totalLevel = 0;
        for (Villager villager : villagers) {
            var villagerData = VillagerDataAttachment.get(villager);
            totalLevel += villagerData.getLevel();
        }
        
        village.averageLevel = villagers.isEmpty() ? 0 : totalLevel / villagers.size();
        
        EndshopJob.LOGGER.debug("[村庄防御] 发现新村庄 at {}, 村民数量: {}, 平均等级: {}", 
            center, villagers.size(), village.averageLevel);
        
        return village;
    }
    
    /**
     * 触发村庄防御 - 命令铁傀儡攻击玩家
     */
    private static void triggerVillageDefense(Level level, VillageData village, net.minecraft.world.entity.player.Player player) {
        // 查找村庄内的所有铁傀儡
        var searchBox = net.minecraft.world.phys.AABB.ofSize(
            village.center.getCenter(),
            village.radius * 2, village.radius * 2, village.radius * 2
        );
        List<IronGolem> ironGolems = level.getEntitiesOfClass(
            IronGolem.class,
            searchBox
        );
        
        if (ironGolems.isEmpty()) {
            EndshopJob.LOGGER.debug("[村庄防御] 村庄内没有铁傀儡,无法触发防御");
            return;
        }
        
        EndshopJob.LOGGER.debug("[村庄防御] 触发防御! {} 个铁傀儡将攻击玩家 {}", 
            ironGolems.size(), player.getName().getString());
        
        // 命令所有铁傀儡攻击玩家
        for (IronGolem golem : ironGolems) {
            // 设置攻击目标
            golem.setTarget(player);
            
            // 播放警告音效
            level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                net.minecraft.sounds.SoundEvents.IRON_GOLEM_ATTACK,
                net.minecraft.sounds.SoundSource.HOSTILE,
                1.0f, 1.0f);
            
            // 显示粒子效果
            spawnWarningParticles(level, golem);
        }
        
        // 向玩家发送警告消息
        player.sendSystemMessage(
            net.minecraft.network.chat.Component.literal(
                "§c⚠ 警告! §f你的等级 (§e" + getPlayerLevel(player) + "§f) 低于此村庄的平均等级 (§e" + 
                String.format("%.1f", village.averageLevel) + "§f), 铁傀儡正在驱逐你!"
            )
        );
    }
    
    /**
     * 生成警告粒子效果
     */
    private static void spawnWarningParticles(Level level, IronGolem golem) {
        for (int i = 0; i < 10; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 2.0;
            double offsetY = level.random.nextDouble() * 2.0;
            double offsetZ = (level.random.nextDouble() - 0.5) * 2.0;
            
            level.addParticle(
                net.minecraft.core.particles.ParticleTypes.CRIT,
                golem.getX() + offsetX,
                golem.getY() + offsetY,
                golem.getZ() + offsetZ,
                0.0, 0.1, 0.0
            );
        }
    }
    
    /**
     * 获取玩家等级
     * 优先从干员系统获取,如果没有则使用经验等级
     */
    private static int getPlayerLevel(net.minecraft.world.entity.player.Player player) {
        // 尝试从干员系统获取等级
        try {
            var operatorList = com.endshop.job.data.OperatorDataAttachment.getOperatorData(player);
            if (operatorList != null && !operatorList.getAllOperators().isEmpty()) {
                // 返回最高等级的干员等级
                return operatorList.getAllOperators().values().stream()
                    .mapToInt(op -> op != null ? op.level : 1)
                    .max()
                    .orElse(1);
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.debug("[村庄防御] 无法从干员系统获取等级");
        }
        
        // 回退到经验等级
        return player.experienceLevel;
    }
    
    /**
     * 清除村庄缓存(用于调试或重置)
     */
    public static void clearCache() {
        villageCache.clear();
        EndshopJob.LOGGER.debug("[村庄防御] 村庄缓存已清除");
    }
}
