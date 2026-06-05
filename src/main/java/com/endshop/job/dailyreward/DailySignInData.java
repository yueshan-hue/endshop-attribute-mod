package com.endshop.job.dailyreward;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 每日签到数据
 * 存储玩家签到进度、连续签到天数、奖励领取状态等
 */
public class DailySignInData implements INBTSerializable<CompoundTag> {
    
    private UUID playerId;
    private int consecutiveDays;        // 连续签到天数
    private int totalSignInDays;        // 累计签到天数
    private String lastSignInDate;      // 上次签到日期 (YYYY-MM-DD)
    private List<Boolean> claimedRewards; // 本月已领取奖励标记(31天)
    private int currentMonth;           // 当前月份
    private int currentYear;            // 当前年份
    private int streakBonus;            // 连续签到额外奖励等级
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public DailySignInData(UUID playerId) {
        this.playerId = playerId;
        this.consecutiveDays = 0;
        this.totalSignInDays = 0;
        this.lastSignInDate = "";
        this.claimedRewards = new ArrayList<>(31);
        for (int i = 0; i < 31; i++) {
            claimedRewards.add(false);
        }
        LocalDate now = LocalDate.now();
        this.currentMonth = now.getMonthValue();
        this.currentYear = now.getYear();
        this.streakBonus = 0;
    }
    
    /**
     * 检查今天是否可以签到
     */
    public boolean canSignInToday() {
        String today = LocalDate.now().format(DATE_FORMATTER);
        return !lastSignInDate.equals(today);
    }
    
    /**
     * 执行签到
     * @return 签到奖励等级 (1-7, 7为额外奖励)
     */
    public int signIn() {
        if (!canSignInToday()) {
            return 0; // 今天已签到
        }
        
        LocalDate today = LocalDate.now();
        String todayStr = today.format(DATE_FORMATTER);
        
        // 检查是否连续签到
        if (!lastSignInDate.isEmpty()) {
            LocalDate lastDate = LocalDate.parse(lastSignInDate, DATE_FORMATTER);
            long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(lastDate, today);
            
            if (daysBetween == 1) {
                // 连续签到
                consecutiveDays++;
            } else if (daysBetween > 1) {
                // 断签,重置连续天数
                consecutiveDays = 1;
            }
        } else {
            // 首次签到
            consecutiveDays = 1;
        }
        
        lastSignInDate = todayStr;
        totalSignInDays++;
        
        // 检查月份是否变更
        if (today.getMonthValue() != currentMonth || today.getYear() != currentYear) {
            // 新月重置已领取奖励
            claimedRewards.clear();
            for (int i = 0; i < 31; i++) {
                claimedRewards.add(false);
            }
            currentMonth = today.getMonthValue();
            currentYear = today.getYear();
        }
        
        // 标记今天已领取
        int dayOfMonth = today.getDayOfMonth();
        if (dayOfMonth <= 31) {
            claimedRewards.set(dayOfMonth - 1, true);
        }
        
        // 计算连续签到奖励等级
        // 每7天一个周期,连续签到可获得额外奖励
        streakBonus = consecutiveDays / 7;
        
        // 返回今日奖励等级 (1-7循环,第7天有额外奖励)
        return Math.min(7, consecutiveDays % 7 == 0 ? 7 : consecutiveDays % 7);
    }
    
    /**
     * 获取今日奖励等级
     */
    public int getTodayRewardLevel() {
        if (!canSignInToday()) {
            return 0;
        }
        
        int nextConsecutive = consecutiveDays + 1;
        return Math.min(7, nextConsecutive % 7 == 0 ? 7 : nextConsecutive % 7);
    }
    
    /**
     * 检查指定日期的奖励是否已领取
     */
    public boolean isRewardClaimed(int day) {
        if (day < 1 || day > 31) {
            return false;
        }
        return claimedRewards.get(day - 1);
    }
    
    /**
     * 获取连续签到天数
     */
    public int getConsecutiveDays() {
        return consecutiveDays;
    }
    
    /**
     * 获取累计签到天数
     */
    public int getTotalSignInDays() {
        return totalSignInDays;
    }
    
    /**
     * 获取连续签到额外奖励等级
     */
    public int getStreakBonus() {
        return streakBonus;
    }
    
    /**
     * 获取距离下次连续奖励还差几天
     */
    public int getDaysUntilNextStreakReward() {
        int daysInCurrentStreak = consecutiveDays % 7;
        return 7 - daysInCurrentStreak;
    }
    
    @Override
    public CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putString("playerId", playerId.toString());
        tag.putInt("consecutiveDays", consecutiveDays);
        tag.putInt("totalSignInDays", totalSignInDays);
        tag.putString("lastSignInDate", lastSignInDate);
        tag.putInt("currentMonth", currentMonth);
        tag.putInt("currentYear", currentYear);
        tag.putInt("streakBonus", streakBonus);
        
        // 保存已领取奖励
        ListTag claimedList = new ListTag();
        for (boolean claimed : claimedRewards) {
            claimedList.add(net.minecraft.nbt.ByteTag.valueOf(claimed));
        }
        tag.put("claimedRewards", claimedList);
        
        return tag;
    }
    
    @Override
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, CompoundTag tag) {
        this.consecutiveDays = tag.getInt("consecutiveDays");
        this.totalSignInDays = tag.getInt("totalSignInDays");
        this.lastSignInDate = tag.getString("lastSignInDate");
        this.currentMonth = tag.getInt("currentMonth");
        this.currentYear = tag.getInt("currentYear");
        this.streakBonus = tag.getInt("streakBonus");
        
        // 加载已领取奖励
        this.claimedRewards.clear();
        ListTag claimedList = tag.getList("claimedRewards", Tag.TAG_BYTE);
        for (int i = 0; i < claimedList.size() && i < 31; i++) {
            claimedRewards.add(claimedList.getInt(i) != 0);
        }
        // 填充剩余天数
        while (claimedRewards.size() < 31) {
            claimedRewards.add(false);
        }
    }
    
    public UUID getPlayerId() {
        return playerId;
    }
}
