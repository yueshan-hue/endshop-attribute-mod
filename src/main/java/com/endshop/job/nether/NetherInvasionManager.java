package com.endshop.job.nether;

import com.endshop.job.EndshopJob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/**
 * 地狱入侵管理器 - 管理地狱生物的入侵和地狱门建造
 */
public class NetherInvasionManager {
    
    // 记录每个玩家的入侵数据 (玩家UUID -> 入侵数据)
    private static final Map<UUID, InvasionData> invasionDataMap = new HashMap<>();
    
    /**
     * 入侵数据结构
     */
    public static class InvasionData {
        public BlockPos portalCenter;      // 地狱门中心位置
        public int buildProgress;           // 建造进度 (0-100)
        public long lastBuildDay;           // 上次建造的天数
        public List<BlockPos> placedBlocks; // 已放置的黑曜石位置
        public boolean isActive;            // 是否处于活跃状态
        
        public InvasionData(BlockPos center) {
            this.portalCenter = center;
            this.buildProgress = 0;
            this.lastBuildDay = 0;
            this.placedBlocks = new ArrayList<>();
            this.isActive = true;
        }
    }
    
    /**
     * 检查并处理地狱入侵
     */
    public static void checkInvasion(Level level, net.minecraft.world.entity.player.Player player) {
        if (level.isClientSide) return;
        
        UUID playerId = player.getUUID();
        int playerLevel = getPlayerLevel(player);
        
        // 如果玩家等级达到50级
        if (playerLevel >= 50) {
            // 检查世界中是否有地狱门
            if (!hasNetherPortalNearby(level, player.blockPosition(), 256)) {
                // 没有地狱门,启动入侵程序
                handleInvasion(level, player, playerId);
            }
        }
    }
    
    /**
     * 处理地狱入侵
     */
    private static void handleInvasion(Level level, net.minecraft.world.entity.player.Player player, UUID playerId) {
        InvasionData invasion = invasionDataMap.get(playerId);
        
        // 如果没有入侵数据,创建新的入侵
        if (invasion == null || !invasion.isActive) {
            invasion = createNewInvasion(level, player);
            invasionDataMap.put(playerId, invasion);
            
            EndshopJob.LOGGER.warn("[地狱入侵] 警告! 玩家 {} 等级达到50级但未发现地狱门,地狱先遣部队已部署!", 
                player.getName().getString());
            
            // 发送警告消息
            player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal(
                    "§c§l⚠ 警告! §f地狱察觉到你的强大力量,先遣部队正在你的出生点附近建造地狱门!"
                )
            );
        }
        
        // 更新建造进度
        updateBuildProgress(level, invasion, player);
        
        // 生成守卫生物
        spawnGuardianMobs(level, invasion);
    }
    
    /**
     * 创建新的入侵
     */
    private static InvasionData createNewInvasion(Level level, net.minecraft.world.entity.player.Player player) {
        // 在玩家出生点附近随机选择位置
        BlockPos spawnPos = level.getSharedSpawnPos();
        Random random = new Random();
        
        // 在出生点周围50格内随机选择
        int offsetX = random.nextInt(100) - 50;
        int offsetZ = random.nextInt(100) - 50;
        BlockPos portalCenter = spawnPos.offset(offsetX, 0, offsetZ);
        
        // 找到地面高度
        portalCenter = level.getHeightmapPos(
            net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
            portalCenter
        );
        
        EndshopJob.LOGGER.debug("[地狱入侵] 在 {} 开始建造地狱门", portalCenter);
        
        return new InvasionData(portalCenter);
    }
    
    /**
     * 更新建造进度
     */
    private static void updateBuildProgress(Level level, InvasionData invasion, net.minecraft.world.entity.player.Player player) {
        long currentDay = level.getDayTime() / 24000;
        
        // 每天增加2%进度
        if (currentDay > invasion.lastBuildDay) {
            invasion.buildProgress += 2;
            invasion.lastBuildDay = currentDay;
            
            EndshopJob.LOGGER.debug("[地狱入侵] 建造进度: {}/100", invasion.buildProgress);
            
            // 每25%进度放置一部分黑曜石
            if (invasion.buildProgress % 25 == 0 && invasion.buildProgress <= 100) {
                placeObsidianFrame(level, invasion, invasion.buildProgress);
                
                // 发送进度提示
                player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal(
                        "§c§l⚠ 地狱门建造进度: §e" + invasion.buildProgress + "%§c! 快阻止他们!"
                    )
                );
            }
            
            // 完成建造
            if (invasion.buildProgress >= 100) {
                completePortalConstruction(level, invasion, player);
            }
        }
    }
    
    /**
     * 放置黑曜石框架
     */
    private static void placeObsidianFrame(Level level, InvasionData invasion, int progress) {
        BlockPos center = invasion.portalCenter;
        
        // 根据进度放置不同部分的黑曜石
        switch (progress / 25) {
            case 1 -> placeBottomFrame(level, center, invasion);
            case 2 -> placeSideFrames(level, center, invasion);
            case 3 -> placeTopFrame(level, center, invasion);
            case 4 -> activatePortal(level, center, invasion);
        }
    }
    
    /**
     * 放置底部框架
     */
    private static void placeBottomFrame(Level level, BlockPos center, InvasionData invasion) {
        for (int x = -2; x <= 2; x++) {
            BlockPos pos = center.offset(x, 0, 0);
            level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
            invasion.placedBlocks.add(pos);
        }
    }
    
    /**
     * 放置两侧框架
     */
    private static void placeSideFrames(Level level, BlockPos center, InvasionData invasion) {
        for (int y = 1; y <= 3; y++) {
            // 左侧
            BlockPos leftPos = center.offset(-2, y, 0);
            level.setBlockAndUpdate(leftPos, Blocks.OBSIDIAN.defaultBlockState());
            invasion.placedBlocks.add(leftPos);
            
            // 右侧
            BlockPos rightPos = center.offset(2, y, 0);
            level.setBlockAndUpdate(rightPos, Blocks.OBSIDIAN.defaultBlockState());
            invasion.placedBlocks.add(rightPos);
        }
    }
    
    /**
     * 放置顶部框架
     */
    private static void placeTopFrame(Level level, BlockPos center, InvasionData invasion) {
        for (int x = -2; x <= 2; x++) {
            BlockPos pos = center.offset(x, 4, 0);
            level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
            invasion.placedBlocks.add(pos);
        }
    }
    
    /**
     * 激活地狱门
     */
    private static void activatePortal(Level level, BlockPos center, InvasionData invasion) {
        // 填充内部为地狱门方块
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 3; y++) {
                BlockPos pos = center.offset(x, y, 0);
                level.setBlockAndUpdate(pos, Blocks.NETHER_PORTAL.defaultBlockState());
            }
        }
        
        // 播放激活音效
        level.playSound(null, center, 
            net.minecraft.sounds.SoundEvents.PORTAL_TRIGGER,
            net.minecraft.sounds.SoundSource.BLOCKS,
            1.0f, 1.0f);
        
        EndshopJob.LOGGER.error("[地狱入侵] 地狱门建造完成! 地狱大军即将入侵!");
    }
    
    /**
     * 生成守卫生物
     */
    private static void spawnGuardianMobs(Level level, InvasionData invasion) {
        BlockPos center = invasion.portalCenter;
        Random random = new Random();
        
        // 根据建造进度生成不同强度的守卫
        int mobCount = invasion.buildProgress / 20; // 每20%进度增加1个守卫
        
        for (int i = 0; i < mobCount; i++) {
            // 在地狱门周围随机位置生成
            int offsetX = random.nextInt(20) - 10;
            int offsetZ = random.nextInt(20) - 10;
            BlockPos spawnPos = center.offset(offsetX, 0, offsetZ);
            spawnPos = level.getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                spawnPos
            );
            
            // 根据进度生成不同类型的生物
            Mob mob = createGuardianMob(level, invasion.buildProgress, random);
            if (mob != null) {
                mob.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                level.addFreshEntity(mob);
            }
        }
    }
    
    /**
     * 创建守卫生物
     */
    private static Mob createGuardianMob(Level level, int progress, Random random) {
        Mob mob;
        
        if (progress < 50) {
            // 前期: 僵尸、骷髅
            if (random.nextBoolean()) {
                mob = new Zombie(net.minecraft.world.entity.EntityType.ZOMBIE, level);
            } else {
                mob = new Skeleton(net.minecraft.world.entity.EntityType.SKELETON, level);
            }
        } else if (progress < 75) {
            // 中期: 烈焰人、岩浆怪
            if (random.nextBoolean()) {
                mob = new Blaze(net.minecraft.world.entity.EntityType.BLAZE, level);
            } else {
                mob = new MagmaCube(net.minecraft.world.entity.EntityType.MAGMA_CUBE, level);
            }
        } else {
            // 后期: 恶魂、凋灵骷髅
            if (random.nextBoolean()) {
                mob = new Ghast(net.minecraft.world.entity.EntityType.GHAST, level);
            } else {
                mob = new WitherSkeleton(net.minecraft.world.entity.EntityType.WITHER_SKELETON, level);
            }
        }
        
        return mob;
    }
    
    /**
     * 完成地狱门建造
     */
    private static void completePortalConstruction(Level level, InvasionData invasion, net.minecraft.world.entity.player.Player player) {
        invasion.isActive = false;
        
        // 生成大量地狱生物
        spawnInvasionWave(level, invasion.portalCenter);
        
        player.sendSystemMessage(
            net.minecraft.network.chat.Component.literal(
                "§c§l☠ 地狱门已激活! 地狱大军正在入侵! §f准备战斗!"
            )
        );
        
        // 播放警告音效
        level.playSound(null, invasion.portalCenter,
            net.minecraft.sounds.SoundEvents.WITHER_SPAWN,
            net.minecraft.sounds.SoundSource.HOSTILE,
            1.0f, 1.0f);
    }
    
    /**
     * 生成入侵波次
     */
    private static void spawnInvasionWave(Level level, BlockPos center) {
        Random random = new Random();
        
        // 生成3波生物
        for (int wave = 0; wave < 3; wave++) {
            level.scheduleTick(center, Blocks.AIR, wave * 100); // 每5秒一波
            
            // 每波生成5-8个生物
            int mobCount = 5 + random.nextInt(4);
            for (int i = 0; i < mobCount; i++) {
                BlockPos spawnPos = center.offset(
                    random.nextInt(30) - 15,
                    random.nextInt(5),
                    random.nextInt(30) - 15
                );
                
                Mob mob = createInvasionMob(level, random);
                if (mob != null) {
                    mob.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                    level.addFreshEntity(mob);
                }
            }
        }
    }
    
    /**
     * 创建入侵生物
     */
    private static Mob createInvasionMob(Level level, Random random) {
        double roll = random.nextDouble();
        
        if (roll < 0.3) {
            return new Blaze(net.minecraft.world.entity.EntityType.BLAZE, level);
        } else if (roll < 0.5) {
            return new Ghast(net.minecraft.world.entity.EntityType.GHAST, level);
        } else if (roll < 0.7) {
            return new MagmaCube(net.minecraft.world.entity.EntityType.MAGMA_CUBE, level);
        } else if (roll < 0.85) {
            return new WitherSkeleton(net.minecraft.world.entity.EntityType.WITHER_SKELETON, level);
        } else {
            return new Zombie(net.minecraft.world.entity.EntityType.ZOMBIE, level);
        }
    }
    
    /**
     * 检查附近是否有地狱门
     */
    private static boolean hasNetherPortalNearby(Level level, BlockPos pos, int radius) {
        for (int x = -radius; x <= radius; x += 16) {
            for (int y = -radius; y <= radius; y += 16) {
                for (int z = -radius; z <= radius; z += 16) {
                    BlockPos checkPos = pos.offset(x, y, z);
                    BlockState state = level.getBlockState(checkPos);
                    
                    if (state.getBlock() == Blocks.NETHER_PORTAL) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * 获取玩家等级
     */
    private static int getPlayerLevel(net.minecraft.world.entity.player.Player player) {
        // 尝试从干员系统获取等级
        try {
            var operatorList = com.endshop.job.data.OperatorDataAttachment.getOperatorData(player);
            if (operatorList != null && !operatorList.getAllOperators().isEmpty()) {
                return operatorList.getAllOperators().values().stream()
                    .mapToInt(op -> op != null ? op.level : 1)
                    .max()
                    .orElse(1);
            }
        } catch (Exception e) {
            EndshopJob.LOGGER.debug("[地狱入侵] 无法从干员系统获取等级");
        }
        
        // 回退到经验等级
        return player.experienceLevel;
    }
    
    /**
     * 清除入侵数据(用于调试或重置)
     */
    public static void clearInvasionData(UUID playerId) {
        invasionDataMap.remove(playerId);
        EndshopJob.LOGGER.debug("[地狱入侵] 已清除玩家 {} 的入侵数据", playerId);
    }
}
