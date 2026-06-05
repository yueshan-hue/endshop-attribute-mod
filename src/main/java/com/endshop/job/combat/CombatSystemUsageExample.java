package com.endshop.job.combat;

/**
 * 战斗系统使用示例
 * 
 * 这个类展示了如何在EndshopEntity中集成连击和失衡系统
 */
public class CombatSystemUsageExample {
    
    /*
     * ==================== 在 EndshopEntity 中集成战斗系统 ====================
     * 
     * 1. 添加字段：
     *    private final CombatManager combatManager = new CombatManager();
     * 
     * 2. 在 tick() 方法中添加：
     *    @Override
     *    public void tick() {
     *        super.tick();
     *        
     *        // 更新战斗系统（只在服务端）
     *        if (!level().isClientSide()) {
     *            combatManager.tick(this, tickCount);
     *        }
     *    }
     * 
     * 3. 修改攻击方法：
     *    private void attack(LivingEntity target) {
     *        // 执行连击攻击
     *        boolean isHeavyAttack = combatManager.performAttack(this, target, tickCount);
     *        
     *        // 计算伤害
     *        float baseDamage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
     *        
     *        // 如果是重击，增加伤害
     *        if (isHeavyAttack) {
     *            baseDamage *= 2.0F; // 重击造成2倍伤害
     *            
     *            // 恢复技力
     *            skillEnergy += 10;
     *            if (skillEnergy > maxSkillEnergy) {
     *                skillEnergy = maxSkillEnergy;
     *            }
     *            
     *            System.out.println("§e§l重击！恢复10点技力");
     *        }
     *        
     *        // 应用目标的伤害倍率（失衡状态下受到伤害增加）
     *        if (target instanceof EndshopEntity endshopTarget) {
     *            baseDamage *= endshopTarget.getCombatManager().getDamageMultiplier();
     *        }
     *        
     *        // 造成伤害
     *        target.hurt(damageSources().mobAttack(this), baseDamage);
     *        
     *        // 播放攻击动画
     *        swing(InteractionHand.MAIN_HAND);
     *    }
     * 
     * 4. 在AI中检查目标是否失衡：
     *    private boolean canAttackTarget(LivingEntity target) {
     *        // 如果目标是EndshopEntity且处于失衡状态，可以优先攻击
     *        if (target instanceof EndshopEntity endshopTarget) {
     *            return !endshopTarget.getCombatManager().isTargetImbalanced();
     *        }
     *        return true;
     *    }
     * 
     * 5. 保存和加载NBT数据：
     *    @Override
     *    public void addAdditionalSaveData(CompoundTag tag) {
     *        super.addAdditionalSaveData(tag);
     *        combatManager.saveToNBT(tag);
     *    }
     *    
     *    @Override
     *    public void readAdditionalSaveData(CompoundTag tag) {
     *        super.readAdditionalSaveData(tag);
     *        combatManager.loadFromNBT(tag);
     *    }
     * 
     * ==================== 技能中累积失衡值 ====================
     * 
     * 在技能代码中，可以这样累积敌人的失衡值：
     * 
     *    // 对敌人造成伤害并累积失衡值
     *    entity.hurt(damageSources().playerAttack(player), damage);
     *    
     *    // 如果敌人是EndshopEntity，累积失衡值
     *    if (entity instanceof EndshopEntity endshopEntity) {
     *        endshopEntity.getCombatManager()
     *            .getImbalanceSystem()
     *            .addImbalance(entity, 15, entity.tickCount);
     *    }
     * 
     * ==================== 失衡状态效果 ====================
     * 
     * 当敌人处于失衡状态时：
     * - 无法移动和行动（需要在AI中检查）
     * - 受到的伤害增加50%（通过getDamageMultiplier()自动应用）
     * - 持续5秒（100tick）
     * - 结束后失衡值清零
     * 
     * 在短时间内多次触发失衡：
     * - 第一次：正常累积
     * - 第二次（30秒内）：累积效率降低50%
     * - 第三次（30秒内）：累积效率再降低50%（总计25%）
     * - 最低降至20%
     * - 随着时间推移逐渐恢复到100%
     * 
     * ==================== 连击系统 ====================
     * 
     * 连击规则：
     * - 最多4段连击
     * - 第4段为重击
     * - 超过3秒不攻击则重置连击
     * - 重击后重置连击计数
     * 
     * 重击效果：
     * - 造成2倍伤害
     * - 恢复10点技力
     * - 累积25点失衡值（普通攻击为10点）
     */
}
