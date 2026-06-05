package com.endshop.job.talent;

import com.endshop.job.EndshopJob;
import net.minecraft.world.entity.player.Player;

/**
 * 天赋抽象基类
 * 天赋分为：基础天赋（精英0解锁）和高阶天赋（精英2解锁）
 */
public abstract class Talent {

    protected final String id;
    protected final String name;
    protected final String description;
    /** 解锁所需精英阶段（0=默认解锁，2=精英2解锁）*/
    protected final int requiredElite;

    public Talent(String id, String name, String description, int requiredElite) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.requiredElite = requiredElite;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getRequiredElite() { return requiredElite; }

    /**
     * 天赋是否对给定精英阶段的干员生效
     */
    public boolean isActiveForElite(int eliteStage) {
        return eliteStage >= requiredElite;
    }

    /**
     * 在攻击目标后触发（如：双击天赋）
     * @param attacker 干员实体（可以是EndshopEntity）
     * @param target   被攻击实体
     * @param damage   伤害值
     * @return 修正后的伤害值
     */
    public double onAttack(net.minecraft.world.entity.LivingEntity attacker,
                           net.minecraft.world.entity.LivingEntity target,
                           double damage) {
        return damage;
    }

    /**
     * 在被攻击时触发（如：减伤天赋）
     */
    public double onDefend(net.minecraft.world.entity.LivingEntity defender,
                            net.minecraft.world.entity.LivingEntity attacker,
                            double damage) {
        return damage;
    }

    /**
     * 周期性被动效果（每20tick调用一次）
     * @param player 绑定的玩家
     */
    public void onTick(Player player) {}

    /**
     * 击杀时触发
     */
    public void onKill(net.minecraft.world.entity.LivingEntity attacker,
                       net.minecraft.world.entity.LivingEntity killed) {}
}
