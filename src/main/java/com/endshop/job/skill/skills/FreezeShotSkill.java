package com.endshop.job.skill.skills;

import com.endshop.job.entity.EndshopEntityTypes;
import com.endshop.job.entity.FreezeProjectileEntity;
import com.endshop.job.skill.ActiveSkill;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/**
 * 远程攻击技能 - 冻结射击
 * 发射冻结弹投射物，击中目标时造成冰冻伤害和减速效果
 */
public class FreezeShotSkill extends ActiveSkill {
    
    public FreezeShotSkill() {
        super("freeze_shot", "Freeze Shot", "Shoot a freeze projectile that deals ice damage and slows enemies", 10, 8, "freeze_shot");
    }
    
    @Override
    public void execute(Player player) {
        if (player == null) return;
        
        var level = player.level();
        
        // 计算伤害（根据技能等级）
        float damage = 8.0f * getCurrentLevel();
        
        // 创建冻结弹实体
        FreezeProjectileEntity projectile = new FreezeProjectileEntity(
            EndshopEntityTypes.FREEZE_PROJECTILE.get(),
            player,
            level
        );
        
        // 设置初始位置（玩家眼睛位置）
        Vec3 eyePos = player.getEyePosition();
        projectile.setPos(eyePos.x, eyePos.y, eyePos.z);
        
        // 设置伤害
        projectile.setDamage(damage);
        
        // 计算射击方向（玩家朝向）
        Vec3 look = player.getLookAngle();
        double speed = 1.5; // 飞行速度
        
        // 设置初速度
        projectile.setDeltaMovement(
            look.x * speed,
            look.y * speed,
            look.z * speed
        );
        
        // 添加到世界
        level.addFreshEntity(projectile);
        
        // 发送消息给玩家
        player.sendSystemMessage(Component.literal("§b§l❄ 冻结射击 §7- 发射冻结弹造成 §c" + damage + "§7 点冰冻伤害"));
    }
    
    @Override
    public boolean isUnlocked() {
        return true;
    }
    
    @Override
    public ActiveSkill copy() {
        return new FreezeShotSkill();
    }
}
