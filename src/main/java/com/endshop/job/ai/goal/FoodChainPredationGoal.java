package com.endshop.job.ai.goal;

import com.endshop.job.combat.foodchain.FoodChainManager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * 食物链捕食目标 - 让低等级敌对生物主动攻击高等级中立生物
 */
public class FoodChainPredationGoal extends Goal {
    
    private final Mob mob;
    private final double searchRadius;
    private final double speedModifier;
    private LivingEntity currentPrey;
    private int searchCooldown;
    private int attackCooldown;
    
    public FoodChainPredationGoal(Mob mob, double searchRadius, double speedModifier) {
        this.mob = mob;
        this.searchRadius = searchRadius;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    
    @Override
    public boolean canUse() {
        // 搜索冷却
        if (searchCooldown > 0) {
            searchCooldown--;
            return false;
        }
        
        // 如果已经有目标，检查是否还有效
        if (currentPrey != null) {
            if (!currentPrey.isAlive()) {
                currentPrey = null;
                searchCooldown = 20; // 1秒后重新搜索
                return false;
            }
            
            // 检查距离，如果太远则放弃
            if (mob.distanceToSqr(currentPrey) > searchRadius * searchRadius * 2) {
                currentPrey = null;
                searchCooldown = 40; // 2秒后重新搜索
                return false;
            }
            
            return true;
        }
        
        // 寻找新的猎物
        currentPrey = FoodChainManager.findPrey(mob, searchRadius);
        
        if (currentPrey != null) {
            return true;
        } else {
            searchCooldown = 60; // 3秒后重新搜索
            return false;
        }
    }
    
    @Override
    public boolean canContinueToUse() {
        return currentPrey != null && 
               currentPrey.isAlive() && 
               mob.distanceToSqr(currentPrey) <= searchRadius * searchRadius * 2;
    }
    
    @Override
    public void start() {
        // 开始追捕
    }
    
    @Override
    public void stop() {
        currentPrey = null;
        searchCooldown = 20;
    }
    
    @Override
    public void tick() {
        if (currentPrey == null) {
            return;
        }
        
        // 看向猎物
        mob.getLookControl().setLookAt(currentPrey);
        
        // 移动到猎物
        double distance = mob.distanceToSqr(currentPrey);
        
        if (distance > 2.0) {
            // 追击猎物
            mob.getNavigation().moveTo(currentPrey, speedModifier);
        } else {
            // 接近到攻击范围，执行攻击
            if (attackCooldown <= 0) {
                performAttack();
                attackCooldown = 20; // 1秒攻击间隔
            }
        }
        
        // 减少攻击冷却
        if (attackCooldown > 0) {
            attackCooldown--;
        }
    }
    
    /**
     * 执行攻击
     */
    private void performAttack() {
        if (currentPrey == null || !currentPrey.isAlive()) {
            return;
        }
        
        // 造成伤害
        float damage = (float) mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue();
        currentPrey.hurt(mob.damageSources().mobAttack(mob), damage);
        
        // 播放攻击动画
        mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
    }
}
