package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;

/**
 * 铁傀儡驱逐玩家系统 - "逃杀"模式
 * 
 * 迷失效果层数：
 * - 4层：击退32格
 * - 7层：击退32格 + 随机删除7件物品
 * - 10层：击退32格 + 传送至最近地牢 + 清除迷失
 * 
 * 每日重置：新的一天迷失归零
 * 
 * 村庄保护机制：
 * - 村庄没有铁傀儡时，玩家靠近且等级≤村民平均等级
 * - 生成5词缀的Boss铁傀儡锁定攻击玩家
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class IronGolemBanishmentHandler {
    
    // 迷失效果NBT键
    private static final String LOST_TAG = "endshopattribute:lost_count";
    private static final String LAST_DAY_TAG = "endshopattribute:lost_last_day";
    private static final String VILLAGE_SPAWN_TAG = "endshopattribute:village_golem_spawned";
    
    // 村庄扫描冷却（每5秒扫描一次）
    private static int villageScanCooldown = 0;
    private static final int VILLAGE_SCAN_INTERVAL = 100; // 5秒 = 100 tick
    
    // 玩家与村庄的最小触发距离
    private static final double VILLAGE_TRIGGER_DISTANCE = 32.0;
    
    // 上次处理服务器tick的世界时间（防止重复处理）
    private static long lastServerTick = -1;
    
    /**
     * 实体受伤事件 - 检测铁傀儡攻击玩家
     */
    @SubscribeEvent
    public static void onPlayerHurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        
        // 检查是否是被铁傀儡攻击
        if (!(event.getSource().getEntity() instanceof net.minecraft.world.entity.animal.IronGolem)) {
            return;
        }
        
        // 叠加迷失层数
        addLostStack(player);
        
        // 获取当前迷失层数
        int lostCount = getLostCount(player);
        
        EndshopJob.LOGGER.info("[铁傀儡驱逐] 玩家 {} 被铁傀儡攻击，迷失层数：{}", 
            player.getName().getString(), lostCount);
        
        // 根据层数触发效果
        applyLostEffect(player, lostCount);
    }
    
    /**
     * 添加迷失层数
     */
    private static void addLostStack(Player player) {
        var persistentData = player.getPersistentData();
        int currentCount = persistentData.getInt(LOST_TAG);
        persistentData.putInt(LOST_TAG, Math.min(currentCount + 1, 10));
    }
    
    /**
     * 获取当前迷失层数
     */
    public static int getLostCount(Player player) {
        return player.getPersistentData().getInt(LOST_TAG);
    }
    
    /**
     * 清除迷失层数
     */
    public static void clearLost(Player player) {
        player.getPersistentData().putInt(LOST_TAG, 0);
        player.getPersistentData().putLong(LAST_DAY_TAG, 
            player.level().getDayTime() / 24000L);
        
        // 发送提示
        player.sendSystemMessage(Component.literal("§a[迷失] §f迷失效果已清除"));
        EndshopJob.LOGGER.info("[铁傀儡驱逐] 玩家 {} 的迷失效果已清除", 
            player.getName().getString());
    }
    
    /**
     * 根据迷失层数应用效果
     */
    private static void applyLostEffect(Player player, int lostCount) {
        // 4层及以上：击退32格
        if (lostCount >= 4) {
            applyKnockback(player, 32.0);
            player.sendSystemMessage(Component.literal(
                "§c[迷失 " + lostCount + "/10] §f你被铁傀儡的威压击退了！"));
        }
        
        // 7层：击退 + 随机删除7件物品
        if (lostCount >= 7) {
            deleteRandomItems(player, 7);
            player.sendSystemMessage(Component.literal(
                "§4[迷失 " + lostCount + "/10] §f你的物品被铁傀儡的力量摧毁了！"));
        }
        
        // 10层：击退 + 传送至最近地牢 + 清除迷失
        if (lostCount >= 10) {
            applyKnockback(player, 32.0);
            teleportToNearestDungeon(player);
            clearLost(player);
            player.sendSystemMessage(Component.literal(
                "§4[迷失 MAX] §f你已被驱逐到地牢！"));
        }
    }
    
    /**
     * 击退玩家
     */
    private static void applyKnockback(Player player, double distance) {
        // 获取铁傀儡的方向
        var level = player.level();
        List<net.minecraft.world.entity.animal.IronGolem> nearbyGolems = level.getEntitiesOfClass(
            net.minecraft.world.entity.animal.IronGolem.class,
            player.getBoundingBox().inflate(10.0)
        );
        
        Vec3 knockbackDir;
        if (!nearbyGolems.isEmpty()) {
            var golem = nearbyGolems.get(0);
            knockbackDir = player.position().subtract(golem.position()).normalize();
        } else {
            // 如果没有找到铁傀儡，向随机方向击退
            double angle = Math.random() * 2 * Math.PI;
            knockbackDir = new Vec3(Math.cos(angle), 0, Math.sin(angle));
        }
        
        // 应用击退（setDeltaMovement会自动同步到客户端）
        player.setDeltaMovement(
            knockbackDir.x * distance * 0.5, 
            1.5, 
            knockbackDir.z * distance * 0.5
        );
    }
    
    /**
     * 随机删除玩家物品栏中的物品
     */
    private static void deleteRandomItems(Player player, int count) {
        var inventory = player.getInventory();
        var random = new Random();
        
        // 收集所有非空的物品槽位
        List<Integer> nonEmptySlots = new ArrayList<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (!inventory.getItem(i).isEmpty()) {
                nonEmptySlots.add(i);
            }
        }
        
        // 随机删除指定数量的物品
        int deleted = 0;
        while (deleted < count && !nonEmptySlots.isEmpty()) {
            int index = random.nextInt(nonEmptySlots.size());
            int slot = nonEmptySlots.remove(index);
            inventory.removeItem(slot, inventory.getItem(slot).getCount());
            deleted++;
        }
        
        EndshopJob.LOGGER.info("[铁傀儡驱逐] 删除了玩家 {} 的 {} 件物品", 
            player.getName().getString(), deleted);
    }
    
    /**
     * 传送玩家到最近的地牢（简化为传送到世界出生点）
     */
    private static void teleportToNearestDungeon(Player player) {
        Level level = player.level();
        
        // 简化：传送到世界出生点
        BlockPos spawnPoint = level.getSharedSpawnPos();
        
        // 找到地面
        while (level.getBlockState(spawnPoint).isAir() && spawnPoint.getY() > level.getMinBuildHeight()) {
            spawnPoint = spawnPoint.below();
        }
        spawnPoint = spawnPoint.above();
        
        player.teleportTo(spawnPoint.getX() + 0.5, spawnPoint.getY(), spawnPoint.getZ() + 0.5);
        
        EndshopJob.LOGGER.info("[铁傀儡驱逐] 玩家 {} 已被传送至地牢坐标：{}", 
            player.getName().getString(), spawnPoint);
    }
    
    /**
     * 玩家Tick事件 - 检查每日重置 + 村庄保护机制
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        
        if (player.level().isClientSide) {
            return;
        }
        
        // 检查是否需要重置迷失层数（新的一天）
        checkDailyReset(player);
    }
    
    /**
     * 服务器级Tick事件 - 检查村庄保护机制（每个服务器tick执行一次）
     */
    @SubscribeEvent
    public static void onServerLevelTick(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        // 只处理服务器级别
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        
        // 使用冷却控制扫描频率（每100 tick = 5秒）
        if (villageScanCooldown > 0) {
            villageScanCooldown--;
            return;
        }
        villageScanCooldown = VILLAGE_SCAN_INTERVAL;
        
        // 遍历所有在线玩家
        for (var player : level.players()) {
            checkVillageProtection(player);
        }
    }
    
    /**
     * 检查并重置每日迷失层数
     */
    private static void checkDailyReset(Player player) {
        long currentDay = player.level().getDayTime() / 24000L;
        var persistentData = player.getPersistentData();
        long lastDay = persistentData.getLong(LAST_DAY_TAG);
        
        // 如果是新的一天，重置迷失层数
        if (currentDay > lastDay && persistentData.getInt(LOST_TAG) > 0) {
            int oldCount = persistentData.getInt(LOST_TAG);
            persistentData.putInt(LOST_TAG, 0);
            persistentData.putLong(LAST_DAY_TAG, currentDay);
            
            player.sendSystemMessage(Component.literal(
                "§a[迷失] §f新的一天开始了，迷失效果已消退"));
            EndshopJob.LOGGER.info("[铁傀儡驱逐] 玩家 {} 的迷失效果因新的一天而重置（前一天：{}层）", 
                player.getName().getString(), oldCount);
        }
    }
    
    /**
     * 检查村庄保护机制
     */
    private static void checkVillageProtection(Player player) {
        var level = player.level();
        if (level.isClientSide) {
            return;
        }
        
        // 获取玩家等级（使用EnemyDataAttachment，因为玩家也有等级数据）
        int playerLevel = 1; // 默认值
        try {
            var playerData = com.endshop.job.data.EnemyDataAttachment.get(player);
            playerLevel = playerData.getLevel();
        } catch (Exception e) {
            // 如果获取失败，使用默认值1
        }
        
        // 搜索附近的村民
        List<Villager> nearbyVillagers = level.getEntitiesOfClass(
            Villager.class,
            player.getBoundingBox().inflate(VILLAGE_TRIGGER_DISTANCE)
        );
        
        if (nearbyVillagers.isEmpty()) {
            return; // 附近没有村民，不是村庄
        }
        
        // 计算村民平均等级
        double avgVillagerLevel = nearbyVillagers.stream()
            .mapToInt(v -> {
                try {
                    return com.endshop.job.data.EnemyDataAttachment.get(v).getLevel();
                } catch (Exception e) {
                    return 1;
                }
            })
            .average()
            .orElse(0);
        
        // 检查玩家等级是否≤村民平均等级
        if (playerLevel > avgVillagerLevel) {
            return; // 玩家等级更高，不触发保护
        }
        
        // 检查附近是否有铁傀儡
        List<net.minecraft.world.entity.animal.IronGolem> nearbyGolems = level.getEntitiesOfClass(
            net.minecraft.world.entity.animal.IronGolem.class,
            player.getBoundingBox().inflate(VILLAGE_TRIGGER_DISTANCE)
        );
        
        boolean hasGolem = nearbyGolems.stream()
            .anyMatch(g -> g.isAlive());
        
        if (hasGolem) {
            return; // 村庄有铁傀儡，不触发
        }
        
        // 检查是否已经为该玩家生成了保护铁傀儡
        if (player.getPersistentData().getBoolean(VILLAGE_SPAWN_TAG)) {
            return; // 已经生成过了
        }
        
        // 生成5词缀的Boss铁傀儡
        if (level instanceof ServerLevel serverLevel) {
            spawnBossGolem(player, serverLevel);
            player.getPersistentData().putBoolean(VILLAGE_SPAWN_TAG, true);
            
            player.sendSystemMessage(Component.literal(
                "§4[村庄保护] §f村民们的守护者已苏醒！"));
        }
    }
    
    /**
     * 生成Boss铁傀儡
     */
    private static void spawnBossGolem(Player player, ServerLevel level) {
        // 在玩家附近生成铁傀儡
        double spawnX = player.getX() + (Math.random() - 0.5) * 6;
        double spawnZ = player.getZ() + (Math.random() - 0.5) * 6;
        double spawnY = player.getY();
        
        // 找到地面
        BlockPos spawnPos = new BlockPos((int)spawnX, (int)spawnY, (int)spawnZ);
        while (level.getBlockState(spawnPos).isAir() && spawnPos.getY() > level.getMinBuildHeight()) {
            spawnPos = spawnPos.below();
        }
        spawnY = spawnPos.getY() + 1;
        
        // 创建铁傀儡
        var golem = EntityType.IRON_GOLEM.create(level);
        if (golem == null) {
            return;
        }
        
        golem.moveTo(spawnX, spawnY, spawnZ, 0, 0);
        
        // 标记为召唤物（村庄保护铁傀儡）
        golem.getPersistentData().putBoolean("endshopattribute:is_village_protector", true);
        
        // 应用Boss数据
        com.endshop.job.data.EnemyDataAttachment golemData = 
            com.endshop.job.data.EnemyDataAttachment.get(golem);
        golemData.initialize(50, 2); // 50级，Boss稀有度
        golemData.applyToEntity(golem);
        
        // 分配5个词缀
        var affixes = com.endshop.job.combat.enemy.EnemyAffixSystem.assignAffixes(golem, 2);
        for (int i = 0; i < Math.min(5, affixes.size()); i++) {
            golemData.addAffix(affixes.get(i).name());
        }
        
        // 设置为Boss名称
        golem.setCustomName(Component.literal("§4§l村庄守护者"));
        golem.setCustomNameVisible(true);
        
        // 锁定攻击玩家
        golem.setTarget(player);
        
        level.addFreshEntity(golem);
        
        EndshopJob.LOGGER.info("[铁傀儡驱逐] 村庄保护机制触发，生成Boss铁傀儡攻击玩家 {}", 
            player.getName().getString());
    }
}
