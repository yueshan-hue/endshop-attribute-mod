package com.endshop.job.tutorial;

/**
 * 教程内容注册类 - 填充所有教程条目内容
 */
public class TutorialContent {
    
    public static void registerAll() {
        TutorialRegistry registry = TutorialRegistry.getInstance();
        
        // ==================== 基本界面 ====================
        registerInterfaceTutorials(registry);
        
        // ==================== 干员成长 ====================
        registerGrowthTutorials(registry);
        
        // ==================== 探索进程 ====================
        registerExplorationTutorials(registry);
        
        // ==================== 地区建设 ====================
        registerConstructionTutorials(registry);
        
        // ==================== 帝江号 ====================
        registerShipTutorials(registry);
    }
    
    private static void registerInterfaceTutorials(TutorialRegistry registry) {
        // 协议同步器
        registry.register(TutorialEntry.builder()
            .id("interface_protocol")
            .category(TutorialCategory.INTERFACE)
            .titleKey("tutorial.interface.protocol.title")
            .sortOrder(0)
            .addContent("tutorial.interface.protocol.content.1")
            .addContent("tutorial.interface.protocol.content.2")
            .addRelatedEntry("interface_map")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 地图
        registry.register(TutorialEntry.builder()
            .id("interface_map")
            .category(TutorialCategory.INTERFACE)
            .titleKey("tutorial.interface.map.title")
            .sortOrder(1)
            .addContent("tutorial.interface.map.content.1")
            .addContent("tutorial.interface.map.content.2")
            .addRelatedEntry("interface_protocol")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 背包与仓库
        registry.register(TutorialEntry.builder()
            .id("interface_inventory")
            .category(TutorialCategory.INTERFACE)
            .titleKey("tutorial.interface.inventory.title")
            .sortOrder(2)
            .addContent("tutorial.interface.inventory.content.1")
            .addContent("tutorial.interface.inventory.content.2")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 贵重品库
        registry.register(TutorialEntry.builder()
            .id("interface_vault")
            .category(TutorialCategory.INTERFACE)
            .titleKey("tutorial.interface.vault.title")
            .sortOrder(3)
            .addContent("tutorial.interface.vault.content.1")
            .addRelatedEntry("growth_weapon")
            .addRelatedEntry("growth_matrix")
            .addRelatedEntry("growth_equipment")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 编队
        registry.register(TutorialEntry.builder()
            .id("interface_team")
            .category(TutorialCategory.INTERFACE)
            .titleKey("tutorial.interface.team.title")
            .sortOrder(4)
            .addContent("tutorial.interface.team.content.1")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 好友
        registry.register(TutorialEntry.builder()
            .id("interface_friends")
            .category(TutorialCategory.INTERFACE)
            .titleKey("tutorial.interface.friends.title")
            .sortOrder(5)
            .addContent("tutorial.interface.friends.content.1")
            .addContent("tutorial.interface.friends.content.2")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 光荣之路
        registry.register(TutorialEntry.builder()
            .id("interface_glory")
            .category(TutorialCategory.INTERFACE)
            .titleKey("tutorial.interface.glory.title")
            .sortOrder(6)
            .addContent("tutorial.interface.glory.content.1")
            .addContent("tutorial.interface.glory.content.2")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 档案库
        registry.register(TutorialEntry.builder()
            .id("interface_archive")
            .category(TutorialCategory.INTERFACE)
            .titleKey("tutorial.interface.archive.title")
            .sortOrder(7)
            .addContent("tutorial.interface.archive.content.1")
            .addContent("tutorial.interface.archive.content.2")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
    }
    
    private static void registerGrowthTutorials(TutorialRegistry registry) {
        // 干员升级
        registry.register(TutorialEntry.builder()
            .id("growth_upgrade")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.upgrade.title")
            .sortOrder(0)
            .addContent("tutorial.growth.upgrade.content.1")
            .addContent("tutorial.growth.upgrade.content.2")
            .addRelatedEntry("growth_talent")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 天赋阵列
        registry.register(TutorialEntry.builder()
            .id("growth_talent")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.talent.title")
            .sortOrder(1)
            .addContent("tutorial.growth.talent.content.1")
            .addContent("tutorial.growth.talent.content.2")
            .addRelatedEntry("growth_upgrade")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 干员能力值
        registry.register(TutorialEntry.builder()
            .id("growth_attributes")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.attributes.title")
            .sortOrder(2)
            .addContent("tutorial.growth.attributes.content.1")
            .addContent("tutorial.growth.attributes.content.2")
            .addRelatedEntry("growth_upgrade")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 干员潜能
        registry.register(TutorialEntry.builder()
            .id("growth_potential")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.potential.title")
            .sortOrder(3)
            .addContent("tutorial.growth.potential.content.1")
            .addContent("tutorial.growth.potential.content.2")
            .unlockCondition(TutorialUnlockCondition.HAS_ELITE_OPERATOR)
            .build());
        
        // 武器
        registry.register(TutorialEntry.builder()
            .id("growth_weapon")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.weapon.title")
            .sortOrder(4)
            .addContent("tutorial.growth.weapon.content.1")
            .addContent("tutorial.growth.weapon.content.2")
            .addRelatedEntry("growth_matrix")
            .unlockCondition(TutorialUnlockCondition.HAS_WEAPON_SYSTEM)
            .build());
        
        // 基质
        registry.register(TutorialEntry.builder()
            .id("growth_matrix")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.matrix.title")
            .sortOrder(5)
            .addContent("tutorial.growth.matrix.content.1")
            .addRelatedEntry("growth_weapon")
            .unlockCondition(TutorialUnlockCondition.HAS_WEAPON_SYSTEM)
            .build());
        
        // 基质蚀刻
        registry.register(TutorialEntry.builder()
            .id("growth_matrix_etching")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.matrix_etching.title")
            .sortOrder(6)
            .addContent("tutorial.growth.matrix_etching.content.1")
            .addContent("tutorial.growth.matrix_etching.content.2")
            .addContent("tutorial.growth.matrix_etching.content.3")
            .unlockCondition(TutorialUnlockCondition.HAS_WEAPON_SYSTEM)
            .build());
        
        // 装备
        registry.register(TutorialEntry.builder()
            .id("growth_equipment")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.equipment.title")
            .sortOrder(7)
            .addContent("tutorial.growth.equipment.content.1")
            .addRelatedEntry("growth_equipment_craft")
            .unlockCondition(TutorialUnlockCondition.HAS_EQUIPMENT_SYSTEM)
            .build());
        
        // 装备制造
        registry.register(TutorialEntry.builder()
            .id("growth_equipment_craft")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.equipment_craft.title")
            .sortOrder(8)
            .addContent("tutorial.growth.equipment_craft.content.1")
            .addContent("tutorial.growth.equipment_craft.content.2")
            .unlockCondition(TutorialUnlockCondition.HAS_EQUIPMENT_SYSTEM)
            .build());
        
        // 装备精锻
        registry.register(TutorialEntry.builder()
            .id("growth_equipment_refine")
            .category(TutorialCategory.GROWTH)
            .titleKey("tutorial.growth.equipment_refine.title")
            .sortOrder(9)
            .addContent("tutorial.growth.equipment_refine.content.1")
            .addContent("tutorial.growth.equipment_refine.content.2")
            .addContent("tutorial.growth.equipment_refine.content.3")
            .addContent("tutorial.growth.equipment_refine.content.4")
            .unlockCondition(TutorialUnlockCondition.HAS_EQUIPMENT_SYSTEM)
            .build());
    }
    
    private static void registerExplorationTutorials(TutorialRegistry registry) {
        // 权限等阶与行动资历
        registry.register(TutorialEntry.builder()
            .id("exploration_permission")
            .category(TutorialCategory.EXPLORATION)
            .titleKey("tutorial.exploration.permission.title")
            .sortOrder(0)
            .addContent("tutorial.exploration.permission.content.1")
            .addContent("tutorial.exploration.permission.content.2")
            .addContent("tutorial.exploration.permission.content.3")
            .addRelatedEntry("exploration_level")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 探索等级
        registry.register(TutorialEntry.builder()
            .id("exploration_level")
            .category(TutorialCategory.EXPLORATION)
            .titleKey("tutorial.exploration.level.title")
            .sortOrder(1)
            .addContent("tutorial.exploration.level.content.1")
            .addContent("tutorial.exploration.level.content.2")
            .addContent("tutorial.exploration.level.content.3")
            .addContent("tutorial.exploration.level.content.4")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 行动手册
        registry.register(TutorialEntry.builder()
            .id("exploration_manual")
            .category(TutorialCategory.EXPLORATION)
            .titleKey("tutorial.exploration.manual.title")
            .sortOrder(2)
            .addContent("tutorial.exploration.manual.content.1")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 简易制作系统
        registry.register(TutorialEntry.builder()
            .id("exploration_craft")
            .category(TutorialCategory.EXPLORATION)
            .titleKey("tutorial.exploration.craft.title")
            .sortOrder(3)
            .addContent("tutorial.exploration.craft.content.1")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 简制手册
        registry.register(TutorialEntry.builder()
            .id("exploration_collect")
            .category(TutorialCategory.EXPLORATION)
            .titleKey("tutorial.exploration.collect.title")
            .sortOrder(4)
            .addContent("tutorial.exploration.collect.content.1")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 背包中物品的使用
        registry.register(TutorialEntry.builder()
            .id("exploration_item_use")
            .category(TutorialCategory.EXPLORATION)
            .titleKey("tutorial.exploration.item_use.title")
            .sortOrder(5)
            .addContent("tutorial.exploration.item_use.content.1")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 战术物品
        registry.register(TutorialEntry.builder()
            .id("exploration_tactical")
            .category(TutorialCategory.EXPLORATION)
            .titleKey("tutorial.exploration.tactical.title")
            .sortOrder(6)
            .addContent("tutorial.exploration.tactical.content.1")
            .addRelatedEntry("exploration_item_use")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
    }
    
    private static void registerConstructionTutorials(TutorialRegistry registry) {
        // 地区建设系统
        registry.register(TutorialEntry.builder()
            .id("construction_system")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.system.title")
            .sortOrder(0)
            .addContent("tutorial.construction.system.content.1")
            .addContent("tutorial.construction.system.content.2")
            .addRelatedEntry("construction_base")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 据点管理
        registry.register(TutorialEntry.builder()
            .id("construction_base")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.base.title")
            .sortOrder(1)
            .addContent("tutorial.construction.base.content.1")
            .addContent("tutorial.construction.base.content.2")
            .addContent("tutorial.construction.base.content.3")
            .addRelatedEntry("construction_supply")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 物资调度
        registry.register(TutorialEntry.builder()
            .id("construction_supply")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.supply.title")
            .sortOrder(2)
            .addContent("tutorial.construction.supply.content.1")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 弹性需求物资
        registry.register(TutorialEntry.builder()
            .id("construction_flex")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.flex.title")
            .sortOrder(3)
            .addContent("tutorial.construction.flex.content.1")
            .addContent("tutorial.construction.flex.content.2")
            .addRelatedEntry("ship_visit")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 仓储节点
        registry.register(TutorialEntry.builder()
            .id("construction_storage")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.storage.title")
            .sortOrder(4)
            .addContent("tutorial.construction.storage.content.1")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 装箱运送
        registry.register(TutorialEntry.builder()
            .id("construction_delivery")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.delivery.title")
            .sortOrder(5)
            .addContent("tutorial.construction.delivery.content.1")
            .addContent("tutorial.construction.delivery.content.2")
            .addContent("tutorial.construction.delivery.content.3")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 转交运送委托
        registry.register(TutorialEntry.builder()
            .id("construction_delegate")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.delegate.title")
            .sortOrder(6)
            .addContent("tutorial.construction.delegate.content.1")
            .addContent("tutorial.construction.delegate.content.2")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 环境监测
        registry.register(TutorialEntry.builder()
            .id("construction_monitor")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.monitor.title")
            .sortOrder(7)
            .addContent("tutorial.construction.monitor.content.1")
            .addContent("tutorial.construction.monitor.content.2")
            .addContent("tutorial.construction.monitor.content.3")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 种植
        registry.register(TutorialEntry.builder()
            .id("construction_farming")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.farming.title")
            .sortOrder(8)
            .addContent("tutorial.construction.farming.content.1")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 武陵地区种植
        registry.register(TutorialEntry.builder()
            .id("construction_wuling_farming")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.wuling_farming.title")
            .sortOrder(9)
            .addContent("tutorial.construction.wuling_farming.content.1")
            .addContent("tutorial.construction.wuling_farming.content.2")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
        
        // 区域防护
        registry.register(TutorialEntry.builder()
            .id("construction_defense")
            .category(TutorialCategory.CONSTRUCTION)
            .titleKey("tutorial.construction.defense.title")
            .sortOrder(10)
            .addContent("tutorial.construction.defense.content.1")
            .addContent("tutorial.construction.defense.content.2")
            .addContent("tutorial.construction.defense.content.3")
            .addContent("tutorial.construction.defense.content.4")
            .addContent("tutorial.construction.defense.content.5")
            .unlockCondition(TutorialUnlockCondition.ALWAYS_UNLOCKED)
            .build());
    }
    
    private static void registerShipTutorials(TutorialRegistry registry) {
        // 总控中枢
        registry.register(TutorialEntry.builder()
            .id("ship_core")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.core.title")
            .sortOrder(0)
            .addContent("tutorial.ship.core.content.1")
            .addRelatedEntry("ship_deploy")
            .addRelatedEntry("ship_trust")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 制造舱
        registry.register(TutorialEntry.builder()
            .id("ship_manufacture")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.manufacture.title")
            .sortOrder(1)
            .addContent("tutorial.ship.manufacture.content.1")
            .addContent("tutorial.ship.manufacture.content.2")
            .addRelatedEntry("ship_deploy")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 培养舱
        registry.register(TutorialEntry.builder()
            .id("ship_cultivate")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.cultivate.title")
            .sortOrder(2)
            .addContent("tutorial.ship.cultivate.content.1")
            .addContent("tutorial.ship.cultivate.content.2")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 干员进驻与状态变化
        registry.register(TutorialEntry.builder()
            .id("ship_deploy")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.deploy.title")
            .sortOrder(3)
            .addContent("tutorial.ship.deploy.content.1")
            .addContent("tutorial.ship.deploy.content.2")
            .addContent("tutorial.ship.deploy.content.3")
            .addRelatedEntry("ship_manufacture")
            .addRelatedEntry("ship_cultivate")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 干员信赖度
        registry.register(TutorialEntry.builder()
            .id("ship_trust")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.trust.title")
            .sortOrder(4)
            .addContent("tutorial.ship.trust.content.1")
            .addContent("tutorial.ship.trust.content.2")
            .addContent("tutorial.ship.trust.content.3")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 干员联络台
        registry.register(TutorialEntry.builder()
            .id("ship_contact")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.contact.title")
            .sortOrder(5)
            .addContent("tutorial.ship.contact.content.1")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 会客室
        registry.register(TutorialEntry.builder()
            .id("ship_lounge")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.lounge.title")
            .sortOrder(6)
            .addContent("tutorial.ship.lounge.content.1")
            .addContent("tutorial.ship.lounge.content.2")
            .addContent("tutorial.ship.lounge.content.3")
            .addRelatedEntry("interface_glory")
            .addRelatedEntry("ship_visit")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 线索收集
        registry.register(TutorialEntry.builder()
            .id("ship_clue")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.clue.title")
            .sortOrder(7)
            .addContent("tutorial.ship.clue.content.1")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 陈列品
        registry.register(TutorialEntry.builder()
            .id("ship_display")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.display.title")
            .sortOrder(8)
            .addContent("tutorial.ship.display.content.1")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 静滞核心
        registry.register(TutorialEntry.builder()
            .id("ship_stasis")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.stasis.title")
            .sortOrder(9)
            .addContent("tutorial.ship.stasis.content.1")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 信用获取
        registry.register(TutorialEntry.builder()
            .id("ship_credit")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.credit.title")
            .sortOrder(10)
            .addContent("tutorial.ship.credit.content.1")
            .addRelatedEntry("ship_clue")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 拜访好友
        registry.register(TutorialEntry.builder()
            .id("ship_visit")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.visit.title")
            .sortOrder(11)
            .addContent("tutorial.ship.visit.content.1")
            .addContent("tutorial.ship.visit.content.2")
            .addContent("tutorial.ship.visit.content.3")
            .addRelatedEntry("ship_lounge")
            .addRelatedEntry("construction_flex")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 待建舱室
        registry.register(TutorialEntry.builder()
            .id("ship_pending")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.pending.title")
            .sortOrder(12)
            .addContent("tutorial.ship.pending.content.1")
            .addRelatedEntry("ship_core")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
        
        // 舱室升级
        registry.register(TutorialEntry.builder()
            .id("ship_upgrade")
            .category(TutorialCategory.SHIP)
            .titleKey("tutorial.ship.upgrade.title")
            .sortOrder(13)
            .addContent("tutorial.ship.upgrade.content.1")
            .addContent("tutorial.ship.upgrade.content.2")
            .addRelatedEntry("ship_core")
            .unlockCondition(TutorialUnlockCondition.HAS_OPERATOR)
            .build());
    }
}
