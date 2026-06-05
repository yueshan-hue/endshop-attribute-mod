package com.endshop.job;

import com.endshop.job.command.SetJobCommand;
import com.endshop.job.command.AdminTaskCommand;
import com.endshop.job.config.ModConfig;
import com.endshop.job.data.JobDataAttachment;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.entity.EndshopEntityTypes;
import com.endshop.job.item.JobBookItem;
import com.endshop.job.item.OperatorArtItem;
import com.endshop.job.item.ErosionBucketItem;
import com.endshop.job.item.VoidErosionBucketItem;
import com.endshop.job.item.HydrochloricAcidBucketItem;
import com.endshop.job.item.CoolingLavaBucketItem;
import com.endshop.job.item.FerrousChlorideBucketItem;
import com.endshop.job.item.DeepWaterBucketItem;
import com.endshop.job.item.HotMagmaBucketItem;
import com.endshop.job.item.BlazeFoodBucketItem;
import com.endshop.job.item.FerrousSulfateBucketItem;
import com.endshop.job.item.GrapeJuiceBucketItem;
import com.endshop.job.skill.SkillDataAttachment;
import com.endshop.job.skill.SkillInitializer;
import com.endshop.job.operators.OperatorProfileManager;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(EndshopJob.MODID)
public class EndshopJob {

    public static final String MODID = "endshopattribute";
    public static final Logger LOGGER = LogUtils.getLogger();

    // 物品注册表
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // 创造标签注册表
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = 
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // 职业书物品
    public static final DeferredItem<Item> JOB_BOOK = 
            ITEMS.register("job_book", () -> new JobBookItem(new Item.Properties().stacksTo(1)));

    // 庄方宜美图物品
    public static final DeferredItem<Item> ZHUANG_FANGYI_ART_ZONG_XIANG_YI = 
            ITEMS.register("zhuang_fangyi_art_zong_xiang_yi", () -> new OperatorArtItem(
                    new Item.Properties().stacksTo(1), 
                    "庄方宜", 
                    "总相宜", 
                    "Momoku"));
    
    public static final DeferredItem<Item> ZHUANG_FANGYI_ART_YU_TING_DE_SHUN_JIAN = 
            ITEMS.register("zhuang_fangyi_art_yu_ting_de_shun_jian", () -> new OperatorArtItem(
                    new Item.Properties().stacksTo(1), 
                    "庄方宜", 
                    "雨停的瞬间", 
                    "KU"));
    
    public static final DeferredItem<Item> ZHUANG_FANGYI_ART_DA_JU_YI_DING = 
            ITEMS.register("zhuang_fangyi_art_da_ju_yi_ding", () -> new OperatorArtItem(
                    new Item.Properties().stacksTo(1), 
                    "庄方宜", 
                    "大局已定", 
                    "LM7"));

    // 射流无人机物品
    public static final DeferredItem<Item> JET_DRONE_ITEM = 
            ITEMS.register("jet_drone", () -> new Item(new Item.Properties().stacksTo(64)));

    // 侵蚀流体桶
    public static final DeferredItem<Item> EROSION_BUCKET = 
            ITEMS.register("erosion_bucket", ErosionBucketItem::new);

    // 虚空侵蚀流体桶
    public static final DeferredItem<Item> VOID_EROSION_BUCKET = 
            ITEMS.register("void_erosion_bucket", VoidErosionBucketItem::new);

    // 工业盐酸流体桶
    public static final DeferredItem<Item> HYDROCHLORIC_ACID_BUCKET = 
            ITEMS.register("hydrochloric_acid_bucket", HydrochloricAcidBucketItem::new);

    // 快要冷却的熔岩流体桶
    public static final DeferredItem<Item> COOLING_LAVA_BUCKET = 
            ITEMS.register("cooling_lava_bucket", CoolingLavaBucketItem::new);

    // 氯化亚铁流体桶
    public static final DeferredItem<Item> FERROUS_CHLORIDE_BUCKET = 
            ITEMS.register("ferrous_chloride_bucket", FerrousChlorideBucketItem::new);

    // 深水流体桶
    public static final DeferredItem<Item> DEEP_WATER_BUCKET = 
            ITEMS.register("deep_water_bucket", DeepWaterBucketItem::new);

    // 灼热的岩浆流体桶
    public static final DeferredItem<Item> HOT_MAGMA_BUCKET = 
            ITEMS.register("hot_magma_bucket", HotMagmaBucketItem::new);

    // 烈焰人的食物流体桶
    public static final DeferredItem<Item> BLAZE_FOOD_BUCKET = 
            ITEMS.register("blaze_food_bucket", BlazeFoodBucketItem::new);

    // 硫酸亚铁流体桶
    public static final DeferredItem<Item> FERROUS_SULFATE_BUCKET = 
            ITEMS.register("ferrous_sulfate_bucket", FerrousSulfateBucketItem::new);

    // 葡萄汁流体桶
    public static final DeferredItem<Item> GRAPE_JUICE_BUCKET = 
            ITEMS.register("grape_juice_bucket", GrapeJuiceBucketItem::new);

    // 侵蚀核心掉落物
    public static final DeferredItem<Item> EROSION_CORE_ITEM = 
            ITEMS.register("erosion_core_item", () -> new Item(new Item.Properties().stacksTo(64)));

    // ===== 基础装备物品（武器由 WeaponRegistry 统一注册） =====
    
    // 基础防具
    public static final DeferredItem<Item> BASIC_ARMOR = 
            ITEMS.register("basic_armor", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> BASIC_GAUNTLET = 
            ITEMS.register("basic_gauntlet", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> BASIC_ACCESSORY = 
            ITEMS.register("basic_accessory", () -> new Item(new Item.Properties().stacksTo(1)));
    
    // 进阶防具
    public static final DeferredItem<Item> LIGHT_ARMOR = 
            ITEMS.register("light_armor", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> HEAVY_ARMOR = 
            ITEMS.register("heavy_armor", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> HEAVY_ARMOR_MK1 = 
            ITEMS.register("heavy_armor_mk1", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> TACTICAL_GLOVES = 
            ITEMS.register("tactical_gloves", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> TACTICAL_GAUNTLETS = 
            ITEMS.register("tactical_gauntlets", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> TACTICAL_GAUNTLETS_MK1 = 
            ITEMS.register("tactical_gauntlets_mk1", () -> new Item(new Item.Properties().stacksTo(1)));
    
    // 配件
    public static final DeferredItem<Item> LOCATOR_BEACON = 
            ITEMS.register("locator_beacon", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> MICRO_FILTER = 
            ITEMS.register("micro_filter", () -> new Item(new Item.Properties().stacksTo(1)));
    
    public static final DeferredItem<Item> FIRE_STONE = 
            ITEMS.register("fire_stone", () -> new Item(new Item.Properties().stacksTo(1)));

    // ===== 宝石系统物品（12种） =====

    public static final DeferredItem<Item> GEM_RUBY =
            ITEMS.register("gem_ruby", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.RUBY));

    public static final DeferredItem<Item> GEM_SAPPHIRE =
            ITEMS.register("gem_sapphire", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.SAPPHIRE));

    public static final DeferredItem<Item> GEM_EMERALD =
            ITEMS.register("gem_emerald", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.EMERALD));

    public static final DeferredItem<Item> GEM_AMETHYST =
            ITEMS.register("gem_amethyst", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.AMETHYST));

    public static final DeferredItem<Item> GEM_TOPAZ =
            ITEMS.register("gem_topaz", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.TOPAZ));

    public static final DeferredItem<Item> GEM_CHALCEDONY =
            ITEMS.register("gem_chalcedony", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.CHALCEDONY));

    public static final DeferredItem<Item> GEM_OBSIDIAN_SHARD =
            ITEMS.register("gem_obsidian_shard", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.OBSIDIAN_SHARD));

    public static final DeferredItem<Item> GEM_STAR_EYE =
            ITEMS.register("gem_star_eye", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.STAR_EYE));

    public static final DeferredItem<Item> GEM_ABYSS_CRYSTAL =
            ITEMS.register("gem_abyss_crystal", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.ABYSS_CRYSTAL));

    public static final DeferredItem<Item> GEM_CHAOS_STONE =
            ITEMS.register("gem_chaos_stone", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.CHAOS_STONE));

    public static final DeferredItem<Item> GEM_VOID_CORE =
            ITEMS.register("gem_void_core", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.VOID_CORE));

    public static final DeferredItem<Item> GEM_DRAGON_CRYSTAL =
            ITEMS.register("gem_dragon_crystal", () -> new com.endshop.job.item.gem.GemItem(
                new Item.Properties(), com.endshop.job.item.gem.GemType.DRAGON_CRYSTAL));

    // 宝石槽开凿工具（3个等级）
    public static final DeferredItem<Item> GEM_DRILL_BASIC =
            ITEMS.register("gem_drill_basic", () -> new com.endshop.job.item.gem.GemDrillItem(
                new Item.Properties(), com.endshop.job.item.gem.GemDrillItem.DrillTier.BASIC));

    public static final DeferredItem<Item> GEM_DRILL_ADVANCED =
            ITEMS.register("gem_drill_advanced", () -> new com.endshop.job.item.gem.GemDrillItem(
                new Item.Properties(), com.endshop.job.item.gem.GemDrillItem.DrillTier.ADVANCED));

    public static final DeferredItem<Item> GEM_DRILL_SUPREME =
            ITEMS.register("gem_drill_supreme", () -> new com.endshop.job.item.gem.GemDrillItem(
                new Item.Properties(), com.endshop.job.item.gem.GemDrillItem.DrillTier.SUPREME));

    // ===== 混沌系统物品 =====
    
    // 混沌精华（4种稀有度）
    public static final DeferredItem<Item> CHAOS_ESSENCE_COMMON = 
            ITEMS.register("chaos_essence_common", () -> new com.endshop.job.item.chaos.ChaosEssenceItem(
                new Item.Properties().stacksTo(64), 1, com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity.COMMON));
    
    public static final DeferredItem<Item> CHAOS_ESSENCE_UNCOMMON = 
            ITEMS.register("chaos_essence_uncommon", () -> new com.endshop.job.item.chaos.ChaosEssenceItem(
                new Item.Properties().stacksTo(64), 2, com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity.UNCOMMON));
    
    public static final DeferredItem<Item> CHAOS_ESSENCE_RARE = 
            ITEMS.register("chaos_essence_rare", () -> new com.endshop.job.item.chaos.ChaosEssenceItem(
                new Item.Properties().stacksTo(64), 3, com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity.RARE));
    
    public static final DeferredItem<Item> CHAOS_ESSENCE_LEGENDARY = 
            ITEMS.register("chaos_essence_legendary", () -> new com.endshop.job.item.chaos.ChaosEssenceItem(
                new Item.Properties().stacksTo(64), 5, com.endshop.job.item.chaos.ChaosEssenceItem.EssenceRarity.LEGENDARY));
    
    // 混沌提取器
    public static final DeferredItem<Item> CHAOS_EXTRACTOR = 
            ITEMS.register("chaos_extractor", () -> new com.endshop.job.item.chaos.ChaosExtractorItem(
                new Item.Properties().stacksTo(1)));
    
    // 混沌强化器（3种类型）
    public static final DeferredItem<Item> CHAOS_ENHANCER_RARITY = 
            ITEMS.register("chaos_enhancer_rarity", () -> new com.endshop.job.item.chaos.ChaosEnhancerItem(
                new Item.Properties(), com.endshop.job.item.chaos.ChaosEnhancerItem.EnhanceType.RARITY_UPGRADE));
    
    public static final DeferredItem<Item> CHAOS_ENHANCER_AFFIX = 
            ITEMS.register("chaos_enhancer_affix", () -> new com.endshop.job.item.chaos.ChaosEnhancerItem(
                new Item.Properties(), com.endshop.job.item.chaos.ChaosEnhancerItem.EnhanceType.AFFIX_UPGRADE));
    
    public static final DeferredItem<Item> CHAOS_ENHANCER_REFORGE = 
            ITEMS.register("chaos_enhancer_reforge", () -> new com.endshop.job.item.chaos.ChaosEnhancerItem(
                new Item.Properties(), com.endshop.job.item.chaos.ChaosEnhancerItem.EnhanceType.REFORGE));

    // ===== 珍贵物品（23个） =====
    
    // 抽卡券（2个）
    public static final DeferredItem<Item> GACHA_TICKET_STANDARD = 
            ITEMS.register("gacha_ticket_standard", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> GACHA_TICKET_SPECIAL = 
            ITEMS.register("gacha_ticket_special", () -> new Item(new Item.Properties().stacksTo(64)));
    
    // 凭证类物品（14个）
    public static final DeferredItem<Item> VOUCHER_BASIC = 
            ITEMS.register("voucher_basic", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_GUARANTEE = 
            ITEMS.register("voucher_guarantee", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_INTEGRATED = 
            ITEMS.register("voucher_integrated", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_JOURNEY = 
            ITEMS.register("voucher_journey", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_LIMITED_COLORFUL = 
            ITEMS.register("voucher_limited_colorful", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_LIMITED_FIRE = 
            ITEMS.register("voucher_limited_fire", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_LIMITED_MESSENGER = 
            ITEMS.register("voucher_limited_messenger", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_LIMITED_SPRING = 
            ITEMS.register("voucher_limited_spring", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_LIMITED_WAVE = 
            ITEMS.register("voucher_limited_wave", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_LIMITED_WEAPON = 
            ITEMS.register("voucher_limited_weapon", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_LIMITED_WOLF = 
            ITEMS.register("voucher_limited_wolf", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_SPECIAL_10 = 
            ITEMS.register("voucher_special_10", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_TERMINUS = 
            ITEMS.register("voucher_terminus", () -> new Item(new Item.Properties().stacksTo(64)));
    
    // 芯片（3个）
    public static final DeferredItem<Item> CHIP_BASIC = 
            ITEMS.register("chip_basic", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> CHIP_ADVANCED = 
            ITEMS.register("chip_advanced", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> CHIP_SUPREME = 
            ITEMS.register("chip_supreme", () -> new Item(new Item.Properties().stacksTo(64)));
    
    // 精英材料（3个）
    public static final DeferredItem<Item> ELITE_MATERIAL_1 = 
            ITEMS.register("elite_material_1", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> ELITE_MATERIAL_2 = 
            ITEMS.register("elite_material_2", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> ELITE_MATERIAL_3 = 
            ITEMS.register("elite_material_3", () -> new Item(new Item.Properties().stacksTo(64)));
    
    // 经验书（3个）
    public static final DeferredItem<Item> EXP_BOOK_LOW = 
            ITEMS.register("exp_book_low", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> EXP_BOOK_MID = 
            ITEMS.register("exp_book_mid", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> EXP_BOOK_HIGH = 
            ITEMS.register("exp_book_high", () -> new Item(new Item.Properties().stacksTo(64)));
    
    // 战术手册（3个）
    public static final DeferredItem<Item> TACTICAL_MANUAL_LOW = 
            ITEMS.register("tactical_manual_low", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> TACTICAL_MANUAL_MID = 
            ITEMS.register("tactical_manual_mid", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> TACTICAL_MANUAL_HIGH = 
            ITEMS.register("tactical_manual_high", () -> new Item(new Item.Properties().stacksTo(64)));
    
    // 技能概要（3个）
    public static final DeferredItem<Item> SKILL_SUMMARY_1 = 
            ITEMS.register("skill_summary_1", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> SKILL_SUMMARY_2 = 
            ITEMS.register("skill_summary_2", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> SKILL_SUMMARY_3 = 
            ITEMS.register("skill_summary_3", () -> new Item(new Item.Properties().stacksTo(64)));
    
    // 其他珍贵物品（6个）
    public static final DeferredItem<Item> ORIROCK_CUBE = 
            ITEMS.register("orirock_cube", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> ORORIGINIUM_DERIVATIVE = 
            ITEMS.register("ororiginium_derivative", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> POTENTIAL_SHARD = 
            ITEMS.register("potential_shard", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> TRACE_SURVIVAL = 
            ITEMS.register("trace_survival", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_SPECIAL = 
            ITEMS.register("voucher_special", () -> new Item(new Item.Properties().stacksTo(64)));
    
    public static final DeferredItem<Item> VOUCHER_STAR = 
            ITEMS.register("voucher_star", () -> new Item(new Item.Properties().stacksTo(64)));
    
    // ===== 词缀精华物品（示例） =====
    public static final DeferredItem<Item> AFFIX_ESSENCE_BERSERKER = 
            ITEMS.register("affix_essence_berserker", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "BERSERKER", com.endshop.job.item.AffixEssenceItem.AffixTier.RARE));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_SWIFT = 
            ITEMS.register("affix_essence_swift", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "SWIFT", com.endshop.job.item.AffixEssenceItem.AffixTier.UNCOMMON));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_TANK = 
            ITEMS.register("affix_essence_tank", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "TANK", com.endshop.job.item.AffixEssenceItem.AffixTier.EPIC));
    
    // ===== 更多奇幻词缀精华 =====
    // 攻击类
    public static final DeferredItem<Item> AFFIX_ESSENCE_PRECISION = 
            ITEMS.register("affix_essence_precision", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "PRECISION", com.endshop.job.item.AffixEssenceItem.AffixTier.RARE));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_VAMPIRE = 
            ITEMS.register("affix_essence_vampire", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "VAMPIRE", com.endshop.job.item.AffixEssenceItem.AffixTier.EPIC));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_DEVASTATOR = 
            ITEMS.register("affix_essence_devastator", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "DEVASTATOR", com.endshop.job.item.AffixEssenceItem.AffixTier.LEGENDARY));
    
    // 防御类
    public static final DeferredItem<Item> AFFIX_ESSENCE_REGENERATION = 
            ITEMS.register("affix_essence_regeneration", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "REGENERATION", com.endshop.job.item.AffixEssenceItem.AffixTier.RARE));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_PHANTOM = 
            ITEMS.register("affix_essence_phantom", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "PHANTOM", com.endshop.job.item.AffixEssenceItem.AffixTier.EPIC));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_UNDEAD = 
            ITEMS.register("affix_essence_undead", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "UNDEAD", com.endshop.job.item.AffixEssenceItem.AffixTier.LEGENDARY));
    
    // 速度类
    public static final DeferredItem<Item> AFFIX_ESSENCE_AGILE = 
            ITEMS.register("affix_essence_agile", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "AGILE", com.endshop.job.item.AffixEssenceItem.AffixTier.UNCOMMON));
    
    // 元素类
    public static final DeferredItem<Item> AFFIX_ESSENCE_INFERNO = 
            ITEMS.register("affix_essence_inferno", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "INFERNO", com.endshop.job.item.AffixEssenceItem.AffixTier.LEGENDARY));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_STORM = 
            ITEMS.register("affix_essence_storm", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "STORM", com.endshop.job.item.AffixEssenceItem.AffixTier.LEGENDARY));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_VOID = 
            ITEMS.register("affix_essence_void", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "VOID", com.endshop.job.item.AffixEssenceItem.AffixTier.LEGENDARY));
    
    public static final DeferredItem<Item> AFFIX_ESSENCE_CURSED = 
            ITEMS.register("affix_essence_cursed", () -> new com.endshop.job.item.AffixEssenceItem(
                new Item.Properties().stacksTo(1), "CURSED", com.endshop.job.item.AffixEssenceItem.AffixTier.EPIC));

    // ===== 终末地武器系统 =====
    

    // ===== 单手剑（19把） =====
    public static final DeferredItem<Item> WEAPON_O_B_J_LIGHT_EDGE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("o_b_j_light_edge");

    public static final DeferredItem<Item> WEAPON_NO_RETURN =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("no_return");

    public static final DeferredItem<Item> WEAPON_LOOK_UP =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("look_up");

    public static final DeferredItem<Item> WEAPON_GLORY_MEMORY =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("glory_memory");

    public static final DeferredItem<Item> WEAPON_TWELVE_QUESTIONS =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("twelve_questions");

    public static final DeferredItem<Item> WEAPON_FORTRESS_FORGER =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("fortress_forger");

    public static final DeferredItem<Item> WEAPON_TAR11 =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("tar11");

    public static final DeferredItem<Item> WEAPON_GREAT_WISH =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("great_wish");

    public static final DeferredItem<Item> WEAPON_SOARING =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("soaring");

    public static final DeferredItem<Item> WEAPON_FAMOUS_REPUTATION =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("famous_reputation");

    public static final DeferredItem<Item> WEAPON_SHARP_EDGE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("sharp_edge");

    public static final DeferredItem<Item> WEAPON_WAVE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("wave");

    public static final DeferredItem<Item> WEAPON_THERMAL_CUTTER =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("thermal_cutter");

    public static final DeferredItem<Item> WEAPON_MOLTEN_FLAME =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("molten_flame");

    public static final DeferredItem<Item> WEAPON_WOLF_CRIMSON =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("wolf_crimson");

    public static final DeferredItem<Item> WEAPON_WHITE_NIGHT_STAR =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("white_night_star");

    public static final DeferredItem<Item> WEAPON_SCALE_CHASER3_0 =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("scale_chaser3_0");

    public static final DeferredItem<Item> WEAPON_STEEL_ECHO =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("steel_echo");

    public static final DeferredItem<Item> WEAPON_DARK_TORCH =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("dark_torch");

    // ===== 双手剑（12把） =====
    public static final DeferredItem<Item> WEAPON_O_B_J_HEAVY_LOAD =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("o_b_j_heavy_load");

    public static final DeferredItem<Item> WEAPON_PARAGON =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("paragon");

    public static final DeferredItem<Item> WEAPON_ANCIENT_CHANNEL =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("ancient_channel");

    public static final DeferredItem<Item> WEAPON_THUNDER_SPOT =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("thunder_spot");

    public static final DeferredItem<Item> WEAPON_INDUSTRY_ZERO_ONE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("industry_zero_one");

    public static final DeferredItem<Item> WEAPON_DRAGON_SEEKER =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("dragon_seeker");

    public static final DeferredItem<Item> WEAPON_PAST_MASTERPIECE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("past_masterpiece");

    public static final DeferredItem<Item> WEAPON_QUENCHER =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("quencher");

    public static final DeferredItem<Item> WEAPON_BROKEN_KING =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("broken_king");

    public static final DeferredItem<Item> WEAPON_FINAL_VOICE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("final_voice");

    public static final DeferredItem<Item> WEAPON_HRAFEN =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("hrafen");

    public static final DeferredItem<Item> WEAPON_DARHOF7 =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("darhof7");

    // ===== 手铳（12把） =====
    public static final DeferredItem<Item> WEAPON_O_B_J_SWIFT_EXTREME =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("o_b_j_swift_extreme");

    public static final DeferredItem<Item> WEAPON_WORK_ALL_BEINGS =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("work_all_beings");

    public static final DeferredItem<Item> WEAPON_PEKO5 =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("peko5");

    public static final DeferredItem<Item> WEAPON_CANNIBALISM =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("cannibalism");

    public static final DeferredItem<Item> WEAPON_HOWLING_GUARD =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("howling_guard");

    public static final DeferredItem<Item> WEAPON_HOMESICK =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("homesick");

    public static final DeferredItem<Item> WEAPON_WEDGE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("wedge");

    public static final DeferredItem<Item> WEAPON_RATIONAL_FAREWELL =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("rational_farewell");

    public static final DeferredItem<Item> WEAPON_ART_TYRANT =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("art_tyrant");

    public static final DeferredItem<Item> WEAPON_FALL_GRASS =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("fall_grass");

    public static final DeferredItem<Item> WEAPON_LONG_ROAD =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("long_road");

    public static final DeferredItem<Item> WEAPON_NAVIGATOR =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("navigator");

    // ===== 施术单元（16把） =====
    public static final DeferredItem<Item> WEAPON_O_B_J_ARCANE_KNOWLEDGE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("o_b_j_arcane_knowledge");

    public static final DeferredItem<Item> WEAPON_WORK_EROSION_TRACE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("work_erosion_trace");

    public static final DeferredItem<Item> WEAPON_MISSION_ACCOMPLISHED =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("mission_accomplished");

    public static final DeferredItem<Item> WEAPON_AUTO_NOVA =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("auto_nova");

    public static final DeferredItem<Item> WEAPON_JIMINY12 =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("jiminy12");

    public static final DeferredItem<Item> WEAPON_LONELY_BOAT =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("lonely_boat");

    public static final DeferredItem<Item> WEAPON_PREACH_FREEDOM =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("preach_freedom");

    public static final DeferredItem<Item> WEAPON_ELEGY =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("elegy");

    public static final DeferredItem<Item> WEAPON_OCEAN_STAR_DREAM =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("ocean_star_dream");

    public static final DeferredItem<Item> WEAPON_BLAST_UNIT =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("blast_unit");

    public static final DeferredItem<Item> WEAPON_FLUORESCENT_THUNDER_FEATHER =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("fluorescent_thunder_feather");

    public static final DeferredItem<Item> WEAPON_MO_NAIHE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("mo_naihe");

    public static final DeferredItem<Item> WEAPON_LOST_WILDERNESS =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("lost_wilderness");

    public static final DeferredItem<Item> WEAPON_FORGET =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("forget");

    public static final DeferredItem<Item> WEAPON_MIST_GLIMMER =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("mist_glimmer");

    public static final DeferredItem<Item> WEAPON_CHIVALRY =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("chivalry");

    // 方庄宜专武 - 孤舟（支持GeckoLib 3D渲染）
    public static final DeferredItem<Item> WEAPON_LONELY_BOAT_FANGZHUANGYI =
            ITEMS.register("lonely_boat_fangzhuangyi", () -> new com.endshop.job.item.weapon.LonelyBoatFangzhuangyiItem(
                new net.minecraft.world.item.Item.Properties(), 
                com.endshop.job.item.weapon.WeaponType.CASTING_UNIT, 16, 3, 1.2f));

    // ===== 长柄武器（9把） =====
    public static final DeferredItem<Item> WEAPON_J_E_T =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("j_e_t");

    public static final DeferredItem<Item> WEAPON_O_B_J_PEAK =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("o_b_j_peak");

    public static final DeferredItem<Item> WEAPON_CENTRIPETAL_PULL =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("centripetal_pull");

    public static final DeferredItem<Item> WEAPON_ANGEL_SLAYER =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("angel_slayer");

    public static final DeferredItem<Item> WEAPON_OPERO77 =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("opero77");

    public static final DeferredItem<Item> WEAPON_PATHFINDER_BEACON =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("pathfinder_beacon");

    public static final DeferredItem<Item> WEAPON_CHIMERA_JUSTICE =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("chimera_justice");

    public static final DeferredItem<Item> WEAPON_MOUNTAIN_BEARER =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("mountain_bearer");

    public static final DeferredItem<Item> WEAPON_VALIANT =
            com.endshop.job.item.weapon.WeaponRegistry.getInstance().getDeferred("valiant");

    // 创造标签
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ENDSHOP_TAB = 
            CREATIVE_MODE_TABS.register("endshop_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> JOB_BOOK.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        // ── 宝石槽开凿工具（3种） ──
                        output.accept(GEM_DRILL_BASIC.get());
                        output.accept(GEM_DRILL_ADVANCED.get());
                        output.accept(GEM_DRILL_SUPREME.get());

                        // ── 宝石（12种） ──
                        output.accept(GEM_RUBY.get());
                        output.accept(GEM_SAPPHIRE.get());
                        output.accept(GEM_EMERALD.get());
                        output.accept(GEM_AMETHYST.get());
                        output.accept(GEM_TOPAZ.get());
                        output.accept(GEM_CHALCEDONY.get());
                        output.accept(GEM_OBSIDIAN_SHARD.get());
                        output.accept(GEM_STAR_EYE.get());
                        output.accept(GEM_ABYSS_CRYSTAL.get());
                        output.accept(GEM_CHAOS_STONE.get());
                        output.accept(GEM_VOID_CORE.get());
                        output.accept(GEM_DRAGON_CRYSTAL.get());

                        // 基本物品
                        output.accept(JOB_BOOK.get());
                        output.accept(ZHUANG_FANGYI_ART_ZONG_XIANG_YI.get());
                        output.accept(ZHUANG_FANGYI_ART_YU_TING_DE_SHUN_JIAN.get());
                        output.accept(ZHUANG_FANGYI_ART_DA_JU_YI_DING.get());
                        output.accept(JET_DRONE_ITEM.get());
                        output.accept(EROSION_BUCKET.get());
                        output.accept(VOID_EROSION_BUCKET.get());
                        output.accept(HYDROCHLORIC_ACID_BUCKET.get());
                        output.accept(COOLING_LAVA_BUCKET.get());
                        output.accept(FERROUS_CHLORIDE_BUCKET.get());
                        output.accept(DEEP_WATER_BUCKET.get());
                        output.accept(HOT_MAGMA_BUCKET.get());
                        output.accept(BLAZE_FOOD_BUCKET.get());
                        output.accept(FERROUS_SULFATE_BUCKET.get());
                        output.accept(GRAPE_JUICE_BUCKET.get());
                        output.accept(EROSION_CORE_ITEM.get());
                        
                        // 基础防具与配件
                        output.accept(BASIC_ARMOR.get());
                        output.accept(BASIC_GAUNTLET.get());
                        output.accept(BASIC_ACCESSORY.get());
                        output.accept(LIGHT_ARMOR.get());
                        output.accept(HEAVY_ARMOR.get());
                        output.accept(HEAVY_ARMOR_MK1.get());
                        output.accept(TACTICAL_GLOVES.get());
                        output.accept(TACTICAL_GAUNTLETS.get());
                        output.accept(TACTICAL_GAUNTLETS_MK1.get());
                        output.accept(LOCATOR_BEACON.get());
                        output.accept(MICRO_FILTER.get());
                        output.accept(FIRE_STONE.get());
                        
                        // 混沌系统物品
                        output.accept(CHAOS_ESSENCE_COMMON.get());
                        output.accept(CHAOS_ESSENCE_UNCOMMON.get());
                        output.accept(CHAOS_ESSENCE_RARE.get());
                        output.accept(CHAOS_ESSENCE_LEGENDARY.get());
                        output.accept(CHAOS_EXTRACTOR.get());
                        output.accept(CHAOS_ENHANCER_RARITY.get());
                        output.accept(CHAOS_ENHANCER_AFFIX.get());
                        output.accept(CHAOS_ENHANCER_REFORGE.get());

                        // 装备制造 / 精锻
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.EQUIPMENT_FORGE.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.EQUIPMENT_REFINE.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.DISPATCH_TICKET.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.EQUIPMENT_COMPONENT.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.REFINEMENT_REAGENT.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.BASIC_ARMOR_TEMPLATE.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.LIGHT_ARMOR_TEMPLATE.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.HEAVY_ARMOR_TEMPLATE.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.TACTICAL_GAUNTLETS_TEMPLATE.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.LOCATOR_BEACON_TEMPLATE.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.STEEL_BLADE_TEMPLATE.get());
                        output.accept(com.endshop.job.item.equipment.EquipmentMachineItems.ARCANE_STAFF_TEMPLATE.get());
                        
                        // 词缀精华物品
                        output.accept(AFFIX_ESSENCE_BERSERKER.get());
                        output.accept(AFFIX_ESSENCE_SWIFT.get());
                        output.accept(AFFIX_ESSENCE_TANK.get());
                        output.accept(AFFIX_ESSENCE_PRECISION.get());
                        output.accept(AFFIX_ESSENCE_VAMPIRE.get());
                        output.accept(AFFIX_ESSENCE_DEVASTATOR.get());
                        output.accept(AFFIX_ESSENCE_REGENERATION.get());
                        output.accept(AFFIX_ESSENCE_PHANTOM.get());
                        output.accept(AFFIX_ESSENCE_UNDEAD.get());
                        output.accept(AFFIX_ESSENCE_AGILE.get());
                        output.accept(AFFIX_ESSENCE_INFERNO.get());
                        output.accept(AFFIX_ESSENCE_STORM.get());
                        output.accept(AFFIX_ESSENCE_VOID.get());
                        output.accept(AFFIX_ESSENCE_CURSED.get());
                        
                        // 珍贵物品（23个）
                        output.accept(GACHA_TICKET_STANDARD.get());
                        output.accept(GACHA_TICKET_SPECIAL.get());
                        
                        // 凭证类物品（14个）
                        output.accept(VOUCHER_BASIC.get());
                        output.accept(VOUCHER_GUARANTEE.get());
                        output.accept(VOUCHER_INTEGRATED.get());
                        output.accept(VOUCHER_JOURNEY.get());
                        output.accept(VOUCHER_LIMITED_COLORFUL.get());
                        output.accept(VOUCHER_LIMITED_FIRE.get());
                        output.accept(VOUCHER_LIMITED_MESSENGER.get());
                        output.accept(VOUCHER_LIMITED_SPRING.get());
                        output.accept(VOUCHER_LIMITED_WAVE.get());
                        output.accept(VOUCHER_LIMITED_WEAPON.get());
                        output.accept(VOUCHER_LIMITED_WOLF.get());
                        output.accept(VOUCHER_SPECIAL_10.get());
                        output.accept(VOUCHER_TERMINUS.get());
                        
                        // 芯片（3个）
                        output.accept(CHIP_BASIC.get());
                        output.accept(CHIP_ADVANCED.get());
                        output.accept(CHIP_SUPREME.get());
                        
                        // 精英材料（3个）
                        output.accept(ELITE_MATERIAL_1.get());
                        output.accept(ELITE_MATERIAL_2.get());
                        output.accept(ELITE_MATERIAL_3.get());
                        
                        // 经验书（3个）
                        output.accept(EXP_BOOK_LOW.get());
                        output.accept(EXP_BOOK_MID.get());
                        output.accept(EXP_BOOK_HIGH.get());
                        
                        // 战术手册（3个）
                        output.accept(TACTICAL_MANUAL_LOW.get());
                        output.accept(TACTICAL_MANUAL_MID.get());
                        output.accept(TACTICAL_MANUAL_HIGH.get());
                        
                        // 技能概要（3个）
                        output.accept(SKILL_SUMMARY_1.get());
                        output.accept(SKILL_SUMMARY_2.get());
                        output.accept(SKILL_SUMMARY_3.get());
                        
                        // 其他珍贵物品（6个）
                        output.accept(ORIROCK_CUBE.get());
                        output.accept(ORORIGINIUM_DERIVATIVE.get());
                        output.accept(POTENTIAL_SHARD.get());
                        output.accept(TRACE_SURVIVAL.get());
                        output.accept(VOUCHER_SPECIAL.get());
                        output.accept(VOUCHER_STAR.get());
                        
                        // 单手剑（19把）
                        if (WEAPON_O_B_J_LIGHT_EDGE != null) output.accept(WEAPON_O_B_J_LIGHT_EDGE.get());
                        if (WEAPON_NO_RETURN != null) output.accept(WEAPON_NO_RETURN.get());
                        if (WEAPON_LOOK_UP != null) output.accept(WEAPON_LOOK_UP.get());
                        if (WEAPON_GLORY_MEMORY != null) output.accept(WEAPON_GLORY_MEMORY.get());
                        if (WEAPON_TWELVE_QUESTIONS != null) output.accept(WEAPON_TWELVE_QUESTIONS.get());
                        if (WEAPON_FORTRESS_FORGER != null) output.accept(WEAPON_FORTRESS_FORGER.get());
                        if (WEAPON_TAR11 != null) output.accept(WEAPON_TAR11.get());
                        if (WEAPON_GREAT_WISH != null) output.accept(WEAPON_GREAT_WISH.get());
                        if (WEAPON_SOARING != null) output.accept(WEAPON_SOARING.get());
                        if (WEAPON_FAMOUS_REPUTATION != null) output.accept(WEAPON_FAMOUS_REPUTATION.get());
                        if (WEAPON_SHARP_EDGE != null) output.accept(WEAPON_SHARP_EDGE.get());
                        if (WEAPON_WAVE != null) output.accept(WEAPON_WAVE.get());
                        if (WEAPON_THERMAL_CUTTER != null) output.accept(WEAPON_THERMAL_CUTTER.get());
                        if (WEAPON_MOLTEN_FLAME != null) output.accept(WEAPON_MOLTEN_FLAME.get());
                        if (WEAPON_WOLF_CRIMSON != null) output.accept(WEAPON_WOLF_CRIMSON.get());
                        if (WEAPON_WHITE_NIGHT_STAR != null) output.accept(WEAPON_WHITE_NIGHT_STAR.get());
                        if (WEAPON_SCALE_CHASER3_0 != null) output.accept(WEAPON_SCALE_CHASER3_0.get());
                        if (WEAPON_STEEL_ECHO != null) output.accept(WEAPON_STEEL_ECHO.get());
                        if (WEAPON_DARK_TORCH != null) output.accept(WEAPON_DARK_TORCH.get());
                        
                        // 双手剑（12把）
                        if (WEAPON_O_B_J_HEAVY_LOAD != null) output.accept(WEAPON_O_B_J_HEAVY_LOAD.get());
                        if (WEAPON_PARAGON != null) output.accept(WEAPON_PARAGON.get());
                        if (WEAPON_ANCIENT_CHANNEL != null) output.accept(WEAPON_ANCIENT_CHANNEL.get());
                        if (WEAPON_THUNDER_SPOT != null) output.accept(WEAPON_THUNDER_SPOT.get());
                        if (WEAPON_INDUSTRY_ZERO_ONE != null) output.accept(WEAPON_INDUSTRY_ZERO_ONE.get());
                        if (WEAPON_DRAGON_SEEKER != null) output.accept(WEAPON_DRAGON_SEEKER.get());
                        if (WEAPON_PAST_MASTERPIECE != null) output.accept(WEAPON_PAST_MASTERPIECE.get());
                        if (WEAPON_QUENCHER != null) output.accept(WEAPON_QUENCHER.get());
                        if (WEAPON_BROKEN_KING != null) output.accept(WEAPON_BROKEN_KING.get());
                        if (WEAPON_FINAL_VOICE != null) output.accept(WEAPON_FINAL_VOICE.get());
                        if (WEAPON_HRAFEN != null) output.accept(WEAPON_HRAFEN.get());
                        if (WEAPON_DARHOF7 != null) output.accept(WEAPON_DARHOF7.get());
                        
                        // 手铳（12把）
                        if (WEAPON_O_B_J_SWIFT_EXTREME != null) output.accept(WEAPON_O_B_J_SWIFT_EXTREME.get());
                        if (WEAPON_WORK_ALL_BEINGS != null) output.accept(WEAPON_WORK_ALL_BEINGS.get());
                        if (WEAPON_PEKO5 != null) output.accept(WEAPON_PEKO5.get());
                        if (WEAPON_CANNIBALISM != null) output.accept(WEAPON_CANNIBALISM.get());
                        if (WEAPON_HOWLING_GUARD != null) output.accept(WEAPON_HOWLING_GUARD.get());
                        if (WEAPON_HOMESICK != null) output.accept(WEAPON_HOMESICK.get());
                        if (WEAPON_WEDGE != null) output.accept(WEAPON_WEDGE.get());
                        if (WEAPON_RATIONAL_FAREWELL != null) output.accept(WEAPON_RATIONAL_FAREWELL.get());
                        if (WEAPON_ART_TYRANT != null) output.accept(WEAPON_ART_TYRANT.get());
                        if (WEAPON_FALL_GRASS != null) output.accept(WEAPON_FALL_GRASS.get());
                        if (WEAPON_LONG_ROAD != null) output.accept(WEAPON_LONG_ROAD.get());
                        if (WEAPON_NAVIGATOR != null) output.accept(WEAPON_NAVIGATOR.get());
                        
                        // 施术单元（17把）
                        if (WEAPON_O_B_J_ARCANE_KNOWLEDGE != null) output.accept(WEAPON_O_B_J_ARCANE_KNOWLEDGE.get());
                        if (WEAPON_WORK_EROSION_TRACE != null) output.accept(WEAPON_WORK_EROSION_TRACE.get());
                        if (WEAPON_MISSION_ACCOMPLISHED != null) output.accept(WEAPON_MISSION_ACCOMPLISHED.get());
                        if (WEAPON_AUTO_NOVA != null) output.accept(WEAPON_AUTO_NOVA.get());
                        if (WEAPON_JIMINY12 != null) output.accept(WEAPON_JIMINY12.get());
                        if (WEAPON_LONELY_BOAT != null) output.accept(WEAPON_LONELY_BOAT.get());
                        if (WEAPON_LONELY_BOAT_FANGZHUANGYI != null) output.accept(WEAPON_LONELY_BOAT_FANGZHUANGYI.get());  // 方庄宜专武 - 孤舟
                        if (WEAPON_PREACH_FREEDOM != null) output.accept(WEAPON_PREACH_FREEDOM.get());
                        if (WEAPON_ELEGY != null) output.accept(WEAPON_ELEGY.get());
                        if (WEAPON_OCEAN_STAR_DREAM != null) output.accept(WEAPON_OCEAN_STAR_DREAM.get());
                        if (WEAPON_BLAST_UNIT != null) output.accept(WEAPON_BLAST_UNIT.get());
                        if (WEAPON_FLUORESCENT_THUNDER_FEATHER != null) output.accept(WEAPON_FLUORESCENT_THUNDER_FEATHER.get());
                        if (WEAPON_MO_NAIHE != null) output.accept(WEAPON_MO_NAIHE.get());
                        if (WEAPON_LOST_WILDERNESS != null) output.accept(WEAPON_LOST_WILDERNESS.get());
                        if (WEAPON_FORGET != null) output.accept(WEAPON_FORGET.get());
                        if (WEAPON_MIST_GLIMMER != null) output.accept(WEAPON_MIST_GLIMMER.get());
                        if (WEAPON_CHIVALRY != null) output.accept(WEAPON_CHIVALRY.get());
                        
                        // 长柄武器（9把）
                        if (WEAPON_J_E_T != null) output.accept(WEAPON_J_E_T.get());
                        if (WEAPON_O_B_J_PEAK != null) output.accept(WEAPON_O_B_J_PEAK.get());
                        if (WEAPON_CENTRIPETAL_PULL != null) output.accept(WEAPON_CENTRIPETAL_PULL.get());
                        if (WEAPON_ANGEL_SLAYER != null) output.accept(WEAPON_ANGEL_SLAYER.get());
                        if (WEAPON_OPERO77 != null) output.accept(WEAPON_OPERO77.get());
                        if (WEAPON_PATHFINDER_BEACON != null) output.accept(WEAPON_PATHFINDER_BEACON.get());
                        if (WEAPON_CHIMERA_JUSTICE != null) output.accept(WEAPON_CHIMERA_JUSTICE.get());
                        if (WEAPON_MOUNTAIN_BEARER != null) output.accept(WEAPON_MOUNTAIN_BEARER.get());
                        if (WEAPON_VALIANT != null) output.accept(WEAPON_VALIANT.get());

                        // 可合成工具（带副词条）
                        for (var weapon : com.endshop.job.item.weapon.WeaponRegistry.getInstance().getCraftableWeaponItems()) {
                            output.accept(weapon.get());
                        }

                        // 可合成工具类（镐/斧/锹/锄）
                        for (var tool : com.endshop.job.item.weapon.WeaponRegistry.getInstance().getCraftableToolItems()) {
                            output.accept(tool.get());
                        }
                    })
                    .build());

    public EndshopJob(IEventBus modEventBus, ModContainer modContainer) {
        ITEMS.register(modEventBus);
        
        // 初始化武器注册表（必须在 ITEMS.register 之后调用）
        com.endshop.job.item.weapon.WeaponRegistry.getInstance().init(ITEMS);
        
        CREATIVE_MODE_TABS.register(modEventBus);
    
        // 注册配置
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, ModConfig.SPEC);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, com.endshop.job.config.VillagerTradeConfig.SPEC);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, com.endshop.job.config.DailySignInConfig.SPEC);
        EndshopJob.LOGGER.info("[终末地职业] 配置文件已加载");
    
        // 注册实体类型
        EndshopEntityTypes.register(modEventBus);
    
        // 注册自定义效果
        com.endshop.job.effect.ModEffects.register(modEventBus);
        
        // 注册自定义属性（法术抗性等）
        com.endshop.job.attribute.ModAttributes.register(modEventBus);
        
        // 注册流体类型（NeoForge专属，必须在Fluid之前注册）
        com.endshop.job.fluid.ModFluidTypes.register(modEventBus);
        
        // 注册流体
        com.endshop.job.fluid.ModFluids.register(modEventBus);
        
        // 注册方块
        com.endshop.job.block.ModBlocks.register(modEventBus);
        com.endshop.job.block.machine.ModMachineBlocks.register(modEventBus);
        com.endshop.job.block.machine.ModBlockEntities.register(modEventBus);
        com.endshop.job.item.equipment.EquipmentMachineItems.register(modEventBus);
    
        // 注册数据附件类型
        JobDataAttachment.register(modEventBus);
        com.endshop.job.data.AttributeDataAttachment.register(modEventBus);
        com.endshop.job.data.ExperienceDataAttachment.register(modEventBus);
            
        // 注册技能数据附件
        SkillDataAttachment.register(modEventBus);
            
        // 注册任务数据附件
        com.endshop.job.task.TaskDataAttachment.register(modEventBus);
            
        // 注册天赋数据附件
        com.endshop.job.talent.extended.TalentAttachments.ATTACHMENTS.register(modEventBus);
            
        // 注册魔力数据附件
        com.endshop.job.talent.extended.ManaDataAttachment.register(modEventBus);
            
        // 注册体力数据附件
        com.endshop.job.combat.stamina.StaminaDataAttachment.register(modEventBus);
            
        // 注册技能能量数据附件
        com.endshop.job.combat.energy.SkillEnergyDataAttachment.register(modEventBus);
        
        // 注册敌人数据附件
        com.endshop.job.data.EnemyDataAttachment.register(modEventBus);
        
        // 注册战斗数据附件
        com.endshop.job.data.CombatDataAttachment.register(modEventBus);
        
        // 注册饥饿数据附件
        com.endshop.job.data.HungerDataAttachment.register(modEventBus);
        
        // 注册装备数据附件
        com.endshop.job.data.EquipmentDataAttachment.register(modEventBus);

        // 注册怪物混沌词缀附件
        com.endshop.job.affix.chaos.MonsterChaosAffixAttachment.register(modEventBus);

        // 注册村民数据附件
        com.endshop.job.data.VillagerDataAttachment.register(modEventBus);
        
        // 注册干员数据附件
        com.endshop.job.data.OperatorDataAttachment.register(modEventBus);
        
        // 注册数据组件（符文槽等）
        com.endshop.job.data.ModDataComponents.register(modEventBus);
        
        // 注册敌人击杀成就附件
        com.endshop.job.achievement.EnemyKillAchievement.register(modEventBus);
        
        // 注册敌人能力数据附件
        com.endshop.job.data.EnemyAbilityData.register(modEventBus);
        
        // 注册玩家词缀数据附件
        com.endshop.job.combat.enemy.PlayerAffixData.register(modEventBus);
        
        // 注册通行证数据附件
        com.endshop.job.battlepass.BattlePassAttachment.register(modEventBus);
        
        // 注册每日签到数据附件
        com.endshop.job.dailyreward.DailySignInAttachment.register(modEventBus);
        
        // 注册理智值数据附件
        com.endshop.job.sanity.SanityDataAttachment.register(modEventBus);
        
        // 注册庄方宜终结技数据附件
        com.endshop.job.operators.zhuangfangyi.ZhuangFangyiUltimateData.register(modEventBus);

        // 注册干员接管状态附件
        com.endshop.job.operator.OperatorControlData.register(modEventBus);
        
        // 注册天赋树菜单
        com.endshop.job.client.gui.talent.TalentTreeMenu.register(modEventBus);
        
        // 注册符文镶嵌菜单
        com.endshop.job.client.gui.rune.RuneSocketMenu.register(modEventBus);
        com.endshop.job.client.gui.operator.OperatorInventoryMenu.register(modEventBus);
        com.endshop.job.client.gui.equipment.EquipmentForgeMenu.register(modEventBus);
        com.endshop.job.client.gui.equipment.EquipmentRefineMenu.register(modEventBus);
            
        // 初始化并注册所有技能
        SkillInitializer.init();
        
        // 初始化干员档案
        OperatorProfileManager.initialize();
        
        // 初始化通行证系统
        com.endshop.job.battlepass.BattlePassManager.initializeSeasons();
        
        // 注册套装系统事件监听器
        com.endshop.job.affix.set.EquipmentSetEventHandler.register();

        // 注册符文之语效果处理器
        com.endshop.job.affix.rune.RuneWordEffectHandler.register();

        // 注册宝石效果处理器
        com.endshop.job.item.gem.GemEffectHandler.register();

        // 注册处决事件处理器
        com.endshop.job.combat.execution.ExecutionEventHandler.register();

        // 游戏初始化完成后，填充 GemRegistry 映射并后期初始化套装系统
        modEventBus.addListener(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent.class, event -> {
            event.enqueueWork(() -> {
                // 后期初始化套装系统（必须在所有物品注册完成后调用）
                com.endshop.job.affix.set.EquipmentSetRegistry.getInstance().finalizeRegistration();

                com.endshop.job.item.gem.GemRegistry reg = com.endshop.job.item.gem.GemRegistry.getInstance();
                reg.register(com.endshop.job.item.gem.GemType.RUBY,           (com.endshop.job.item.gem.GemItem) GEM_RUBY.get());
                reg.register(com.endshop.job.item.gem.GemType.SAPPHIRE,       (com.endshop.job.item.gem.GemItem) GEM_SAPPHIRE.get());
                reg.register(com.endshop.job.item.gem.GemType.EMERALD,        (com.endshop.job.item.gem.GemItem) GEM_EMERALD.get());
                reg.register(com.endshop.job.item.gem.GemType.AMETHYST,       (com.endshop.job.item.gem.GemItem) GEM_AMETHYST.get());
                reg.register(com.endshop.job.item.gem.GemType.TOPAZ,          (com.endshop.job.item.gem.GemItem) GEM_TOPAZ.get());
                reg.register(com.endshop.job.item.gem.GemType.CHALCEDONY,     (com.endshop.job.item.gem.GemItem) GEM_CHALCEDONY.get());
                reg.register(com.endshop.job.item.gem.GemType.OBSIDIAN_SHARD, (com.endshop.job.item.gem.GemItem) GEM_OBSIDIAN_SHARD.get());
                reg.register(com.endshop.job.item.gem.GemType.STAR_EYE,       (com.endshop.job.item.gem.GemItem) GEM_STAR_EYE.get());
                reg.register(com.endshop.job.item.gem.GemType.ABYSS_CRYSTAL,  (com.endshop.job.item.gem.GemItem) GEM_ABYSS_CRYSTAL.get());
                reg.register(com.endshop.job.item.gem.GemType.CHAOS_STONE,    (com.endshop.job.item.gem.GemItem) GEM_CHAOS_STONE.get());
                reg.register(com.endshop.job.item.gem.GemType.VOID_CORE,      (com.endshop.job.item.gem.GemItem) GEM_VOID_CORE.get());
                reg.register(com.endshop.job.item.gem.GemType.DRAGON_CRYSTAL, (com.endshop.job.item.gem.GemItem) GEM_DRAGON_CRYSTAL.get());
                EndshopJob.LOGGER.info("[宝石系统] GemRegistry 已初始化，共 {} 种宝石", com.endshop.job.item.gem.GemType.values().length);
            });
        });
        
        // 注册游戏事件（Tab 名显示、指令等）到 NeoForge 总线
        NeoForge.EVENT_BUS.register(new GameEvents());
        
        // 监听配置加载完成事件，然后初始化每日签到系统和通行证系统
        modEventBus.addListener(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent.class, event -> {
            event.enqueueWork(() -> {
                com.endshop.job.dailyreward.DailySignInManager.initializeRewards();
                EndshopJob.LOGGER.info("[终末地职业] 每日签到系统已初始化");
                
                com.endshop.job.battlepass.BattlePassManager.initializeSeasons();
                EndshopJob.LOGGER.info("[终末地职业] 通行证系统已初始化");
                
                // 加载村民职业交易配置
                try {
                    java.nio.file.Path configDir = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
                    com.endshop.job.config.VillagerProfessionTradeConfig.getInstance().loadConfig(configDir);
                    EndshopJob.LOGGER.info("[终末地职业] 村民职业交易配置已加载");
                    
                    // 加载敌人等级配置
                    com.endshop.job.config.EnemyLevelConfig.getInstance().loadConfig(configDir);
                    EndshopJob.LOGGER.info("[终末地职业] 敌人等级配置已加载");
                                    
                    // 加载词缀配置
                    com.endshop.job.combat.enemy.EnemyAffixConfig.load();
                    EndshopJob.LOGGER.info("[终末地职业] 词缀配置已加载");
                } catch (Exception e) {
                    EndshopJob.LOGGER.error("[终末地职业] 加载配置文件失败: {}", e.getMessage());
                }
            });
        });
    }
    
    /**
     * 游戏事件处理类
     */
    private static class GameEvents {
        @SubscribeEvent
        public void onRegisterCommands(RegisterCommandsEvent event) {
            com.endshop.job.command.SetJobCommand.register(event.getDispatcher());
            com.endshop.job.command.AdminTaskCommand.register(event.getDispatcher());
            com.endshop.job.command.ErosionDebugCommand.register(event.getDispatcher());
            com.endshop.job.command.TalentCommand.register(event.getDispatcher());
            com.endshop.job.command.DailySignInCommand.register(event.getDispatcher());
            com.endshop.job.command.SanityCommand.register(event.getDispatcher());
            com.endshop.job.command.MaterialCalculatorCommand.register(event.getDispatcher());
            com.endshop.job.battlepass.BattlePassCommand.register(event.getDispatcher());
            com.endshop.job.command.AdminCommand.register(event.getDispatcher());
            com.endshop.job.command.AffixInfoCommand.register(event.getDispatcher());
            com.endshop.job.command.UltimateTestCommand.register(event.getDispatcher());
        }
    }


}