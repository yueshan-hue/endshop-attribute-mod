package com.endshop.job.gacha;

import com.endshop.job.EndshopJob;
import net.minecraft.resources.ResourceLocation;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * 自定义干员管理器
 * 支持从配置文件动态加载自定义干员
 */
public class CustomOperatorManager {
    
    private static final String CUSTOM_OPERATORS_DIR = "config/endshopattribute/custom_operators";
    
    /** 存储自定义干员信息 */
    private static final Map<String, CustomOperatorInfo> customOperators = new HashMap<>();
    
    /**
     * 初始化并加载所有自定义干员
     */
    public static void initCustomOperators() {
        Path operatorsDir = Path.of(CUSTOM_OPERATORS_DIR);
        
        // 创建目录
        try {
            Files.createDirectories(operatorsDir);
        } catch (IOException e) {
            EndshopJob.LOGGER.error("[自定义干员] 无法创建自定义干员目录: {}", CUSTOM_OPERATORS_DIR, e);
            return;
        }
        
        // 生成示例配置文件（如果不存在）
        File sampleFile = new File(CUSTOM_OPERATORS_DIR + "/sample_custom_operator.txt");
        if (!sampleFile.exists()) {
            generateSampleConfig();
        }
        
        // 加载所有 .txt 配置文件
        try (Stream<Path> paths = Files.walk(operatorsDir)) {
            int loadedCount = 0;
            for (Path configFile : paths.filter(p -> p.toString().endsWith(".txt")).toList()) {
                if (loadCustomOperator(configFile)) {
                    loadedCount++;
                }
            }
            EndshopJob.LOGGER.info("[自定义干员] 从配置文件加载了 {} 个自定义干员", loadedCount);
        } catch (IOException e) {
            EndshopJob.LOGGER.error("[自定义干员] 读取自定义干员目录失败", e);
        }
    }
    
    /**
     * 从配置文件加载单个自定义干员
     */
    private static boolean loadCustomOperator(Path configFile) {
        String operatorId = null;
        String operatorName = null;
        int rarity = 3;
        String texturePath = null;
        String description = "";
        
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
                    case "operator_id" -> operatorId = value;
                    case "operator_name" -> operatorName = value;
                    case "rarity" -> rarity = Integer.parseInt(value);
                    case "texture_path" -> texturePath = value;
                    case "description" -> description = value;
                }
            }
            
            // 验证必填字段
            if (operatorId == null || operatorId.isEmpty()) {
                EndshopJob.LOGGER.warn("[自定义干员] 配置文件 {} 缺少 operator_id", configFile.getFileName());
                return false;
            }
            if (operatorName == null || operatorName.isEmpty()) {
                EndshopJob.LOGGER.warn("[自定义干员] 配置文件 {} 缺少 operator_name", configFile.getFileName());
                return false;
            }
            if (texturePath == null || texturePath.isEmpty()) {
                EndshopJob.LOGGER.warn("[自定义干员] 配置文件 {} 缺少 texture_path", configFile.getFileName());
                return false;
            }
            
            // 验证稀有度
            if (rarity < 3 || rarity > 6) {
                EndshopJob.LOGGER.warn("[自定义干员] 干员 {} 的稀有度 {} 无效，必须在3-6之间", operatorId, rarity);
                return false;
            }
            
            // 检查是否已存在
            if (customOperators.containsKey(operatorId)) {
                EndshopJob.LOGGER.warn("[自定义干员] 干员 {} 已存在，跳过加载", operatorId);
                return false;
            }
            
            // 创建干员信息
            CustomOperatorInfo info = new CustomOperatorInfo();
            info.operatorId = operatorId;
            info.operatorName = operatorName;
            info.rarity = rarity;
            info.texturePath = texturePath;
            info.description = description;
            
            // 验证贴图文件是否存在
            Path textureFile = Path.of(texturePath);
            if (!Files.exists(textureFile)) {
                EndshopJob.LOGGER.warn("[自定义干员] 干员 {} 的贴图文件不存在: {}", operatorId, texturePath);
                // 不返回false，允许继续加载，但会在日志中警告
            }
            
            customOperators.put(operatorId, info);
            
            EndshopJob.LOGGER.info("[自定义干员] 成功加载: {} ({}) - {}星", operatorId, operatorName, rarity);
            
            return true;
            
        } catch (IOException e) {
            EndshopJob.LOGGER.error("[自定义干员] 读取配置文件失败: {}", configFile, e);
            return false;
        } catch (NumberFormatException e) {
            EndshopJob.LOGGER.error("[自定义干员] 配置文件格式错误: {}", configFile, e);
            return false;
        }
    }
    
    /**
     * 生成示例配置文件
     */
    private static void generateSampleConfig() {
        String sampleContent = """
                # =====================================
                # 自定义干员配置文件
                # =====================================
                # 将此文件放在 config/endshopattribute/custom_operators/ 目录下
                # 文件名格式: <干员ID>.txt
                # 
                # 修改配置后需要重启游戏才能生效
                # =====================================
                
                # 干员唯一标识符（必填，只能包含字母、数字、下划线）
                operator_id=my_custom_operator
                
                # 干员中文名称（必填，显示在游戏中的名称）
                operator_name=我的自定义干员
                
                # 稀有度（必填，范围：3-6）
                rarity=5
                
                # 贴图文件路径（必填，PNG格式，建议尺寸：128x128或256x256）
                # 可以是绝对路径或相对路径
                # 示例：C:/Users/YourName/Pictures/operator.png
                # 或：./config/endshopattribute/custom_operators/textures/my_operator.png
                texture_path=./config/endshopattribute/custom_operators/textures/sample_operator.png
                
                # 干员描述（可选，显示在档案中）
                description=这是一个通过配置文件创建的自定义干员！
                """;
        
        try {
            Files.writeString(Path.of(CUSTOM_OPERATORS_DIR + "/sample_custom_operator.txt"), sampleContent);
            
            // 创建示例贴图目录
            Path texturesDir = Path.of(CUSTOM_OPERATORS_DIR + "/textures");
            Files.createDirectories(texturesDir);
            
            EndshopJob.LOGGER.info("[自定义干员] 已生成示例配置文件: {}", CUSTOM_OPERATORS_DIR + "/sample_custom_operator.txt");
            EndshopJob.LOGGER.info("[自定义干员] 请将您的贴图文件放在: {}", texturesDir);
        } catch (IOException e) {
            EndshopJob.LOGGER.error("[自定义干员] 生成示例配置文件失败", e);
        }
    }
    
    /**
     * 获取所有自定义干员
     */
    public static Map<String, CustomOperatorInfo> getAllCustomOperators() {
        return Collections.unmodifiableMap(customOperators);
    }
    
    /**
     * 获取指定ID的自定义干员
     */
    public static CustomOperatorInfo getCustomOperator(String operatorId) {
        return customOperators.get(operatorId);
    }
    
    /**
     * 检查是否为自定义干员
     */
    public static boolean isCustomOperator(String operatorId) {
        return customOperators.containsKey(operatorId);
    }
    
    /**
     * 将自定义干员注册到指定卡池
     */
    public static void registerToPool(GachaPool pool, String operatorId) {
        CustomOperatorInfo info = customOperators.get(operatorId);
        if (info != null) {
            pool.addOperator(info.operatorId, info.rarity);
            // 设置自定义贴图
            pool.setOperatorTexture(info.operatorId, info.texturePath);
            EndshopJob.LOGGER.debug("[自定义干员] 已将 {} 注册到卡池 {}", operatorId, pool.getPoolId());
        }
    }
    
    /**
     * 自定义干员信息类
     */
    public static class CustomOperatorInfo {
        public String operatorId;
        public String operatorName;
        public int rarity;
        public String texturePath;
        public String description;
        
        /**
         * 获取贴图资源位置
         */
        public ResourceLocation getTextureLocation() {
            try {
                return ResourceLocation.parse(texturePath);
            } catch (Exception e) {
                EndshopJob.LOGGER.error("[自定义干员] 无效的贴图路径: {}", texturePath);
                return null;
            }
        }
    }
}
