package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 天赋树JSON加载器 - 从JSON配置文件加载完整的320个天赋
 */
public class TalentTreeJsonLoader {
    
    /**
     * 从资源文件加载天赋树配置
     */
    public static void loadTalentTreeFromJson(ExtendedTalentTree talentTree) {
        try {
            // 尝试加载主配置文件
            var resource = ExtendedTalentTree.class.getResourceAsStream("/data/endshopattribute/talent_tree.json");
            
            if (resource == null) {
                EndshopJob.LOGGER.warn("[天赋树] 未找到天赋树配置文件，使用默认配置");
                return;
            }
            
            JsonObject rootConfig = JsonParser.parseReader(
                new InputStreamReader(resource, StandardCharsets.UTF_8)
            ).getAsJsonObject();
            
            // 加载各个分支
            if (rootConfig.has("branches")) {
                JsonObject branches = rootConfig.getAsJsonObject("branches");
                
                for (String branchId : branches.keySet()) {
                    JsonObject branchData = branches.getAsJsonObject(branchId);
                    loadBranchTalents(talentTree, branchId, branchData);
                }
            }
            
            EndshopJob.LOGGER.info("[天赋树] 已从JSON配置加载天赋数据");
            
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋树] 加载JSON配置失败: {}", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 加载单个分支的所有天赋
     */
    private static void loadBranchTalents(ExtendedTalentTree talentTree, String branchId, JsonObject branchData) {
        if (!branchData.has("talents")) {
            return;
        }
        
        JsonArray talentsArray = branchData.getAsJsonArray("talents");
        int loadedCount = 0;
        
        for (JsonElement element : talentsArray) {
            JsonObject talentData = element.getAsJsonObject();
            TalentNode node = parseTalentNode(talentData, branchId);
            
            if (node != null) {
                talentTree.addNodeDirectly(node);
                loadedCount++;
            }
        }
        
        EndshopJob.LOGGER.debug("[天赋树] 分支 {} 加载了 {} 个天赋", branchId, loadedCount);
    }
    
    /**
     * 解析单个天赋节点
     */
    private static TalentNode parseTalentNode(JsonObject data, String branchId) {
        try {
            // 解析基本信息
            String nodeId = data.get("id").getAsString();
            int tier = data.get("tier").getAsInt();
            String name = data.get("name").getAsString();
            String description = data.get("description").getAsString();
            int maxRank = data.has("max_rank") ? data.get("max_rank").getAsInt() : 1;
            
            // 解析前置条件
            ResourceLocation[] prerequisites = new ResourceLocation[0];
            if (data.has("prerequisites")) {
                JsonArray prereqArray = data.getAsJsonArray("prerequisites");
                prerequisites = new ResourceLocation[prereqArray.size()];
                for (int i = 0; i < prereqArray.size(); i++) {
                    prerequisites[i] = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID,
                        prereqArray.get(i).getAsString()
                    );
                }
            }
            
            // 解析效果
            TalentNode.TalentEffect effect = parseEffect(data.getAsJsonObject("effect"));

            String exclusiveGroup = data.has("exclusive_group") ? data.get("exclusive_group").getAsString() : null;
            boolean entryNode = data.has("entry") && data.get("entry").getAsBoolean();
            
            // 创建节点
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, nodeId);
            
            return new TalentNode(
                id,
                branchId,
                tier,
                Component.literal(name),
                description,
                maxRank,
                null, // 图标暂时为null
                prerequisites,
                effect,
                exclusiveGroup,
                entryNode
            );
            
        } catch (Exception e) {
            EndshopJob.LOGGER.warn("[天赋树] 解析天赋节点失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 解析天赋效果
     */
    private static TalentNode.TalentEffect parseEffect(JsonObject effectData) {
        String typeStr = effectData.get("type").getAsString();
        double value = effectData.get("value").getAsDouble();
        String attribute = effectData.has("attribute") ? effectData.get("attribute").getAsString() : "";
        
        TalentNode.TalentEffect.EffectType type = switch (typeStr.toLowerCase()) {
            case "attribute_modifier" -> TalentNode.TalentEffect.EffectType.ATTRIBUTE_MODIFIER;
            case "damage_bonus" -> TalentNode.TalentEffect.EffectType.DAMAGE_BONUS;
            case "defense_bonus" -> TalentNode.TalentEffect.EffectType.DEFENSE_BONUS;
            case "speed_bonus" -> TalentNode.TalentEffect.EffectType.SPEED_BONUS;
            case "cooldown_reduction" -> TalentNode.TalentEffect.EffectType.COOLDOWN_REDUCTION;
            case "mana_regen" -> TalentNode.TalentEffect.EffectType.MANA_REGEN;
            case "learn_skill" -> TalentNode.TalentEffect.EffectType.LEARN_SKILL;
            case "special_ability" -> TalentNode.TalentEffect.EffectType.SPECIAL_ABILITY;
            default -> TalentNode.TalentEffect.EffectType.ATTRIBUTE_MODIFIER;
        };
        
        return new TalentNode.TalentEffect(type, value, attribute);
    }
    
    /**
     * 生成示例JSON配置文件（用于参考）
     */
    public static void generateExampleConfig() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"branches\": {\n");
        
        // 战斗系示例
        json.append("    \"combat\": {\n");
        json.append("      \"name\": \"战斗\",\n");
        json.append("      \"talents\": [\n");
        json.append("        {\n");
        json.append("          \"id\": \"combat_tier0\",\n");
        json.append("          \"tier\": 0,\n");
        json.append("          \"name\": \"战斗\",\n");
        json.append("          \"description\": \"基础战力，提升1点基础攻击力与1点基础防御力\",\n");
        json.append("          \"max_rank\": 1,\n");
        json.append("          \"prerequisites\": [],\n");
        json.append("          \"effect\": {\n");
        json.append("            \"type\": \"attribute_modifier\",\n");
        json.append("            \"value\": 1.0,\n");
        json.append("            \"attribute\": \"attack_damage\"\n");
        json.append("          }\n");
        json.append("        },\n");
        json.append("        {\n");
        json.append("          \"id\": \"combat_tier1_resilience\",\n");
        json.append("          \"tier\": 1,\n");
        json.append("          \"name\": \"战斗韧性\",\n");
        json.append("          \"description\": \"基础防御力额外+1，受到的物理伤害降低1%\",\n");
        json.append("          \"max_rank\": 1,\n");
        json.append("          \"prerequisites\": [\"combat_tier0\"],\n");
        json.append("          \"effect\": {\n");
        json.append("            \"type\": \"defense_bonus\",\n");
        json.append("            \"value\": 1.0,\n");
        json.append("            \"attribute\": \"armor\"\n");
        json.append("          }\n");
        json.append("        }\n");
        json.append("      ]\n");
        json.append("    }\n");
        
        json.append("  }\n");
        json.append("}\n");
        
        EndshopJob.LOGGER.info("[天赋树] 示例JSON配置:\n{}", json.toString());
    }
}
