package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.EnemyDataAttachment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 敌人特殊词缀事件处理器
 * 处理爆炸、剧毒、冰冻等特殊词缀效果
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class EnemyAffixEventHandler {
    
    /**
     * 实体死亡事件 - 处理爆炸词缀
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        
        // 获取敌人数据
        EnemyDataAttachment enemyData = EnemyDataAttachment.get(entity);
        
        // 检查是否有爆炸词缀
        if (enemyData.hasAffix("EXPLOSIVE")) {
            triggerExplosiveDeath(entity);
        }
        
        // 处理词缀掉落（只有真正死亡时才掉落）
        if (!entity.level().isClientSide) {
            com.endshop.job.combat.enemy.EnemyAffixLoot.handleAffixLoot(
                entity, enemyData.getAffixList()
            );
            
            // 记录词缀击杀统计
            recordAffixKillStats(entity, enemyData);
        }
    }
    
    /**
     * 记录词缀击杀统计
     */
    private static void recordAffixKillStats(LivingEntity entity, EnemyDataAttachment enemyData) {
        // 获取攻击者（玩家）
        if (entity.getLastHurtByMob() instanceof net.minecraft.world.entity.player.Player player) {
            var stats = com.endshop.job.combat.enemy.EnemyAffixStats.get(player);
            
            boolean isBoss = enemyData.getRarity() >= 2;
            
            // 发送掉落通知
            com.endshop.job.combat.enemy.EnemyAffixDropNotification.sendDropNotification(
                player, entity, enemyData.getAffixList()
            );
            
            // 记录每个词缀的击杀
            for (String affix : enemyData.getAffixList()) {
                stats.recordKill(affix, isBoss);
                
                // 检查并解锁成就
                int killCount = stats.getKillCount(affix);
                var achievement = com.endshop.job.combat.enemy.EnemyAffixAchievement.get(player);
                boolean unlocked = achievement.checkAndUnlock(player, affix, killCount);
                
                // 如果解锁了成就，发送特殊通知
                if (unlocked) {
                    // 成就通知已在checkAndUnlock中发送
                }
            }
            
            // 保存统计和成就
            stats.save(player);
        }
    }
    
    /**
     * 实体受伤事件 - 处理剧毒和冰冻词缀的攻击效果
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        
        LivingEntity target = event.getEntity();
        
        // 获取敌人数据
        EnemyDataAttachment attackerData = EnemyDataAttachment.get(attacker);
        EnemyDataAttachment targetData = EnemyDataAttachment.get(target);
        
        // 应用词缀弱点系统
        float weaknessMultiplier = com.endshop.job.combat.enemy.EnemyAffixWeakness.getWeaknessMultiplier(
            target, event.getSource()
        );
        
        if (weaknessMultiplier != 1.0f) {
            float originalDamage = event.getAmount();
            float adjustedDamage = originalDamage * weaknessMultiplier;
            event.setAmount(adjustedDamage);
            
            // 播放弱点克制音效
            com.endshop.job.combat.enemy.EnemyAffixSound.playWeaknessHitSound(target, weaknessMultiplier);
            
            EndshopJob.LOGGER.debug("[词缀弱点] 伤害调整: {} -> {} (倍率: {})", 
                originalDamage, adjustedDamage, weaknessMultiplier);
        }
        
        // 处理幻影词缀 - 30%概率闪避攻击
        if (targetData.hasAffix("PHANTOM")) {
            if (target.level().getRandom().nextFloat() < 0.3f) {
                // 取消伤害
                event.setAmount(0.0f);
                event.setCanceled(true);
                
                // 生成闪避粒子
                for (int i = 0; i < 15; i++) {
                    target.level().addParticle(
                        ParticleTypes.CLOUD,
                        target.getX() + (Math.random() - 0.5) * 1.0,
                        target.getY() + Math.random() * 2.0,
                        target.getZ() + (Math.random() - 0.5) * 1.0,
                        0.0,
                        0.1,
                        0.0
                    );
                }
                
                EndshopJob.LOGGER.debug("[敌人词缀] 幻影 {} 闪避了攻击！", target.getName().getString());
                return;
            }
        }
        
        // 处理剧毒词缀 - 攻击时给目标施加中毒
        if (attackerData.hasAffix("POISONOUS")) {
            applyPoisonOnAttack(attacker, target);
        }
        
        // 处理冰冻词缀 - 攻击时给目标施加减速
        if (attackerData.hasAffix("FREEZING")) {
            applyFreezingOnAttack(attacker, target);
        }
        
        // 处理地狱火词缀 - 攻击时附加火焰伤害
        if (attackerData.hasAffix("INFERNO")) {
            applyInfernoOnAttack(attacker, target);
        }
        
        // 处理风暴词缀 - 攻击时触发闪电链
        if (attackerData.hasAffix("STORM")) {
            applyStormOnAttack(attacker, target);
        }
        
        // 处理炼狱风暴组合 - 同时触发火焰和闪电，造成范围伤害
        if (attacker.getPersistentData().getBoolean("HasInfernalStormCombo")) {
            applyInfernalStormCombo(attacker, target);
        }
        
        // 处理虚空词缀 - 攻击无视护甲
        if (attackerData.hasAffix("VOID")) {
            applyVoidOnAttack(event, target);
        }
        
        // 处理诅咒词缀 - 降低玩家属性
        if (attackerData.hasAffix("CURSED")) {
            applyCurseOnAttack(attacker, target);
        }
        
        // 处理反射词缀 - 反弹伤害
        if (targetData.hasAffix("REFLECTOR")) {
            reflectDamage(event, attacker, target);
        }
    }
    
    /**
     * 实体Tick事件 - 处理冰冻词缀的粒子效果和瞬移者
     * TODO: NeoForge 1.21+ 中 EntityTickEvent 已被废弃，需要迁移到具体的子类事件
     */
    // @SubscribeEvent
    // public static void onEntityTick(EntityTickEvent.Post event) {
    //     if (!(event.getEntity() instanceof LivingEntity entity)) {
    //         return;
    //     }
    //     
    //     if (entity.level().isClientSide) {
    //         return;
    //     }
    //     
    //     // 获取敌人数据
    //     EnemyDataAttachment enemyData = EnemyDataAttachment.get(entity);
    //     
    //     // 处理冰冻词缀的粒子效果
    //     if (enemyData.hasAffix("FREEZING")) {
    //         spawnFreezingParticles(entity);
    //     }
    //     
    //     // 处理瞬移者词缀 - 每5秒随机瞬移一次
    //     if (enemyData.hasAffix("TELEPORTER")) {
    //         handleTeleporter(entity);
    //     }
    //     
    //     // 处理时空扭曲词缀 - 周期性时间停止
    //     if (enemyData.hasAffix("TIMEWARP")) {
    //         handleTimeWarp(entity);
    //     }
    //     
    //     // 处理召唤师词缀 - 低血量时召唤小怪
    //     if (enemyData.hasAffix("SUMMONER")) {
    //         handleSummoner(entity);
    //     }
    // }
    
    /**
     * 触发爆炸死亡效果
     */
    private static void triggerExplosiveDeath(LivingEntity entity) {
        if (entity.level().isClientSide) {
            return;
        }
        
        // 在实体位置创建爆炸
        float explosionPower = 3.0f; // 爆炸威力（相当于苦力怕）
        
        // 使用Level.explode的简化版本
        entity.level().explode(
            null,
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            explosionPower,
            Level.ExplosionInteraction.MOB
        );
        
        EndshopJob.LOGGER.debug("[敌人词缀] 触发爆炸词缀，威力: {}", explosionPower);
    }
    
    /**
     * 攻击时应用剧毒效果
     */
    private static void applyPoisonOnAttack(LivingEntity attacker, LivingEntity target) {
        if (target.level().isClientSide) {
            return;
        }
        
        // 给目标施加中毒效果（5秒）
        target.addEffect(new MobEffectInstance(
            MobEffects.POISON,
            100,  // 5秒
            1,    // 等级2
            false,
            true
        ));
        
        // 生成绿色粒子效果
        for (int i = 0; i < 10; i++) {
            target.level().addParticle(
                ParticleTypes.HAPPY_VILLAGER,
                target.getX() + (Math.random() - 0.5) * 1.0,
                target.getY() + Math.random() * 2.0,
                target.getZ() + (Math.random() - 0.5) * 1.0,
                0.0,
                0.1,
                0.0
            );
        }
    }
    
    /**
     * 攻击时应用冰冻效果
     */
    private static void applyFreezingOnAttack(LivingEntity attacker, LivingEntity target) {
        if (target.level().isClientSide) {
            return;
        }
        
        // 给目标施加缓慢效果（3秒）
        target.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            60,   // 3秒
            1,    // 等级2
            false,
            true
        ));
        
        // 生成冰霜粒子效果
        for (int i = 0; i < 15; i++) {
            target.level().addParticle(
                ParticleTypes.SNOWFLAKE,
                target.getX() + (Math.random() - 0.5) * 1.0,
                target.getY() + Math.random() * 2.0,
                target.getZ() + (Math.random() - 0.5) * 1.0,
                0.0,
                0.05,
                0.0
            );
        }
    }
    
    /**
     * 生成冰冻粒子效果
     */
    private static void spawnFreezingParticles(LivingEntity entity) {
        if (entity.tickCount % 10 != 0) {
            return; // 每10tick生成一次粒子
        }
        
        // 在实体周围生成冰霜粒子
        for (int i = 0; i < 5; i++) {
            entity.level().addParticle(
                ParticleTypes.SNOWFLAKE,
                entity.getX() + (Math.random() - 0.5) * 1.5,
                entity.getY() + Math.random() * 2.5,
                entity.getZ() + (Math.random() - 0.5) * 1.5,
                (Math.random() - 0.5) * 0.1,
                Math.random() * 0.1,
                (Math.random() - 0.5) * 0.1
            );
        }
    }
    
    /**
     * 地狱火词缀 - 攻击时附加火焰伤害
     */
    private static void applyInfernoOnAttack(LivingEntity attacker, LivingEntity target) {
        if (target.level().isClientSide) {
            return;
        }
        
        // 给目标施加着火效果（3秒 = 60 tick）
        target.setRemainingFireTicks(60);
        
        // 生成火焰粒子
        for (int i = 0; i < 15; i++) {
            target.level().addParticle(
                ParticleTypes.FLAME,
                target.getX() + (Math.random() - 0.5) * 1.0,
                target.getY() + Math.random() * 2.0,
                target.getZ() + (Math.random() - 0.5) * 1.0,
                0.0,
                0.1,
                0.0
            );
        }
    }
    
    /**
     * 风暴词缀 - 攻击时触发闪电链
     */
    private static void applyStormOnAttack(LivingEntity attacker, LivingEntity target) {
        if (target.level().isClientSide) {
            return;
        }
        
        // 召唤闪电劈向目标
        var lightning = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(target.level());
        if (lightning != null) {
            lightning.moveTo(target.getX(), target.getY(), target.getZ());
            target.level().addFreshEntity(lightning);
        }
        
        // 生成闪电粒子
        for (int i = 0; i < 20; i++) {
            target.level().addParticle(
                ParticleTypes.ELECTRIC_SPARK,
                target.getX() + (Math.random() - 0.5) * 2.0,
                target.getY() + Math.random() * 3.0,
                target.getZ() + (Math.random() - 0.5) * 2.0,
                0.0,
                0.2,
                0.0
            );
        }
    }
    
    /**
     * 虚空词缀 - 攻击无视护甲
     */
    private static void applyVoidOnAttack(LivingIncomingDamageEvent event, LivingEntity target) {
        // 增加50%的伤害（绕过护甲）
        float originalDamage = event.getAmount();
        event.setAmount(originalDamage * 1.5f);
        
        // 生成紫色粒子
        for (int i = 0; i < 10; i++) {
            target.level().addParticle(
                ParticleTypes.PORTAL,
                target.getX() + (Math.random() - 0.5) * 1.0,
                target.getY() + Math.random() * 2.0,
                target.getZ() + (Math.random() - 0.5) * 1.0,
                0.0,
                0.05,
                0.0
            );
        }
    }
    
    /**
     * 诅咒词缀 - 降低玩家属性
     */
    private static void applyCurseOnAttack(LivingEntity attacker, LivingEntity target) {
        if (target.level().isClientSide || !(target instanceof net.minecraft.world.entity.player.Player player)) {
            return;
        }
        
        // 给玩家施加虚弱和缓慢效果（10秒）
        player.addEffect(new MobEffectInstance(
            MobEffects.WEAKNESS,
            200,  // 10秒
            1,    // 等级2
            false,
            true
        ));
        
        player.addEffect(new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN,
            200,
            0,    // 等级1
            false,
            true
        ));
        
        // 生成诅咒粒子
        for (int i = 0; i < 15; i++) {
            player.level().addParticle(
                ParticleTypes.SOUL,
                player.getX() + (Math.random() - 0.5) * 1.5,
                player.getY() + Math.random() * 2.5,
                player.getZ() + (Math.random() - 0.5) * 1.5,
                0.0,
                0.05,
                0.0
            );
        }
    }
    
    /**
     * 反射词缀 - 反弹50%伤害
     */
    private static void reflectDamage(LivingIncomingDamageEvent event, LivingEntity attacker, LivingEntity target) {
        if (attacker.level().isClientSide) {
            return;
        }
        
        // 反弹50%的伤害给攻击者
        float reflectedDamage = event.getAmount() * 0.5f;
        attacker.hurt(attacker.damageSources().magic(), reflectedDamage);
        
        // 生成白色粒子表示反射
        for (int i = 0; i < 10; i++) {
            target.level().addParticle(
                ParticleTypes.GLOW,
                target.getX() + (Math.random() - 0.5) * 1.0,
                target.getY() + Math.random() * 2.0,
                target.getZ() + (Math.random() - 0.5) * 1.0,
                0.0,
                0.1,
                0.0
            );
        }
    }
    
    /**
     * 瞬移者词缀 - 随机瞬移
     */
    private static void handleTeleporter(LivingEntity entity) {
        // 每100tick（5秒）瞬移一次
        if (entity.tickCount % 100 != 0) {
            return;
        }
        
        // 在周围10格范围内随机选择一个位置
        double range = 10.0;
        double newX = entity.getX() + (Math.random() - 0.5) * 2 * range;
        double newY = entity.getY();
        double newZ = entity.getZ() + (Math.random() - 0.5) * 2 * range;
        
        // 确保Y坐标在地面上
        var blockPos = new net.minecraft.core.BlockPos((int)newX, (int)newY, (int)newZ);
        while (!entity.level().getBlockState(blockPos).isAir() && blockPos.getY() > entity.level().getMinBuildHeight()) {
            blockPos = blockPos.above();
        }
        newY = blockPos.getY();
        
        // 执行瞬移
        entity.teleportTo(newX, newY, newZ);
        
        // 生成传送粒子效果
        for (int i = 0; i < 30; i++) {
            entity.level().addParticle(
                ParticleTypes.PORTAL,
                entity.getX() + (Math.random() - 0.5) * 2.0,
                entity.getY() + Math.random() * 2.5,
                entity.getZ() + (Math.random() - 0.5) * 2.0,
                (Math.random() - 0.5) * 0.5,
                Math.random() * 0.5,
                (Math.random() - 0.5) * 0.5
            );
        }
        
        EndshopJob.LOGGER.debug("[敌人词缀] 瞬移者 {} 瞬移到 ({}, {}, {})", 
            entity.getName().getString(), newX, newY, newZ);
    }
    
    /**
     * 时空扭曲词缀 - 周期性时间停止
     */
    private static void handleTimeWarp(LivingEntity entity) {
        // 每200tick（10秒）触发一次
        if (entity.tickCount % 200 != 0) {
            return;
        }
        
        // 获取周围10格内的所有玩家
        var nearbyPlayers = entity.level().getEntitiesOfClass(
            net.minecraft.world.entity.player.Player.class,
            entity.getBoundingBox().inflate(10.0)
        );
        
        for (var player : nearbyPlayers) {
            if (!player.isCreative() && !player.isSpectator()) {
                // 给玩家施加缓慢V效果（3秒）- 模拟时间停止
                player.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    60,   // 3秒
                    4,    // 等级V（几乎无法移动）
                    false,
                    true
                ));
                
                // 也给挖掘疲劳效果
                player.addEffect(new MobEffectInstance(
                    MobEffects.DIG_SLOWDOWN,
                    60,
                    4,
                    false,
                    true
                ));
                
                // 生成紫色扭曲粒子
                for (int i = 0; i < 20; i++) {
                    player.level().addParticle(
                        ParticleTypes.REVERSE_PORTAL,
                        player.getX() + (Math.random() - 0.5) * 2.0,
                        player.getY() + Math.random() * 2.5,
                        player.getZ() + (Math.random() - 0.5) * 2.0,
                        0.0,
                        0.1,
                        0.0
                    );
                }
            }
        }
        
        EndshopJob.LOGGER.debug("[敌人词缀] 时空扭曲 {} 影响了 {} 个玩家", 
            entity.getName().getString(), nearbyPlayers.size());
    }
    
    /**
     * 召唤师词缀 - 低血量时召唤小怪
     */
    private static void handleSummoner(LivingEntity entity) {
        // 只在生命值低于50%时触发
        if (entity.getHealth() > entity.getMaxHealth() * 0.5f) {
            return;
        }
        
        // 检查冷却时间 - 30分钟冷却（1800秒 = 36000 tick）
        var persistentData = entity.getPersistentData();
        int lastSummonTick = persistentData.getInt("endshopattribute:summoner_last_tick");
        int summonCooldown = 36000; // 30分钟冷却（36000 tick）
        
        // 如果还在冷却中，跳过
        if (entity.tickCount - lastSummonTick < summonCooldown) {
            return;
        }
        
        // 检查已召唤数量
        int summonedCount = persistentData.getInt("endshopattribute:summoner_count");
        int maxSummons = 3; // 最多召唤3次
        
        if (summonedCount >= maxSummons) {
            return; // 达到最大召唤次数
        }
        
        // 更新冷却时间和召唤计数
        persistentData.putInt("endshopattribute:summoner_last_tick", entity.tickCount);
        persistentData.putInt("endshopattribute:summoner_count", summonedCount + 1);
        
        // 30%概率召唤1个同种生物，70%概率召唤1个基础怪物
        boolean summonSameType = entity.level().random.nextFloat() < 0.3f;
        
        LivingEntity minion;
        if (summonSameType) {
            // 召唤同种生物
            minion = createSameTypeMinion(entity);
        } else {
            // 召唤基础怪物
            minion = createBasicMinion(entity);
        }
        
        if (minion != null) {
            // 在召唤师周围3格内随机位置生成
            double range = 3.0;
            double spawnX = entity.getX() + (Math.random() - 0.5) * 2 * range;
            double spawnZ = entity.getZ() + (Math.random() - 0.5) * 2 * range;
            double spawnY = entity.getY();
            
            // 找到地面位置
            var blockPos = new net.minecraft.core.BlockPos((int)spawnX, (int)spawnY, (int)spawnZ);
            while (!entity.level().getBlockState(blockPos).isAir() && blockPos.getY() > entity.level().getMinBuildHeight()) {
                blockPos = blockPos.above();
            }
            spawnY = blockPos.getY();
            
            minion.moveTo(spawnX, spawnY, spawnZ, entity.getYRot(), entity.getXRot());
            
            // 设置小怪为敌对状态
            if (minion instanceof net.minecraft.world.entity.Mob mob) {
                mob.setTarget(entity.getLastHurtByMob());
            }
            
            entity.level().addFreshEntity(minion);
            
            // 生成召唤粒子
            for (int j = 0; j < 20; j++) {
                entity.level().addParticle(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    spawnX + (Math.random() - 0.5) * 1.5,
                    spawnY + Math.random() * 2.0,
                    spawnZ + (Math.random() - 0.5) * 1.5,
                    (Math.random() - 0.5) * 0.2,
                    0.15,
                    (Math.random() - 0.5) * 0.2
                );
            }
            
            EndshopJob.LOGGER.debug("[敌人词缀] 召唤师 {} 召唤了 {} (第{}次召唤)", 
                entity.getName().getString(), 
                summonSameType ? "同种生物" : "基础怪物",
                summonedCount + 1);
        }
    }
    
    /**
     * 创建同种生物（30%概率）
     */
    private static LivingEntity createSameTypeMinion(LivingEntity summoner) {
        // 直接复制原实体类型
        net.minecraft.world.entity.Entity entityBase = summoner.getType().create(summoner.level());
        if (!(entityBase instanceof LivingEntity minion)) {
            return null;
        }
        
        // 标记为召唤物
        var persistentData = minion.getPersistentData();
        persistentData.putBoolean("endshopattribute:is_summoned", true);
        persistentData.putBoolean("endshopattribute:summoner_clone", true); // 标记为召唤克隆体
        
        // 获取召唤师的等级数据并应用到小怪
        com.endshop.job.data.EnemyDataAttachment summonerData = 
            com.endshop.job.data.EnemyDataAttachment.get(summoner);
        
        com.endshop.job.data.EnemyDataAttachment data = 
            com.endshop.job.data.EnemyDataAttachment.get(minion);
        // 召唤同种生物：等级=召唤师等级-5（最低1级），稀有度=1（精英）
        int minionLevel = Math.max(1, summonerData.getLevel() - 5);
        data.initialize(minionLevel, 1); // 精英品质
        data.applyToEntity(minion);
        
        // 为召唤的同种生物添加装备
        equipMinion(minion, summonerData.getLevel());
        
        return minion;
    }
    
    /**
     * 为小怪添加装备
     */
    private static void equipMinion(LivingEntity minion, int summonerLevel) {
        if (!(minion instanceof net.minecraft.world.entity.Mob mob)) {
            return;
        }
        
        // 根据召唤师等级决定装备品质
        // 等级越高，装备越好
        int equipQuality = Math.min(3, summonerLevel / 20); // 0=铁装, 1=钻石装, 2=下界合金
        
        // 随机决定装备类型
        float equipRoll = minion.level().random.nextFloat();
        
        if (equipRoll < 0.5f) {
            // 50%概率：只装备头盔
            equipHelmet(mob, equipQuality);
        } else if (equipRoll < 0.8f) {
            // 30%概率：装备胸甲
            equipChestplate(mob, equipQuality);
        } else {
            // 20%概率：装备全身套
            equipHelmet(mob, equipQuality);
            equipChestplate(mob, equipQuality);
            equipLeggings(mob, equipQuality);
            equipBoots(mob, equipQuality);
        }
        
        // 30%概率装备武器
        if (minion.level().random.nextFloat() < 0.3f) {
            equipWeapon(mob, equipQuality);
        }
    }
    
    /**
     * 装备头盔
     */
    private static void equipHelmet(net.minecraft.world.entity.Mob mob, int quality) {
        var item = switch (quality) {
            case 0 -> net.minecraft.world.item.Items.IRON_HELMET;
            case 1 -> net.minecraft.world.item.Items.DIAMOND_HELMET;
            default -> net.minecraft.world.item.Items.NETHERITE_HELMET;
        };
        mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(item));
    }
    
    /**
     * 装备胸甲
     */
    private static void equipChestplate(net.minecraft.world.entity.Mob mob, int quality) {
        var item = switch (quality) {
            case 0 -> net.minecraft.world.item.Items.IRON_CHESTPLATE;
            case 1 -> net.minecraft.world.item.Items.DIAMOND_CHESTPLATE;
            default -> net.minecraft.world.item.Items.NETHERITE_CHESTPLATE;
        };
        mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(item));
    }
    
    /**
     * 装备护腿
     */
    private static void equipLeggings(net.minecraft.world.entity.Mob mob, int quality) {
        var item = switch (quality) {
            case 0 -> net.minecraft.world.item.Items.IRON_LEGGINGS;
            case 1 -> net.minecraft.world.item.Items.DIAMOND_LEGGINGS;
            default -> net.minecraft.world.item.Items.NETHERITE_LEGGINGS;
        };
        mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new net.minecraft.world.item.ItemStack(item));
    }
    
    /**
     * 装备靴子
     */
    private static void equipBoots(net.minecraft.world.entity.Mob mob, int quality) {
        var item = switch (quality) {
            case 0 -> net.minecraft.world.item.Items.IRON_BOOTS;
            case 1 -> net.minecraft.world.item.Items.DIAMOND_BOOTS;
            default -> net.minecraft.world.item.Items.NETHERITE_BOOTS;
        };
        mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new net.minecraft.world.item.ItemStack(item));
    }
    
    /**
     * 装备武器
     */
    private static void equipWeapon(net.minecraft.world.entity.Mob mob, int quality) {
        var item = switch (quality) {
            case 0 -> net.minecraft.world.item.Items.IRON_SWORD;
            case 1 -> net.minecraft.world.item.Items.DIAMOND_SWORD;
            default -> net.minecraft.world.item.Items.NETHERITE_SWORD;
        };
        mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(item));
    }
    
    /**
     * 创建基础小怪（70%概率，防止无限连锁召唤）
     */
    private static LivingEntity createBasicMinion(LivingEntity summoner) {
        // 随机选择一种基础怪物作为小怪
        var entityType = switch (summoner.level().random.nextInt(4)) {
            case 0 -> net.minecraft.world.entity.EntityType.ZOMBIE;
            case 1 -> net.minecraft.world.entity.EntityType.SKELETON;
            case 2 -> net.minecraft.world.entity.EntityType.CREEPER;
            default -> net.minecraft.world.entity.EntityType.SPIDER;
        };
        
        net.minecraft.world.entity.Entity entityBase = entityType.create(summoner.level());
        if (!(entityBase instanceof LivingEntity minion)) {
            return null;
        }
        
        // 标记为召唤物
        var persistentData = minion.getPersistentData();
        persistentData.putBoolean("endshopattribute:is_summoned", true);
        
        // 获取召唤师等级用于装备
        com.endshop.job.data.EnemyDataAttachment summonerData = 
            com.endshop.job.data.EnemyDataAttachment.get(summoner);
        
        // 为小怪分配数据
        com.endshop.job.data.EnemyDataAttachment data = 
            com.endshop.job.data.EnemyDataAttachment.get(minion);
        // 基础小怪：等级=召唤师等级-10（最低1级），稀有度=1
        int minionLevel = Math.max(1, summonerData.getLevel() - 10);
        data.initialize(minionLevel, 1);
        data.applyToEntity(minion);
        
        // 为基础小怪也添加装备（装备品质较低）
        equipMinion(minion, summonerData.getLevel());
        
        return minion;
    }
    
    /**
     * 炼狱风暴组合效果 - 同时触发火焰和闪电，造成范围伤害
     */
    private static void applyInfernalStormCombo(LivingEntity attacker, LivingEntity target) {
        if (target.level().isClientSide) {
            return;
        }
        
        // 给目标施加着火效果
        target.setRemainingFireTicks(60);
        
        // 召唤闪电
        var lightning = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(target.level());
        if (lightning != null) {
            lightning.moveTo(target.getX(), target.getY(), target.getZ());
            target.level().addFreshEntity(lightning);
        }
        
        // 对周围5格内的所有实体造成范围伤害
        var nearbyEntities = target.level().getEntitiesOfClass(
            LivingEntity.class,
            target.getBoundingBox().inflate(5.0)
        );
        
        for (var nearby : nearbyEntities) {
            if (nearby != attacker && nearby != target) {
                // 造成3点魔法伤害
                nearby.hurt(attacker.damageSources().magic(), 3.0f);
                
                // 也有着火效果
                nearby.setRemainingFireTicks(40);
            }
        }
        
        // 生成华丽的粒子效果
        for (int i = 0; i < 30; i++) {
            target.level().addParticle(
                ParticleTypes.FLAME,
                target.getX() + (Math.random() - 0.5) * 3.0,
                target.getY() + Math.random() * 3.0,
                target.getZ() + (Math.random() - 0.5) * 3.0,
                0.0,
                0.2,
                0.0
            );
        }
        
        for (int i = 0; i < 20; i++) {
            target.level().addParticle(
                ParticleTypes.ELECTRIC_SPARK,
                target.getX() + (Math.random() - 0.5) * 3.0,
                target.getY() + Math.random() * 3.0,
                target.getZ() + (Math.random() - 0.5) * 3.0,
                0.0,
                0.3,
                0.0
            );
        }
        
        EndshopJob.LOGGER.debug("[词缀组合] 炼狱风暴触发了范围伤害！");
    }
}
