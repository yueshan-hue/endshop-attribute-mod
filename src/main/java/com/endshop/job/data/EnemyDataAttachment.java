package com.endshop.job.data;

import com.endshop.job.EndshopJob;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 敌人数据附件 - 存储敌人的等级、稀有度和属性
 */
public class EnemyDataAttachment implements INBTSerializable<CompoundTag> {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<EnemyDataAttachment>> ENEMY_DATA = 
        ATTACHMENT_TYPES.register("enemy_data", () -> 
            AttachmentType.serializable(() -> new EnemyDataAttachment())
                .build()
        );
    
    /**
     * 注册附件类型
     */
    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    // 敌人等级
    private int level = 1;
    
    // 敌人稀有度 (0=普通, 1=精英, 2=首领)
    private int rarity = 0;
    
    // 是否已初始化（防止重复随机化）
    private boolean initialized = false;
    
    // 基础攻击力
    private float baseAttackDamage = 2.0f;
    
    // 基础生命值
    private float baseMaxHealth = 20.0f;
    
    // 基础防御力
    private float baseArmor = 0.0f;
    
    // 装备列表（最多6件：主手、副手、头盔、胸甲、护腿、靴子）
    private java.util.List<String> equipmentList = new java.util.ArrayList<>();
    
    // 词缀列表
    private java.util.List<String> affixList = new java.util.ArrayList<>();
    
    // 已附魔的装备索引列表
    private java.util.List<Integer> enchantedEquipmentIndices = new java.util.ArrayList<>();
    
    /**
     * 获取或创建敌人的数据附件
     */
    public static EnemyDataAttachment get(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(ENEMY_DATA.get());
    }
    
    public EnemyDataAttachment() {
    }
    
    /**
     * 初始化敌人属性（根据等级和稀有度）
     */
    public void initialize(int level, int rarity) {
        // 如果已经初始化过，不再重新随机化
        if (this.initialized) {
            EndshopJob.LOGGER.debug("[生物等级] {} 已初始化，跳过重复处理", level);
            return;
        }
        
        this.level = level;
        this.rarity = rarity;
        this.initialized = true;
        
        // 清空装备和词缀列表
        this.equipmentList.clear();
        this.affixList.clear();
        this.enchantedEquipmentIndices.clear();
        
        // 根据等级计算基础属性
        calculateBaseStats();
    }
    
    /**
     * 根据等级计算基础属性
     */
    private void calculateBaseStats() {
        // 等级倍率：每级增加10%
        float levelMultiplier = 1.0f + (level - 1) * 0.1f;
        
        // 稀有度倍率
        float rarityMultiplier = switch (rarity) {
            case 0 -> 1.0f;   // 普通
            case 1 -> 1.5f;   // 精英
            case 2 -> 2.5f;   // 首领
            default -> 1.0f;
        };
        
        float totalMultiplier = levelMultiplier * rarityMultiplier;
        
        // 计算最终属性
        this.baseAttackDamage = 2.0f * totalMultiplier;
        this.baseMaxHealth = 20.0f * totalMultiplier;
        this.baseArmor = (rarity >= 1 ? 2.0f : 0.0f) * levelMultiplier;
        
        EndshopJob.LOGGER.info("[敌人数据] 等级={}, 稀有度={}, 等级倍率={}, 稀有度倍率={}, 总倍率={}",
            level, rarity, levelMultiplier, rarityMultiplier, totalMultiplier);
        EndshopJob.LOGGER.info("[敌人数据] 基础生命={}, 基础攻击={}, 基础护甲={}",
            baseMaxHealth, baseAttackDamage, baseArmor);
    }
    
    /**
     * 应用属性到实体
     */
    public void applyToEntity(net.minecraft.world.entity.LivingEntity entity) {
        EndshopJob.LOGGER.debug("[敌人数据] 开始应用属性到 {}", entity.getType().getDescriptionId());
        
        // 设置最大生命值
        var maxHealthAttr = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            float oldMaxHealth = (float) maxHealthAttr.getValue();
            maxHealthAttr.setBaseValue(baseMaxHealth);
            entity.setHealth(baseMaxHealth);
            EndshopJob.LOGGER.info("[敌人数据] 生命值: {} -> {}", oldMaxHealth, baseMaxHealth);
        }
        
        // 设置攻击力
        var attackDamageAttr = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (attackDamageAttr != null) {
            float oldAttack = (float) attackDamageAttr.getValue();
            attackDamageAttr.setBaseValue(baseAttackDamage);
            EndshopJob.LOGGER.info("[敌人数据] 攻击力: {} -> {}", oldAttack, baseAttackDamage);
        }
        
        // 设置防御力
        if (baseArmor > 0) {
            var armorAttr = entity.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
            if (armorAttr != null) {
                float oldArmor = (float) armorAttr.getValue();
                armorAttr.setBaseValue(baseArmor);
                EndshopJob.LOGGER.info("[敌人数据] 护甲: {} -> {}", oldArmor, baseArmor);
            }
        }
        
        // 应用装备到实体
        applyEquipmentToEntity(entity);
    }
    
    /**
     * 应用装备到实体
     */
    private void applyEquipmentToEntity(net.minecraft.world.entity.LivingEntity entity) {
        if (!(entity instanceof net.minecraft.world.entity.Mob mob)) {
            return;
        }
        
        // 清除现有装备
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            mob.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
        }
        
        // 应用新装备
        for (int i = 0; i < equipmentList.size() && i < 6; i++) {
            String itemId = equipmentList.get(i);
            if (itemId == null || itemId.isEmpty()) continue;
            
            try {
                net.minecraft.resources.ResourceLocation itemLocation = 
                    net.minecraft.resources.ResourceLocation.parse(itemId);
                java.util.Optional<net.minecraft.world.item.Item> itemOptional = 
                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(itemLocation);
                
                if (itemOptional.isPresent()) {
                    net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(itemOptional.get());
                    
                    // 确定装备槽位
                    net.minecraft.world.entity.EquipmentSlot slot = getEquipmentSlotByIndex(i);
                    
                    // 如果装备已附魔，添加随机附魔
                    if (enchantedEquipmentIndices.contains(i)) {
                        addRandomEnchantment(entity, stack, entity.level().random);
                    }
                    
                    mob.setItemSlot(slot, stack);
                }
            } catch (Exception e) {
                EndshopJob.LOGGER.warn("无法加载敌人装备: {}", itemId);
            }
        }
    }
    
    /**
     * 根据索引获取装备槽位
     */
    private net.minecraft.world.entity.EquipmentSlot getEquipmentSlotByIndex(int index) {
        return switch (index) {
            case 0 -> net.minecraft.world.entity.EquipmentSlot.MAINHAND;  // 主手武器
            case 1 -> net.minecraft.world.entity.EquipmentSlot.OFFHAND;   // 副手
            case 2 -> net.minecraft.world.entity.EquipmentSlot.HEAD;      // 头盔
            case 3 -> net.minecraft.world.entity.EquipmentSlot.CHEST;     // 胸甲
            case 4 -> net.minecraft.world.entity.EquipmentSlot.LEGS;      // 护腿
            case 5 -> net.minecraft.world.entity.EquipmentSlot.FEET;      // 靴子
            default -> net.minecraft.world.entity.EquipmentSlot.MAINHAND;
        };
    }
    
    /**
     * 为物品添加随机附魔（简化版本）
     */
    private void addRandomEnchantment(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.item.ItemStack stack, net.minecraft.util.RandomSource random) {
        // 1.21+ Enchantments API已变更，暂时跳过附魔
        // TODO: 后续需要使用registryAccess正确获取附魔
    }
    
    /**
     * 升级时获得装备
     */
    public void onLevelUp(net.minecraft.world.entity.LivingEntity entity) {
        // 每次升级获得一件装备
        addRandomEquipment(entity);
        
        // 每10级获得一个词缀
        if (level % 10 == 0) {
            addRandomAffix(entity);
        }
        
        // 重新应用所有效果
        applyToEntity(entity);
    }
    
    /**
     * 添加随机装备
     */
    private void addRandomEquipment(net.minecraft.world.entity.LivingEntity entity) {
        // 最多6件装备
        if (equipmentList.size() >= 6) {
            return;
        }
        
        // 根据当前装备数量决定装备类型
        int slotIndex = equipmentList.size();
        String itemId = generateRandomItemId(slotIndex, entity.level().random);
        
        if (itemId != null) {
            equipmentList.add(itemId);
            EndshopJob.LOGGER.debug("[敌人装备] {} 获得了装备: {}", 
                entity.getName().getString(), itemId);
        }
    }
    
    /**
     * 根据槽位生成随机物品ID
     */
    private String generateRandomItemId(int slotIndex, net.minecraft.util.RandomSource random) {
        return switch (slotIndex) {
            case 0 -> { // 主手武器
                String[] weapons = {
                    "minecraft:iron_sword",
                    "minecraft:diamond_sword",
                    "minecraft:iron_axe",
                    "minecraft:bow"
                };
                yield weapons[random.nextInt(weapons.length)];
            }
            case 1 -> { // 副手
                String[] offhands = {
                    "minecraft:shield",
                    "minecraft:torch"
                };
                yield offhands[random.nextInt(offhands.length)];
            }
            case 2 -> { // 头盔
                String[] helmets = {
                    "minecraft:iron_helmet",
                    "minecraft:chainmail_helmet"
                };
                yield helmets[random.nextInt(helmets.length)];
            }
            case 3 -> { // 胸甲
                String[] chestplates = {
                    "minecraft:iron_chestplate",
                    "minecraft:chainmail_chestplate"
                };
                yield chestplates[random.nextInt(chestplates.length)];
            }
            case 4 -> { // 护腿
                String[] leggings = {
                    "minecraft:iron_leggings",
                    "minecraft:chainmail_leggings"
                };
                yield leggings[random.nextInt(leggings.length)];
            }
            case 5 -> { // 靴子
                String[] boots = {
                    "minecraft:iron_boots",
                    "minecraft:chainmail_boots"
                };
                yield boots[random.nextInt(boots.length)];
            }
            default -> null;
        };
    }
    
    /**
     * 添加随机词缀
     */
    private void addRandomAffix(net.minecraft.world.entity.LivingEntity entity) {
        // 使用现有的词缀系统
        var affixes = com.endshop.job.combat.enemy.EnemyAffixSystem.assignAffixes(entity, 1);
        
        for (var affix : affixes) {
            affixList.add(affix.name());
        }
        
        EndshopJob.LOGGER.debug("[敌人词缀] {} 获得了 {} 个词缀", 
            entity.getName().getString(), affixes.size());
    }
    
    /**
     * 击杀高等级生物后的奖励
     * @param victimLevel 被击杀者的等级
     */
    public void onKillHighLevelTarget(net.minecraft.world.entity.LivingEntity entity, int victimLevel) {
        int levelDiff = victimLevel - this.level;
        
        // 只有等级差超过10才触发
        if (levelDiff <= 10) {
            return;
        }
        
        // 如果有装备，给随机一件装备附魔
        if (!equipmentList.isEmpty()) {
            enchantRandomEquipment(entity);
        } else {
            // 如果没有装备，提升基础属性
            boostBaseStats();
        }
        
        // 重新应用属性
        applyToEntity(entity);
    }
    
    /**
     * 为随机一件装备附魔
     */
    private void enchantRandomEquipment(net.minecraft.world.entity.LivingEntity entity) {
        // 选择一个未附魔的装备
        java.util.List<Integer> unenchantedIndices = new java.util.ArrayList<>();
        for (int i = 0; i < equipmentList.size(); i++) {
            if (!enchantedEquipmentIndices.contains(i)) {
                unenchantedIndices.add(i);
            }
        }
        
        if (unenchantedIndices.isEmpty()) {
            // 所有装备都已附魔，提升已有附魔的等级
            boostExistingEnchantments(entity);
            return;
        }
        
        // 随机选择一个装备进行附魔
        int selectedIndex = unenchantedIndices.get(entity.level().random.nextInt(unenchantedIndices.size()));
        enchantedEquipmentIndices.add(selectedIndex);
        
        EndshopJob.LOGGER.debug("[敌人附魔] {} 的装备 #{} 获得了附魔", 
            entity.getName().getString(), selectedIndex);
    }
    
    /**
     * 提升已有附魔的等级
     */
    private void boostExistingEnchantments(net.minecraft.world.entity.LivingEntity entity) {
        // 简单地提升基础属性作为替代
        boostBaseStats();
        
        EndshopJob.LOGGER.debug("[敌人强化] {} 的所有装备已满附魔，提升基础属性", 
            entity.getName().getString());
    }
    
    /**
     * 提升基础属性
     */
    private void boostBaseStats() {
        // 提升10%的基础属性
        this.baseAttackDamage *= 1.1f;
        this.baseMaxHealth *= 1.1f;
        this.baseArmor *= 1.1f;
        
        EndshopJob.LOGGER.debug("[敌人强化] 基础属性提升10%");
    }
    
    // Getters and Setters
    
    public int getLevel() {
        return level;
    }
    
    public void setLevel(int level) {
        this.level = level;
        calculateBaseStats();
    }
    
    public int getRarity() {
        return rarity;
    }
    
    public void setRarity(int rarity) {
        this.rarity = rarity;
        calculateBaseStats();
    }
    
    public float getBaseAttackDamage() {
        return baseAttackDamage;
    }
    
    public float getBaseMaxHealth() {
        return baseMaxHealth;
    }
    
    public float getBaseArmor() {
        return baseArmor;
    }
    
    public String getRarityName() {
        return switch (rarity) {
            case 0 -> "普通";
            case 1 -> "精英";
            case 2 -> "首领";
            default -> "未知";
        };
    }
    
    public String getRarityColor() {
        return switch (rarity) {
            case 0 -> "§7";  // 灰色
            case 1 -> "§a";  // 绿色
            case 2 -> "§c";  // 红色
            default -> "§7";
        };
    }
    
    /**
     * 移除所有危险词缀（用于召唤物，防止无限连锁）
     * 包括：SUMMONER（召唤）、UNDEAD（不死）、EXPLOSIVE（爆炸）
     */
    public void removeDangerousAffixes() {
        java.util.List<String> dangerousAffixes = java.util.List.of(
            "SUMMONER",   // 召唤师 - 防止无限召唤
            "UNDEAD",     // 不死 - 防止多次复活
            "EXPLOSIVE"   // 爆炸 - 防止死亡连锁爆炸
        );
        
        affixList.removeIf(dangerousAffixes::contains);
        EndshopJob.LOGGER.debug("[敌人数据] 已移除危险词缀");
    }
    
    /**
     * 获取词缀列表
     */
    public java.util.List<String> getAffixList() {
        return java.util.Collections.unmodifiableList(affixList);
    }
    
    /**
     * 添加词缀
     */
    public void addAffix(String affixName) {
        if (!affixList.contains(affixName)) {
            affixList.add(affixName);
        }
    }
    
    /**
     * 移除词缀
     */
    public void removeAffix(String affixName) {
        affixList.remove(affixName);
    }
    
    /**
     * 检查是否拥有指定词缀
     */
    public boolean hasAffix(String affixName) {
        return affixList.contains(affixName);
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("level", level);
        tag.putInt("rarity", rarity);
        tag.putBoolean("initialized", initialized);
        tag.putFloat("baseAttackDamage", baseAttackDamage);
        tag.putFloat("baseMaxHealth", baseMaxHealth);
        tag.putFloat("baseArmor", baseArmor);
        
        // 序列化装备列表
        var equipmentTag = new net.minecraft.nbt.ListTag();
        for (String itemId : equipmentList) {
            if (itemId != null) {
                equipmentTag.add(net.minecraft.nbt.StringTag.valueOf(itemId));
            }
        }
        tag.put("equipmentList", equipmentTag);
        
        // 序列化词缀列表
        var affixTag = new net.minecraft.nbt.ListTag();
        for (String affix : affixList) {
            if (affix != null) {
                affixTag.add(net.minecraft.nbt.StringTag.valueOf(affix));
            }
        }
        tag.put("affixList", affixTag);
        
        // 序列化已附魔装备索引
        var enchantedTag = new net.minecraft.nbt.ListTag();
        for (Integer index : enchantedEquipmentIndices) {
            enchantedTag.add(net.minecraft.nbt.IntTag.valueOf(index));
        }
        tag.put("enchantedEquipmentIndices", enchantedTag);
        
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.level = tag.getInt("level");
        this.rarity = tag.getInt("rarity");
        this.initialized = tag.getBoolean("initialized");
        this.baseAttackDamage = tag.getFloat("baseAttackDamage");
        this.baseMaxHealth = tag.getFloat("baseMaxHealth");
        this.baseArmor = tag.getFloat("baseArmor");
        
        // 反序列化装备列表
        this.equipmentList.clear();
        var equipmentTag = tag.getList("equipmentList", net.minecraft.nbt.Tag.TAG_STRING);
        for (int i = 0; i < equipmentTag.size(); i++) {
            this.equipmentList.add(equipmentTag.getString(i));
        }
        
        // 反序列化词缀列表
        this.affixList.clear();
        var affixTag = tag.getList("affixList", net.minecraft.nbt.Tag.TAG_STRING);
        for (int i = 0; i < affixTag.size(); i++) {
            this.affixList.add(affixTag.getString(i));
        }
        
        // 反序列化已附魔装备索引
        this.enchantedEquipmentIndices.clear();
        var enchantedTag = tag.getList("enchantedEquipmentIndices", net.minecraft.nbt.Tag.TAG_INT);
        for (int i = 0; i < enchantedTag.size(); i++) {
            this.enchantedEquipmentIndices.add(enchantedTag.getInt(i));
        }
    }
}
