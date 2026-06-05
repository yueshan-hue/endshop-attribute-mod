package com.endshop.job.talent.extended;

import com.endshop.job.EndshopJob;
import com.google.gson.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Path;
import java.util.*;

/**
 * 天赋数据JSON加载器
 */
public class TalentDataLoader {
    
    private static final String TALENT_DATA_FILE = "talent_data.json";
    
    /**
     * 从JSON文件加载天赋数据
     * @return 是否成功加载数据
     */
    public static boolean loadTalentsFromJson(ExtendedTalentTree tree) {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve(TALENT_DATA_FILE);
        File configFile = configPath.toFile();
        
        if (!configFile.exists()) {
            EndshopJob.LOGGER.info("[天赋树] 未找到天赋数据文件，将使用默认示例数据");
            return false;
        }
        
        try (Reader reader = new FileReader(configFile)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            
            // 加载所有分支的天赋
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                String branchId = entry.getKey();
                JsonArray talentsArray = entry.getValue().getAsJsonArray();
                
                for (JsonElement element : talentsArray) {
                    JsonObject talentObj = element.getAsJsonObject();
                    TalentNode node = parseTalentNode(talentObj, branchId);
                    
                    if (node != null) {
                        // 通过反射添加到tree（因为addTalentNode是私有的）
                        addNodeToTree(tree, node);
                    }
                }
            }
            
            EndshopJob.LOGGER.info("[天赋树] 已从JSON加载 {} 个天赋节点", tree.getTotalNodeCount());
            return tree.getTotalNodeCount() > 0;
            
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋树] 加载天赋数据失败: {}", e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 解析单个天赋节点
     */
    private static TalentNode parseTalentNode(JsonObject obj, String branchId) {
        try {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                EndshopJob.MODID, 
                obj.get("id").getAsString()
            );
            
            int tier = obj.get("tier").getAsInt();
            String name = obj.get("name").getAsString();
            String description = obj.get("description").getAsString();
            int maxRank = obj.has("maxRank") ? obj.get("maxRank").getAsInt() : 1;
            
            // 解析前置节点
            ResourceLocation[] prerequisites = new ResourceLocation[0];
            if (obj.has("prerequisites")) {
                JsonArray prereqArray = obj.getAsJsonArray("prerequisites");
                prerequisites = new ResourceLocation[prereqArray.size()];
                for (int i = 0; i < prereqArray.size(); i++) {
                    prerequisites[i] = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID,
                        prereqArray.get(i).getAsString()
                    );
                }
            }
            
            // 解析效果
            TalentNode.TalentEffect effect = parseEffect(obj.getAsJsonObject("effect"));
            
            return new TalentNode(
                id,
                branchId,
                tier,
                Component.literal(name),
                description,
                maxRank,
                null, // icon暂时为null
                prerequisites,
                effect
            );
            
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋树] 解析天赋节点失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 解析天赋效果
     */
    private static TalentNode.TalentEffect parseEffect(JsonObject effectObj) {
        String typeStr = effectObj.get("type").getAsString();
        double value = effectObj.get("value").getAsDouble();
        String attribute = effectObj.has("attribute") ? effectObj.get("attribute").getAsString() : "";
        
        TalentNode.TalentEffect.EffectType type = switch (typeStr.toLowerCase()) {
            case "attribute_modifier" -> TalentNode.TalentEffect.EffectType.ATTRIBUTE_MODIFIER;
            case "damage_bonus" -> TalentNode.TalentEffect.EffectType.DAMAGE_BONUS;
            case "defense_bonus" -> TalentNode.TalentEffect.EffectType.DEFENSE_BONUS;
            case "speed_bonus" -> TalentNode.TalentEffect.EffectType.SPEED_BONUS;
            case "cooldown_reduction" -> TalentNode.TalentEffect.EffectType.COOLDOWN_REDUCTION;
            case "mana_regen" -> TalentNode.TalentEffect.EffectType.MANA_REGEN;
            case "special_ability" -> TalentNode.TalentEffect.EffectType.SPECIAL_ABILITY;
            default -> TalentNode.TalentEffect.EffectType.ATTRIBUTE_MODIFIER;
        };
        
        return new TalentNode.TalentEffect(type, value, attribute);
    }
    
    /**
     * 通过反射添加节点到树（临时方案）
     */
    private static void addNodeToTree(ExtendedTalentTree tree, TalentNode node) {
        try {
            var method = ExtendedTalentTree.class.getDeclaredMethod("addTalentNode", TalentNode.class);
            method.setAccessible(true);
            method.invoke(tree, node);
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋树] 添加节点失败: {}", e.getMessage());
        }
    }
    
    /**
     * 创建示例天赋数据文件
     * @return 是否成功创建
     */
    private static boolean createExampleTalentData(File file) {
        try {
            JsonObject root = new JsonObject();
            
            // 战斗系示例
            JsonArray combatTalents = new JsonArray();
            
            // 0层 - 根基
            JsonObject tier0 = new JsonObject();
            tier0.addProperty("id", "combat_tier0");
            tier0.addProperty("tier", 0);
            tier0.addProperty("name", "战斗");
            tier0.addProperty("description", "基础战力，提升1点基础攻击力与1点基础防御力");
            tier0.addProperty("maxRank", 1);
            tier0.add("prerequisites", new JsonArray());
            
            JsonObject effect0 = new JsonObject();
            effect0.addProperty("type", "attribute_modifier");
            effect0.addProperty("value", 1.0);
            effect0.addProperty("attribute", "attack_damage");
            tier0.add("effect", effect0);
            
            combatTalents.add(tier0);
            
            // 1层 - 战斗韧性
            JsonObject tier1a = new JsonObject();
            tier1a.addProperty("id", "combat_tier1_resilience");
            tier1a.addProperty("tier", 1);
            tier1a.addProperty("name", "战斗韧性");
            tier1a.addProperty("description", "基础防御力额外+1，受到的物理伤害降低1%");
            tier1a.addProperty("maxRank", 1);
            
            JsonArray prereq1a = new JsonArray();
            prereq1a.add("combat_tier0");
            tier1a.add("prerequisites", prereq1a);
            
            JsonObject effect1a = new JsonObject();
            effect1a.addProperty("type", "defense_bonus");
            effect1a.addProperty("value", 1.0);
            effect1a.addProperty("attribute", "armor");
            tier1a.add("effect", effect1a);
            
            combatTalents.add(tier1a);
            
            // 1层 - 近战精通
            JsonObject tier1b = new JsonObject();
            tier1b.addProperty("id", "combat_tier1_melee");
            tier1b.addProperty("tier", 1);
            tier1b.addProperty("name", "近战精通");
            tier1b.addProperty("description", "基础攻击力额外+1，近战攻击时有3%概率造成小额额外伤害");
            tier1b.addProperty("maxRank", 1);
            
            JsonArray prereq1b = new JsonArray();
            prereq1b.add("combat_tier0");
            tier1b.add("prerequisites", prereq1b);
            
            JsonObject effect1b = new JsonObject();
            effect1b.addProperty("type", "damage_bonus");
            effect1b.addProperty("value", 1.0);
            effect1b.addProperty("attribute", "melee_damage");
            tier1b.add("effect", effect1b);
            
            combatTalents.add(tier1b);
            
            root.add("combat", combatTalents);
            
            // 其他分支可以类似添加...
            
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            try (Writer writer = new FileWriter(file)) {
                writer.write(gson.toJson(root));
            }
            
            EndshopJob.LOGGER.info("[天赋树] 已创建示例天赋数据文件: {}", file.getAbsolutePath());
            return true;
            
        } catch (Exception e) {
            EndshopJob.LOGGER.error("[天赋树] 创建示例数据失败: {}", e.getMessage());
            return false;
        }
    }
}
