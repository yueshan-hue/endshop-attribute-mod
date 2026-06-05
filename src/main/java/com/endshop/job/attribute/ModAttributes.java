package com.endshop.job.attribute;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 自定义属性注册表
 */
public class ModAttributes {
    
    public static final DeferredRegister<Attribute> ATTRIBUTES = 
            DeferredRegister.create(Registries.ATTRIBUTE, "endshopattribute");
    
    // ========== 法术抗性属性 ==========
    
    /**
     * 法术抗性 - 减少受到的法术伤害百分比
     * 默认值: 0.0 (0%)
     * 最大值: 0.75 (75% - 防止完全免疫)
     */
    public static final DeferredHolder<Attribute, Attribute> SPELL_RESISTANCE = 
            ATTRIBUTES.register("spell_resistance", () -> 
                new RangedAttribute("attribute.endshopattribute.spell_resistance", 0.0, 0.0, 0.75)
                    .setSyncable(true));
    
    /**
     * 元素抗性 - 减少受到的元素反应伤害百分比
     * 默认值: 0.0 (0%)
     * 最大值: 0.75 (75%)
     */
    public static final DeferredHolder<Attribute, Attribute> ELEMENT_RESISTANCE = 
            ATTRIBUTES.register("element_resistance", () -> 
                new RangedAttribute("attribute.endshopattribute.element_resistance", 0.0, 0.0, 0.75)
                    .setSyncable(true));
    
    /**
     * 灼燃抗性 - 专门减少灼燃相关伤害
     */
    public static final DeferredHolder<Attribute, Attribute> BURNING_RESISTANCE = 
            ATTRIBUTES.register("burning_resistance", () -> 
                new RangedAttribute("attribute.endshopattribute.burning_resistance", 0.0, 0.0, 0.75)
                    .setSyncable(true));
    
    /**
     * 电磁抗性 - 专门减少电磁相关伤害
     */
    public static final DeferredHolder<Attribute, Attribute> ELECTROMAGNETIC_RESISTANCE = 
            ATTRIBUTES.register("electromagnetic_resistance", () -> 
                new RangedAttribute("attribute.endshopattribute.electromagnetic_resistance", 0.0, 0.0, 0.75)
                    .setSyncable(true));
    
    /**
     * 寒冷抗性 - 专门减少寒冷相关伤害
     */
    public static final DeferredHolder<Attribute, Attribute> COLD_RESISTANCE = 
            ATTRIBUTES.register("cold_resistance", () -> 
                new RangedAttribute("attribute.endshopattribute.cold_resistance", 0.0, 0.0, 0.75)
                    .setSyncable(true));
    
    /**
     * 自然抗性 - 专门减少自然相关伤害
     */
    public static final DeferredHolder<Attribute, Attribute> NATURE_RESISTANCE =
            ATTRIBUTES.register("nature_resistance", () ->
                new RangedAttribute("attribute.endshopattribute.nature_resistance", 0.0, 0.0, 0.75)
                    .setSyncable(true));

    // ========== 战斗属性 ==========

    /**
     * 暴击率 - 增加攻击时的暴击概率
     * 默认值: 0.0 (0%)
     * 最大值: 1.0 (100%)
     */
    public static final DeferredHolder<Attribute, Attribute> CRITICAL_HIT_CHANCE =
            ATTRIBUTES.register("critical_hit_chance", () ->
                new RangedAttribute("attribute.endshopattribute.critical_hit_chance", 0.0, 0.0, 1.0)
                    .setSyncable(true));

    /**
     * 暴击伤害 - 增加暴击时的伤害倍率
     * 默认值: 1.0 (基础伤害)
     * 最大值: 5.0 (500% 伤害)
     */
    public static final DeferredHolder<Attribute, Attribute> CRITICAL_HIT_DAMAGE =
            ATTRIBUTES.register("critical_hit_damage", () ->
                new RangedAttribute("attribute.endshopattribute.critical_hit_damage", 1.0, 0.0, 5.0)
                    .setSyncable(true));

    /**
     * 注册所有属性
     */
    public static void register(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
    }
}
