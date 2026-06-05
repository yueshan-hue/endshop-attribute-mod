package com.endshop.job.ai.goal;

import com.endshop.job.data.EnemyDataAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;
import java.util.List;

/**
 * 高傲中立生物目标 - 高等级中立生物会攻击靠近的低等级玩家
 */
public class ArrogantNeutralMobGoal extends Goal {
    
    private final Mob mob;
    private final double searchRadius;
    private final int levelThreshold; // 等级差阈值
    private Player currentTarget;
    private int searchCooldown;
    private int attackCooldown;
    
    public ArrogantNeutralMobGoal(Mob mob, double searchRadius, int levelThreshold) {
        this.mob = mob;
        this.searchRadius = searchRadius;
        this.levelThreshold = levelThreshold;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    
    @Override
    public boolean canUse() {
        // 搜索冷却
        if (searchCooldown > 0) {
            searchCooldown--;
            return false;
        }
        
        // 如果已经有目标,检查是否还有效
        if (currentTarget != null) {
            if (!currentTarget.isAlive()) {
                currentTarget = null;
                searchCooldown = 20;
                return false;
            }
            
            // 检查距离
            if (mob.distanceToSqr(currentTarget) > searchRadius * searchRadius * 2) {
                currentTarget = null;
                searchCooldown = 40;
                return false;
            }
            
            return true;
        }
        
        // 寻找新的目标(低等级玩家)
        currentTarget = findLowLevelPlayer();
        
        if (currentTarget != null) {
            return true;
        } else {
            searchCooldown = 60;
            return false;
        }
    }
    
    @Override
    public boolean canContinueToUse() {
        return currentTarget != null && 
               currentTarget.isAlive() && 
               mob.distanceToSqr(currentTarget) <= searchRadius * searchRadius * 2;
    }
    
    @Override
    public void start() {
        // 开始追击
    }
    
    @Override
    public void stop() {
        currentTarget = null;
        searchCooldown = 20;
    }
    
    @Override
    public void tick() {
        if (currentTarget == null) {
            return;
        }
        
        // 看向目标
        mob.getLookControl().setLookAt(currentTarget);
        
        // 移动到目标
        double distance = mob.distanceToSqr(currentTarget);
        
        if (distance > 2.0) {
            // 追击
            mob.getNavigation().moveTo(currentTarget, 1.0); // 全速追击
        } else {
            // 接近到攻击范围
            if (attackCooldown <= 0) {
                performAttack();
                attackCooldown = 20;
            }
        }
        
        // 减少攻击冷却
        if (attackCooldown > 0) {
            attackCooldown--;
        }
    }
    
    /**
     * 寻找低等级玩家
     */
    private Player findLowLevelPlayer() {
        var level = mob.level();
        if (level == null) return null;
        
        // 获取中立生物的等级
        EnemyDataAttachment mobData = EnemyDataAttachment.get(mob);
        int mobLevel = mobData.getLevel();
        
        // 搜索范围内的所有玩家
        List<Player> nearbyPlayers = level.getEntitiesOfClass(
            Player.class, 
            mob.getBoundingBox().inflate(searchRadius)
        );
        
        Player nearestTarget = null;
        double minDistance = Double.MAX_VALUE;
        
        for (Player player : nearbyPlayers) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                continue;
            }
            
            // 获取玩家等级
            int playerLevel = getPlayerLevel(player);
            
            // 检查等级差: 生物等级 - 玩家等级 >= 阈值
            int levelDiff = mobLevel - playerLevel;
            
            if (levelDiff >= levelThreshold) {
                double distance = mob.distanceToSqr(player);
                if (distance < minDistance) {
                    minDistance = distance;
                    nearestTarget = player;
                }
            }
        }
        
        return nearestTarget;
    }
    
    /**
     * 执行攻击
     */
    private void performAttack() {
        if (currentTarget == null || !currentTarget.isAlive()) {
            return;
        }
        
        // 获取攻击伤害（原版动物可能没有此属性）
        var attackDamageAttr = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (attackDamageAttr == null) {
            return; // 没有攻击属性的生物不执行攻击
        }
        
        // 造成伤害
        float damage = (float) attackDamageAttr.getValue();
        currentTarget.hurt(mob.damageSources().mobAttack(mob), damage);
        
        // 播放攻击动画
        mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
    }
    
    /**
     * 获取玩家等级
     */
    private int getPlayerLevel(Player player) {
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
            // 忽略错误
        }
        
        // 回退到经验等级
        return player.experienceLevel;
    }
}
