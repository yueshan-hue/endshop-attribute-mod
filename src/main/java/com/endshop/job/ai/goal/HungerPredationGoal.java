package com.endshop.job.ai.goal;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.HungerDataAttachment;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumSet;
import java.util.List;

/**
 * 饥饿捕食目标 - 让饥饿的僵尸、骷髅、猪灵攻击友方单位获取腐肉
 */
public class HungerPredationGoal extends Goal {
    
    private final Mob mob;
    private final double searchRadius;
    private final double speedModifier;
    private LivingEntity currentTarget;
    private int searchCooldown;
    private int attackCooldown;
    
    public HungerPredationGoal(Mob mob, double searchRadius, double speedModifier) {
        this.mob = mob;
        this.searchRadius = searchRadius;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }
    
    @Override
    public boolean canUse() {
        // 检查是否处于饥饿状态
        HungerDataAttachment hungerData = HungerDataAttachment.get(mob);
        if (!hungerData.isStarving()) {
            return false;
        }
        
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
        
        // 寻找新的猎物(友方单位)
        currentTarget = findFriendlyTarget();
        
        if (currentTarget != null) {
            return true;
        } else {
            searchCooldown = 60;
            return false;
        }
    }
    
    @Override
    public boolean canContinueToUse() {
        HungerDataAttachment hungerData = HungerDataAttachment.get(mob);
        return hungerData.isStarving() && 
               currentTarget != null && 
               currentTarget.isAlive() && 
               mob.distanceToSqr(currentTarget) <= searchRadius * searchRadius * 2;
    }
    
    @Override
    public void start() {
        // 开始追捕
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
            mob.getNavigation().moveTo(currentTarget, speedModifier);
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
     * 寻找友方单位作为猎物
     */
    private LivingEntity findFriendlyTarget() {
        var level = mob.level();
        if (level == null) return null;
        
        LivingEntity nearestTarget = null;
        double minDistance = Double.MAX_VALUE;
        
        // 搜索范围内的所有生物
        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(
            LivingEntity.class, 
            mob.getBoundingBox().inflate(searchRadius)
        );
        
        for (LivingEntity entity : nearbyEntities) {
            if (entity == mob || !entity.isAlive()) {
                continue;
            }
            
            // 只攻击友方单位(村民、铁傀儡、狼等)
            if (isFriendlyTarget(entity)) {
                double distance = mob.distanceToSqr(entity);
                if (distance < minDistance) {
                    minDistance = distance;
                    nearestTarget = entity;
                }
            }
        }
        
        return nearestTarget;
    }
    
    /**
     * 判断是否为友方单位
     */
    private boolean isFriendlyTarget(LivingEntity entity) {
        String entityId = entity.getType().getDescriptionId();
        
        // 友方单位列表
        return entityId.equals("entity.minecraft.villager") ||
               entityId.equals("entity.minecraft.iron_golem") ||
               entityId.equals("entity.minecraft.wolf") ||
               entityId.equals("entity.minecraft.cat") ||
               entityId.equals("entity.minecraft.parrot") ||
               entityId.equals("entity.minecraft.horse") ||
               entityId.equals("entity.minecraft.donkey") ||
               entityId.equals("entity.minecraft.mule") ||
               entityId.equals("entity.minecraft.llama") ||
               entityId.equals("entity.minecraft.trader_llama") ||
               entityId.equals("entity.minecraft.piglin") ||
               entityId.equals("entity.minecraft.piglin_brute");
    }
    
    /**
     * 执行攻击
     */
    private void performAttack() {
        if (currentTarget == null || !currentTarget.isAlive()) {
            return;
        }
        
        // 造成伤害
        float damage = (float) mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE).getValue();
        currentTarget.hurt(mob.damageSources().mobAttack(mob), damage);
        
        // 播放攻击动画
        mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        
        // 如果击杀了目标,掉落腐肉并食用
        if (currentTarget.getHealth() <= damage) {
            dropAndEatRottenFlesh();
        }
    }
    
    /**
     * 掉落并食用腐肉
     */
    private void dropAndEatRottenFlesh() {
        var level = mob.level();
        if (level == null || level.isClientSide) return;
        
        // 在目标位置生成腐肉
        var pos = currentTarget.blockPosition();
        var rottenFlesh = new ItemStack(Items.ROTTEN_FLESH, 1 + level.random.nextInt(3));
        
        var itemEntity = new net.minecraft.world.entity.item.ItemEntity(
            level,
            pos.getX() + 0.5,
            pos.getY(),
            pos.getZ() + 0.5,
            rottenFlesh
        );
        
        level.addFreshEntity(itemEntity);
        
        // 立即拾取并食用
        HungerDataAttachment hungerData = HungerDataAttachment.get(mob);
        hungerData.increaseSaturation(8); // 食用腐肉恢复8点饱食度
        
        EndshopJob.LOGGER.debug("[饥饿系统] {} 食用了腐肉,饱食度恢复到 {}", 
            mob.getName().getString(),
            hungerData.getSaturation());
    }
}
