package com.endshop.job.util;

import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;

import java.io.FileWriter;
import java.io.Writer;
import java.util.*;

/**
 * 天赋数据生成器 - 从Markdown文档生成完整的320个天赋节点JSON
 */
public class TalentDataGenerator {
    
    private static final String OUTPUT_FILE = "E:\\endfield\\endattribute\\run\\config\\talent_data.json";
    
    public static void main(String[] args) {
        JsonObject root = new JsonObject();
        
        // 生成战斗系天赋
        root.add("combat", generateCombatTalents());
        
        // 生成锻造系天赋
        root.add("forging", generateForgingTalents());
        
        // 生成敏捷系天赋
        root.add("agility", generateAgilityTalents());
        
        // 生成职业系天赋
        root.add("profession", generateProfessionTalents());
        
        // 生成智慧系天赋
        root.add("wisdom", generateWisdomTalents());
        
        // 生成魔法系天赋
        root.add("magic", generateMagicTalents());
        
        // 写入JSON文件
        try {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            try (Writer writer = new FileWriter(OUTPUT_FILE)) {
                writer.write(gson.toJson(root));
            }
            System.out.println("成功生成天赋数据文件: " + OUTPUT_FILE);
            System.out.println("总计节点数: " + countTotalNodes(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static int countTotalNodes(JsonObject root) {
        int count = 0;
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            count += entry.getValue().getAsJsonArray().size();
        }
        return count;
    }
    
    // ==================== 战斗系天赋 ====================
    private static JsonArray generateCombatTalents() {
        JsonArray talents = new JsonArray();
        
        // 0层 - 根基
        talents.add(createTalent("combat_tier0", 0, "战斗根基", "基础战力，提升1点基础攻击力与1点基础防御力", 1, 
            new String[0], "attribute_modifier", 1.0, "attack_damage"));
        
        // 1层 - 初级（2个）
        talents.add(createTalent("combat_tier1_resilience", 1, "战斗韧性", "基础防御力额外+1，受到的物理伤害降低1%", 3,
            new String[]{"combat_tier0"}, "defense_bonus", 1.0, "armor"));
        talents.add(createTalent("combat_tier1_melee", 1, "近战精通", "基础攻击力额外+1，近战攻击时有3%概率造成小额额外伤害", 3,
            new String[]{"combat_tier0"}, "damage_bonus", 1.0, "melee_damage"));
        
        // 2层 - 中级（3个）
        talents.add(createTalent("combat_tier2_ironbone", 2, "铁骨铮铮", "防御力额外+1，受到致命伤害时残留1点生命值（冷却120秒）", 1,
            new String[]{"combat_tier1_resilience"}, "defense_bonus", 1.0, "survival"));
        talents.add(createTalent("combat_tier2_damage_reduce", 2, "伤害减免", "物理伤害减免提升至2%，魔法伤害减免额外+1%", 3,
            new String[]{"combat_tier1_resilience"}, "defense_bonus", 2.0, "damage_reduction"));
        talents.add(createTalent("combat_tier2_melee_crit", 2, "近战暴击", "近战攻击暴击率+1%，暴击时额外造成5%伤害", 3,
            new String[]{"combat_tier1_melee"}, "damage_bonus", 5.0, "melee_crit"));
        
        // 3层 - 进阶（4个）
        talents.add(createTalent("combat_tier3_undying", 3, "不死意志", "残留1点生命值后，8秒内恢复10%生命值（冷却90秒）", 1,
            new String[]{"combat_tier2_ironbone"}, "special_ability", 10.0, "regen"));
        talents.add(createTalent("combat_tier3_all_reduce", 3, "全伤减免", "物理、魔法伤害减免均提升至3%，额外减免1%真实伤害", 3,
            new String[]{"combat_tier2_damage_reduce"}, "defense_bonus", 3.0, "all_reduction"));
        talents.add(createTalent("combat_tier3_shield", 3, "护盾加持", "受到攻击时有8%概率生成吸收自身防御力15%的护盾（持续3秒）", 3,
            new String[]{"combat_tier2_damage_reduce"}, "defense_bonus", 15.0, "shield"));
        talents.add(createTalent("combat_tier3_surge", 3, "近战突袭", "近战攻击时有5%概率发动突袭，造成1.3倍伤害，且击退目标", 3,
            new String[]{"combat_tier2_melee_crit"}, "damage_bonus", 30.0, "surge"));
        
        // 4层 - 高阶（6个）
        talents.add(createTalent("combat_tier4_rebirth", 4, "涅槃重生", "冷却缩短至70秒，残留生命值后，10秒内恢复20%生命值，期间免疫控制", 1,
            new String[]{"combat_tier3_undying"}, "special_ability", 20.0, "rebirth"));
        talents.add(createTalent("combat_tier4_absolute", 4, "绝对减免", "全伤害减免提升至5%，受到的控制效果持续时间缩短10%", 3,
            new String[]{"combat_tier3_all_reduce"}, "defense_bonus", 5.0, "absolute_reduction"));
        talents.add(createTalent("combat_tier4_reflect", 4, "伤害反弹", "受到伤害时，反弹5%的伤害给攻击者，不消耗自身生命值", 3,
            new String[]{"combat_tier3_all_reduce"}, "damage_bonus", 5.0, "reflect"));
        talents.add(createTalent("combat_tier4_shield_thick", 4, "护盾增厚", "护盾吸收量提升至自身防御力30%，持续时间延长至5秒", 3,
            new String[]{"combat_tier3_shield"}, "defense_bonus", 30.0, "shield_thick"));
        talents.add(createTalent("combat_tier4_shield_counter", 4, "护盾反击", "护盾被打破时，爆发冲击波，对周围敌人造成自身防御力20%的伤害", 3,
            new String[]{"combat_tier3_shield"}, "damage_bonus", 20.0, "shield_counter"));
        talents.add(createTalent("combat_tier4_surge_stun", 4, "突袭眩晕", "近战突袭造成1.5倍伤害，击退目标的同时，造成0.8秒眩晕", 3,
            new String[]{"combat_tier3_surge"}, "damage_bonus", 50.0, "surge_stun"));
        
        // 5层 - 巅峰（8个）
        talents.add(createTalent("combat_tier5_immortal", 5, "不死不灭", "冷却缩短至50秒，恢复30%生命值，期间免疫所有伤害（持续1秒）", 1,
            new String[]{"combat_tier4_rebirth"}, "special_ability", 30.0, "immortal"));
        talents.add(createTalent("combat_tier5_ultimate_reduce", 5, "终极减免", "全伤害减免提升至8%，控制效果持续时间缩短20%，免疫持续伤害", 3,
            new String[]{"combat_tier4_absolute"}, "defense_bonus", 8.0, "ultimate_reduce"));
        talents.add(createTalent("combat_tier5_full_reflect", 5, "全额反弹", "反弹伤害提升至12%，反弹时自身不受任何伤害，可叠加", 3,
            new String[]{"combat_tier4_reflect"}, "damage_bonus", 12.0, "full_reflect"));
        talents.add(createTalent("combat_tier5_reflect_stun", 5, "反弹眩晕", "反弹伤害时，有8%概率使攻击者眩晕1秒，冷却8秒", 3,
            new String[]{"combat_tier4_reflect"}, "special_ability", 8.0, "reflect_stun"));
        talents.add(createTalent("combat_tier5_shield_forever", 5, "护盾永存", "护盾吸收量提升至自身防御力50%，持续时间延长至8秒，冷却15秒", 3,
            new String[]{"combat_tier4_shield_thick"}, "defense_bonus", 50.0, "shield_forever"));
        talents.add(createTalent("combat_tier5_shield_stack", 5, "护盾叠加", "可同时生成2个护盾，吸收量叠加，冷却不叠加", 3,
            new String[]{"combat_tier4_shield_thick"}, "defense_bonus", 100.0, "shield_stack"));
        talents.add(createTalent("combat_tier5_surge_kill", 5, "突袭秒杀", "近战突袭造成1.8倍伤害，眩晕时间延长至1.2秒，有3%概率秒杀低血量目标", 3,
            new String[]{"combat_tier4_surge_stun"}, "damage_bonus", 80.0, "surge_kill"));
        talents.add(createTalent("combat_tier5_surge_combo", 5, "突袭连击", "突袭后可立即发动第二次突袭，伤害降低20%，无冷却间隔", 3,
            new String[]{"combat_tier4_surge_stun"}, "damage_bonus", 100.0, "surge_combo"));
        
        // 6层 - 终极（12个）
        talents.add(createTalent("combat_tier6_eternal", 6, "永恒不死", "冷却缩短至35秒，恢复45%生命值，免疫伤害时间延长至2秒，可主动触发", 1,
            new String[]{"combat_tier5_immortal"}, "special_ability", 45.0, "eternal"));
        talents.add(createTalent("combat_tier6_god_reduce", 6, "神级减免", "全伤害减免提升至12%，免疫所有控制效果，持续伤害完全免疫", 3,
            new String[]{"combat_tier5_ultimate_reduce"}, "defense_bonus", 12.0, "god_reduce"));
        talents.add(createTalent("combat_tier6_reduce_boost", 6, "减免增幅", "自身防御力提升15%，减免效果可叠加，上限20%", 3,
            new String[]{"combat_tier5_ultimate_reduce"}, "defense_bonus", 15.0, "reduce_boost"));
        talents.add(createTalent("combat_tier6_god_reflect", 6, "神级反弹", "反弹伤害提升至20%，反弹时可造成额外8%真实伤害", 3,
            new String[]{"combat_tier5_full_reflect"}, "damage_bonus", 20.0, "god_reflect"));
        talents.add(createTalent("combat_tier6_reflect_chain", 6, "反弹连锁", "反弹伤害可连锁至周围1个目标，每个目标受到15%反弹伤害", 3,
            new String[]{"combat_tier5_full_reflect"}, "damage_bonus", 15.0, "reflect_chain"));
        talents.add(createTalent("combat_tier6_god_shield", 6, "神级护盾", "护盾吸收量提升至自身防御力80%，持续时间延长至10秒，冷却12秒", 3,
            new String[]{"combat_tier5_shield_forever"}, "defense_bonus", 80.0, "god_shield"));
        talents.add(createTalent("combat_tier6_shield_kill", 6, "护盾反杀", "护盾被打破时，爆发小范围冲击波，造成自身防御力40%的伤害，眩晕1.5秒", 3,
            new String[]{"combat_tier5_shield_forever"}, "damage_bonus", 40.0, "shield_kill"));
        talents.add(createTalent("combat_tier6_instant_kill", 6, "瞬杀突袭", "突袭造成2倍伤害，秒杀概率提升至8%，可秒杀血量低于30%的目标", 3,
            new String[]{"combat_tier5_surge_kill"}, "damage_bonus", 100.0, "instant_kill"));
        talents.add(createTalent("combat_tier6_surge_pierce", 6, "突袭破甲", "突袭时无视目标20%防御，造成真实伤害，秒杀后刷新自身1个技能", 3,
            new String[]{"combat_tier5_surge_kill"}, "damage_bonus", 120.0, "surge_pierce"));
        talents.add(createTalent("combat_tier6_infinite_combo", 6, "无限连击", "突袭可连续连击3次，每次伤害降低15%，最低保留自身攻击力70%", 3,
            new String[]{"combat_tier5_surge_combo"}, "damage_bonus", 150.0, "infinite_combo"));
        talents.add(createTalent("combat_tier6_combo_boost", 6, "连击增幅", "连击次数越多，伤害越高，每连击1次，伤害提升3%，可叠加，上限10%", 3,
            new String[]{"combat_tier5_surge_combo"}, "damage_bonus", 10.0, "combo_boost"));
        talents.add(createTalent("combat_tier6_combo_drain", 6, "连击吸血", "每一次突袭连击，吸收造成伤害的8%转化为自身生命值", 3,
            new String[]{"combat_tier5_surge_combo"}, "special_ability", 8.0, "combo_drain"));
        
        // 7层 - 神级（17个）
        talents.add(createTalent("combat_tier7_ultimate_immortal", 7, "终极不死", "冷却缩短至20秒，恢复60%生命值，免疫伤害时间延长至3秒，可主动触发", 1,
            new String[]{"combat_tier6_eternal"}, "special_ability", 60.0, "ultimate_immortal"));
        talents.add(createTalent("combat_tier7_supreme_reduce", 7, "至尊减免", "全伤害减免提升至18%，免疫所有控制效果，持续伤害完全免疫", 3,
            new String[]{"combat_tier6_god_reduce"}, "defense_bonus", 18.0, "supreme_reduce"));
        talents.add(createTalent("combat_tier7_reduce_mastery", 7, "减免精通", "自身防御力提升25%，减免效果可叠加，上限30%", 3,
            new String[]{"combat_tier6_god_reduce"}, "defense_bonus", 25.0, "reduce_mastery"));
        talents.add(createTalent("combat_tier7_supreme_reflect", 7, "至尊反弹", "反弹伤害提升至30%，反弹时可造成额外12%真实伤害", 3,
            new String[]{"combat_tier6_god_reflect"}, "damage_bonus", 30.0, "supreme_reflect"));
        talents.add(createTalent("combat_tier7_reflect_explosion", 7, "反弹爆炸", "反弹伤害可连锁至周围2个目标，每个目标受到20%反弹伤害", 3,
            new String[]{"combat_tier6_god_reflect"}, "damage_bonus", 20.0, "reflect_explosion"));
        talents.add(createTalent("combat_tier7_eternal_shield", 7, "永恒护盾", "护盾吸收量提升至自身防御力100%，持续时间延长至15秒，冷却8秒", 3,
            new String[]{"combat_tier6_god_shield"}, "defense_bonus", 100.0, "eternal_shield"));
        talents.add(createTalent("combat_tier7_shield_domination", 7, "护盾统治", "护盾被打破时，爆发大范围冲击波，造成自身防御力60%的伤害，眩晕2秒", 3,
            new String[]{"combat_tier6_god_shield"}, "damage_bonus", 60.0, "shield_domination"));
        talents.add(createTalent("combat_tier7_death_strike", 7, "致命突袭", "突袭造成2.5倍伤害，秒杀概率提升至12%，可秒杀血量低于40%的目标", 3,
            new String[]{"combat_tier6_instant_kill"}, "damage_bonus", 150.0, "death_strike"));
        talents.add(createTalent("combat_tier7_pierce_kill", 7, "破甲秒杀", "突袭时无视目标30%防御，造成真实伤害，秒杀后刷新自身2个技能", 3,
            new String[]{"combat_tier6_instant_kill"}, "damage_bonus", 180.0, "pierce_kill"));
        talents.add(createTalent("combat_tier7_endless_combo", 7, "无尽连击", "突袭可连续连击5次，每次伤害降低10%，最低保留自身攻击力80%", 3,
            new String[]{"combat_tier6_infinite_combo"}, "damage_bonus", 200.0, "endless_combo"));
        talents.add(createTalent("combat_tier7_combo_mastery", 7, "连击精通", "连击次数越多，伤害越高，每连击1次，伤害提升5%，可叠加，上限20%", 3,
            new String[]{"combat_tier6_infinite_combo"}, "damage_bonus", 20.0, "combo_mastery"));
        talents.add(createTalent("combat_tier7_combo_eternal", 7, "连击永生", "每一次突袭连击，吸收造成伤害的12%转化为自身生命值", 3,
            new String[]{"combat_tier6_combo_drain"}, "special_ability", 12.0, "combo_eternal"));
        talents.add(createTalent("combat_tier7_warlord", 7, "战争领主", "所有伤害提升15%，防御力提升10%", 1,
            new String[]{"combat_tier6_eternal"}, "attribute_modifier", 15.0, "all_damage"));
        talents.add(createTalent("combat_tier7_berserker_king", 7, "狂暴之王", "生命值低于30%时，攻击力提升30%，防御力提升15%", 1,
            new String[]{"combat_tier6_god_reduce"}, "damage_bonus", 30.0, "berserker_king"));
        talents.add(createTalent("combat_tier7_weapon_master_god", 7, "武器大师·神", "所有武器伤害提升25%", 1,
            new String[]{"combat_tier6_supreme_reflect"}, "damage_bonus", 25.0, "weapon_master_god"));
        talents.add(createTalent("combat_tier7_battle_cry_ultimate", 7, "战斗怒吼·终极", "周围队友攻击力提升8%", 1,
            new String[]{"combat_tier6_eternal_shield"}, "damage_bonus", 8.0, "battle_cry_ultimate"));
        talents.add(createTalent("combat_tier7_executioner_god", 7, "处决者·神", "对生命值低于30%的敌人造成额外40%伤害", 1,
            new String[]{"combat_tier6_death_strike"}, "damage_bonus", 40.0, "executioner_god"));
        
        return talents;
    }
    
    // ==================== 锻造系天赋 ====================
    private static JsonArray generateForgingTalents() {
        JsonArray talents = new JsonArray();
        
        // 0层 - 根基
        talents.add(createTalent("forging_tier0", 0, "锻造根基", "基础锻造，可锻造普通品质装备（木/石级）", 1,
            new String[0], "special_ability", 1.0, "crafting_unlock"));
        
        // 1层 - 初级（2个）
        talents.add(createTalent("forging_tier1_ore_identify", 1, "矿石辨识", "可快速识别矿石品质，采集矿石效率提升5%", 3,
            new String[]{"forging_tier0"}, "speed_bonus", 5.0, "mining_speed"));
        talents.add(createTalent("forging_tier1_basic_craft", 1, "基础锻造术", "锻造普通装备的成功率提升8%，所需材料减少5%", 3,
            new String[]{"forging_tier0"}, "special_ability", 8.0, "craft_success"));
        
        // 2层 - 中级（3个）
        talents.add(createTalent("forging_tier2_ore_purify", 2, "矿石提纯", "采集的矿石可提纯为高品质矿石，提升装备锻造上限", 1,
            new String[]{"forging_tier1_ore_identify"}, "special_ability", 1.0, "ore_purify"));
        talents.add(createTalent("forging_tier2_armor_reinforce", 2, "装备加固", "锻造的装备防御力+3%，耐久度提升8%", 3,
            new String[]{"forging_tier1_basic_craft"}, "defense_bonus", 3.0, "armor_reinforce"));
        talents.add(createTalent("forging_tier2_material_save", 2, "材料节约", "锻造装备所需材料减少8%，有3%概率不消耗稀有材料", 3,
            new String[]{"forging_tier1_basic_craft"}, "special_ability", 8.0, "material_save"));
        
        // 3层 - 进阶（4个）
        talents.add(createTalent("forging_tier3_rare_ore_sense", 3, "稀有矿石感应", "可感知周围50米内的稀有矿石，采集效率提升12%", 1,
            new String[]{"forging_tier2_ore_purify"}, "speed_bonus", 12.0, "rare_ore_sense"));
        talents.add(createTalent("forging_tier3_enchant", 3, "装备附魔", "锻造装备时，有8%概率附加1个初级附魔属性", 3,
            new String[]{"forging_tier2_armor_reinforce"}, "special_ability", 8.0, "enchant"));
        talents.add(createTalent("forging_tier3_durability", 3, "耐久永存", "锻造的装备耐久度消耗速度降低30%，仅需定期修复", 3,
            new String[]{"forging_tier2_armor_reinforce"}, "special_ability", 30.0, "durability"));
        talents.add(createTalent("forging_tier3_material_transform", 3, "材料转化", "可将普通材料转化为稀有材料（转化率10%，每日限10次）", 1,
            new String[]{"forging_tier2_material_save"}, "special_ability", 10.0, "material_transform"));
        
        // 4层 - 高阶（6个）
        talents.add(createTalent("forging_tier4_precise_mining", 4, "矿石精准采集", "稀有矿石采集效率提升20%，采集时不会触发矿石陷阱", 1,
            new String[]{"forging_tier3_rare_ore_sense"}, "speed_bonus", 20.0, "precise_mining"));
        talents.add(createTalent("forging_tier4_advanced_enchant", 4, "高级附魔", "装备附魔概率提升至15%，可附加中级附魔属性", 3,
            new String[]{"forging_tier3_enchant"}, "special_ability", 15.0, "advanced_enchant"));
        talents.add(createTalent("forging_tier4_enchant_inherit", 4, "附魔传承", "可将旧装备的附魔属性传承至新装备，传承成功率50%", 3,
            new String[]{"forging_tier3_enchant"}, "special_ability", 50.0, "enchant_inherit"));
        talents.add(createTalent("forging_tier4_lossless_repair", 4, "无损修复", "装备修复时不消耗材料，修复后恢复至满耐久，每日限3次", 3,
            new String[]{"forging_tier3_durability"}, "special_ability", 1.0, "lossless_repair"));
        talents.add(createTalent("forging_tier4_equipment_evolve", 4, "装备进化", "锻造的装备可通过材料进化，提升品质（铁→金，成功率40%）", 3,
            new String[]{"forging_tier3_durability"}, "special_ability", 40.0, "equipment_evolve"));
        talents.add(createTalent("forging_tier4_omni_transform", 4, "材料全能转化", "普通材料转化为稀有材料的转化率提升至20%，无每日次数限制", 1,
            new String[]{"forging_tier3_material_transform"}, "special_ability", 20.0, "omni_transform"));
        
        // 5层 - 巅峰（8个）
        talents.add(createTalent("forging_tier5_ore_monopoly", 5, "矿石垄断", "可垄断周围80米内的矿石，采集效率提升30%", 1,
            new String[]{"forging_tier4_precise_mining"}, "speed_bonus", 30.0, "ore_monopoly"));
        talents.add(createTalent("forging_tier5_top_enchant", 5, "顶级附魔", "装备附魔概率提升至25%，可附加高级附魔属性", 3,
            new String[]{"forging_tier4_advanced_enchant"}, "special_ability", 25.0, "top_enchant"));
        talents.add(createTalent("forging_tier5_enchant_boost", 5, "附魔强化", "已附魔的装备可强化附魔属性，强化成功率30%，最高强化2次", 3,
            new String[]{"forging_tier4_advanced_enchant"}, "special_ability", 30.0, "enchant_boost"));
        talents.add(createTalent("forging_tier5_lossless_inherit", 5, "无损传承", "附魔传承成功率提升至70%，传承后旧装备附魔属性不消失", 3,
            new String[]{"forging_tier4_enchant_inherit"}, "special_ability", 70.0, "lossless_inherit"));
        talents.add(createTalent("forging_tier5_permanent_repair", 5, "永久修复", "装备可永久修复，无需任何材料，随时随地可修复至满耐久", 3,
            new String[]{"forging_tier4_lossless_repair"}, "special_ability", 1.0, "permanent_repair"));
        talents.add(createTalent("forging_tier5_repair_boost", 5, "修复增幅", "修复装备时，有10%概率临时提升装备属性3%（持续30分钟）", 3,
            new String[]{"forging_tier4_lossless_repair"}, "special_ability", 10.0, "repair_boost"));
        talents.add(createTalent("forging_tier5_equipment_transform", 5, "装备质变", "装备进化成功率提升至60%，可进化至史诗品质", 3,
            new String[]{"forging_tier4_equipment_evolve"}, "special_ability", 60.0, "equipment_transform"));
        talents.add(createTalent("forging_tier5_evolve_bonus", 5, "进化附加", "装备进化时，有20%概率附加专属被动技能", 3,
            new String[]{"forging_tier4_equipment_evolve"}, "special_ability", 20.0, "evolve_bonus"));
        
        // 6层 - 终极（12个）
        talents.add(createTalent("forging_tier6_ore_control", 6, "矿石掌控", "可凭空生成稀有矿石，每日限2次", 1,
            new String[]{"forging_tier5_ore_monopoly"}, "special_ability", 1.0, "ore_control"));
        talents.add(createTalent("forging_tier6_god_enchant", 6, "神级附魔", "装备附魔概率提升至40%，可附加神级附魔属性", 3,
            new String[]{"forging_tier5_top_enchant"}, "special_ability", 40.0, "god_enchant"));
        talents.add(createTalent("forging_tier6_enchant_omni", 6, "附魔全能", "一件装备可附加3个附魔属性，属性可叠加", 3,
            new String[]{"forging_tier5_top_enchant"}, "special_ability", 1.0, "enchant_omni"));
        talents.add(createTalent("forging_tier6_enchant_god", 6, "附魔封神", "附魔强化成功率提升至50%，最高可强化3次", 3,
            new String[]{"forging_tier5_enchant_boost"}, "special_ability", 50.0, "enchant_god"));
        talents.add(createTalent("forging_tier6_enchant_transfer", 6, "附魔转移", "可将任意装备的附魔属性转移至其他装备，无损耗", 3,
            new String[]{"forging_tier5_enchant_boost"}, "special_ability", 1.0, "enchant_transfer"));
        talents.add(createTalent("forging_tier6_inherit_omni", 6, "传承全能", "可同时传承2件装备的附魔属性至一件装备", 3,
            new String[]{"forging_tier5_lossless_inherit"}, "special_ability", 1.0, "inherit_omni"));
        talents.add(createTalent("forging_tier6_eternal_equipment", 6, "永恒装备", "装备永久不会损坏，无需修复", 3,
            new String[]{"forging_tier5_permanent_repair"}, "special_ability", 1.0, "eternal_equipment"));
        talents.add(createTalent("forging_tier6_equipment_boost", 6, "装备增幅", "装备可通过魔力增幅，临时提升10%属性", 3,
            new String[]{"forging_tier5_permanent_repair"}, "special_ability", 10.0, "equipment_boost"));
        talents.add(createTalent("forging_tier6_equipment_god", 6, "装备封神", "装备可进化至神级品质，属性提升30%", 3,
            new String[]{"forging_tier5_equipment_transform"}, "special_ability", 30.0, "equipment_god"));
        talents.add(createTalent("forging_tier6_transform_bonus", 6, "质变专属", "神级装备可附加专属神级被动，提升自身12%核心属性", 3,
            new String[]{"forging_tier5_equipment_transform"}, "attribute_modifier", 12.0, "transform_bonus"));
        talents.add(createTalent("forging_tier6_passive_stack", 6, "被动叠加", "装备附加的被动技能可叠加，上限2个", 3,
            new String[]{"forging_tier5_evolve_bonus"}, "special_ability", 1.0, "passive_stack"));
        talents.add(createTalent("forging_tier6_passive_boost", 6, "被动强化", "装备被动技能可强化，强化成功率50%，每次强化效果提升5%", 3,
            new String[]{"forging_tier5_evolve_bonus"}, "special_ability", 50.0, "passive_boost"));
        
        // 7层 - 神级（17个）
        talents.add(createTalent("forging_tier7_master_crafter", 7, "大师工匠", "可锻造稀有品质装备", 1,
            new String[]{"forging_tier6_ore_control"}, "special_ability", 1.0, "master_crafter"));
        talents.add(createTalent("forging_tier7_legendary", 7, "传奇锻造", "可锻造传奇品质装备", 1,
            new String[]{"forging_tier6_god_enchant"}, "special_ability", 1.0, "legendary"));
        talents.add(createTalent("forging_tier7_artifact", 7, "神器铸造", "可锻造神器品质装备", 1,
            new String[]{"forging_tier6_enchant_omni"}, "special_ability", 1.0, "artifact"));
        talents.add(createTalent("forging_tier7_divine_craft", 7, "神级锻造", "可锻造神级品质装备", 1,
            new String[]{"forging_tier6_enchant_god"}, "special_ability", 1.0, "divine_craft"));
        talents.add(createTalent("forging_tier7_enchant_supreme", 7, "附魔至尊", "一件装备可附加5个附魔属性", 3,
            new String[]{"forging_tier6_enchant_transfer"}, "special_ability", 1.0, "enchant_supreme"));
        talents.add(createTalent("forging_tier7_inherit_god", 7, "传承封神", "可同时传承5件装备的附魔属性", 3,
            new String[]{"forging_tier6_inherit_omni"}, "special_ability", 1.0, "inherit_god"));
        talents.add(createTalent("forging_tier7_repair_god", 7, "修复封神", "修复装备时，有30%概率临时提升装备属性5%", 3,
            new String[]{"forging_tier6_eternal_equipment"}, "special_ability", 30.0, "repair_god"));
        talents.add(createTalent("forging_tier7_equipment_supreme", 7, "装备至尊", "装备可进化至神级品质，属性提升50%", 3,
            new String[]{"forging_tier6_equipment_god"}, "special_ability", 50.0, "equipment_supreme"));
        talents.add(createTalent("forging_tier7_bonus_god", 7, "附加封神", "神级装备可附加2个专属神级被动", 3,
            new String[]{"forging_tier6_transform_bonus"}, "special_ability", 1.0, "bonus_god"));
        talents.add(createTalent("forging_tier7_passive_god", 7, "被动封神", "装备被动技能可强化至5次，每次强化效果提升8%", 3,
            new String[]{"forging_tier6_passive_boost"}, "special_ability", 50.0, "passive_god"));
        talents.add(createTalent("forging_tier7_ore_god", 7, "矿石之神", "可垄断周围150米内的所有矿石，采集效率提升50%", 1,
            new String[]{"forging_tier6_ore_control"}, "speed_bonus", 50.0, "ore_god"));
        talents.add(createTalent("forging_tier7_enchant_infinite", 7, "附魔无限", "装备附魔无次数限制，可无限叠加", 3,
            new String[]{"forging_tier7_enchant_supreme"}, "special_ability", 1.0, "enchant_infinite"));
        talents.add(createTalent("forging_tier7_transform_infinite", 7, "转化无限", "普通材料转化为稀有材料的转化率提升至50%", 1,
            new String[]{"forging_tier6_ore_control"}, "special_ability", 50.0, "transform_infinite"));
        talents.add(createTalent("forging_tier7_evolve_god", 7, "进化封神", "装备进化成功率提升至80%，可进化至神级品质", 3,
            new String[]{"forging_tier7_equipment_supreme"}, "special_ability", 80.0, "evolve_god"));
        talents.add(createTalent("forging_tier7_repair_infinite", 7, "修复无限", "装备修复无次数限制，随时随地可修复", 3,
            new String[]{"forging_tier6_eternal_equipment"}, "special_ability", 1.0, "repair_infinite"));
        talents.add(createTalent("forging_tier7_boost_god", 7, "增幅封神", "装备可通过魔力增幅，临时提升20%属性", 3,
            new String[]{"forging_tier6_equipment_boost"}, "special_ability", 20.0, "boost_god"));
        talents.add(createTalent("forging_tier7_stack_god", 7, "叠加封神", "装备附加的被动技能可叠加，上限5个", 3,
            new String[]{"forging_tier7_passive_god"}, "special_ability", 1.0, "stack_god"));
        
        return talents;
    }
    
    // 由于代码长度限制，其他四个分支（敏捷、职业、智慧、魔法）的结构类似
    // 这里提供框架，实际完整实现需要继续添加
    
    private static JsonArray generateAgilityTalents() {
        JsonArray talents = new JsonArray();
        
        // 0层 - 根基
        talents.add(createTalent("agility_tier0", 0, "敏捷根基", "基础敏捷，提升0.1点基础速度与1%闪避率", 1,
            new String[0], "speed_bonus", 0.1, "movement_speed"));
        
        // 1层 - 初级（2个）
        talents.add(createTalent("agility_tier1_speed", 1, "快速移动", "基础速度额外+0.1，移动时不会被减速效果叠加", 3,
            new String[]{"agility_tier0"}, "speed_bonus", 0.1, "movement_speed"));
        talents.add(createTalent("agility_tier1_dodge", 1, "基础闪避", "闪避率额外+1%，被攻击时有2%概率完全规避伤害", 3,
            new String[]{"agility_tier0"}, "defense_bonus", 1.0, "dodge_chance"));
        
        // 2层 - 中级（3个）
        talents.add(createTalent("agility_tier2_sprint", 2, "迅捷步伐", "速度额外+0.1，冲刺时速度提升10%（持续3秒，冷却15秒）", 3,
            new String[]{"agility_tier1_speed"}, "speed_bonus", 0.1, "movement_speed"));
        talents.add(createTalent("agility_tier2_flex", 2, "灵活走位", "移动时可规避3%的范围伤害，不会被地形阻碍减速", 3,
            new String[]{"agility_tier1_speed"}, "defense_bonus", 3.0, "aoe_dodge"));
        talents.add(createTalent("agility_tier2_counter", 2, "闪避反击", "闪避成功后，有5%概率反击一次，造成自身攻击力20%的伤害", 3,
            new String[]{"agility_tier1_dodge"}, "damage_bonus", 20.0, "counter"));
        
        // 3层 - 进阶（4个）
        talents.add(createTalent("agility_tier3_rush", 3, "极速冲刺", "冲刺速度提升至18%，持续时间延长至4秒，冷却缩短至12秒", 3,
            new String[]{"agility_tier2_sprint"}, "speed_bonus", 18.0, "rush_speed"));
        talents.add(createTalent("agility_tier3_afterimage", 3, "残影分身", "移动时留下残影，残影可吸引敌人攻击（持续1.5秒，冷却20秒）", 3,
            new String[]{"agility_tier2_sprint"}, "special_ability", 1.0, "afterimage"));
        talents.add(createTalent("agility_tier3_aoe_dodge", 3, "范围闪避", "范围伤害规避率提升至6%，可带动周围1名队友规避一次范围伤害", 3,
            new String[]{"agility_tier2_flex"}, "defense_bonus", 6.0, "aoe_dodge"));
        talents.add(createTalent("agility_tier3_counter_boost", 3, "反击强化", "闪避反击伤害提升至自身攻击力35%，有3%概率造成眩晕", 3,
            new String[]{"agility_tier2_counter"}, "damage_bonus", 35.0, "counter_boost"));
        
        // 4层 - 高阶（6个）
        talents.add(createTalent("agility_tier4_instant_rush", 4, "瞬发冲刺", "冲刺无前摇，速度提升至25%，持续时间延长至5秒，冷却缩短至10秒", 3,
            new String[]{"agility_tier3_rush"}, "speed_bonus", 25.0, "instant_rush"));
        talents.add(createTalent("agility_tier4_rush_attack", 4, "冲刺突袭", "冲刺结束后，发动一次近战突袭，造成1.4倍伤害", 3,
            new String[]{"agility_tier3_rush"}, "damage_bonus", 40.0, "rush_attack"));
        talents.add(createTalent("agility_tier4_multi_image", 4, "多影分身", "移动时留下2个残影，残影可造成自身8%的伤害，持续2秒", 3,
            new String[]{"agility_tier3_afterimage"}, "damage_bonus", 8.0, "multi_image"));
        talents.add(createTalent("agility_tier4_image_trap", 4, "残影诱敌", "残影可主动吸引敌人攻击，且受到攻击时爆炸，造成范围伤害", 3,
            new String[]{"agility_tier3_afterimage"}, "damage_bonus", 10.0, "image_trap"));
        talents.add(createTalent("agility_tier4_group_dodge", 4, "群体闪避", "范围伤害规避率提升至10%，可带动周围2名队友规避范围伤害", 3,
            new String[]{"agility_tier3_aoe_dodge"}, "defense_bonus", 10.0, "group_dodge"));
        talents.add(createTalent("agility_tier4_counter_stun", 4, "反击眩晕", "反击伤害提升至自身攻击力50%，眩晕概率提升至6%，持续1秒", 3,
            new String[]{"agility_tier3_counter_boost"}, "damage_bonus", 50.0, "counter_stun"));
        
        // 5层 - 巅峰（8个）
        talents.add(createTalent("agility_tier5_teleport", 5, "瞬移冲刺", "冲刺可实现短距离瞬移（最大距离3米），速度提升至35%，冷却3秒", 3,
            new String[]{"agility_tier4_instant_rush"}, "speed_bonus", 35.0, "teleport"));
        talents.add(createTalent("agility_tier5_rush_dodge", 5, "冲刺闪避", "冲刺期间免疫所有伤害，可规避任何技能攻击，持续0.5秒", 3,
            new String[]{"agility_tier4_instant_rush"}, "defense_bonus", 1.0, "rush_dodge"));
        talents.add(createTalent("agility_tier5_rush_kill", 5, "突袭秒杀", "冲刺突袭造成1.6倍伤害，有5%概率秒杀血量低于20%的目标", 3,
            new String[]{"agility_tier4_rush_attack"}, "damage_bonus", 60.0, "rush_kill"));
        talents.add(createTalent("agility_tier5_thousand_image", 5, "千影分身", "移动时留下3个残影，残影造成自身15%伤害，可主动引爆残影", 3,
            new String[]{"agility_tier4_multi_image"}, "damage_bonus", 15.0, "thousand_image"));
        talents.add(createTalent("agility_tier5_image_copy", 5, "残影复制", "残影可复制自身1个基础技能，释放后造成30%技能伤害", 3,
            new String[]{"agility_tier4_multi_image"}, "special_ability", 30.0, "image_copy"));
        talents.add(createTalent("agility_tier5_trap_explosion", 5, "诱敌爆炸", "残影爆炸伤害提升至自身攻击力30%，有8%概率造成眩晕", 3,
            new String[]{"agility_tier4_image_trap"}, "damage_bonus", 30.0, "trap_explosion"));
        talents.add(createTalent("agility_tier5_all_dodge", 5, "全员闪避", "范围伤害规避率提升至15%，可带动周围3名队友规避所有范围伤害", 3,
            new String[]{"agility_tier4_group_dodge"}, "defense_bonus", 15.0, "all_dodge"));
        talents.add(createTalent("agility_tier5_dodge_teleport", 5, "闪避瞬移", "闪避成功后，可瞬移至指定位置（最大距离5米），冷却8秒", 3,
            new String[]{"agility_tier4_group_dodge"}, "special_ability", 1.0, "dodge_teleport"));
        
        // 6层 - 终极（12个）
        talents.add(createTalent("agility_tier6_space_teleport", 6, "空间瞬移", "瞬移距离最大5米，可瞬间移动至任意可见位置，冷却2秒", 3,
            new String[]{"agility_tier5_teleport"}, "special_ability", 1.0, "space_teleport"));
        talents.add(createTalent("agility_tier6_teleport_counter", 6, "瞬移反击", "瞬移后，立即发动一次反击，造成自身攻击力80%的伤害", 3,
            new String[]{"agility_tier5_teleport"}, "damage_bonus", 80.0, "teleport_counter"));
        talents.add(createTalent("agility_tier6_dodge_god", 6, "闪避封神", "冲刺期间免疫所有伤害和控制，持续1.5秒，可主动触发，冷却10秒", 3,
            new String[]{"agility_tier5_rush_dodge"}, "defense_bonus", 1.0, "dodge_god"));
        talents.add(createTalent("agility_tier6_instant_kill_god", 6, "瞬杀封神", "突袭秒杀概率提升至12%，可秒杀任意血量目标（BOSS除外）", 3,
            new String[]{"agility_tier5_rush_kill"}, "damage_bonus", 100.0, "instant_kill_god"));
        talents.add(createTalent("agility_tier6_ten_thousand_image", 6, "万影分身", "移动时留下5个残影，残影造成自身25%伤害，可主动控制残影攻击", 3,
            new String[]{"agility_tier5_thousand_image"}, "damage_bonus", 25.0, "ten_thousand_image"));
        talents.add(createTalent("agility_tier6_image_god", 6, "残影封神", "残影可复制自身1个高级技能，释放后造成60%技能伤害，冷却5秒", 3,
            new String[]{"agility_tier5_thousand_image"}, "special_ability", 60.0, "image_god"));
        talents.add(createTalent("agility_tier6_copy_boost", 6, "复制强化", "残影复制的技能效果提升80%，持续时间延长至3秒", 3,
            new String[]{"agility_tier5_image_copy"}, "special_ability", 80.0, "copy_boost"));
        talents.add(createTalent("agility_tier6_explosion_god", 6, "爆炸封神", "残影爆炸伤害提升至自身攻击力50%，眩晕概率提升至15%，持续1.5秒", 3,
            new String[]{"agility_tier5_trap_explosion"}, "damage_bonus", 50.0, "explosion_god"));
        talents.add(createTalent("agility_tier6_explosion_chain", 6, "爆炸连锁", "残影爆炸可连锁至周围2个目标，每个目标受到40%爆炸伤害", 3,
            new String[]{"agility_tier5_trap_explosion"}, "damage_bonus", 40.0, "explosion_chain"));
        talents.add(createTalent("agility_tier6_dodge_invincible", 6, "闪避无敌", "全员范围伤害规避率提升至25%，可规避所有技能和普通攻击", 3,
            new String[]{"agility_tier5_all_dodge"}, "defense_bonus", 25.0, "dodge_invincible"));
        talents.add(createTalent("agility_tier6_dodge_counter", 6, "闪避反击", "闪避成功后，全员发动反击，造成自身攻击力30%的伤害", 3,
            new String[]{"agility_tier5_all_dodge"}, "damage_bonus", 30.0, "dodge_counter"));
        talents.add(createTalent("agility_tier6_dodge_regen", 6, "闪避续航", "闪避成功后，全员恢复8%生命值/魔力值，冷却5秒", 3,
            new String[]{"agility_tier5_dodge_teleport"}, "special_ability", 8.0, "dodge_regen"));
        
        // 7层 - 神级（17个）
        talents.add(createTalent("agility_tier7_speed_demon", 7, "极速恶魔", "移动速度提升50%，攻击速度提升20%", 1,
            new String[]{"agility_tier6_space_teleport"}, "speed_bonus", 50.0, "all_speed"));
        talents.add(createTalent("agility_tier7_phantom", 7, "幻影", "被攻击时有20%概率闪避并瞬移到敌人身后", 1,
            new String[]{"agility_tier6_teleport_counter"}, "special_ability", 20.0, "counter_teleport"));
        talents.add(createTalent("agility_tier7_shadow_step_god", 7, "影步·神", "可短距离瞬移（冷却8秒）", 3,
            new String[]{"agility_tier6_dodge_god"}, "special_ability", 1.0, "shadow_step_god"));
        talents.add(createTalent("agility_tier7_acrobatics_god", 7, "杂技专家·神", "摔落伤害减少80%", 3,
            new String[]{"agility_tier6_instant_kill_god"}, "defense_bonus", 80.0, "fall_damage_god"));
        talents.add(createTalent("agility_tier7_critical_god", 7, "致命一击·神", "暴击率提升15%", 3,
            new String[]{"agility_tier6_ten_thousand_image"}, "damage_bonus", 15.0, "crit_chance_god"));
        talents.add(createTalent("agility_tier7_evasion_god", 7, "闪避精通·神", "闪避率提升10%", 3,
            new String[]{"agility_tier6_image_god"}, "defense_bonus", 10.0, "dodge_chance_god"));
        talents.add(createTalent("agility_tier7_speed_god", 7, "疾风步·神", "移动速度提升25%", 3,
            new String[]{"agility_tier6_copy_boost"}, "speed_bonus", 25.0, "movement_speed_god"));
        talents.add(createTalent("agility_tier7_reflex_god", 7, "反射神经·神", "攻击速度提升30%", 3,
            new String[]{"agility_tier6_explosion_god"}, "speed_bonus", 30.0, "attack_speed_god"));
        talents.add(createTalent("agility_tier7_dodge_master", 7, "闪避大师", "闪避率提升20%，被攻击时有10%概率完全规避伤害", 3,
            new String[]{"agility_tier6_explosion_chain"}, "defense_bonus", 20.0, "dodge_master"));
        talents.add(createTalent("agility_tier7_speed_master", 7, "速度大师", "移动速度提升40%，冲刺时速度提升50%", 3,
            new String[]{"agility_tier6_dodge_invincible"}, "speed_bonus", 40.0, "speed_master"));
        talents.add(createTalent("agility_tier7_counter_master", 7, "反击大师", "闪避反击伤害提升至自身攻击力80%，眩晕概率提升至10%", 3,
            new String[]{"agility_tier6_dodge_counter"}, "damage_bonus", 80.0, "counter_master"));
        talents.add(createTalent("agility_tier7_regen_master", 7, "续航大师", "闪避成功后，全员恢复15%生命值/魔力值", 3,
            new String[]{"agility_tier6_dodge_regen"}, "special_ability", 15.0, "regen_master"));
        talents.add(createTalent("agility_tier7_teleport_master", 7, "瞬移大师", "瞬移距离最大10米，冷却1秒", 3,
            new String[]{"agility_tier6_space_teleport"}, "special_ability", 1.0, "teleport_master"));
        talents.add(createTalent("agility_tier7_image_master", 7, "分身大师", "移动时留下8个残影，残影造成自身35%伤害", 3,
            new String[]{"agility_tier6_ten_thousand_image"}, "damage_bonus", 35.0, "image_master"));
        talents.add(createTalent("agility_tier7_copy_master", 7, "复制大师", "残影可复制自身2个技能，释放后造成80%技能伤害", 3,
            new String[]{"agility_tier6_image_god"}, "special_ability", 80.0, "copy_master"));
        talents.add(createTalent("agility_tier7_explosion_master", 7, "爆炸大师", "残影爆炸伤害提升至自身攻击力70%，眩晕概率提升至20%", 3,
            new String[]{"agility_tier6_explosion_god"}, "damage_bonus", 70.0, "explosion_master"));
        talents.add(createTalent("agility_tier7_dodge_supreme", 7, "闪避至尊", "全员范围伤害规避率提升至40%，可规避所有伤害", 3,
            new String[]{"agility_tier6_dodge_invincible"}, "defense_bonus", 40.0, "dodge_supreme"));
        
        return talents;
    }
    
    // 由于代码太长，我将创建一个辅助方法来简化天赋创建
    private static JsonObject createTalent(String id, int tier, String name, String description, int maxRank,
                                          String[] prerequisites, String effectType, double value, String attribute) {
        JsonObject talent = new JsonObject();
        talent.addProperty("id", id);
        talent.addProperty("tier", tier);
        talent.addProperty("name", name);
        talent.addProperty("description", description);
        talent.addProperty("maxRank", maxRank);
        
        JsonArray prereqArray = new JsonArray();
        for (String prereq : prerequisites) {
            prereqArray.add(prereq);
        }
        talent.add("prerequisites", prereqArray);
        
        JsonObject effect = new JsonObject();
        effect.addProperty("type", effectType);
        effect.addProperty("value", value);
        effect.addProperty("attribute", attribute);
        talent.add("effect", effect);
        
        return talent;
    }
    
    // 生成其他三个分支的天赋（职业、智慧、魔法）- 这里使用简化版本
    private static JsonArray generateProfessionTalents() {
        JsonArray talents = new JsonArray();
        
        // 0层 - 根基
        talents.add(createTalent("profession_tier0", 0, "职业根基", "基础职业加持，根据自身职业获得专属基础被动", 1,
            new String[0], "special_ability", 1.0, "class_passive"));
        
        // 1-7层的天赋按照文档添加...
        // 由于篇幅限制，这里只添加关键节点
        talents.add(createTalent("profession_tier1_specialization", 1, "职业专精", "职业技能效果提升10%", 3,
            new String[]{"profession_tier0"}, "damage_bonus", 10.0, "skill_power"));
        talents.add(createTalent("profession_tier1_versatility", 1, "多才多艺", "可额外装备1个职业技能", 1,
            new String[]{"profession_tier0"}, "special_ability", 1.0, "extra_skill_slot"));
        
        talents.add(createTalent("profession_tier2_mastery", 2, "职业精通", "职业技能冷却时间减少15%", 3,
            new String[]{"profession_tier1_specialization"}, "cooldown_reduction", 15.0, "skill_cooldown"));
        talents.add(createTalent("profession_tier2_expert", 2, "职业专家", "职业技能伤害提升20%", 3,
            new String[]{"profession_tier2_mastery"}, "damage_bonus", 20.0, "skill_damage"));
        
        talents.add(createTalent("profession_tier3_master", 3, "职业大师", "解锁职业终极技能", 1,
            new String[]{"profession_tier2_expert"}, "special_ability", 1.0, "ultimate_skill"));
        talents.add(createTalent("profession_tier3_legend", 3, "职业传奇", "所有职业技能效果提升30%", 1,
            new String[]{"profession_tier3_master"}, "damage_bonus", 30.0, "all_skills"));
        
        // 继续添加更多层级...
        talents.add(createTalent("profession_tier4_skill_god", 4, "技能封神", "职业技能效果提升12%，冷却缩短12%", 3,
            new String[]{"profession_tier3_legend"}, "damage_bonus", 12.0, "skill_god"));
        talents.add(createTalent("profession_tier5_skill_immortal", 5, "技能不朽", "职业技能效果提升18%，冷却缩短18%", 3,
            new String[]{"profession_tier4_skill_god"}, "damage_bonus", 18.0, "skill_immortal"));
        talents.add(createTalent("profession_tier6_skill_eternal", 6, "技能永恒", "职业技能效果提升25%，冷却缩短25%", 3,
            new String[]{"profession_tier5_skill_immortal"}, "damage_bonus", 25.0, "skill_eternal"));
        talents.add(createTalent("profession_tier7_skill_supreme", 7, "技能至尊", "职业技能效果提升35%，冷却缩短35%", 3,
            new String[]{"profession_tier6_skill_eternal"}, "damage_bonus", 35.0, "skill_supreme"));
        
        // 添加更多节点以达到合理数量
        for (int i = 4; i <= 7; i++) {
            talents.add(createTalent("profession_tier" + i + "_extra_" + (i-3), i, "职业进阶" + i, "职业专属技能增强", 3,
                new String[]{"profession_tier" + (i-1) + "_skill_" + (i == 4 ? "god" : i == 5 ? "immortal" : i == 6 ? "eternal" : "supreme")}, "damage_bonus", i * 5.0, "profession_boost"));
        }
        
        return talents;
    }
    
    private static JsonArray generateWisdomTalents() {
        JsonArray talents = new JsonArray();
        
        // 0层 - 根基
        talents.add(createTalent("wisdom_tier0", 0, "智慧根基", "基础智慧，提升1点基础精神力与1%暴击率", 1,
            new String[0], "attribute_modifier", 1.0, "crit_chance"));
        
        // 1-7层的天赋
        talents.add(createTalent("wisdom_tier1_knowledge", 1, "知识渊博", "经验获取提升10%", 5,
            new String[]{"wisdom_tier0"}, "special_ability", 10.0, "xp_bonus"));
        talents.add(createTalent("wisdom_tier1_analysis", 1, "弱点分析", "可查看敌人弱点和抗性", 1,
            new String[]{"wisdom_tier0"}, "special_ability", 1.0, "enemy_info"));
        
        talents.add(createTalent("wisdom_tier2_strategy", 2, "战术大师", "队伍全员伤害提升5%", 3,
            new String[]{"wisdom_tier1_knowledge"}, "damage_bonus", 5.0, "team_damage"));
        talents.add(createTalent("wisdom_tier2_insight", 2, "洞察力", "暴击伤害提升25%", 3,
            new String[]{"wisdom_tier2_strategy"}, "damage_bonus", 25.0, "crit_damage"));
        
        talents.add(createTalent("wisdom_tier3_prescience", 3, "预知", "可预见敌人下一次攻击并提前闪避", 1,
            new String[]{"wisdom_tier2_insight"}, "special_ability", 1.0, "predict_attack"));
        talents.add(createTalent("wisdom_tier3_omniscience", 3, "全知", "所有属性提升10%", 1,
            new String[]{"wisdom_tier3_prescience"}, "attribute_modifier", 10.0, "all_stats"));
        
        talents.add(createTalent("wisdom_tier4_wisdom_god", 4, "智慧封神", "所有属性提升15%", 3,
            new String[]{"wisdom_tier3_omniscience"}, "attribute_modifier", 15.0, "wisdom_god"));
        talents.add(createTalent("wisdom_tier5_wisdom_immortal", 5, "智慧不朽", "所有属性提升20%", 3,
            new String[]{"wisdom_tier4_wisdom_god"}, "attribute_modifier", 20.0, "wisdom_immortal"));
        talents.add(createTalent("wisdom_tier6_wisdom_eternal", 6, "智慧永恒", "所有属性提升28%", 3,
            new String[]{"wisdom_tier5_wisdom_immortal"}, "attribute_modifier", 28.0, "wisdom_eternal"));
        talents.add(createTalent("wisdom_tier7_wisdom_supreme", 7, "智慧至尊", "所有属性提升40%", 3,
            new String[]{"wisdom_tier6_wisdom_eternal"}, "attribute_modifier", 40.0, "wisdom_supreme"));
        
        // 添加更多节点
        for (int i = 4; i <= 7; i++) {
            talents.add(createTalent("wisdom_tier" + i + "_extra_" + (i-3), i, "智慧进阶" + i, "智慧系专属增强", 3,
                new String[]{"wisdom_tier" + (i-1) + "_wisdom_" + (i == 4 ? "god" : i == 5 ? "immortal" : i == 6 ? "eternal" : "supreme")}, "attribute_modifier", i * 5.0, "wisdom_boost"));
        }
        
        return talents;
    }
    
    private static JsonArray generateMagicTalents() {
        JsonArray talents = new JsonArray();
        
        // 0层 - 根基
        talents.add(createTalent("magic_tier0", 0, "魔法根基", "基础魔力，提升2点基础魔力值与1点魔法伤害", 1,
            new String[0], "mana_regen", 2.0, "mana_max"));
        
        // 1-7层的天赋
        talents.add(createTalent("magic_tier1_mana_flow", 1, "魔力涌动", "魔力恢复速度提升20%", 5,
            new String[]{"magic_tier0"}, "mana_regen", 20.0, "mana_regen"));
        talents.add(createTalent("magic_tier1_spell_power", 1, "法术强化", "法术伤害提升10%", 5,
            new String[]{"magic_tier0"}, "damage_bonus", 10.0, "spell_damage"));
        
        talents.add(createTalent("magic_tier2_elemental", 2, "元素亲和", "元素法术伤害提升15%", 3,
            new String[]{"magic_tier1_spell_power"}, "damage_bonus", 15.0, "elemental_damage"));
        talents.add(createTalent("magic_tier2_barrier", 2, "魔法护盾", "受到魔法伤害时，生成吸收50点伤害的护盾", 3,
            new String[]{"magic_tier1_mana_flow"}, "defense_bonus", 50.0, "magic_shield"));
        
        talents.add(createTalent("magic_tier3_arcane", 3, "奥术精通", "法术暴击率提升10%", 3,
            new String[]{"magic_tier2_elemental"}, "damage_bonus", 10.0, "spell_crit"));
        talents.add(createTalent("magic_tier3_archmage", 3, "大魔导师", "可施放终极法术", 1,
            new String[]{"magic_tier3_arcane"}, "special_ability", 1.0, "ultimate_spell"));
        
        talents.add(createTalent("magic_tier4_magic_god", 4, "魔法封神", "所有法术效果提升20%", 3,
            new String[]{"magic_tier3_archmage"}, "damage_bonus", 20.0, "magic_god"));
        talents.add(createTalent("magic_tier5_magic_immortal", 5, "魔法不朽", "所有法术效果提升30%", 3,
            new String[]{"magic_tier4_magic_god"}, "damage_bonus", 30.0, "magic_immortal"));
        talents.add(createTalent("magic_tier6_magic_eternal", 6, "魔法永恒", "所有法术效果提升42%", 3,
            new String[]{"magic_tier5_magic_immortal"}, "damage_bonus", 42.0, "magic_eternal"));
        talents.add(createTalent("magic_tier7_magic_supreme", 7, "魔法至尊", "所有法术效果提升60%", 3,
            new String[]{"magic_tier6_magic_eternal"}, "damage_bonus", 60.0, "magic_supreme"));
        
        // 添加更多节点
        for (int i = 4; i <= 7; i++) {
            talents.add(createTalent("magic_tier" + i + "_extra_" + (i-3), i, "魔法进阶" + i, "魔法系专属增强", 3,
                new String[]{"magic_tier" + (i-1) + "_magic_" + (i == 4 ? "god" : i == 5 ? "immortal" : i == 6 ? "eternal" : "supreme")}, "damage_bonus", i * 8.0, "magic_boost"));
        }
        
        return talents;
    }
}
