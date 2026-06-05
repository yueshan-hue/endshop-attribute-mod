package com.endshop.job.affix.chaos;

import com.endshop.job.affix.AttributeAffix;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import java.util.*;

public class ChaosAffix {
    private final ChaosAffixType type;
    private final String customName; // 用于自定义词缀
    private double value; // 改为可修改
    private int tier; // 1-5，词缀等级越高数值越大，改为可修改
    private final boolean isPrefix;
    
    /**
     * 内置词缀构造函数
     */
    public ChaosAffix(ChaosAffixType type, double value, int tier, boolean isPrefix) {
        this.type = type;
        this.customName = null;
        this.value = value;
        this.tier = tier;
        this.isPrefix = isPrefix;
    }
    
    /**
     * 自定义词缀构造函数
     */
    public ChaosAffix(String customName, double value, int tier, boolean isPrefix) {
        this.type = null;
        this.customName = customName;
        this.value = value;
        this.tier = tier;
        this.isPrefix = isPrefix;
    }
    
    /**
     * 简化构造函数（用于自定义词缀）
     */
    public ChaosAffix(String customName, double value, boolean isPrefix) {
        this(customName, value, 1, isPrefix);
    }
    
    public static ChaosAffix createRandom(Random random, boolean isPrefix) {
        ChaosAffixType[] types = ChaosAffixType.values();
        ChaosAffixType type = types[random.nextInt(types.length)];
        int tier = random.nextInt(5) + 1; // 1-5级
        
        // 根据等级调整数值范围
        double tierMultiplier = 1.0 + (tier - 1) * 0.25;
        double min = type.getMinValue() * tierMultiplier;
        double max = type.getMaxValue() * tierMultiplier;
        double value = min + random.nextDouble() * (max - min);
        
        return new ChaosAffix(type, value, tier, isPrefix);
    }
    
    public ChaosAffixType getType() {
        return type;
    }
    
    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getCustomName() {
        return customName;
    }
    
    public int getTier() {
        return tier;
    }
    
    public boolean isPrefix() {
        return isPrefix;
    }
    
    public String getTierSuffix() {
        return switch (tier) {
            case 1 -> " I";
            case 2 -> " II";
            case 3 -> " III";
            case 4 -> " IV";
            case 5 -> " V";
            default -> "";
        };
    }
    
    public String getDisplayName() {
        String prefix = isPrefix ? "精致的" : "强力的";
        return prefix + type.getDisplayName(value).getString() + getTierSuffix();
    }
    
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", type.name());
        tag.putDouble("value", value);
        tag.putInt("tier", tier);
        tag.putBoolean("isPrefix", isPrefix);
        return tag;
    }
    
    public static ChaosAffix load(CompoundTag tag) {
        ChaosAffixType type = ChaosAffixType.valueOf(tag.getString("type"));
        double value = tag.getDouble("value");
        int tier = tag.getInt("tier");
        boolean isPrefix = tag.getBoolean("isPrefix");
        return new ChaosAffix(type, value, tier, isPrefix);
    }
    
    // NBT 存储格式：List of CompoundTags
    public static CompoundTag saveAffixList(List<ChaosAffix> affixes) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (ChaosAffix affix : affixes) {
            list.add(affix.save());
        }
        tag.put("affixes", list);
        return tag;
    }
    
    public static List<ChaosAffix> loadAffixList(CompoundTag tag) {
        List<ChaosAffix> affixes = new ArrayList<>();
        ListTag list = tag.getList("affixes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            affixes.add(load(list.getCompound(i)));
        }
        return affixes;
    }
    
    /**
     * 提升词缀等级
     */
    public void upgradeTier() {
        if (tier < 5) {
            tier++;
            // 重新计算数值
            double tierMultiplier = 1.0 + (tier - 1) * 0.25;
            double baseValue = value / (1.0 + (tier - 2) * 0.25); // 获取基础值
            double min = type.getMinValue() * tierMultiplier;
            double max = type.getMaxValue() * tierMultiplier;
            value = baseValue + (max - min) * 0.1; // 小幅提升
        }
    }
}
