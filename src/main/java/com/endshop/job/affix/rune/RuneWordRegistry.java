package com.endshop.job.affix.rune;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.endshop.job.EndshopJob;
import java.util.*;

public class RuneWordRegistry {
    private static final RuneWordRegistry INSTANCE = new RuneWordRegistry();
    
    private final Map<ResourceLocation, RuneWord> runeWords = new LinkedHashMap<>();
    private final Multimap<Item, RuneWord> runeWordsByItem = ArrayListMultimap.create();
    
    private RuneWordRegistry() {
        registerDefaultRuneWords();
    }
    
    public static RuneWordRegistry getInstance() {
        return INSTANCE;
    }
    
    private void registerDefaultRuneWords() {
        // 基础符文之语
        register(new RuneWord.Builder(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "strength_el"))
                .name("艾尔之力")
                .addRune(RuneType.EL)
                .addRune(RuneType.TIR)
                .addBonus(RuneWordBonus.damage(1, 3.0))
                .addBonus(RuneWordBonus.damage(2, 6.0))
                .color(ChatFormatting.WHITE)
                .build());
        
        register(new RuneWord.Builder(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "agility_neo"))
                .name("尼欧之速")
                .addRune(RuneType.NEO)
                .addRune(RuneType.SOL)
                .addBonus(RuneWordBonus.speed(1, 0.05))
                .addBonus(RuneWordBonus.speed(2, 0.10))
                .color(ChatFormatting.AQUA)
                .build());
        
        // 高级符文之语
        register(new RuneWord.Builder(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "guardian_eth"))
                .name("埃斯守护")
                .addRune(RuneType.ETH)
                .addRune(RuneType.KAL)
                .addRune(RuneType.RAL)
                .addBonus(RuneWordBonus.defense(1, 5.0))
                .addBonus(RuneWordBonus.defense(2, 10.0))
                .addBonus(RuneWordBonus.defense(3, 20.0))
                .color(ChatFormatting.DARK_GREEN)
                .build());
        
        register(new RuneWord.Builder(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "vitality_lum"))
                .name("卢姆生机")
                .addRune(RuneType.LUM)
                .addRune(RuneType.SOL)
                .addRune(RuneType.NEO)
                .addBonus(RuneWordBonus.health(1, 20.0))
                .addBonus(RuneWordBonus.health(2, 50.0))
                .addBonus(RuneWordBonus.health(3, 100.0))
                .color(ChatFormatting.GOLD)
                .build());
        
        // 传说符文之语
        register(new RuneWord.Builder(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "destruction_pul"))
                .name("普尔毁灭")
                .addRune(RuneType.PUL)
                .addRune(RuneType.IST)
                .addRune(RuneType.GUL)
                .addRune(RuneType.VEX)
                .addBonus(RuneWordBonus.damage(1, 15.0))
                .addBonus(RuneWordBonus.damage(2, 30.0))
                .addBonus(RuneWordBonus.crit(3, 0.10))
                .addBonus(RuneWordBonus.special(4, 
                        net.minecraft.network.chat.Component.translatable("rune.endshopattribute.bonus.life_steal", "3%")))
                .color(ChatFormatting.DARK_PURPLE)
                .build());
        
        register(new RuneWord.Builder(ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "void_chaos"))
                .name("虚空混沌")
                .addRune(RuneType.CHAO)
                .addRune(RuneType.VOID)
                .addRune(RuneType.GUL)
                .addRune(RuneType.VEX)
                .addRune(RuneType.IST)
                .addBonus(RuneWordBonus.damage(2, 50.0))
                .addBonus(RuneWordBonus.damage(3, 75.0))
                .addBonus(RuneWordBonus.crit(4, 0.15))
                .addBonus(RuneWordBonus.special(5,
                        net.minecraft.network.chat.Component.translatable("rune.endshopattribute.bonus.void_power")))
                .color(ChatFormatting.DARK_GRAY)
                .build());
    }
    
    public void register(RuneWord runeWord) {
        runeWords.put(runeWord.getId(), runeWord);
        
        // 建立物品与符文之语的映射
        for (Item item : runeWord.getApplicableItems()) {
            runeWordsByItem.put(item, runeWord);
        }
    }
    
    public RuneWord get(ResourceLocation id) {
        return runeWords.get(id);
    }
    
    public Collection<RuneWord> getAll() {
        return runeWords.values();
    }
    
    public List<RuneWord> getForItem(Item item) {
        return new ArrayList<>(runeWordsByItem.get(item));
    }
    
    /**
     * 检查已镶嵌的符文是否能激活某个符文之语
     */
    public RuneWord checkRuneWordMatch(List<RuneType> socketedRunes, ItemStack stack) {
        for (RuneWord runeWord : runeWords.values()) {
            if (!runeWord.matchesItem(stack)) {
                continue;
            }
            
            // 检查是否满足所有符文
            List<RuneType> required = runeWord.getRunes();
            if (socketedRunes.size() < required.size()) {
                continue;
            }
            
            boolean match = true;
            List<RuneType> remaining = new ArrayList<>(socketedRunes);
            for (RuneType rune : required) {
                if (!remaining.remove(rune)) {
                    match = false;
                    break;
                }
            }
            
            if (match) {
                return runeWord;
            }
        }
        return null;
    }
    
    /**
     * 获取物品可能激活的符文之语（用于提示）
     */
    public List<RuneWord> getPossibleMatches(ItemStack stack, List<RuneType> socketedRunes) {
        List<RuneWord> matches = new ArrayList<>();
        
        for (RuneWord runeWord : runeWords.values()) {
            if (!runeWord.matchesItem(stack)) {
                continue;
            }
            
            // 检查是否缺少的符文可以放入剩余槽位
            List<RuneType> remaining = new ArrayList<>(socketedRunes);
            int missingSlots = runeWord.getRunes().size() - socketedRunes.size();
            
            if (missingSlots >= 0 && missingSlots <= 3) { // 假设最多3个未镶嵌槽
                matches.add(runeWord);
            }
        }
        
        return matches;
    }
}
