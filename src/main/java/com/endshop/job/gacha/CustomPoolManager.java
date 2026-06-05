package com.endshop.job.gacha;

import com.endshop.job.EndshopJob;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * 自定义卡池管理器
 * 支持从配置文件动态加载卡池
 */
public class CustomPoolManager {
    
    private static final String CUSTOM_POOLS_DIR = "config/endshopattribute/gacha_pools";
    
    /**
     * 初始化并加载所有自定义卡池
     */
    public static void initCustomPools() {
        Path poolsDir = Path.of(CUSTOM_POOLS_DIR);
        
        // 创建目录
        try {
            Files.createDirectories(poolsDir);
        } catch (IOException e) {
            EndshopJob.LOGGER.error("[抽卡] 无法创建自定义卡池目录: {}", CUSTOM_POOLS_DIR, e);
            return;
        }
        
        // 生成示例配置文件（如果不存在）
        File sampleFile = new File(CUSTOM_POOLS_DIR + "/sample_custom_pool.txt");
        if (!sampleFile.exists()) {
            generateSampleConfig();
        }
        
        // 加载所有 .txt 配置文件
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(poolsDir, "*.txt")) {
            int loadedCount = 0;
            for (Path configFile : stream) {
                if (loadCustomPool(configFile)) {
                    loadedCount++;
                }
            }
            EndshopJob.LOGGER.info("[抽卡] 从配置文件加载了 {} 个自定义卡池", loadedCount);
        } catch (IOException e) {
            EndshopJob.LOGGER.error("[抽卡] 读取自定义卡池目录失败", e);
        }
    }
    
    /**
     * 从配置文件加载单个卡池
     */
    private static boolean loadCustomPool(Path configFile) {
        String poolId = null;
        String poolName = null;
        boolean allowItems = false;
        double itemChance = 0.3;
        
        // 存储卡池内容
        List<String[]> operators = new ArrayList<>(); // [operatorId, rarity]
        List<String[]> items = new ArrayList<>(); // [itemId, rarity, count]
        List<String[]> operatorTextures = new ArrayList<>(); // [operatorId, texturePath]
        List<String[]> itemTextures = new ArrayList<>(); // [itemId, texturePath]
        
        try {
            List<String> lines = Files.readAllLines(configFile);
            
            for (String line : lines) {
                line = line.trim();
                
                // 跳过空行和注释
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                String[] parts = line.split("=", 2);
                if (parts.length < 2) continue;
                
                String key = parts[0].trim();
                String value = parts[1].trim();
                
                switch (key.toLowerCase()) {
                    case "pool_id" -> poolId = value;
                    case "pool_name" -> poolName = value;
                    case "allow_items" -> allowItems = Boolean.parseBoolean(value);
                    case "item_pull_chance" -> itemChance = Double.parseDouble(value);
                    case "operator" -> {
                        // 格式: operator=<干员ID>:<稀有度>
                        String[] opParts = value.split(":");
                        if (opParts.length == 2) {
                            operators.add(opParts);
                        }
                    }
                    case "item" -> {
                        // 格式: item=<物品ID>:<稀有度>:<数量>
                        String[] itemParts = value.split(":");
                        if (itemParts.length == 3) {
                            items.add(itemParts);
                        }
                    }
                    case "operator_texture" -> {
                        // 格式: operator_texture=<干员ID>:<贴图路径>
                        String[] texParts = value.split(":", 2);
                        if (texParts.length == 2) {
                            operatorTextures.add(texParts);
                        }
                    }
                    case "item_texture" -> {
                        // 格式: item_texture=<物品ID>:<贴图路径>
                        String[] texParts = value.split(":", 2);
                        if (texParts.length == 2) {
                            itemTextures.add(texParts);
                        }
                    }
                }
            }
            
            // 验证必填字段
            if (poolId == null || poolId.isEmpty()) {
                EndshopJob.LOGGER.warn("[抽卡] 配置文件 {} 缺少 pool_id", configFile.getFileName());
                return false;
            }
            if (poolName == null || poolName.isEmpty()) {
                poolName = poolId; // 使用ID作为名称
            }
            
            // 检查是否已存在
            if (GachaPoolRegistry.hasPool(poolId)) {
                EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 已存在，跳过加载", poolId);
                return false;
            }
            
            // 创建卡池
            GachaPool pool = new GachaPool(poolId, poolName);
            pool.setAllowItems(allowItems);
            
            // 添加干员
            for (String[] op : operators) {
                try {
                    String opId = op[0];
                    int rarity = Integer.parseInt(op[1]);
                    pool.addOperator(opId, rarity);
                } catch (Exception e) {
                    EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 添加干员失败: {}", poolId, Arrays.toString(op));
                }
            }
            
            // 添加物品
            for (String[] item : items) {
                try {
                    String itemId = item[0];
                    int rarity = Integer.parseInt(item[1]);
                    int count = Integer.parseInt(item[2]);
                    pool.addItem(itemId, rarity, count);
                } catch (Exception e) {
                    EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 添加物品失败: {}", poolId, Arrays.toString(item));
                }
            }
            
            // 设置干员贴图
            for (String[] tex : operatorTextures) {
                try {
                    String opId = tex[0];
                    String texPath = tex[1];
                    pool.setOperatorTexture(opId, texPath);
                } catch (Exception e) {
                    EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 设置干员贴图失败: {}", poolId, Arrays.toString(tex));
                }
            }
            
            // 设置物品贴图
            for (String[] tex : itemTextures) {
                try {
                    String itemId = tex[0];
                    String texPath = tex[1];
                    pool.setItemTexture(itemId, texPath);
                } catch (Exception e) {
                    EndshopJob.LOGGER.warn("[抽卡] 卡池 {} 设置物品贴图失败: {}", poolId, Arrays.toString(tex));
                }
            }
            
            // 注册卡池
            GachaPoolRegistry.register(pool);
            
            EndshopJob.LOGGER.info("[抽卡] 成功加载自定义卡池: {} ({}) - {}干员, {}物品", 
                    poolId, poolName, operators.size(), items.size());
            
            return true;
            
        } catch (IOException e) {
            EndshopJob.LOGGER.error("[抽卡] 读取配置文件失败: {}", configFile, e);
            return false;
        }
    }
    
    /**
     * 生成示例配置文件
     */
    private static void generateSampleConfig() {
        String sampleContent = """
                # =====================================
                # 自定义抽卡卡池配置文件
                # =====================================
                # 将此文件放在 config/endshopattribute/gacha_pools/ 目录下
                # 文件名格式: <卡池ID>.txt
                # 
                # 修改配置后需要重启游戏才能生效
                # =====================================
                
                # 卡池唯一标识符（必填，只能包含字母、数字、下划线）
                pool_id=custom_pool_1
                
                # 卡池显示名称（必填）
                pool_name=自定义寻访
                
                # 是否允许抽取物品（true/false）
                allow_items=true
                
                # 物品抽取概率（0.0-1.0，默认0.3表示30%）
                item_pull_chance=0.3
                
                # =====================================
                # 干员配置
                # 格式: operator=<干员ID>:<稀有度>
                # 稀有度范围: 3-6
                # =====================================
                operator=my_mod:custom_operator_1:6
                operator=my_mod:custom_operator_2:5
                operator=my_mod:custom_operator_3:4
                operator=my_mod:custom_operator_4:3
                
                # =====================================
                # 物品配置
                # 格式: item=<物品ID>:<稀有度>:<数量>
                # =====================================
                item=minecraft:diamond:6:1
                item=minecraft:gold_ingot:5:5
                item=minecraft:iron_ingot:4:10
                item=minecraft:coal:3:20
                
                # =====================================
                # 自定义贴图配置（可选）
                # 格式: operator_texture=<干员ID>:<贴图路径>
                # 贴图路径格式: <命名空间>:textures/gui/operators/<文件名>.png
                # =====================================
                operator_texture=my_mod:custom_operator_1:mymod:textures/gui/operators/custom_1.png
                operator_texture=my_mod:custom_operator_2:mymod:textures/gui/operators/custom_2.png
                
                # 物品贴图（可选）
                # 格式: item_texture=<物品ID>:<贴图路径>
                item_texture=minecraft:diamond:mymod:textures/gui/items/diamond_custom.png
                """;
        
        try {
            Files.writeString(Path.of(CUSTOM_POOLS_DIR + "/sample_custom_pool.txt"), sampleContent);
            EndshopJob.LOGGER.info("[抽卡] 已生成示例配置文件: {}", CUSTOM_POOLS_DIR + "/sample_custom_pool.txt");
        } catch (IOException e) {
            EndshopJob.LOGGER.error("[抽卡] 生成示例配置文件失败", e);
        }
    }
}
