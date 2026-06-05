package com.endshop.job.affix.set;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import com.endshop.job.EndshopJob;
import java.util.*;

public class EquipmentSet {
    private final ResourceLocation id;
    private final String name;
    private final Map<Integer, SetBonus> bonuses;
    private final Set<Item> pieces;
    private final ChatFormatting color;
    private final String icon;
    
    public EquipmentSet(ResourceLocation id, String name, Map<Integer, SetBonus> bonuses, 
                       Set<Item> pieces, ChatFormatting color, String icon) {
        this.id = id;
        this.name = name;
        this.bonuses = bonuses;
        this.pieces = pieces;
        this.color = color;
        this.icon = icon;
    }
    
    public ResourceLocation getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public Map<Integer, SetBonus> getBonuses() {
        return bonuses;
    }
    
    public Set<Item> getPieces() {
        return pieces;
    }
    
    public ChatFormatting getColor() {
        return color;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public int getPieceCount() {
        return pieces.size();
    }
    
    public Component getDisplayName() {
        return Component.literal(icon + " " + name)
                .withStyle(Style.EMPTY.withColor(color).withBold(true));
    }
    
    /**
     * 获取指定数量的套装件激活的奖励
     */
    public SetBonus getBonusForPieceCount(int count) {
        // 找到满足条件的最优奖励
        SetBonus bestBonus = null;
        int bestCount = 0;
        
        for (Map.Entry<Integer, SetBonus> entry : bonuses.entrySet()) {
            if (entry.getKey() <= count && entry.getKey() > bestCount) {
                bestBonus = entry.getValue();
                bestCount = entry.getKey();
            }
        }
        
        return bestBonus;
    }
    
    /**
     * 获取当前已激活的奖励数量
     */
    public int getActiveBonusCount(Set<Item> equippedPieces) {
        int matchedCount = 0;
        for (Item piece : pieces) {
            if (equippedPieces.contains(piece)) {
                matchedCount++;
            }
        }
        return matchedCount;
    }
    
    /**
     * 检查装备是否完整
     */
    public boolean isComplete(Set<Item> equippedPieces) {
        return equippedPieces.containsAll(pieces);
    }
    
    public static class Builder {
        private final ResourceLocation id;
        private String name = "";
        private final Map<Integer, SetBonus> bonuses = new LinkedHashMap<>();
        private final Set<Item> pieces = new HashSet<>();
        private ChatFormatting color = ChatFormatting.GOLD;
        private String icon = "";
        
        public Builder(ResourceLocation id) {
            this.id = id;
        }
        
        public Builder name(String name) {
            this.name = name;
            return this;
        }
        
        public Builder addPiece(Item item) {
            this.pieces.add(item);
            return this;
        }
        
        public Builder addBonus(int pieceCount, SetBonus bonus) {
            this.bonuses.put(pieceCount, bonus);
            return this;
        }
        
        public Builder color(ChatFormatting color) {
            this.color = color;
            return this;
        }
        
        public Builder icon(String icon) {
            this.icon = icon;
            return this;
        }
        
        public EquipmentSet build() {
            return new EquipmentSet(id, name, new LinkedHashMap<>(bonuses), 
                    new HashSet<>(pieces), color, icon);
        }
    }
}
