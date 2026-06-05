package com.endshop.job.affix.rune;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.endshop.job.EndshopJob;
import java.util.*;

public class RuneWord {
    private final ResourceLocation id;
    private final String name;
    private final List<RuneType> runes;
    private final List<RuneWordBonus> bonuses;
    private final Set<Item> applicableItems;
    private final ChatFormatting color;
    
    public RuneWord(ResourceLocation id, String name, List<RuneType> runes, 
                    List<RuneWordBonus> bonuses, Set<Item> applicableItems, ChatFormatting color) {
        this.id = id;
        this.name = name;
        this.runes = runes;
        this.bonuses = bonuses;
        this.applicableItems = applicableItems;
        this.color = color;
    }
    
    public ResourceLocation getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public List<RuneType> getRunes() {
        return runes;
    }
    
    public List<RuneWordBonus> getBonuses() {
        return bonuses;
    }
    
    public Set<Item> getApplicableItems() {
        return applicableItems;
    }
    
    public ChatFormatting getColor() {
        return color;
    }
    
    public int getRuneCount() {
        return runes.size();
    }
    
    public Component getDisplayName() {
        return Component.literal(name)
                .withStyle(Style.EMPTY.withColor(color).withBold(true));
    }
    
    public String getRuneSequence() {
        StringBuilder sb = new StringBuilder();
        for (RuneType rune : runes) {
            sb.append(rune.getCode().toUpperCase());
        }
        return sb.toString();
    }
    
    /**
     * 检查物品是否匹配此符文之语
     */
    public boolean matchesItem(ItemStack stack) {
        if (applicableItems.isEmpty()) {
            return true; // 无限制
        }
        return applicableItems.contains(stack.getItem());
    }
    
    /**
     * 获取当前已激活的奖励数量
     */
    public int getActiveBonusCount(List<RuneType> socketedRunes) {
        int matchedCount = 0;
        for (RuneType required : runes) {
            if (socketedRunes.contains(required)) {
                matchedCount++;
            }
        }
        return Math.min(matchedCount, bonuses.size());
    }
    
    /**
     * 获取当前已激活的奖励
     */
    public List<RuneWordBonus> getActiveBonuses(List<RuneType> socketedRunes) {
        int activeCount = getActiveBonusCount(socketedRunes);
        return bonuses.subList(0, activeCount);
    }
    
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id.toString());
        tag.putString("name", name);
        
        ListTag runeList = new ListTag();
        for (RuneType rune : runes) {
            runeList.add(StringTag.valueOf(rune.name()));
        }
        tag.put("runes", runeList);
        
        tag.putString("color", color.getName());
        return tag;
    }
    
    public static RuneWord load(CompoundTag tag) {
        ResourceLocation id = ResourceLocation.parse(tag.getString("id"));
        String name = tag.getString("name");
        
        ListTag runeList = tag.getList("runes", Tag.TAG_STRING);
        List<RuneType> runes = new ArrayList<>();
        for (int i = 0; i < runeList.size(); i++) {
            runes.add(RuneType.valueOf(runeList.getString(i)));
        }
        
        return new RuneWord(id, name, runes, new ArrayList<>(), new HashSet<>(), ChatFormatting.GOLD);
    }
    
    public static class Builder {
        private final ResourceLocation id;
        private String name = "";
        private final List<RuneType> runes = new ArrayList<>();
        private final List<RuneWordBonus> bonuses = new ArrayList<>();
        private final Set<Item> applicableItems = new HashSet<>();
        private ChatFormatting color = ChatFormatting.GOLD;
        
        public Builder(ResourceLocation id) {
            this.id = id;
        }
        
        public Builder name(String name) {
            this.name = name;
            return this;
        }
        
        public Builder addRune(RuneType rune) {
            this.runes.add(rune);
            return this;
        }
        
        public Builder addBonus(RuneWordBonus bonus) {
            this.bonuses.add(bonus);
            return this;
        }
        
        public Builder addApplicableItem(Item item) {
            this.applicableItems.add(item);
            return this;
        }
        
        public Builder color(ChatFormatting color) {
            this.color = color;
            return this;
        }
        
        public RuneWord build() {
            return new RuneWord(id, name, new ArrayList<>(runes), 
                    new ArrayList<>(bonuses), new HashSet<>(applicableItems), color);
        }
    }
}
