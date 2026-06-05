package com.endshop.job.client.gui;

import com.endshop.job.combat.enemy.PlayerAffixData;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.Map;

/**
 * 玩家词缀HUD显示
 * 在屏幕右上角显示当前装备的词缀
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = "endshopattribute")
public class PlayerAffixHUD {
    
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameMode == null || mc.player == null) return;
        
        Player player = mc.player;
        Map<String, Integer> equippedAffixes = PlayerAffixData.getEquippedAffixes(player);
        
        if (equippedAffixes.isEmpty()) return;
        
        GuiGraphics guiGraphics = event.getGuiGraphics();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int startY = 10;
        int xOffset = 10;
        
        // 渲染标题
        Component title = Component.literal("§6§l词缀装备");
        guiGraphics.drawString(mc.font, title, screenWidth - xOffset - mc.font.width(title), startY, 0xFFFFFF, true);
        
        // 渲染每个词缀
        int y = startY + 12;
        for (Map.Entry<String, Integer> entry : equippedAffixes.entrySet()) {
            String affixName = entry.getKey();
            int level = entry.getValue();
            
            String displayText = getAffixDisplayText(affixName, level);
            Component affixComponent = Component.literal(displayText);
            
            int textWidth = mc.font.width(affixComponent);
            guiGraphics.drawString(mc.font, affixComponent, 
                screenWidth - xOffset - textWidth, y, 0xFFAA00, true);
            
            y += 10;
        }
    }
    
    /**
     * 获取词缀显示文本
     */
    private static String getAffixDisplayText(String affixName, int level) {
        String displayName = switch (affixName.toUpperCase()) {
            case "BERSERKER" -> "§c狂暴";
            case "SWIFT" -> "§b迅捷";
            case "TANK" -> "§8坦克";
            case "PRECISION" -> "§a精准";
            case "VAMPIRE" -> "§4吸血";
            case "DEVASTATOR" -> "§c§l毁灭者";
            case "REGENERATION" -> "§2再生";
            case "PHANTOM" -> "§d幻影";
            case "UNDEAD" -> "§5§l不死";
            case "AGILE" -> "§e敏捷";
            case "INFERNO" -> "§6§l地狱火";
            case "STORM" -> "§9§l风暴";
            case "VOID" -> "§5§l虚空";
            case "CURSED" -> "§4§l诅咒";
            default -> "§7" + affixName;
        };
        
        String levelText = switch (level) {
            case 1 -> "§f普通";
            case 2 -> "§a优秀";
            case 3 -> "§b稀有";
            case 4 -> "§d史诗";
            case 5 -> "§6传说";
            default -> "§7" + level;
        };
        
        return displayName + " " + levelText;
    }
}
