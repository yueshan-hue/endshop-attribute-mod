package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * 将 JSON 中不完整的天赋数据补全至 9 层（tier 0~8，对应 UI 的 T1~T9）。
 */
public final class TalentTreeTierExpander {

    private static final int MAX_TIER = 8;

    private TalentTreeTierExpander() {}

    public static void expandToNineTiers(ExtendedTalentTree tree) {
        expandCombat(tree);
        expandForging(tree);
        expandAgility(tree);
        expandProfession(tree);
        expandWisdom(tree);
        expandMagic(tree);

        EndshopJob.LOGGER.info("[天赋树] 九层扩展完成，当前共 {} 个节点", tree.getTotalNodeCount());
    }

    private static void expandCombat(ExtendedTalentTree tree) {
        def(tree, "combat", 4, "rebirth", "涅槃重生", "残留生命后快速恢复", "combat_tier3_mastery");
        def(tree, "combat", 4, "absorb", "绝对减免", "全伤害减免提升", "combat_tier3_cooldown");
        def(tree, "combat", 5, "undying", "不死不灭", "致命伤后大幅恢复", "combat_tier4_rebirth");
        def(tree, "combat", 5, "ultimate_reduce", "终极减免", "控制与持续伤害抗性", "combat_tier4_absorb");
        def(tree, "combat", 6, "eternal", "永恒不死", "主动触发保命并免疫伤害", "combat_tier5_undying");
        def(tree, "combat", 6, "divine_reduce", "神级减免", "防御提升并叠加减伤", "combat_tier5_ultimate_reduce");
        def(tree, "combat", 7, "warlord", "战斗霸主", "突袭与连击伤害大幅提升", "combat_tier6_eternal");
        def(tree, "combat", 7, "bulwark", "铁壁战神", "护盾与反弹达到巅峰", "combat_tier6_divine_reduce");
        def(tree, "combat", 8, "apotheosis", "战斗封神", "战斗系终极天赋", "combat_tier7_warlord");
        def(tree, "combat", 8, "immortal", "不朽战魂", "战斗系终极天赋·守御", "combat_tier7_bulwark");
    }

    private static void expandForging(ExtendedTalentTree tree) {
        def(tree, "forging", 3, "rare_sense", "稀有矿石感应", "感知周围稀有矿石", "forging_tier2_durability");
        def(tree, "forging", 4, "precise_mine", "矿石精准采集", "采集效率大幅提升", "forging_tier3_rare_sense");
        def(tree, "forging", 5, "monopoly", "矿石垄断", "优先采集钻石级矿石", "forging_tier4_precise_mine");
        def(tree, "forging", 6, "control", "矿石掌控", "可生成顶级矿石", "forging_tier5_monopoly");
        def(tree, "forging", 7, "master_enchant", "神级附魔", "装备附魔概率与属性提升", "forging_tier6_control");
        def(tree, "forging", 8, "godforge", "锻造封神", "锻造系终极天赋", "forging_tier7_master_enchant");
    }

    private static void expandAgility(ExtendedTalentTree tree) {
        def(tree, "agility", 3, "rapid_sprint", "极速冲刺", "冲刺速度与持续时间提升", "agility_tier2_sprint");
        def(tree, "agility", 3, "counter_strike", "反击强化", "闪避反击伤害提升", "agility_tier2_learn_agility");
        def(tree, "agility", 4, "blink_dash", "瞬发冲刺", "冲刺无前摇且更快", "agility_tier3_rapid_sprint");
        def(tree, "agility", 4, "group_dodge", "群体闪避", "带动队友规避范围伤害", "agility_tier3_counter_strike");
        def(tree, "agility", 5, "blink", "瞬移冲刺", "短距离瞬移", "agility_tier4_blink_dash");
        def(tree, "agility", 5, "all_dodge", "全员闪避", "范围规避率大幅提升", "agility_tier4_group_dodge");
        def(tree, "agility", 6, "shadow_clone", "万影分身", "残影造成伤害", "agility_tier5_blink");
        def(tree, "agility", 7, "void_step", "虚空步", "闪避后瞬移", "agility_tier6_shadow_clone");
        def(tree, "agility", 8, "wind_god", "疾风封神", "敏捷系终极天赋", "agility_tier7_void_step");
    }

    private static void expandProfession(ExtendedTalentTree tree) {
        def(tree, "profession", 3, "skill_master", "技能精通", "职业技能效果与冷却提升", "profession_tier2_mastery");
        def(tree, "profession", 4, "skill_perfect", "技能圆满", "技能无前后摇", "profession_tier3_skill_master");
        def(tree, "profession", 5, "skill_god", "技能封神", "职业技能全面强化", "profession_tier4_skill_perfect");
        def(tree, "profession", 6, "skill_immortal", "技能不朽", "释放技能期间免疫伤害", "profession_tier5_skill_god");
        def(tree, "profession", 7, "ultimate_job", "专属终极", "职业专属终极技能", "profession_tier6_skill_immortal");
        def(tree, "profession", 8, "job_apotheosis", "职业封神", "职业系终极天赋", "profession_tier7_ultimate_job");
    }

    private static void expandWisdom(ExtendedTalentTree tree) {
        def(tree, "wisdom", 3, "spirit_crush", "精神压制", "降低敌人施法速度", "wisdom_tier2_crit");
        def(tree, "wisdom", 3, "fatal_crit", "致命暴击", "暴击伤害大幅提升", "wisdom_tier2_learn_wisdom");
        def(tree, "wisdom", 4, "spirit_break", "精神摧毁", "精神压制概率提升", "wisdom_tier3_spirit_crush");
        def(tree, "wisdom", 5, "chaos_crit", "混沌暴击", "高倍暴击概率提升", "wisdom_tier3_fatal_crit");
        def(tree, "wisdom", 6, "mind_kill", "精神湮灭", "对低精神力敌人毁灭打击", "wisdom_tier4_spirit_break");
        def(tree, "wisdom", 7, "omniscient", "全知", "暴击与技能刷新达到巅峰", "wisdom_tier5_chaos_crit");
        def(tree, "wisdom", 8, "wisdom_god", "智慧封神", "智慧系终极天赋", "wisdom_tier7_omniscient");
    }

    private static void expandMagic(ExtendedTalentTree tree) {
        def(tree, "magic", 4, "mana_surge", "魔力海啸", "魔力爆发效果提升", "magic_tier3_arcane");
        def(tree, "magic", 4, "spell_range", "全域魔法", "魔法范围与伤害提升", "magic_tier2_willpower");
        def(tree, "magic", 5, "mana_cataclysm", "魔力浩劫", "爆发期间反弹伤害", "magic_tier4_mana_surge");
        def(tree, "magic", 5, "spell_split", "魔法分裂", "范围魔法分裂命中", "magic_tier4_spell_range");
        def(tree, "magic", 6, "arcane_storm", "奥术风暴", "持续范围魔法伤害", "magic_tier5_mana_cataclysm");
        def(tree, "magic", 7, "absolute_pen", "绝对穿透", "无视大量魔法防御", "magic_tier5_spell_split");
        def(tree, "magic", 8, "arcane_god", "魔法封神", "魔法系终极天赋", "magic_tier6_arcane_storm");
    }

    private static void def(ExtendedTalentTree tree, String branch, int tier, String id,
                            String name, String desc, String prereqId) {
        ResourceLocation nodeId = rl(branch, branch + "_tier" + tier + "_" + id);
        if (tree.getNode(nodeId) != null) return;

        ResourceLocation prereq = rl(branch, prereqId);
        if (tree.getNode(prereq) == null) {
            EndshopJob.LOGGER.warn("[天赋树] 跳过 {}：前置 {} 不存在", nodeId, prereq);
            return;
        }

        TalentNode.TalentEffect effect = tierEffect(tier);
        tree.addNodeDirectly(new TalentNode(
            nodeId,
            branch,
            tier,
            Component.literal(name),
            desc,
            1,
            null,
            new ResourceLocation[]{prereq},
            effect,
            null,
            tier == 0
        ));
    }

    private static ResourceLocation rl(String branch, String id) {
        return ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, id);
    }

    private static TalentNode.TalentEffect tierEffect(int tier) {
        double value = 1.0 + tier * 0.5;
        return new TalentNode.TalentEffect(
            TalentNode.TalentEffect.EffectType.ATTRIBUTE_MODIFIER,
            value,
            tier >= 7 ? "crit_damage" : "attack_damage"
        );
    }

    public static int maxDisplayTier() {
        return MAX_TIER;
    }
}
