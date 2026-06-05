package com.endshop.job.client.gui;

import com.endshop.job.data.EnemyDataAttachment;
import com.endshop.job.entity.EndshopEntity;
import com.endshop.job.entity.EndshopEntityTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 敌人信息HUD - 显示敌人的等级和稀有度
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = "endshopattribute")
public class EnemyInfoHUD {
    
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        
        if (mc.player == null || mc.screen != null) {
            return;
        }
        
        // 获取玩家瞄准的实体
        LivingEntity target = getTargetEntity(mc);
        
        if (target == null) {
            return;
        }
        
        // 获取敌人数据
        EnemyDataAttachment enemyData = EnemyDataAttachment.get(target);
        
        if (enemyData.getLevel() <= 1 && enemyData.getRarity() == 0) {
            return; // 未初始化的敌人不显示
        }
        
        GuiGraphics guiGraphics = event.getGuiGraphics();
        
        // 计算显示位置（屏幕顶部中央）
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int x = screenWidth / 2;
        int y = 10;
        
        // 获取敌人名称（干员优先使用中文名表）
        String entityName;
        if (target instanceof EndshopEntity) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).getPath();
            entityName = EndshopEntityTypes.getOperatorChineseName(id);
        } else {
            entityName = target.getDisplayName().getString();
        }
        String rarityColor = enemyData.getRarityColor();
        String rarityName = enemyData.getRarityName();
        int level = enemyData.getLevel();
        
        // 绘制背景
        String infoText = String.format("[%s%s§r Lv.%d] %s", 
            rarityColor, rarityName, level, entityName);
        int textWidth = mc.font.width(infoText);
        
        guiGraphics.fill(x - textWidth / 2 - 5, y - 2, 
            x + textWidth / 2 + 5, y + 12, 0x80000000);
        
        // 绘制文字
        guiGraphics.drawCenteredString(mc.font, infoText, x, y, 0xFFFFFFFF);
        y += 12;
        
        // 绘制难度指示器（如果有玩家数据）
        if (mc.player != null) {
            String difficultyText = com.endshop.job.combat.enemy.EnemyAffixDifficulty.getAdjustedDangerText(target, mc.player);
            int diffWidth = mc.font.width(difficultyText);
            guiGraphics.fill(x - diffWidth / 2 - 3, y + 1, x + diffWidth / 2 + 3, y + 11, 0x60000000);
            guiGraphics.drawCenteredString(mc.font, difficultyText, x, y + 3, 0xFFFFFFFF);
            y += 12;
        }
        
        // 绘制词缀（如果有）
        String affixText = getAffixText(target);
        if (!affixText.isEmpty()) {
            int affixWidth = mc.font.width(affixText);
            guiGraphics.fill(x - affixWidth / 2 - 5, y + 13, 
                x + affixWidth / 2 + 5, y + 23, 0x80000000);
            guiGraphics.drawCenteredString(mc.font, affixText, x, y + 15, 0xFFFFFFFF);
            y += 12;
        }
        
        // 绘制词缀组合（如果有）
        String comboText = getComboText(target);
        if (!comboText.isEmpty()) {
            int comboWidth = mc.font.width(comboText);
            guiGraphics.fill(x - comboWidth / 2 - 5, y + 13, 
                x + comboWidth / 2 + 5, y + 23, 0x90000000);
            guiGraphics.drawCenteredString(mc.font, comboText, x, y + 15, 0xFFFFD700);
            y += 12;
        }
        
        // 绘制血条（可选）
        drawHealthBar(guiGraphics, mc, target, x, y + 15);
    }
    
    /**
     * 获取玩家瞄准的实体
     */
    private static LivingEntity getTargetEntity(Minecraft mc) {
        if (mc.hitResult == null || !(mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult entityHit)) {
            return null;
        }
        
        if (entityHit.getEntity() instanceof LivingEntity livingEntity) {
            // 距离限制：最多10格
            if (mc.player.distanceTo(livingEntity) <= 10.0) {
                return livingEntity;
            }
        }
        
        return null;
    }
    
    /**
     * 绘制血条
     */
    private static void drawHealthBar(GuiGraphics guiGraphics, Minecraft mc, LivingEntity entity, int centerX, int y) {
        float health = entity.getHealth();
        float maxHealth = entity.getMaxHealth();
        
        if (maxHealth <= 0) {
            return;
        }
        
        int barWidth = 100;
        int barHeight = 6;
        int x = centerX - barWidth / 2;
        
        // 绘制背景
        guiGraphics.fill(x, y, x + barWidth, y + barHeight, 0xFF333333);
        
        // 计算血量比例
        float healthPercent = health / maxHealth;
        int filledWidth = (int) (barWidth * healthPercent);
        
        // 根据血量比例选择颜色
        int barColor;
        if (healthPercent > 0.6f) {
            barColor = 0xFF00FF00; // 绿色
        } else if (healthPercent > 0.3f) {
            barColor = 0xFFFFFF00; // 黄色
        } else {
            barColor = 0xFFFF0000; // 红色
        }
        
        // 绘制血量
        guiGraphics.fill(x, y, x + filledWidth, y + barHeight, barColor);
        
        // 绘制边框
        guiGraphics.hLine(x, x + barWidth, y, 0xFFFFFFFF);
        guiGraphics.hLine(x, x + barWidth, y + barHeight - 1, 0xFFFFFFFF);
        guiGraphics.vLine(x, y, y + barHeight - 1, 0xFFFFFFFF);
        guiGraphics.vLine(x + barWidth - 1, y, y + barHeight - 1, 0xFFFFFFFF);
        
        // 绘制血量数值
        String healthText = String.format("%.0f/%.0f", health, maxHealth);
        guiGraphics.drawCenteredString(mc.font, healthText, centerX, y - 8, 0xFFFFFFFF);
    }
    
    /**
     * 获取敌人的词缀显示文本
     */
    private static String getAffixText(LivingEntity entity) {
        EnemyDataAttachment enemyData = EnemyDataAttachment.get(entity);
        
        // 只有精英和首领才显示词缀
        if (enemyData.getRarity() == 0) {
            return "";
        }
        
        // 从敌人数据附件中获取词缀列表
        java.util.List<String> affixList = enemyData.getAffixList();
        
        if (affixList.isEmpty()) {
            return "";
        }
        
        // 拼接词缀文本
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < affixList.size(); i++) {
            String affixName = affixList.get(i);
            
            // 将大写枚举名转换为小写翻译键（如 BERSERKER -> berserker）
            String translationKey = "enemy.affix." + affixName.toLowerCase();
            String translatedName = net.minecraft.network.chat.Component.translatable(translationKey).getString();
            
            // 根据词缀名称获取颜色（使用原始大写名称匹配）
            String color = switch (affixName) {
                // 攻击类 - 红色系
                case "BERSERKER", "DEVASTATOR" -> "§c";           // 红色
                case "PRECISION", "ASSASSIN" -> "§8§l";          // 深灰粗体
                case "VAMPIRE" -> "§4";                           // 深红
                
                // 防御类 - 金色/紫色系
                case "TANK", "ARMORED" -> "§6";                  // 金色
                case "REGENERATION" -> "§2";                      // 绿色
                case "PHANTOM" -> "§d";                           // 紫色
                case "UNDEAD" -> "§5§l";                          // 紫色粗体
                
                // 速度类 - 青色/黄色系
                case "SWIFT" -> "§b";                             // 青色
                case "AGILE" -> "§e";                             // 黄色
                case "TELEPORTER" -> "§d§l";                      // 紫色粗体
                
                // 元素类 - 亮色系
                case "INFERNO" -> "§6§l";                         // 金色粗体
                case "STORM" -> "§b§l";                           // 青色粗体
                case "VOID" -> "§5§l";                            // 紫色粗体
                case "CURSED" -> "§4§l";                          // 深红粗体
                
                // 特殊类 - 混合色
                case "EXPLOSIVE" -> "§6";                         // 金色
                case "POISONOUS" -> "§5";                         // 紫色
                case "FREEZING" -> "§9";                          // 蓝色
                case "SUMMONER" -> "§e§l";                        // 黄色粗体
                case "REFLECTOR" -> "§f§l";                       // 白色粗体
                case "TIMEWARP" -> "§d§l";                        // 紫色粗体
                
                default -> "§f";                                   // 白色 - 默认
            };
            
            sb.append(color).append(translatedName);
            
            if (i < affixList.size() - 1) {
                sb.append(" §7| "); // 分隔符
            }
        }
        
        return sb.toString();
    }
    
    /**
     * 获取敌人的词缀组合显示文本
     */
    private static String getComboText(LivingEntity entity) {
        java.util.List<String> combos = com.endshop.job.combat.enemy.EnemyAffixCombo.getActiveCombos(entity);
        
        if (combos.isEmpty()) {
            return "";
        }
        
        // 拼接组合文本
        StringBuilder sb = new StringBuilder();
        sb.append("§6§l[组合] ");
        
        for (int i = 0; i < combos.size(); i++) {
            sb.append(combos.get(i));
            if (i < combos.size() - 1) {
                sb.append(" §7+ ");
            }
        }
        
        return sb.toString();
    }
}
