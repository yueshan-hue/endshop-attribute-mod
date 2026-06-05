package com.endshop.job.combat.execution;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.CombatManager;
import com.endshop.job.combat.ImbalanceSystem;
import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.data.CombatDataAttachment;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * 处决事件处理器 - 将 ExecutionSystem 接入事件驱动
 *
 * <p>职责：
 * <ol>
 *   <li>监听玩家攻击事件，检查是否触发处决条件</li>
 *   <li>在 EntityTickEvent 中更新处决冷却</li>
 *   <li>处决命中时恢复技能能量</li>
 * </ol>
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class ExecutionEventHandler {

    private static final float EXECUTION_DAMAGE_MULTIPLIER = 3.0f;
    private static final float SKILL_ENERGY_RESTORE = 15.0f;

    // =================== 注册 ===================

    public static void register() {
        NeoForge.EVENT_BUS.register(ExecutionEventHandler.class);
        EndshopJob.LOGGER.info("[处决系统] 事件处理器已注册");
    }

    // =================== 伤害事件 ===================

    /**
     * 玩家造成伤害时检查处决条件
     */
    @SubscribeEvent
    public static void onPlayerDealDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof Player attacker)) return;
        if (attacker.level().isClientSide()) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;

        // 获取攻击者的战斗数据
        CombatDataAttachment combatData = CombatDataAttachment.get(attacker);
        if (combatData == null) return;

        // 检查处决条件
        if (!canExecute(attacker, target, combatData)) return;

        // 执行处决
        execute(attacker, target, combatData, event.getNewDamage());
    }

    // =================== 处决逻辑 ===================

    /**
     * 客户端请求执行处决（由ExecutionPacket调用）
     */
    public static void tryExecute(Player player, int targetId, CombatDataAttachment combatData) {
        if (combatData.isExecutionOnCooldown()) return;

        // 查找目标实体
        net.minecraft.world.entity.Entity targetEntity = player.level().getEntity(targetId);
        if (!(targetEntity instanceof LivingEntity livingTarget)) return;

        // 检查处决条件
        if (!canExecute(player, livingTarget, combatData)) return;

        // 执行处决
        float baseDamage = (float) player.getAttributeValue(
            net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        execute(player, livingTarget, combatData, baseDamage);
    }

    /**
     * 检查是否可以执行处决
     */
    private static boolean canExecute(Player attacker, LivingEntity target, CombatDataAttachment combatData) {
        // 处决冷却中
        if (combatData.isExecutionOnCooldown()) return false;

        // 检查目标是否处于失衡状态
        ImbalanceSystem imbalance = CombatManager.getImbalanceSystem(target);
        if (imbalance == null || !imbalance.isImbalanced()) return false;

        // 不能是重击段（重击段另外处理）
        if (combatData.getComboSystem().isNextAttackHeavy()) return false;

        return true;
    }

    /**
     * 执行处决攻击
     */
    private static void execute(Player attacker, LivingEntity target, CombatDataAttachment combatData, float baseDamage) {
        float executionDamage = baseDamage * EXECUTION_DAMAGE_MULTIPLIER;

        // 覆盖伤害值为处决伤害
        // 注意：Pre事件中可以直接修改
        target.hurt(target.damageSources().playerAttack(attacker), executionDamage);

        // 设置处决冷却（3秒）
        combatData.setExecutionCooldown(60);

        // 恢复技能能量
        SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(attacker);
        if (energyData != null) {
            energyData.getTacticalEnergySystem().restoreSkillEnergy(SKILL_ENERGY_RESTORE / 100.0f);
        }

        // 添加终结能量
        combatData.addUltimateEnergy(30.0f);

        // 播放音效和粒子
        if (attacker.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.2f, 1.5f);
            serverLevel.sendParticles(ParticleTypes.CRIT,
                target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                20, 0.5, 0.5, 0.5, 0.1);
            serverLevel.sendParticles(ParticleTypes.ENCHANT,
                target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                15, 0.3, 0.5, 0.3, 0.05);
            serverLevel.sendParticles(ParticleTypes.SOUL,
                target.getX(), target.getY() + target.getBbHeight() * 0.3, target.getZ(),
                10, 0.3, 0.3, 0.3, 0.02);
        }

        // 发送处决提示
        attacker.sendSystemMessage(
            Component.literal("\u00a7c\u00a7l\u2726 \u5904\u51b3\uff01\u00a7r \u9020\u6210 \u00a7e"
                + String.format("%.1f", executionDamage) + "\u00a7r \u70b9\u4f24\u5bb3")
        );

        EndshopJob.LOGGER.debug("[处决系统] {} 对 {} 执行处决，造成 {} 点伤害",
            attacker.getName().getString(), target.getName().getString(), executionDamage);
    }
}
