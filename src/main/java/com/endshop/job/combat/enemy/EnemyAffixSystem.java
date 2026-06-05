package com.endshop.job.combat.enemy;

import com.endshop.job.EndshopJob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Explosion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 敌人词缀系统 - 为敌人添加随机词缀（类似装备词缀）
 */
public class EnemyAffixSystem {
    
    private static final Random RANDOM = new Random();
    
    // 词缀类型
    public enum AffixType {
        // ========== 攻击类词缀 ==========
        BERSERKER("狂战士", "§c", AffixCategory.ATTACK, 0.3),      // +30% 攻击
        PRECISION("精准", "§a", AffixCategory.ATTACK, 0.2),         // +20% 暴击
        VAMPIRE("吸血", "§4", AffixCategory.ATTACK, 0.15),          // +15% 吸血
        DEVASTATOR("毁灭者", "§c§l", AffixCategory.ATTACK, 0.5),   // +50% 攻击，-20% 攻速
        ASSASSIN("刺客", "§8§l", AffixCategory.ATTACK, 0.4),       // +40% 背刺伤害
        
        // ========== 防御类词缀 ==========
        TANK("坦克", "§8", AffixCategory.DEFENSE, 0.4),             // +40% 生命
        ARMORED("重甲", "§7", AffixCategory.DEFENSE, 0.3),          // +30% 护甲
        REGENERATION("再生", "§2", AffixCategory.DEFENSE, 0.25),    // +25% 回血
        PHANTOM("幻影", "§d", AffixCategory.DEFENSE, 0.3),         // +30% 闪避率
        UNDEAD("不死", "§5§l", AffixCategory.DEFENSE, 0.5),        // +50% 生命，死亡时复活一次
        
        // ========== 速度类词缀 ==========
        SWIFT("迅捷", "§b", AffixCategory.SPEED, 0.35),             // +35% 移速
        AGILE("敏捷", "§e", AffixCategory.SPEED, 0.2),              // +20% 闪避
        TELEPORTER("瞬移者", "§d§l", AffixCategory.SPEED, 0.0),    // 随机瞬移
        
        // ========== 元素类词缀 ==========
        INFERNO("地狱火", "§6§l", AffixCategory.ELEMENTAL, 0.0),   // 攻击附带火焰伤害
        STORM("风暴", "§b§l", AffixCategory.ELEMENTAL, 0.0),       // 攻击附带闪电链
        VOID("虚空", "§5§l", AffixCategory.ELEMENTAL, 0.0),        // 攻击无视护甲
        CURSED("诅咒", "§4§l", AffixCategory.ELEMENTAL, 0.0),      // 降低玩家属性
        
        // ========== 特殊词缀 ==========
        EXPLOSIVE("爆炸", "§6", AffixCategory.SPECIAL, 0.0),        // 死亡时爆炸
        POISONOUS("剧毒", "§5", AffixCategory.SPECIAL, 0.0),        // 攻击附带中毒
        FREEZING("冰冻", "§9", AffixCategory.SPECIAL, 0.0),         // 攻击附带减速
        SUMMONER("召唤师", "§e§l", AffixCategory.SPECIAL, 0.0),    // 低血量时召唤小怪
        REFLECTOR("反射", "§f§l", AffixCategory.SPECIAL, 0.0),     // 反弹50%伤害
        TIMEWARP("时空扭曲", "§d§l", AffixCategory.SPECIAL, 0.0);  // 周期性时间停止
        
        private final String name;
        private final String color;
        private final AffixCategory category;
        private final double value;
        
        AffixType(String name, String color, AffixCategory category, double value) {
            this.name = name;
            this.color = color;
            this.category = category;
            this.value = value;
        }
        
        public String getName() {
            return name;
        }
        
        public String getColor() {
            return color;
        }
        
        public AffixCategory getCategory() {
            return category;
        }
        
        public double getValue() {
            return value;
        }
    }
    
    // 词缀分类
    public enum AffixCategory {
        ATTACK("攻击"),
        DEFENSE("防御"),
        SPEED("速度"),
        ELEMENTAL("元素"),
        SPECIAL("特殊");
        
        private final String name;
        
        AffixCategory(String name) {
            this.name = name;
        }
        
        public String getName() {
            return name;
        }
    }
    
    /**
     * 为敌人分配词缀
     */
    public static List<AffixType> assignAffixes(LivingEntity entity, int rarity) {
        List<AffixType> affixes = new ArrayList<>();
        
        if (rarity == 0) {
            return affixes; // 普通敌人没有词缀
        }
        
        EndshopJob.LOGGER.debug("[敌人词缀] 开始为 {} 分配词缀，稀有度: {}", 
            entity.getType().getDescriptionId(), rarity);
        
        // 精英：1-2个词缀，首领：2-4个词缀
        int affixCount = rarity == 1 ? (1 + RANDOM.nextInt(2)) : (2 + RANDOM.nextInt(3));
        
        // 避免重复词缀
        List<AffixType> availableAffixes = new ArrayList<>(List.of(AffixType.values()));
        
        for (int i = 0; i < affixCount && !availableAffixes.isEmpty(); i++) {
            int index = RANDOM.nextInt(availableAffixes.size());
            AffixType affix = availableAffixes.remove(index);
            affixes.add(affix);
            
            EndshopJob.LOGGER.info("[敌人词缀] 应用词缀: {} ({})", affix.getName(), affix.getCategory().getName());
            applyAffix(entity, affix);
        }
        
        EndshopJob.LOGGER.info("[敌人词缀] 总共应用了 {} 个词缀", affixes.size());
        return affixes;
    }
    
    /**
     * 应用词缀效果
     */
    private static void applyAffix(LivingEntity entity, AffixType affix) {
        switch (affix.getCategory()) {
            case ATTACK -> applyAttackAffix(entity, affix);
            case DEFENSE -> applyDefenseAffix(entity, affix);
            case SPEED -> applySpeedAffix(entity, affix);
            case ELEMENTAL -> applyElementalAffix(entity, affix);
            case SPECIAL -> applySpecialAffix(entity, affix);
        }
    }
    
    /**
     * 应用攻击类词缀
     */
    private static void applyAttackAffix(LivingEntity entity, AffixType affix) {
        switch (affix) {
            case DEVASTATOR -> {
                // 毁灭者 - +50% 攻击，-20% 攻速
                AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
                if (attackAttr != null) {
                    ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID, "enemy_affix_devastator"
                    );
                    
                    var existingModifier = attackAttr.getModifier(modifierId);
                    if (existingModifier != null) {
                        attackAttr.removeModifier(existingModifier);
                    }
                    
                    AttributeModifier modifier = new AttributeModifier(
                        modifierId,
                        0.5,  // +50% 攻击
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    );
                    
                    attackAttr.addTransientModifier(modifier);
                    EndshopJob.LOGGER.debug("[敌人词缀] 毁灭者攻击力加成: +50%");
                }
                
                // 降低攻速
                AttributeInstance attackSpeedAttr = entity.getAttribute(Attributes.ATTACK_SPEED);
                if (attackSpeedAttr != null) {
                    ResourceLocation speedModifierId = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID, "enemy_affix_devastator_speed"
                    );
                    
                    var existingModifier = attackSpeedAttr.getModifier(speedModifierId);
                    if (existingModifier != null) {
                        attackSpeedAttr.removeModifier(existingModifier);
                    }
                    
                    AttributeModifier speedModifier = new AttributeModifier(
                        speedModifierId,
                        -0.2,  // -20% 攻速
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    );
                    
                    attackSpeedAttr.addTransientModifier(speedModifier);
                    EndshopJob.LOGGER.debug("[敌人词缀] 毁灭者攻速降低: -20%");
                }
            }
            case ASSASSIN -> {
                // 刺客 - 背刺伤害+40%（通过事件处理器实现）
                AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
                if (attackAttr != null) {
                    ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID, "enemy_affix_assassin"
                    );
                    
                    var existingModifier = attackAttr.getModifier(modifierId);
                    if (existingModifier != null) {
                        attackAttr.removeModifier(existingModifier);
                    }
                    
                    AttributeModifier modifier = new AttributeModifier(
                        modifierId,
                        0.4,  // +40% 基础攻击（背刺时额外计算）
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    );
                    
                    attackAttr.addTransientModifier(modifier);
                    EndshopJob.LOGGER.debug("[敌人词缀] 刺客攻击力加成: +40%");
                }
            }
            default -> {
                // 其他攻击词缀使用默认处理
                AttributeInstance attackAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
                if (attackAttr != null) {
                    ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID, "enemy_affix_" + affix.name().toLowerCase()
                    );
                    
                    var existingModifier = attackAttr.getModifier(modifierId);
                    if (existingModifier != null) {
                        attackAttr.removeModifier(existingModifier);
                    }
                    
                    AttributeModifier modifier = new AttributeModifier(
                        modifierId,
                        affix.getValue(),
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    );
                    
                    attackAttr.addTransientModifier(modifier);
                    EndshopJob.LOGGER.debug("[敌人词缀] 攻击力加成: +{}% (当前值: {})", 
                        affix.getValue() * 100, attackAttr.getValue());
                } else {
                    EndshopJob.LOGGER.warn("[敌人词缀] 实体没有攻击力属性: {}", entity.getType().getDescriptionId());
                }
            }
        }
    }
    
    /**
     * 应用防御类词缀
     */
    private static void applyDefenseAffix(LivingEntity entity, AffixType affix) {
        switch (affix) {
            case TANK -> {
                AttributeInstance healthAttr = entity.getAttribute(Attributes.MAX_HEALTH);
                if (healthAttr != null) {
                    ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID, "enemy_affix_tank"
                    );
                    
                    var existingModifier = healthAttr.getModifier(modifierId);
                    if (existingModifier != null) {
                        healthAttr.removeModifier(existingModifier);
                    }
                    
                    AttributeModifier modifier = new AttributeModifier(
                        modifierId,
                        affix.getValue(),
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    );
                    
                    healthAttr.addTransientModifier(modifier);
                    // 恢复满血
                    entity.setHealth(entity.getMaxHealth());
                    EndshopJob.LOGGER.debug("[敌人词缀] 生命值加成: +{}% (当前值: {})", 
                        affix.getValue() * 100, entity.getMaxHealth());
                }
            }
            case ARMORED -> {
                AttributeInstance armorAttr = entity.getAttribute(Attributes.ARMOR);
                if (armorAttr != null) {
                    ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID, "enemy_affix_armored"
                    );
                    
                    var existingModifier = armorAttr.getModifier(modifierId);
                    if (existingModifier != null) {
                        armorAttr.removeModifier(existingModifier);
                    }
                    
                    AttributeModifier modifier = new AttributeModifier(
                        modifierId,
                        affix.getValue() * 10,  // 转换为具体数值
                        AttributeModifier.Operation.ADD_VALUE
                    );
                    
                    armorAttr.addTransientModifier(modifier);
                    EndshopJob.LOGGER.debug("[敌人词缀] 护甲加成: +{} (当前值: {})", 
                        affix.getValue() * 10, armorAttr.getValue());
                }
            }
            case REGENERATION -> {
                // 再生效果通过状态效果实现
                entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.REGENERATION,
                    Integer.MAX_VALUE,
                    1,  // 等级2
                    false,
                    false
                ));
                EndshopJob.LOGGER.debug("[敌人词缀] 应用再生效果");
            }
            case PHANTOM -> {
                // 幻影 - +30% 闪避率（通过事件处理器实现）
                EndshopJob.LOGGER.debug("[敌人词缀] 标记幻影词缀");
            }
            case UNDEAD -> {
                // 不死 - +50% 生命，死亡时复活一次
                AttributeInstance healthAttr = entity.getAttribute(Attributes.MAX_HEALTH);
                if (healthAttr != null) {
                    ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                        EndshopJob.MODID, "enemy_affix_undead"
                    );
                    
                    var existingModifier = healthAttr.getModifier(modifierId);
                    if (existingModifier != null) {
                        healthAttr.removeModifier(existingModifier);
                    }
                    
                    AttributeModifier modifier = new AttributeModifier(
                        modifierId,
                        0.5,  // +50% 生命
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    );
                    
                    healthAttr.addTransientModifier(modifier);
                    entity.setHealth(entity.getMaxHealth());
                    EndshopJob.LOGGER.debug("[敌人词缀] 不死生命值加成: +50%");
                }
            }
        }
    }
    
    /**
     * 应用速度类词缀
     */
    private static void applySpeedAffix(LivingEntity entity, AffixType affix) {
        AttributeInstance speedAttr = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                EndshopJob.MODID, "enemy_affix_" + affix.name().toLowerCase()
            );
            
            var existingModifier = speedAttr.getModifier(modifierId);
            if (existingModifier != null) {
                speedAttr.removeModifier(existingModifier);
            }
            
            AttributeModifier modifier = new AttributeModifier(
                modifierId,
                affix.getValue(),
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            );
            
            speedAttr.addTransientModifier(modifier);
            EndshopJob.LOGGER.debug("[敌人词缀] 移动速度加成: +{}% (当前值: {})", 
                affix.getValue() * 100, speedAttr.getValue());
        } else {
            EndshopJob.LOGGER.warn("[敌人词缀] 实体没有移动速度属性: {}", entity.getType().getDescriptionId());
        }
    }
    
    /**
     * 应用元素类词缀
     */
    private static void applyElementalAffix(LivingEntity entity, AffixType affix) {
        switch (affix) {
            case INFERNO -> {
                // 地狱火 - 攻击时附带火焰伤害
                EndshopJob.LOGGER.debug("[敌人词缀] 标记地狱火词缀");
            }
            case STORM -> {
                // 风暴 - 攻击时触发闪电链
                EndshopJob.LOGGER.debug("[敌人词缀] 标记风暴词缀");
            }
            case VOID -> {
                // 虚空 - 攻击无视护甲（通过事件处理器实现）
                EndshopJob.LOGGER.debug("[敌人词缀] 标记虚空词缀");
            }
            case CURSED -> {
                // 诅咒 - 降低周围玩家属性
                EndshopJob.LOGGER.debug("[敌人词缀] 标记诅咒词缀");
            }
        }
    }
    
    /**
     * 应用特殊词缀
     */
    private static void applySpecialAffix(LivingEntity entity, AffixType affix) {
        switch (affix) {
            case EXPLOSIVE -> {
                // 标记实体拥有爆炸词缀，在死亡时触发
                EndshopJob.LOGGER.debug("[敌人词缀] 标记爆炸词缀");
            }
            case POISONOUS -> {
                // 给实体添加永久中毒效果（攻击时会传染）
                entity.addEffect(new MobEffectInstance(
                    MobEffects.POISON,
                    Integer.MAX_VALUE,
                    0,
                    false,
                    false
                ));
                EndshopJob.LOGGER.debug("[敌人词缀] 应用剧毒效果");
            }
            case FREEZING -> {
                // 给实体添加寒冷粒子效果
                EndshopJob.LOGGER.debug("[敌人词缀] 标记冰冻词缀");
            }
            case SUMMONER -> {
                // 召唤师 - 低血量时召唤小怪
                EndshopJob.LOGGER.debug("[敌人词缀] 标记召唤师词缀");
            }
            case REFLECTOR -> {
                // 反射 - 反弹50%伤害
                EndshopJob.LOGGER.debug("[敌人词缀] 标记反射词缀");
            }
            case TIMEWARP -> {
                // 时空扭曲 - 周期性时间停止
                EndshopJob.LOGGER.debug("[敌人词缀] 标记时空扭曲词缀");
            }
        }
    }
    
    /**
     * 获取词缀显示文本
     */
    public static String getAffixDisplayText(List<AffixType> affixes) {
        if (affixes.isEmpty()) {
            return "";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < affixes.size(); i++) {
            AffixType affix = affixes.get(i);
            sb.append(affix.getColor()).append("[").append(affix.getName()).append("]");
            if (i < affixes.size() - 1) {
                sb.append(" ");
            }
        }
        
        return sb.toString();
    }
}
