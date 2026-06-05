package com.endshop.job.trust;

import com.endshop.job.EndshopJob;
import com.endshop.job.data.OperatorDataAttachment;
import com.endshop.job.data.OperatorDataAttachment.OperatorListData;
import com.endshop.job.data.OperatorDataAttachment.OperatorSaveData;
import com.endshop.job.operator.OperatorControlData;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 信赖系统事件处理器
 *
 * 信赖获取途径：
 * 1. 战斗击杀：附近干员每次击杀 +1 信赖
 * 2. 挂机驻留：玩家每 1200 tick（约1分钟）给附近干员 +1 信赖
 * 3. 道具喂食：通过专属信赖道具右键干员 +5 信赖（由物品类实现）
 *
 * 信赖分级奖励（在 getRewardForTrust 中查询）：
 * 50  → 攻击力 +5
 * 100 → 解锁专属台词
 * 150 → 防御力 +5
 * 200 → 最大生命值 +100，外观细节解锁
 */
@EventBusSubscriber(modid = EndshopJob.MODID)
public class TrustEventHandler {

    /** 每 1200 tick（1分钟）给附近出战干员 +1 信赖 */
    private static final int PASSIVE_TRUST_INTERVAL = 1200;

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        // 每 PASSIVE_TRUST_INTERVAL tick 增加信赖
        if (player.tickCount % PASSIVE_TRUST_INTERVAL == 0) {
            addTrustToTeam(player, 1, "驻留");
        }
    }

    @SubscribeEvent
    public static void onMobDeath(LivingDeathEvent event) {
        // 如果是怪物被杀死，给附近玩家的干员加信赖
        if (!(event.getEntity() instanceof net.minecraft.world.entity.monster.Monster)) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;

        OperatorControlData control = OperatorControlData.get(player);
        if (control.isControllingOperator()) {
            OperatorSaveData opData = OperatorDataAttachment.getOperatorData(player)
                .getOperator(control.getControlledOperatorId());
            if (opData != null) {
                int oldTrust = opData.trust;
                opData.addTrust(1);
                checkTrustMilestones(player, control.getControlledOperatorId(), oldTrust, opData.trust);
            }
            return;
        }

        addTrustToTeam(player, 1, "战斗");
    }

    /**
     * 给玩家出战编队中所有干员增加信赖值
     */
    public static void addTrustToTeam(Player player, int amount, String source) {
        OperatorListData data = OperatorDataAttachment.getOperatorData(player);
        for (String opId : data.getActiveTeam()) {
            if (opId == null || opId.isEmpty()) continue;
            OperatorSaveData opData = data.getOperator(opId);
            if (opData == null) continue;

            int oldTrust = opData.trust;
            opData.addTrust(amount);

            // 检查是否跨越了奖励节点
            checkTrustMilestones(player, opId, oldTrust, opData.trust);
        }
    }

    /**
     * 检查信赖值里程碑奖励
     */
    private static void checkTrustMilestones(Player player, String opId, int oldTrust, int newTrust) {
        int[] milestones = {50, 100, 150, 200};
        for (int milestone : milestones) {
            if (oldTrust < milestone && newTrust >= milestone) {
                onTrustMilestone(player, opId, milestone);
            }
        }
    }

    private static void onTrustMilestone(Player player, String opId, int milestone) {
        EndshopJob.LOGGER.info("[信赖] 玩家 {} 干员 {} 信赖达到 {}",
                player.getName().getString(), opId, milestone);
        switch (milestone) {
            case 50 ->
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§6[信赖] §f干员 §e" + opId + " §f信赖达到50，攻击力小幅提升！"));
            case 100 ->
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§6[信赖] §f干员 §e" + opId + " §f信赖达到100，解锁专属互动台词！"));
            case 150 ->
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§6[信赖] §f干员 §e" + opId + " §f信赖达到150，防御力小幅提升！"));
            case 200 ->
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§d[信赖MAX] §f干员 §e" + opId + " §f信任达到满值！最大生命值提升！"));
        }
    }

    /**
     * 获取指定信赖值对应的属性加成（供属性计算调用）
     * @return {攻击加成, 防御加成, 生命加成}
     */
    public static float[] getTrustBonuses(int trust) {
        float attackBonus = 0;
        float defenseBonus = 0;
        float healthBonus = 0;
        if (trust >= 50) attackBonus += 5;
        if (trust >= 100) attackBonus += 5;
        if (trust >= 150) defenseBonus += 5;
        if (trust >= 200) {
            healthBonus += 100;
            defenseBonus += 5;
        }
        return new float[]{attackBonus, defenseBonus, healthBonus};
    }
}
