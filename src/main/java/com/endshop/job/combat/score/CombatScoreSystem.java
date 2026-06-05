package com.endshop.job.combat.score;

import com.endshop.job.EndshopJob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 战斗评分系统 - 根据战斗表现实时计算评分和评级
 * 支持动态评分、衰减机制和NBT序列化
 */
public class CombatScoreSystem {
    
    // ===== 评分因子 =====
    private int score = 0;
    private int ticksSinceLastActivity = 0;
    private boolean inCombat = false;
    
    // ===== 评分事件分数 =====
    private static final int SCORE_ATTACK_HIT = 10;
    private static final int SCORE_PERFECT_DODGE = 25;
    private static final int SCORE_PARRY = 30;
    private static final int SCORE_EXECUTION = 50;
    private static final int SCORE_ELEMENTAL_REACTION = 15;
    private static final int SCORE_COMBO_STEP = 5;
    
    // ===== 衰减参数 =====
    private static final int DECAY_DELAY_TICKS = 60; // 3秒（60 ticks）
    private static final int DECAY_POINTS_PER_SECOND = 5;
    private static final int DECAY_TICKS_PER_DECAY = 20; // 1秒 = 20 ticks
    
    // ===== 评级阈值 =====
    private static final int RATING_S_THRESHOLD = 1000;
    private static final int RATING_A_THRESHOLD = 500;
    private static final int RATING_B_THRESHOLD = 200;
    private static final int RATING_C_THRESHOLD = 100;
    
    // ===== 连击相关 =====
    private int currentCombo = 0;
    private int maxCombo = 0;
    
    public CombatScoreSystem() {}
    
    /**
     * 添加评分
     * @param amount 分数
     * @param reason 加分原因
     */
    public void addScore(int amount, String reason) {
        this.score += amount;
        recordActivity();
        EndshopJob.LOGGER.debug("[战斗评分] +{} 分 ({})，当前总分: {}", amount, reason, this.score);
    }
    
    /**
     * 记录活动（重置衰减计时器）
     */
    public void recordActivity() {
        this.ticksSinceLastActivity = 0;
        if (!inCombat) {
            inCombat = true;
        }
    }
    
    /**
     * 每tick更新（处理衰减）
     */
    public void tick() {
        ticksSinceLastActivity++;
        
        // 3秒无活动后开始衰减
        if (ticksSinceLastActivity > DECAY_DELAY_TICKS && score > 0) {
            // 每秒衰减5分
            if (ticksSinceLastActivity % DECAY_TICKS_PER_DECAY == 0) {
                score = Math.max(0, score - DECAY_POINTS_PER_SECOND);
                EndshopJob.LOGGER.debug("[战斗评分] 衰减 -5 分，当前: {}", score);
            }
        }
    }
    
    /**
     * 获取当前评分
     */
    public int getScore() {
        return score;
    }
    
    /**
     * 获取评级字母
     */
    public String getRating() {
        if (score >= RATING_S_THRESHOLD) return "S";
        if (score >= RATING_A_THRESHOLD) return "A";
        if (score >= RATING_B_THRESHOLD) return "B";
        if (score >= RATING_C_THRESHOLD) return "C";
        return "D";
    }
    
    /**
     * 获取评级颜色（用于渲染）
     * @return ARGB颜色值
     */
    public int getRatingColor() {
        String rating = getRating();
        return switch (rating) {
            case "S" -> 0xFFFFD700; // 金色
            case "A" -> 0xFFFF4500; // 橙色
            case "B" -> 0xFF00FF00; // 绿色
            case "C" -> 0xFF87CEEB; // 天蓝色
            default -> 0xFF888888; // 灰色
        };
    }
    
    /**
     * 获取评级描述
     */
    public String getRatingDescription() {
        return switch (getRating()) {
            case "S" -> "完美";
            case "A" -> "优秀";
            case "B" -> "良好";
            case "C" -> "及格";
            default -> "需改进";
        };
    }
    
    // ===== 事件记录方法 =====
    
    /**
     * 记录攻击命中
     */
    public void onAttackHit() {
        addScore(SCORE_ATTACK_HIT, "ATTACK_HIT");
    }
    
    /**
     * 记录完美闪避
     */
    public void onPerfectDodge() {
        addScore(SCORE_PERFECT_DODGE, "PERFECT_DODGE");
    }
    
    /**
     * 记录弹反成功
     */
    public void onParry() {
        addScore(SCORE_PARRY, "PARRY");
    }
    
    /**
     * 记录处决
     */
    public void onExecution() {
        addScore(SCORE_EXECUTION, "EXECUTION");
    }
    
    /**
     * 记录元素反应
     */
    public void onElementalReaction() {
        addScore(SCORE_ELEMENTAL_REACTION, "ELEMENTAL_REACTION");
    }
    
    /**
     * 记录连击步数
     * @param comboStep 当前连击步数
     */
    public void onComboStep(int comboStep) {
        this.currentCombo = comboStep;
        if (comboStep > maxCombo) {
            maxCombo = comboStep;
        }
        addScore(SCORE_COMBO_STEP, "COMBO_STEP x" + comboStep);
    }
    
    /**
     * 连击中断
     */
    public void onComboBreak() {
        currentCombo = 0;
    }
    
    // ===== Getter 方法 =====
    
    public int getCurrentCombo() { return currentCombo; }
    public int getMaxCombo() { return maxCombo; }
    public boolean isInCombat() { return inCombat; }
    public int getTicksSinceLastActivity() { return ticksSinceLastActivity; }
    
    // ===== NBT序列化 =====
    
    /**
     * 保存到NBT
     */
    public CompoundTag saveToNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("score", score);
        tag.putInt("ticksSinceLastActivity", ticksSinceLastActivity);
        tag.putBoolean("inCombat", inCombat);
        tag.putInt("currentCombo", currentCombo);
        tag.putInt("maxCombo", maxCombo);
        return tag;
    }
    
    /**
     * 从NBT加载
     */
    public void loadFromNBT(CompoundTag tag) {
        score = tag.getInt("score");
        ticksSinceLastActivity = tag.getInt("ticksSinceLastActivity");
        inCombat = tag.getBoolean("inCombat");
        currentCombo = tag.getInt("currentCombo");
        maxCombo = tag.getInt("maxCombo");
    }
    
    /**
     * 重置系统
     */
    public void reset() {
        score = 0;
        ticksSinceLastActivity = 0;
        inCombat = false;
        currentCombo = 0;
        maxCombo = 0;
    }
    
    /**
     * 战斗评分结果
     */
    public static class CombatScoreResult {
        public final int score;
        public final String rating;
        public final int ratingColor;
        public final String ratingDescription;
        public final int maxCombo;
        
        public CombatScoreResult(int score, String rating, int ratingColor, String ratingDescription, int maxCombo) {
            this.score = score;
            this.rating = rating;
            this.ratingColor = ratingColor;
            this.ratingDescription = ratingDescription;
            this.maxCombo = maxCombo;
        }
        
        public Component getDisplayComponent() {
            return Component.literal(rating)
                .append(" ")
                .append(Component.literal(String.valueOf(score)).withColor(ratingColor));
        }
    }
}
