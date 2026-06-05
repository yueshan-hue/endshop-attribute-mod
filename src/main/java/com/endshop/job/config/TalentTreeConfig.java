package com.endshop.job.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;

import java.io.*;
import java.nio.file.Path;

/**
 * 天赋树布局配置
 */
public class TalentTreeConfig {
    
    private static final String CONFIG_FILE = "talent_tree_layout.json";
    private static TalentTreeConfig INSTANCE;
    
    // UI尺寸配置 - 缩小尺寸防止溢出
    public int imageWidth = 200;  // 400 / 2
    public int imageHeight = 160;  // 320 / 2
    
    // 节点配置
    public int nodeRadius = 4;   // 8 / 2 - 缩小节点半径
    public int maxTier = 8;      // 最大层级（0-8 共9层，对应 T1~T9）
    
    // 间距配置 - 更紧凑布局
    public int branchSpacingX = 15;   // 30 / 2 - 分支之间的水平间距
    public int tierSpacingY = 12;     // 25 / 2 - 层级之间的垂直间距（8层*12.5=100像素）
    
    // 位置配置（相对于窗口中心的偏移）
    public int startXOffset = 57;   // 115 / 2 - X轴偏移
    public int startYOffset = 70;   // 140 / 2 - Y轴偏移
    
    // 颜色配置
    public ColorConfig colors = new ColorConfig();
    
    // 分支配置（六大根基）
    public BranchConfig[] branches = new BranchConfig[] {
        new BranchConfig("combat", "战斗"),
        new BranchConfig("forging", "锻造"),
        new BranchConfig("agility", "敏捷"),
        new BranchConfig("profession", "职业"),
        new BranchConfig("wisdom", "智慧"),
        new BranchConfig("magic", "魔法")
    };
    
    public static class ColorConfig {
        // 节点颜色 - Minecraft风格
        public int unlockedMaxRank = 0x00FF00;      // 已解锁满级（亮绿）
        public int unlockedPartial = 0x008800;      // 已解锁未满级（暗绿）
        public int canUnlockHover = 0xFFFF00;       // 可解锁悬停（亮黄）
        public int canUnlock = 0x888800;            // 可解锁（暗黄）
        public int lockedHover = 0x666666;          // 锁定悬停（浅灰）
        public int locked = 0x333333;               // 锁定（深灰）
        
        // 连接线颜色
        public int connectionUnlocked = 0xFF55FFFF;   // 已解锁连接（亮青，M&S 风格）
        public int connectionLocked = 0xFF2A2A30;     // 未解锁连接
        public int connectionGlow = 0x8055FFFF;       // 连接线发光
        
        // 边框颜色
        public int borderUnlocked = 0x00AAAA;       // 已解锁边框（MC青色）
        public int borderCanUnlock = 0xFFFF00;      // 可解锁边框
        public int borderLocked = 0x666666;         // 锁定边框
        
        // 文字颜色
        public int textWhite = 0xFFFFFF;            // 白色文字
        public int textGray = 0xAAAAAA;             // 灰色文字
        public int textCyan = 0x00AAAA;             // 青色文字（MC青色）
        public int textOrange = 0xFF8800;           // 橙色文字
        
        // 背景颜色
        public int branchSelectedBg = 0x4000AAAA;   // 选中分支背景（MC青色半透明）
        public int branchNormalBg = 0x802D2D2D;     // 普通分支背景（深板岩质感半透明）
        public int tooltipBg = 0xCC000000;          // 提示框背景
    }
    
    public static class BranchConfig {
        public String id;
        public String name;
        
        public BranchConfig() {}
        
        public BranchConfig(String id, String name) {
            this.id = id;
            this.name = name;
        }
    }
    
    /**
     * 获取配置实例
     */
    public static TalentTreeConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new TalentTreeConfig();
            INSTANCE.loadConfig();
        }
        return INSTANCE;
    }
    
    /**
     * 加载配置文件
     */
    private void loadConfig() {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE);
        File configFile = configPath.toFile();
        
        if (configFile.exists()) {
            try (Reader reader = new FileReader(configFile)) {
                Gson gson = new Gson();
                TalentTreeConfig loaded = gson.fromJson(reader, TalentTreeConfig.class);
                
                // 合并配置（保留默认值）
                if (loaded != null) {
                    mergeConfig(loaded);
                }
            } catch (Exception e) {
                System.err.println("[天赋树配置] 加载配置文件失败，使用默认配置: " + e.getMessage());
            }
        } else {
            // 创建默认配置文件
            saveConfig();
        }
    }
    
    /**
     * 保存配置文件
     */
    public void saveConfig() {
        try {
            Path configPath = FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE);
            File configFile = configPath.toFile();
            
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String json = gson.toJson(this);
            
            try (Writer writer = new FileWriter(configFile)) {
                writer.write(json);
            }
            
            System.out.println("[天赋树配置] 配置文件已保存: " + configFile.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("[天赋树配置] 保存配置文件失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 合并配置（只覆盖存在的字段）
     */
    private void mergeConfig(TalentTreeConfig other) {
        if (other.imageWidth > 0) this.imageWidth = other.imageWidth;
        if (other.imageHeight > 0) this.imageHeight = other.imageHeight;
        if (other.nodeRadius > 0) this.nodeRadius = other.nodeRadius;
        if (other.maxTier > 0) this.maxTier = other.maxTier;
        if (other.branchSpacingX > 0) this.branchSpacingX = other.branchSpacingX;
        if (other.tierSpacingY > 0) this.tierSpacingY = other.tierSpacingY;
        if (other.startXOffset != 0) this.startXOffset = other.startXOffset;
        if (other.startYOffset != 0) this.startYOffset = other.startYOffset;
        
        if (other.colors != null) {
            mergeColors(other.colors);
        }
        
        if (other.branches != null && other.branches.length > 0) {
            this.branches = other.branches;
        }
    }
    
    /**
     * 合并颜色配置
     */
    private void mergeColors(ColorConfig other) {
        if (other.unlockedMaxRank != 0) this.colors.unlockedMaxRank = other.unlockedMaxRank;
        if (other.unlockedPartial != 0) this.colors.unlockedPartial = other.unlockedPartial;
        if (other.canUnlockHover != 0) this.colors.canUnlockHover = other.canUnlockHover;
        if (other.canUnlock != 0) this.colors.canUnlock = other.canUnlock;
        if (other.lockedHover != 0) this.colors.lockedHover = other.lockedHover;
        if (other.locked != 0) this.colors.locked = other.locked;
        if (other.connectionUnlocked != 0) this.colors.connectionUnlocked = other.connectionUnlocked;
        if (other.connectionLocked != 0) this.colors.connectionLocked = other.connectionLocked;
        if (other.connectionGlow != 0) this.colors.connectionGlow = other.connectionGlow;
        if (other.borderUnlocked != 0) this.colors.borderUnlocked = other.borderUnlocked;
        if (other.borderCanUnlock != 0) this.colors.borderCanUnlock = other.borderCanUnlock;
        if (other.borderLocked != 0) this.colors.borderLocked = other.borderLocked;
        if (other.textWhite != 0) this.colors.textWhite = other.textWhite;
        if (other.textGray != 0) this.colors.textGray = other.textGray;
        if (other.textCyan != 0) this.colors.textCyan = other.textCyan;
        if (other.textOrange != 0) this.colors.textOrange = other.textOrange;
        if (other.branchSelectedBg != 0) this.colors.branchSelectedBg = other.branchSelectedBg;
        if (other.branchNormalBg != 0) this.colors.branchNormalBg = other.branchNormalBg;
        if (other.tooltipBg != 0) this.colors.tooltipBg = other.tooltipBg;
    }
}
