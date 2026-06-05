package com.endshop.job.item.weapon;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.AttributeAffix;
import com.endshop.job.attribute.ModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.*;

/**
 * 武器注册表 - 管理所有武器物品
 * 作为单一注册入口，同时创建带副词条的 WeaponItem 实例
 * 
 * 使用方式：
 * 1. EndshopJob 中定义：public static final WeaponRegistry REGISTRY = new WeaponRegistry();
 * 2. 在构造函数中调用 REGISTRY.init(ITEMS) 来注册武器
 * 3. 武器字段用 REGISTRY.getDeferred("weapon_id") 获取
 */
public class WeaponRegistry {
    
    // 单例实例
    private static WeaponRegistry instance;
    
    // 初始化标志，防止重复初始化
    private boolean initialized = false;
    
    // 存储 DeferredItem 引用（用于在 EndshopJob 中引用）
    private final Map<String, DeferredItem<Item>> deferredItems = new LinkedHashMap<>();
    // 内部武器定义（不立即创建 WeaponItem）
    private final Map<String, WeaponDefinition> weaponDefinitions = new LinkedHashMap<>();
    // 内部武器实例缓存
    private final Map<String, WeaponItem> internalWeaponMap = new LinkedHashMap<>();
    // 武器套装映射
    private final Map<ResourceLocation, ResourceLocation> weaponSets = new LinkedHashMap<>();
    
    // 武器定义数据类
    private static class WeaponDefinition {
        WeaponType type;
        int baseAttack;
        int socketCount;
        float attackSpeed;
        int rarityLevel;
        List<PrimaryAffix> primaryAffixes;
        
        WeaponDefinition(WeaponType type, int baseAttack, int socketCount, float attackSpeed, int rarityLevel) {
            this.type = type;
            this.baseAttack = baseAttack;
            this.socketCount = socketCount;
            this.attackSpeed = attackSpeed;
            this.rarityLevel = rarityLevel;
        }
        
        WeaponDefinition(WeaponType type, int baseAttack, int socketCount, float attackSpeed, int rarityLevel, List<PrimaryAffix> primaryAffixes) {
            this.type = type;
            this.baseAttack = baseAttack;
            this.socketCount = socketCount;
            this.attackSpeed = attackSpeed;
            this.rarityLevel = rarityLevel;
            this.primaryAffixes = primaryAffixes;
        }
    }
    
    /**
     * 获取单例实例
     */
    public static WeaponRegistry getInstance() {
        if (instance == null) {
            instance = new WeaponRegistry();
        }
        return instance;
    }
    
    /**
     * 私有构造函数：不立即创建武器实例
     */
    private WeaponRegistry() {
        // 不在这里调用 registerDefaultWeapons() 等方法
    }
    
    /**
     * 初始化：定义所有武器并注册到 Minecraft DeferredRegister
     * 此方法必须在 EndshopJob 构造函数中调用，在注册表冻结之前
     * @param itemRegistry NeoForge 的 DeferredRegister.Items
     */
    public void init(DeferredRegister.Items itemRegistry) {
        // 防止重复初始化
        if (initialized) {
            EndshopJob.LOGGER.warn("[武器注册] WeaponRegistry 已经初始化过，跳过重复初始化");
            return;
        }
        initialized = true;
        
        // 先定义所有武器（这不会创建 WeaponItem，只存储定义数据）
        registerDefaultWeapons();
        registerCraftableWeapons();
        registerCraftableTools();
        
        // 将 WeaponItem 的创建延迟到 DeferredRegister 的 supplier 中
        // 这样可以在注册表未冻结时由 NeoForge 自动创建实例
        for (Map.Entry<String, WeaponDefinition> entry : weaponDefinitions.entrySet()) {
            String id = entry.getKey();
            WeaponDefinition def = entry.getValue();
            
            // 注意：这里不创建 WeaponItem 实例，而是传递 supplier
            // NeoForge 会在合适的时机调用这个 supplier 来创建实例
            DeferredItem<Item> deferred = itemRegistry.register(id, () -> {
                List<AttributeAffix> affixes = generateAffixes(def.type, def.rarityLevel);
                WeaponItem weapon;
                if (def.primaryAffixes != null) {
                    weapon = new WeaponItem(new Item.Properties(), def.type, def.baseAttack, def.socketCount, def.attackSpeed, def.primaryAffixes, affixes);
                } else {
                    weapon = new WeaponItem(new Item.Properties(), def.type, def.baseAttack, def.socketCount, def.attackSpeed, affixes);
                }
                // 缓存已创建的实例
                internalWeaponMap.put(id, weapon);
                EndshopJob.LOGGER.info("[武器注册] 已创建武器实例: {} (副词条数量: {})", id, weapon.getAffixes().size());
                return weapon;
            });
            deferredItems.put(id, deferred);
        }
        
        EndshopJob.LOGGER.info("[武器注册] 共注册 {} 把武器 + {} 把可合成工具", 
            deferredItems.size() - getCraftableToolIds().size(), getCraftableToolIds().size());
    }

    // =================== 副词条配置工具 ===================

    private List<AttributeAffix> generateAffixes(WeaponType type, int rarityLevel) {
        List<AttributeAffix> affixes = new ArrayList<>();

        switch (type) {
            case SINGLE_SWORD -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.critRate(0.03, 0.06));
                    case 2 -> {
                        affixes.add(AttributeAffix.critRate(0.04, 0.08));
                        affixes.add(AttributeAffix.attackSpeed(0.5, 1.0));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.critRate(0.05, 0.10));
                        affixes.add(AttributeAffix.attackSpeed(0.8, 1.5));
                        affixes.add(AttributeAffix.attackDamage(1.0, 2.0));
                    }
                    default -> {
                        affixes.add(AttributeAffix.critRate(0.08, 0.15));
                        affixes.add(AttributeAffix.attackSpeed(1.0, 2.0));
                        affixes.add(AttributeAffix.attackDamage(1.5, 3.0));
                        affixes.add(AttributeAffix.armor(1.0, 2.0));
                    }
                }
            }
            case TWO_HANDED_SWORD -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.attackDamage(1.0, 2.0));
                    case 2 -> {
                        affixes.add(AttributeAffix.attackDamage(1.5, 3.0));
                        affixes.add(AttributeAffix.armorToughness(0.5, 1.0));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.attackDamage(2.0, 4.0));
                        affixes.add(AttributeAffix.armorToughness(1.0, 2.0));
                        affixes.add(AttributeAffix.knockbackResistance(1.0, 3.0));
                    }
                    default -> {
                        affixes.add(AttributeAffix.attackDamage(3.0, 6.0));
                        affixes.add(AttributeAffix.armorToughness(1.5, 3.0));
                        affixes.add(AttributeAffix.knockbackResistance(2.0, 5.0));
                        affixes.add(AttributeAffix.maxHealth(5.0, 10.0));
                    }
                }
            }
            case PISTOL -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.attackSpeed(0.5, 1.0));
                    case 2 -> {
                        affixes.add(AttributeAffix.attackSpeed(0.8, 1.5));
                        affixes.add(AttributeAffix.critRate(0.03, 0.06));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.attackSpeed(1.0, 2.0));
                        affixes.add(AttributeAffix.critRate(0.05, 0.10));
                        affixes.add(AttributeAffix.attackDamage(0.5, 1.5));
                    }
                    default -> {
                        affixes.add(AttributeAffix.attackSpeed(1.5, 3.0));
                        affixes.add(AttributeAffix.critRate(0.08, 0.15));
                        affixes.add(AttributeAffix.attackDamage(1.0, 2.0));
                        affixes.add(AttributeAffix.movementSpeed(0.3, 0.6));
                    }
                }
            }
            case CASTING_UNIT -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.armor(1.0, 2.0));
                    case 2 -> {
                        affixes.add(AttributeAffix.armor(1.5, 3.0));
                        affixes.add(AttributeAffix.attackDamage(0.5, 1.0));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.armor(2.0, 4.0));
                        affixes.add(AttributeAffix.attackDamage(1.0, 2.0));
                        affixes.add(AttributeAffix.armorToughness(0.5, 1.5));
                    }
                    default -> {
                        affixes.add(AttributeAffix.armor(3.0, 5.0));
                        affixes.add(AttributeAffix.attackDamage(1.5, 3.0));
                        affixes.add(AttributeAffix.armorToughness(1.0, 2.0));
                        affixes.add(AttributeAffix.luck(1.0, 2.0));
                    }
                }
            }
            case POLEARM -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.attackDamage(1.0, 2.0));
                    case 2 -> {
                        affixes.add(AttributeAffix.attackDamage(1.5, 3.0));
                        affixes.add(AttributeAffix.knockbackResistance(1.0, 2.0));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.attackDamage(2.0, 4.0));
                        affixes.add(AttributeAffix.knockbackResistance(2.0, 4.0));
                        affixes.add(AttributeAffix.armor(1.0, 2.0));
                    }
                    default -> {
                        affixes.add(AttributeAffix.attackDamage(3.0, 6.0));
                        affixes.add(AttributeAffix.knockbackResistance(3.0, 6.0));
                        affixes.add(AttributeAffix.armor(1.5, 3.0));
                        affixes.add(AttributeAffix.maxHealth(5.0, 10.0));
                    }
                }
            }
            case PICKAXE -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.attackDamage(0.5, 1.5));
                    case 2 -> {
                        affixes.add(AttributeAffix.attackDamage(1.0, 2.0));
                        affixes.add(AttributeAffix.armorToughness(0.5, 1.0));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.attackDamage(1.5, 3.0));
                        affixes.add(AttributeAffix.armorToughness(1.0, 2.0));
                        affixes.add(AttributeAffix.attackSpeed(0.3, 0.6));
                    }
                    default -> {
                        affixes.add(AttributeAffix.attackDamage(2.0, 4.0));
                        affixes.add(AttributeAffix.armorToughness(1.5, 3.0));
                        affixes.add(AttributeAffix.attackSpeed(0.5, 1.0));
                        affixes.add(AttributeAffix.armor(1.0, 2.0));
                    }
                }
            }
            case AXE -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.attackDamage(1.0, 2.0));
                    case 2 -> {
                        affixes.add(AttributeAffix.attackDamage(1.5, 3.0));
                        affixes.add(AttributeAffix.critRate(0.02, 0.05));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.attackDamage(2.0, 4.0));
                        affixes.add(AttributeAffix.critRate(0.04, 0.08));
                        affixes.add(AttributeAffix.critDamage(0.1, 0.2));
                    }
                    default -> {
                        affixes.add(AttributeAffix.attackDamage(3.0, 5.0));
                        affixes.add(AttributeAffix.critRate(0.06, 0.12));
                        affixes.add(AttributeAffix.critDamage(0.15, 0.3));
                        affixes.add(AttributeAffix.attackSpeed(0.3, 0.6));
                    }
                }
            }
            case SHOVEL -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.attackSpeed(0.3, 0.6));
                    case 2 -> {
                        affixes.add(AttributeAffix.attackSpeed(0.5, 1.0));
                        affixes.add(AttributeAffix.movementSpeed(0.2, 0.4));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.attackSpeed(0.8, 1.5));
                        affixes.add(AttributeAffix.movementSpeed(0.3, 0.6));
                        affixes.add(AttributeAffix.attackDamage(0.5, 1.0));
                    }
                    default -> {
                        affixes.add(AttributeAffix.attackSpeed(1.0, 2.0));
                        affixes.add(AttributeAffix.movementSpeed(0.4, 0.8));
                        affixes.add(AttributeAffix.attackDamage(1.0, 2.0));
                        affixes.add(AttributeAffix.armor(0.5, 1.0));
                    }
                }
            }
            case HOE -> {
                switch (rarityLevel) {
                    case 1 -> affixes.add(AttributeAffix.maxHealth(2.0, 5.0));
                    case 2 -> {
                        affixes.add(AttributeAffix.maxHealth(3.0, 8.0));
                        affixes.add(AttributeAffix.armor(0.5, 1.0));
                    }
                    case 3 -> {
                        affixes.add(AttributeAffix.maxHealth(5.0, 12.0));
                        affixes.add(AttributeAffix.armor(1.0, 2.0));
                        affixes.add(AttributeAffix.movementSpeed(0.2, 0.4));
                    }
                    default -> {
                        affixes.add(AttributeAffix.maxHealth(8.0, 15.0));
                        affixes.add(AttributeAffix.armor(1.5, 3.0));
                        affixes.add(AttributeAffix.movementSpeed(0.3, 0.6));
                        affixes.add(AttributeAffix.luck(1.0, 2.0));
                    }
                }
            }
        }

        return affixes;
    }

    private void define(String id, WeaponType type, int baseAttack, int socketCount, float attackSpeed, int rarityLevel) {
        weaponDefinitions.put(id, new WeaponDefinition(type, baseAttack, socketCount, attackSpeed, rarityLevel));
    }

    private void defineWithPrimary(String id, WeaponType type, int baseAttack, int socketCount, float attackSpeed,
                                   int rarityLevel, List<PrimaryAffix> primaryAffixes) {
        weaponDefinitions.put(id, new WeaponDefinition(type, baseAttack, socketCount, attackSpeed, rarityLevel, primaryAffixes));
    }

    /**
     * 注册自定义武器实例（支持 WeaponItem 子类）
     */
    public void defineCustom(String id, WeaponItem weapon) {
        internalWeaponMap.put(id, weapon);
    }

    // =================== 武器定义（按注册顺序） ===================

    private void registerDefaultWeapons() {
        // ===== 单手剑 (SINGLE_SWORD) =====
        define("o_b_j_light_edge",      WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 1);
        define("no_return",              WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("look_up",                WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("glory_memory",           WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 3);
        define("twelve_questions",       WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 3);
        define("fortress_forger",        WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 3);
        define("tar11",                  WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("great_wish",             WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("soaring",                WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("famous_reputation",      WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("sharp_edge",             WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("wave",                   WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("thermal_cutter",         WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("molten_flame",           WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);
        define("wolf_crimson",          WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 3);
        define("white_night_star",       WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 4);
        define("scale_chaser3_0",        WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 4);
        define("steel_echo",             WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 4);
        define("dark_torch",             WeaponType.SINGLE_SWORD, 10, 1, 1.6f, 2);

        // ===== 双手剑 (TWO_HANDED_SWORD) =====
        define("o_b_j_heavy_load",       WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 1);
        define("paragon",                WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 3);
        define("ancient_channel",        WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 3);
        define("thunder_spot",           WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 2);
        define("industry_zero_one",      WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 3);
        define("dragon_seeker",          WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 3);
        define("past_masterpiece",       WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 3);
        define("quencher",               WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 4);
        define("broken_king",            WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 3);
        define("final_voice",            WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 4);
        define("hrafen",                 WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 3);
        define("darhof7",                WeaponType.TWO_HANDED_SWORD, 15, 2, 1.2f, 2);

        // ===== 手铳 (PISTOL) =====
        define("o_b_j_swift_extreme",    WeaponType.PISTOL, 12, 1, 2.0f, 1);
        define("work_all_beings",        WeaponType.PISTOL, 12, 1, 2.0f, 3);
        define("peko5",                 WeaponType.PISTOL, 12, 1, 2.0f, 2);
        define("cannibalism",            WeaponType.PISTOL, 12, 1, 2.0f, 2);
        define("howling_guard",          WeaponType.PISTOL, 12, 1, 2.0f, 3);
        define("homesick",               WeaponType.PISTOL, 12, 1, 2.0f, 2);
        define("wedge",                  WeaponType.PISTOL, 12, 1, 2.0f, 2);
        define("rational_farewell",       WeaponType.PISTOL, 12, 1, 2.0f, 2);
        define("art_tyrant",             WeaponType.PISTOL, 12, 1, 2.0f, 4);
        define("fall_grass",             WeaponType.PISTOL, 12, 1, 2.0f, 2);
        define("long_road",              WeaponType.PISTOL, 12, 1, 2.0f, 2);
        define("navigator",              WeaponType.PISTOL, 12, 1, 2.0f, 3);

        // ===== 施术单元 (CASTING_UNIT) =====
        define("o_b_j_arcane_knowledge", WeaponType.CASTING_UNIT, 14, 2, 1.0f, 1);
        define("work_erosion_trace",     WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("mission_accomplished",   WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("auto_nova",              WeaponType.CASTING_UNIT, 14, 2, 1.0f, 3);
        define("jiminy12",               WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("lonely_boat",            WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("preach_freedom",         WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("elegy",                  WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("ocean_star_dream",       WeaponType.CASTING_UNIT, 14, 2, 1.0f, 4);
        define("blast_unit",             WeaponType.CASTING_UNIT, 14, 2, 1.0f, 3);
        define("fluorescent_thunder_feather", WeaponType.CASTING_UNIT, 14, 2, 1.0f, 4);
        define("mo_naihe",               WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("lost_wilderness",        WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("forget",                 WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("mist_glimmer",           WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);
        define("chivalry",               WeaponType.CASTING_UNIT, 14, 2, 1.0f, 2);

        // ===== 长柄武器 (POLEARM) =====
        define("j_e_t",                  WeaponType.POLEARM, 18, 2, 1.3f, 2);
        define("o_b_j_peak",             WeaponType.POLEARM, 18, 2, 1.3f, 1);
        define("centripetal_pull",       WeaponType.POLEARM, 18, 2, 1.3f, 3);
        define("angel_slayer",           WeaponType.POLEARM, 18, 2, 1.3f, 4);
        define("opero77",                WeaponType.POLEARM, 18, 2, 1.3f, 2);
        define("pathfinder_beacon",       WeaponType.POLEARM, 18, 2, 1.3f, 3);
        define("chimera_justice",        WeaponType.POLEARM, 18, 2, 1.3f, 4);
        define("mountain_bearer",        WeaponType.POLEARM, 18, 2, 1.3f, 3);
        define("valiant",                WeaponType.POLEARM, 18, 2, 1.3f, 4);
    }

    // =================== 可合成工具（玩家通过工作台合成） ===================

    private void registerCraftableWeapons() {
        // ===== 单手剑系 =====
        define("basic_sword",    WeaponType.SINGLE_SWORD,  6,  0, 1.6f, 1);
        define("iron_sword_ender", WeaponType.SINGLE_SWORD,  8,  1, 1.6f, 1);
        define("short_blade",   WeaponType.SINGLE_SWORD,  5,  0, 2.2f, 1);
        define("steel_blade",   WeaponType.SINGLE_SWORD,  9,  1, 1.6f, 1);
        define("crystal_blade", WeaponType.SINGLE_SWORD, 10,  1, 1.6f, 2);
        define("ender_katana",  WeaponType.SINGLE_SWORD, 12,  2, 1.6f, 3);
        define("abyssal_blade", WeaponType.SINGLE_SWORD, 14,  3, 1.6f, 4);

        // ===== 法杖系 =====
        define("basic_staff",   WeaponType.CASTING_UNIT,  8,  1, 1.0f, 1);
        define("arcane_staff",  WeaponType.CASTING_UNIT, 10,  2, 1.0f, 2);
        define("flame_staff",   WeaponType.CASTING_UNIT, 12,  2, 1.0f, 3);
        define("frost_staff",   WeaponType.CASTING_UNIT, 12,  2, 1.0f, 3);
        define("storm_caller",  WeaponType.CASTING_UNIT, 13,  2, 1.0f, 3);
        define("chaos_orb",     WeaponType.CASTING_UNIT, 14,  3, 1.0f, 4);

        // ===== 长柄武器系 =====
        define("void_spear",    WeaponType.POLEARM, 14,  2, 1.3f, 3);

        // ===== 双手剑系 =====
        define("dragon_slayer", WeaponType.TWO_HANDED_SWORD, 18,  3, 1.2f, 4);
    }

    // =================== 可合成工具（玩家通过工作台合成） ===================

    private void registerCraftableTools() {
        // ===== 镐系 =====
        define("basic_pickaxe",     WeaponType.PICKAXE, 4,  0, 1.2f, 1);
        define("iron_pickaxe",      WeaponType.PICKAXE, 5,  1, 1.2f, 1);
        define("steel_pickaxe",     WeaponType.PICKAXE, 7,  1, 1.2f, 2);
        define("crystal_pickaxe",   WeaponType.PICKAXE, 9,  2, 1.2f, 2);
        define("ender_pickaxe",     WeaponType.PICKAXE, 11, 2, 1.2f, 3);
        define("abyssal_pickaxe",   WeaponType.PICKAXE, 13, 3, 1.2f, 4);

        // ===== 斧系 =====
        define("basic_axe",         WeaponType.AXE, 5,  0, 0.9f, 1);
        define("iron_axe",          WeaponType.AXE, 6,  1, 0.9f, 1);
        define("steel_axe",         WeaponType.AXE, 8,  1, 0.9f, 2);
        define("crystal_axe",       WeaponType.AXE, 10, 2, 0.9f, 2);
        define("ender_axe",         WeaponType.AXE, 12, 2, 0.9f, 3);
        define("abyssal_axe",       WeaponType.AXE, 14, 3, 0.9f, 4);

        // ===== 锹系 =====
        define("basic_shovel",      WeaponType.SHOVEL, 3, 0, 1.0f, 1);
        define("iron_shovel",       WeaponType.SHOVEL, 4, 1, 1.0f, 1);
        define("steel_shovel",      WeaponType.SHOVEL, 6, 1, 1.0f, 2);
        define("ender_shovel",      WeaponType.SHOVEL, 9, 2, 1.0f, 3);

        // ===== 锄系 =====
        define("basic_hoe",         WeaponType.HOE, 2, 0, 1.0f, 1);
        define("iron_hoe",          WeaponType.HOE, 3, 1, 1.0f, 1);
        define("ender_hoe",         WeaponType.HOE, 7, 2, 1.0f, 3);
    }

    // =================== 公开 API ===================

    /**
     * 获取已注册的 DeferredItem
     */
    public DeferredItem<Item> getDeferred(String id) {
        return deferredItems.get(id);
    }

    public WeaponItem get(ResourceLocation id) {
        DeferredItem<Item> deferred = deferredItems.get(id.toString());
        if (deferred == null) return null;
        return (WeaponItem) deferred.get();
    }

    public WeaponItem get(String id) {
        return get(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, id));
    }

    public Collection<WeaponItem> getAll() {
        return internalWeaponMap.values();
    }

    public Set<ResourceLocation> getAllIds() {
        Set<ResourceLocation> ids = new LinkedHashSet<>();
        for (String id : internalWeaponMap.keySet()) {
            ids.add(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, id));
        }
        return ids;
    }

    /**
     * 获取所有可合成武器的 DeferredItem（用于创造标签等）
     */
    public List<DeferredItem<Item>> getCraftableWeaponItems() {
        return getCraftableWeaponIds().stream()
            .map(deferredItems::get)
            .filter(Objects::nonNull)
            .toList();
    }

    /**
     * 获取所有可合成武器的 ID 列表
     */
    public static List<String> getCraftableWeaponIds() {
        return List.of(
            "basic_sword",
            "iron_sword_ender", "short_blade", "steel_blade", "crystal_blade", "ender_katana", "abyssal_blade",
            "basic_staff", "arcane_staff", "flame_staff", "frost_staff", "storm_caller", "chaos_orb",
            "void_spear",
            "dragon_slayer"
        );
    }

    /**
     * 获取所有可合成工具的 ID 列表
     */
    public static List<String> getCraftableToolIds() {
        return List.of(
            "basic_pickaxe", "iron_pickaxe", "steel_pickaxe", "crystal_pickaxe", "ender_pickaxe", "abyssal_pickaxe",
            "basic_axe", "iron_axe", "steel_axe", "crystal_axe", "ender_axe", "abyssal_axe",
            "basic_shovel", "iron_shovel", "steel_shovel", "ender_shovel",
            "basic_hoe", "iron_hoe", "ender_hoe"
        );
    }

    /**
     * 获取所有可合成工具的 DeferredItem
     */
    public List<DeferredItem<Item>> getCraftableToolItems() {
        return getCraftableToolIds().stream()
            .map(deferredItems::get)
            .filter(Objects::nonNull)
            .toList();
    }

    /**
     * 设置武器所属套装
     */
    public void setWeaponSet(String weaponId, String setId) {
        ResourceLocation weaponLoc = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, weaponId);
        ResourceLocation setLoc = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, setId);
        weaponSets.put(weaponLoc, setLoc);
    }

    /**
     * 获取武器所属套装
     */
    public ResourceLocation getWeaponSet(String weaponId) {
        ResourceLocation weaponLoc = ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, weaponId);
        return weaponSets.get(weaponLoc);
    }
}
