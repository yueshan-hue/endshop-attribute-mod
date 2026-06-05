package com.endshop.job.debug;

import com.endshop.job.combat.energy.SkillEnergyDataAttachment;
import com.endshop.job.combat.ultimate.UltimateEnergySystem;
import com.endshop.job.network.SyncSkillDataPacket;
import com.endshop.job.network.TacticalEnergySyncPacket;
import com.endshop.job.network.UltimateActivatePacket;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateHelper;
import com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateSkill;
import com.endshop.job.skill.ActiveSkill;
import com.endshop.job.skill.Skill;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.skill.SkillRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 大招（终结技）测试辅助类 — 供 {@link com.endshop.job.command.UltimateTestCommand} 调用。
 */
public final class UltimateTestHelper {

    public static final String ZHUANG_ULTIMATE_SKILL_ID = "zhuang_fangyi_ultimate";
    /** 与 OperatorControlHandler 默认装备槽一致 */
    public static final int ULTIMATE_SKILL_SLOT = 3;

    private UltimateTestHelper() {}

    public record CheckResult(String name, boolean passed, String detail) {}

    /**
     * 解锁庄方宜大招、装备到槽位 3、补满技力/终结能量并清除冷却。
     */
    public static void preparePlayer(ServerPlayer player) {
        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
        skillData.unlockSkill(ZHUANG_ULTIMATE_SKILL_ID);
        skillData.equipSkill(ZHUANG_ULTIMATE_SKILL_ID, ULTIMATE_SKILL_SLOT);
        skillData.setSkillCooldown(ZHUANG_ULTIMATE_SKILL_ID, 0);

        SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
        energyData.getTacticalEnergySystem().fillEnergy();
        energyData.getTacticalEnergySystem().fillUltimateEnergy();

        TacticalEnergySyncPacket.syncToPlayer(player);
        PacketDistributor.sendToPlayer(player, new SyncSkillDataPacket(
            new ArrayList<>(skillData.getUnlockedSkillsSet()),
            skillData.getSkillLevelsMap(),
            skillData.getEquippedSkillsMap(),
            new HashMap<>()
        ));
    }

    public static void printStatus(ServerPlayer player) {
        ZhuangFangyiUltimateData ultimate = ZhuangFangyiUltimateData.get(player);
        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
        SkillEnergyDataAttachment energy = SkillEnergyDataAttachment.get(player);

        player.sendSystemMessage(Component.literal("§6════ 大招状态 ════"));
        player.sendSystemMessage(Component.literal(
            "§e天理合真: §f" + (ultimate.isUltimateActive() ? "§a开启" : "§7关闭")
                + " §7| 剩余 §f" + String.format("%.1f", ultimate.getRemainingSeconds()) + "§7 秒"
        ));
        player.sendSystemMessage(Component.literal(
            "§e导电: §f" + ultimate.getConductionResource() + "§7/10"
                + " §7| 召唤干员ID: §f" + ultimate.getOperatorEntityId()
                + " §7| 外观ID: §f" + ultimate.getTransformedVisualId()
        ));

        var op = ultimate.getSummonedOperator(player);
        var visual = ultimate.getTransformedVisual(player);
        player.sendSystemMessage(Component.literal(
            "§e召唤干员: §f" + (op != null && op.isAlive() ? "§a存活" : "§c无")
                + " §7| 变身外观: §f" + (visual != null && visual.isAlive() ? "§a存活" : "§c无")
                + " §7| 接管: §f" + (com.endshop.job.operator.OperatorControlHandler.isControllingOperator(player) ? "§a是" : "§c否")
        ));

        String equipped = skillData.getEquippedSkill(ULTIMATE_SKILL_SLOT);
        player.sendSystemMessage(Component.literal(
            "§e槽位" + ULTIMATE_SKILL_SLOT + "技能: §f" + (equipped != null ? equipped : "§c未装备")
                + " §7| 冷却: §f" + (equipped != null ? skillData.getSkillCooldown(equipped) : 0) + "§7 秒"
        ));

        player.sendSystemMessage(Component.literal(
            "§e技力: §f" + String.format("%.2f", energy.getCurrentEnergy()) + "§7/3"
                + " §7| 终结能量: §f" + String.format("%.0f", energy.getUltimateEnergy()) + "§7/100"
                + " §7| 可放终结: §f" + (energy.isUltimateReady() ? "§a是" : "§c否")
        ));
    }

    /**
     * 走技能槽路径（等同小键盘4 / UseSkillPacket 槽位3，但跳过技力检查便于测试）。
     */
    public static List<CheckResult> activateViaSkill(ServerPlayer player) {
        List<CheckResult> results = new ArrayList<>();
        preparePlayer(player);

        Skill skill = SkillRegistry.getSkill(ZHUANG_ULTIMATE_SKILL_ID);
        if (!(skill instanceof ActiveSkill activeSkill)) {
            results.add(new CheckResult("技能注册", false, "未找到 " + ZHUANG_ULTIMATE_SKILL_ID));
            return results;
        }

        ZhuangFangyiUltimateData before = ZhuangFangyiUltimateData.get(player);
        if (before.isUltimateActive()) {
            before.deactivateUltimate(player);
        }

        ensureSummonedZhuangFangyiForTest(player);

        boolean ok = ZhuangFangyiUltimateHelper.beginTianliHezhen(player);
        results.add(new CheckResult("开启天理合真", ok, ok ? "已变身并接管" : "需先召唤庄方宜"));
        if (ok) {
            results.addAll(verifyZhuangUltimate(player, true));
        }
        return results;
    }

    private static void ensureSummonedZhuangFangyiForTest(ServerPlayer player) {
        if (ZhuangFangyiUltimateHelper.findSummonedZhuangFangyi(player) != null) {
            return;
        }
        var summoned = new com.endshop.job.entity.EndshopEntity(
            com.endshop.job.entity.EndshopEntityTypes.ZHUANG_FANGYI.get(),
            player.level()
        );
        summoned.setPos(player.getX() + 2, player.getY(), player.getZ());
        summoned.setOwner(player);
        player.level().addFreshEntity(summoned);
        player.sendSystemMessage(Component.literal("§7[测试] 已自动召唤庄方宜"));
    }

    /**
     * 模拟 {@link UltimateActivatePacket} 服务端处理。
     */
    public static List<CheckResult> activateViaPacket(ServerPlayer player, int ultimateType) {
        List<CheckResult> results = new ArrayList<>();
        preparePlayer(player);

        ZhuangFangyiUltimateData data = ZhuangFangyiUltimateData.get(player);
        if (data.isUltimateActive()) {
            data.deactivateUltimate(player);
        }

        if (ultimateType == 1) {
            SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
            if (!energyData.isUltimateReady()) {
                energyData.getTacticalEnergySystem().fillUltimateEnergy();
            }
            if (!energyData.consumeUltimateEnergy()) {
                results.add(new CheckResult("终结能量消耗", false, "能量不足"));
                return results;
            }
            ZhuangFangyiUltimateHelper.beginTianliHezhen(player);
            results.add(new CheckResult("数据包激活", true, "type=1 已生成 GeckoLib 变身实体"));
            results.addAll(verifyZhuangUltimate(player, true));
        } else {
            UltimateEnergySystem system = new UltimateEnergySystem();
            for (int i = 0; i < 50; i++) {
                system.onAttack();
            }
            boolean ok = system.useUltimate(player);
            results.add(new CheckResult(
                "通用终结技",
                ok,
                ok ? "UltimateEnergySystem.useUltimate 成功（本地满能量实例）"
                    : "失败：数据包内每次 new UltimateEnergySystem()，能量恒为 0，与游戏内按键路径相同"
            ));
            results.add(new CheckResult(
                "已知问题提示",
                !ok,
                "ModKeyMappings 发送 type=0；服务端需改为读取玩家 SkillEnergyDataAttachment 中的终结能量"
            ));
        }
        return results;
    }

    /**
     * 模拟客户端发送 UseSkillPacket（含技力消耗逻辑）。
     */
    public static List<CheckResult> activateViaUseSkillPacket(ServerPlayer player) {
        List<CheckResult> results = new ArrayList<>();
        preparePlayer(player);

        SkillDataAttachment.SkillData skillData = SkillDataAttachment.getSkillData(player);
        String skillId = skillData.getEquippedSkill(ULTIMATE_SKILL_SLOT);
        if (!ZHUANG_ULTIMATE_SKILL_ID.equals(skillId)) {
            results.add(new CheckResult("装备检查", false, "槽位 " + ULTIMATE_SKILL_SLOT + " 未装备庄方宜大招"));
            return results;
        }

        Skill skill = SkillRegistry.getSkill(skillId);
        if (!(skill instanceof ActiveSkill activeSkill)) {
            results.add(new CheckResult("技能类型", false, "不是 ActiveSkill"));
            return results;
        }

        SkillEnergyDataAttachment energyData = SkillEnergyDataAttachment.get(player);
        if (!energyData.isUltimateReady()) {
            results.add(new CheckResult(
                "终结能量",
                false,
                "需要 100，当前 " + (int) energyData.getUltimateEnergy()
            ));
            return results;
        }

        ZhuangFangyiUltimateData before = ZhuangFangyiUltimateData.get(player);
        if (before.isUltimateActive()) {
            before.deactivateUltimate(player);
        }

        if (!energyData.consumeUltimateEnergy()) {
            results.add(new CheckResult("终结能量消耗", false, "consumeUltimateEnergy 失败"));
            return results;
        }

        activeSkill.execute(player);
        skillData.setSkillCooldown(skillId, activeSkill.getCooldown());
        TacticalEnergySyncPacket.syncToPlayer(player);

        results.add(new CheckResult("终结能量消耗", true, "已消耗 100 终结能量，技力未扣除"));
        results.addAll(verifyZhuangUltimate(player, true));
        return results;
    }

    public static void stopUltimate(ServerPlayer player) {
        ZhuangFangyiUltimateData.get(player).deactivateUltimate(player);
        player.setInvisible(false);
        player.sendSystemMessage(Component.literal("§a[测试] 已强制结束天理合真"));
    }

    public static void setConduction(ServerPlayer player, int amount) {
        ZhuangFangyiUltimateData data = ZhuangFangyiUltimateData.get(player);
        data.addConduction(Math.max(0, amount - data.getConductionResource()));
        player.sendSystemMessage(Component.literal("§a[测试] 导电设为 §f" + data.getConductionResource()));
    }

    /**
     * 完整自检：准备 → 技能释放 → 校验 → 结束。
     */
    public static List<CheckResult> runFullSelfTest(ServerPlayer player) {
        List<CheckResult> results = new ArrayList<>();
        results.add(new CheckResult("阶段", true, "1/3 准备玩家数据"));
        preparePlayer(player);

        results.add(new CheckResult("阶段", true, "2/3 通过技能 execute 释放"));
        results.addAll(activateViaSkill(player));

        boolean allPass = results.stream().filter(r -> !"阶段".equals(r.name())).allMatch(CheckResult::passed);
        if (allPass) {
            results.add(new CheckResult("阶段", true, "3/3 强制结束大招"));
            stopUltimate(player);
            ZhuangFangyiUltimateData after = ZhuangFangyiUltimateData.get(player);
            results.add(new CheckResult(
                "结束状态",
                !after.isUltimateActive(),
                after.isUltimateActive() ? "仍为激活" : "已关闭"
            ));
        }
        return results;
    }

    private static List<CheckResult> verifyZhuangUltimate(ServerPlayer player, boolean expectOperatorEntity) {
        List<CheckResult> results = new ArrayList<>();
        ZhuangFangyiUltimateData data = ZhuangFangyiUltimateData.get(player);

        results.add(new CheckResult(
            "isUltimateActive",
            data.isUltimateActive(),
            data.isUltimateActive() ? "已激活" : "未激活"
        ));
        results.add(new CheckResult(
            "剩余时长",
            data.getRemainingDuration() > 0,
            "ticks=" + data.getRemainingDuration()
        ));

        if (expectOperatorEntity) {
            var operator = data.getSummonedOperator(player);
            var visual = data.getTransformedVisual(player);
            results.add(new CheckResult(
                "召唤干员保留",
                operator != null && operator.isAlive(),
                operator != null ? "id=" + operator.getId() : "未找到召唤干员"
            ));
            results.add(new CheckResult(
                "变身外观",
                visual != null && visual.isAlive(),
                visual != null ? "GeckoLib id=" + visual.getId() : "未生成外观"
            ));
            results.add(new CheckResult(
                "玩家接管",
                com.endshop.job.operator.OperatorControlHandler.isControllingOperator(player),
                "操控召唤干员而非镜头切到另召实体"
            ));
        }
        return results;
    }

    public static void printResults(ServerPlayer player, List<CheckResult> results) {
        int pass = 0;
        int fail = 0;
        for (CheckResult r : results) {
            if ("阶段".equals(r.name()) || "已知问题提示".equals(r.name())) {
                player.sendSystemMessage(Component.literal("§7• " + r.detail));
                continue;
            }
            if (r.passed()) {
                pass++;
                player.sendSystemMessage(Component.literal("§a✔ " + r.name() + " §7— " + r.detail));
            } else {
                fail++;
                player.sendSystemMessage(Component.literal("§c✘ " + r.name() + " §7— " + r.detail));
            }
        }
        player.sendSystemMessage(Component.literal(
            "§6════ 结果: §a" + pass + " 通过 §c" + fail + " 失败 §6════"
        ));
    }
}
