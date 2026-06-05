package com.endshop.job.combat.feedback;

import com.endshop.job.EndshopJob;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * 受击反馈Overlay - 渲染浮动伤害数字
 * 通过RegisterGuiLayersEvent注册为GUI层
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public class HitFeedbackOverlay implements LayeredDraw.Layer {
    
    // 伤害数字列表（使用线程安全的队列）
    private static final ConcurrentLinkedQueue<FloatingDamageNumber> damageNumbers = new ConcurrentLinkedQueue<>();
    
    // 屏幕震动参数
    private static float shakeIntensity = 0.0f;
    private static int shakeDuration = 0;
    private static final float MAX_SHAKE_INTENSITY = 0.5f;
    private static final int MAX_SHAKE_DURATION = 10;
    
    // 受击Overlay参数
    private static int hitOverlayTimer = 0;
    private static final int HIT_OVERLAY_DURATION = 5;
    
    /**
     * 注册为GUI层
     */
    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerBelowAll(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "hit_feedback"),
            new HitFeedbackOverlay()
        );
    }
    
    /**
     * 渲染Overlay
     */
    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        
        // 渲染伤害数字
        renderFloatingDamageNumbers(graphics, mc, deltaTracker.getGameTimeDeltaPartialTick(false));
        
        // 渲染受击红色闪烁
        renderHitOverlay(graphics, mc);
    }
    
    /**
     * 渲染浮动伤害数字
     */
    private static void renderFloatingDamageNumbers(GuiGraphics graphics, Minecraft mc, float partialTick) {
        Font font = mc.font;
        Iterator<FloatingDamageNumber> iterator = damageNumbers.iterator();
        List<FloatingDamageNumber> toRemove = new ArrayList<>();
        
        while (iterator.hasNext()) {
            FloatingDamageNumber dmg = iterator.next();
            dmg.update(partialTick);
            
            if (dmg.isExpired()) {
                toRemove.add(dmg);
                continue;
            }
            
            // 将世界坐标转换为屏幕坐标
            Vec3 cameraPos = mc.getEntityRenderDispatcher().camera.getPosition();
            double screenX = dmg.x - cameraPos.x;
            double screenY = dmg.y - cameraPos.y;
            double screenZ = dmg.z - cameraPos.z;
            
            // 简化的投影
            var window = mc.getWindow();
            int scaledWidth = window.getGuiScaledWidth();
            int scaledHeight = window.getGuiScaledHeight();
            
            // 计算屏幕位置（简化版本）
            float scale = dmg.getScale();
            int alpha = dmg.getAlpha();
            
            // 渲染伤害数字
            String text = dmg.getDisplayText();
            int color = dmg.getColor(alpha);
            
            // 计算文字大小
            float textWidth = font.width(text) * scale;
            float textHeight = 8 * scale;
            
            // 基础位置
            float baseX = scaledWidth / 2f + (float) screenX * 20;
            float baseY = scaledHeight / 2f - (float) screenY * 20 - (float) screenZ * 10;
            
            // 向上漂浮的偏移
            baseY -= dmg.getFloatOffset() * 30;
            
            // 应用缩放居中
            float drawX = baseX - textWidth / 2;
            float drawY = baseY - textHeight / 2;
            
            // 应用震动偏移
            float[] shakeOffset = getShakeOffset();
            drawX += shakeOffset[0];
            drawY += shakeOffset[1];
            
            // 绘制文字
            var poseStack = graphics.pose();
            poseStack.pushPose();
            poseStack.translate(drawX, drawY, 0);
            poseStack.scale(scale, scale, 1.0f);
            
            // 绘制阴影
            graphics.drawString(font, Component.literal(text), (int)(drawX + 1), (int)(drawY + 1), 0x00000000 | (alpha / 2 << 24), false);
            // 绘制主文字
            graphics.drawString(font, Component.literal(text), (int)drawX, (int)drawY, color | (alpha << 24), false);
            
            poseStack.popPose();
        }
        
        // 移除过期的数字
        damageNumbers.removeAll(toRemove);
    }
    
    /**
     * 渲染受击红色闪烁
     */
    private static void renderHitOverlay(GuiGraphics graphics, Minecraft mc) {
        if (hitOverlayTimer <= 0) return;
        
        var window = mc.getWindow();
        int alpha = (int) (hitOverlayTimer * 50.0);
        
        graphics.setColor(1.0f, 0.0f, 0.0f, alpha / 255.0f);
        
        // 填充全屏红色
        int red = 0x88FF0000 & 0x00FFFFFF | (alpha << 24);
        graphics.fill(0, 0, window.getGuiScaledWidth(), window.getGuiScaledHeight(), red);
        
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        
        hitOverlayTimer--;
    }
    
    /**
     * 添加伤害数字
     * @param entity 目标实体
     * @param damage 伤害值
     * @param isCrit 是否暴击
     * @param isBlocked 是否被格挡
     * @param isParried 是否被弹反
     */
    public static void addDamageNumber(LivingEntity entity, float damage, 
            boolean isCrit, boolean isBlocked, boolean isParried) {
        if (entity == null) return;
        
        FloatingDamageNumber dmg = new FloatingDamageNumber(
            entity.getX(),
            entity.getY() + entity.getBbHeight(),
            entity.getZ(),
            damage,
            isCrit,
            isBlocked,
            isParried
        );
        
        damageNumbers.add(dmg);
        EndshopJob.LOGGER.debug("[HitFeedbackOverlay] 添加伤害数字: {} ({})", damage, isCrit ? "暴击" : "普通");
    }
    
    /**
     * 添加伤害数字（简化版本）
     */
    public static void addDamageNumber(double x, double y, double z, float damage, boolean isCrit) {
        addDamageNumber(x, y, z, damage, isCrit, false);
    }
    
    /**
     * 添加伤害数字
     */
    public static void addDamageNumber(double x, double y, double z, float damage, boolean isCrit, boolean isBlocked) {
        addDamageNumber(x, y, z, damage, isCrit, isBlocked, false);
    }
    
    /**
     * 添加伤害数字（完整参数）
     */
    public static void addDamageNumber(double x, double y, double z, float damage, 
            boolean isCrit, boolean isBlocked, boolean isParried) {
        FloatingDamageNumber dmg = new FloatingDamageNumber(x, y, z, damage, isCrit, isBlocked, isParried);
        damageNumbers.add(dmg);
    }
    
    /**
     * 触发屏幕震动
     */
    public static void triggerScreenShake(float intensity) {
        shakeIntensity = Mth.clamp(intensity, 0.0f, MAX_SHAKE_INTENSITY);
        shakeDuration = MAX_SHAKE_DURATION;
    }
    
    /**
     * 触发受击红色闪烁
     */
    public static void triggerHitOverlay() {
        hitOverlayTimer = HIT_OVERLAY_DURATION;
    }
    
    /**
     * 获取震动偏移
     */
    public static float[] getShakeOffset() {
        if (shakeDuration <= 0 || shakeIntensity <= 0) {
            return new float[]{0.0f, 0.0f};
        }
        
        shakeDuration--;
        shakeIntensity *= 0.8f;
        
        float offsetX = (Minecraft.getInstance().level.random.nextFloat() - 0.5f) * 2.0f * shakeIntensity;
        float offsetY = (Minecraft.getInstance().level.random.nextFloat() - 0.5f) * 2.0f * shakeIntensity;
        
        return new float[]{offsetX, offsetY};
    }
    
    /**
     * 清空所有伤害数字
     */
    public static void clear() {
        damageNumbers.clear();
        shakeIntensity = 0.0f;
        shakeDuration = 0;
        hitOverlayTimer = 0;
    }
    
    /**
     * 浮动伤害数字
     */
    private static class FloatingDamageNumber {
        final double x, y, z;
        final float damage;
        final boolean isCrit;
        final boolean isBlocked;
        final boolean isParried;
        
        float lifeTime = 0f;
        float maxLife = 2.0f; // 2秒
        float floatSpeed = 1.0f;
        float maxFloatHeight = 1.5f;
        
        FloatingDamageNumber(double x, double y, double z, float damage, 
                boolean isCrit, boolean isBlocked, boolean isParried) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.damage = damage;
            this.isCrit = isCrit;
            this.isBlocked = isBlocked;
            this.isParried = isParried;
        }
        
        void update(float partialTick) {
            lifeTime += partialTick / 20f; // 转换为秒
        }
        
        boolean isExpired() {
            return lifeTime >= maxLife;
        }
        
        float getProgress() {
            return Math.min(lifeTime / maxLife, 1.0f);
        }
        
        float getFloatOffset() {
            // 余弦曲线向上漂浮
            float progress = getProgress();
            return Mth.sin(progress * (float) Math.PI) * maxFloatHeight;
        }
        
        float getScale() {
            float progress = getProgress();
            // 初始放大，然后缩小
            if (progress < 0.1f) {
                return 0.5f + progress * 5f; // 快速放大
            }
            return 1.0f;
        }
        
        int getAlpha() {
            float progress = getProgress();
            if (progress > 0.7f) {
                // 最后30%淡出
                return (int) ((1.0f - progress) / 0.3f * 255);
            }
            return 255;
        }
        
        String getDisplayText() {
            String prefix = "";
            if (isParried) {
                return "PARRYED";
            }
            if (isBlocked) {
                prefix = "BLOCKED ";
            }
            String damageStr = String.format("%.0f", damage);
            if (isCrit) {
                return prefix + damageStr + "!";
            }
            return prefix + damageStr;
        }
        
        int getColor(int alpha) {
            if (isParried) {
                return 0xFF4444FF | (alpha << 24); // 蓝色
            }
            if (isBlocked) {
                return 0xFF888888 | (alpha << 24); // 灰色
            }
            if (isCrit) {
                return 0xFFFFD700 | (alpha << 24); // 金色
            }
            return 0xFFFFFFFF | (alpha << 24); // 白色
        }
    }
}
