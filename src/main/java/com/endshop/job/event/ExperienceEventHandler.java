package com.endshop.job.event;

import com.endshop.job.EndshopJob;
import com.endshop.job.config.ModConfig;
import com.endshop.job.data.ExperienceDataAttachment;
import com.endshop.job.talent.extended.PlayerTalentData;
import com.endshop.job.talent.extended.TalentAttachments;
import com.endshop.job.operator.OperatorControlData;
import com.endshop.job.operator.OperatorControlledCombat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * 经验值事件处理器 - 处理获得经验值的事件
 */
@EventBusSubscriber(modid = "endshopattribute")
public class ExperienceEventHandler {
    
    /**
     * 实体死亡事件 - 击杀敌人获得经验值
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity 
                ? (LivingEntity) event.getSource().getEntity() : null;
        
        // 如果攻击者是玩家，给予经验值
        if (attacker instanceof Player player && target != player) {
            OperatorControlData controlData = OperatorControlData.get(player);
            if (controlData.isControllingOperator()) {
                OperatorControlledCombat.grantKillRewards(
                    (net.minecraft.server.level.ServerPlayer) player,
                    controlData.getControlledOperatorId(),
                    target
                );
                return;
            }

            // 检查等级差限制
            int playerLevel = ExperienceDataAttachment.getLevel(player);
            int monsterLevel = getMonsterLevel(target);
            
            // 如果玩家等级超过怪物3级以上,不给予经验
            if (playerLevel > monsterLevel + 3) {
                EndshopJob.LOGGER.debug("[经验系统] 玩家 {} (等级 {}) 击杀 {} (等级 {}), 等级差过大,不给予经验", 
                    player.getName().getString(), playerLevel,
                    target.getName().getString(), monsterLevel);
                return;
            }
            
            // 根据目标类型计算经验值
            int xpAmount = calculateXP(target);
            
            if (xpAmount > 0) {
                boolean leveledUp = ExperienceDataAttachment.addExperience(player, xpAmount);
                
                if (leveledUp) {
                    // 播放升级特效
                    playLevelUpEffect(player);

                    // 升级奖励天赋点（借鉴 M&S PlayerPointsType.TALENTS）
                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                        PlayerTalentData talentData = TalentAttachments.getPlayerTalentData(serverPlayer);
                        talentData.setPlayer(serverPlayer);
                        talentData.addPoints(PlayerTalentData.TALENT_POINTS_PER_LEVEL);
                        serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            "§b获得 " + PlayerTalentData.TALENT_POINTS_PER_LEVEL + " 点天赋点！"));
                    }
                    
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                            "§6§l✨ 升级！当前等级: " + ExperienceDataAttachment.getLevel(player)));
                }
            }
        }
        
        // 食物链系统：敌对生物击杀中立生物获得经验值
        if (attacker != null && target != attacker) {
            com.endshop.job.combat.foodchain.FoodChainManager.onKill(attacker, target);
        }
    }
    
    /**
     * 实体掉落事件 - 控制侵蚀核心的掉落物
     */
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        
        // 检查是否是侵蚀核心
        if (entity.getType().getDescriptionId().equals("entity.endshopattribute.erosion_core")) {
            if (!ModConfig.ENABLE_EROSION_CORE_DROP.get()) {
                // 配置关闭时，取消所有掉落物
                event.getDrops().clear();
                return;
            }
            
            // 清除默认掉落物
            event.getDrops().clear();
            
            // 添加自定义掉落物
            try {
                String itemId = ModConfig.EROSION_CORE_MAIN_DROP.get();
                int minCount = ModConfig.EROSION_CORE_MAIN_DROP_MIN.get();
                int maxCount = ModConfig.EROSION_CORE_MAIN_DROP_MAX.get();
                
                // 解析物品ID
                net.minecraft.resources.ResourceLocation itemLocation = 
                        net.minecraft.resources.ResourceLocation.parse(itemId);
                
                // 获取物品
                java.util.Optional<net.minecraft.world.item.Item> itemOptional = 
                        net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(itemLocation);
                
                if (itemOptional.isPresent()) {
                    net.minecraft.world.item.Item item = itemOptional.get();
                    
                    // 随机生成数量
                    int count = minCount == maxCount ? minCount : 
                            entity.level().random.nextInt(maxCount - minCount + 1) + minCount;
                    
                    if (count > 0) {
                        // 创建掉落物实体
                        net.minecraft.world.entity.item.ItemEntity itemEntity = new net.minecraft.world.entity.item.ItemEntity(
                                entity.level(),
                                entity.getX(),
                                entity.getY(),
                                entity.getZ(),
                                new net.minecraft.world.item.ItemStack(item, count)
                        );
                        
                        // 添加到掉落列表
                        event.getDrops().add(itemEntity);
                    }
                } else {
                    // 物品ID无效，记录警告
                    EndshopJob.LOGGER.warn("无效的侵蚀核心掉落物ID: {}", itemId);
                }
            } catch (Exception e) {
                EndshopJob.LOGGER.error("处理侵蚀核心掉落物时出错: {}", e.getMessage());
            }
        }
    }
    
    /**
     * 获取怪物等级
     */
    private static int getMonsterLevel(LivingEntity entity) {
        // 尝试从敌人数据附件获取等级
        try {
            var enemyData = com.endshop.job.data.EnemyDataAttachment.get(entity);
            if (enemyData != null) {
                return enemyData.getLevel();
            }
        } catch (Exception e) {
            // 如果没有敌人数据附件,返回默认等级
        }
        
        // 默认等级为1
        return 1;
    }
    
    /**
     * 根据实体类型计算经验值
     */
    private static int calculateXP(LivingEntity target) {
        String entityType = target.getType().getDescriptionId();
        
        // 敌对生物基础经验值
        if (target.isInvertedHealAndHarm()) {
            return 20; // 敌对生物：20经验
        }
        
        // Boss级别生物
        if (target.getMaxHealth() > 100) {
            return 100; // Boss：100经验
        }
        
        // 普通生物
        return 10; // 普通生物：10经验
    }
    
    /**
     * 播放升级特效
     */
    private static void playLevelUpEffect(Player player) {
        Level level = player.level();
        
        // 播放音效
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP, 
            net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1.0f);
        
        // 生成粒子效果（客户端）
        if (level.isClientSide) {
            for (int i = 0; i < 30; i++) {
                double offsetX = (level.random.nextDouble() - 0.5) * 2;
                double offsetY = level.random.nextDouble() * 2;
                double offsetZ = (level.random.nextDouble() - 0.5) * 2;
                
                level.addParticle(net.minecraft.core.particles.ParticleTypes.ENCHANT,
                    player.getX() + offsetX, player.getY() + offsetY, player.getZ() + offsetZ,
                    0, 0.1, 0);
            }
        }
    }
}
