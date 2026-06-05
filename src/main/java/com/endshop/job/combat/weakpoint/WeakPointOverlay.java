package com.endshop.job.combat.weakpoint;

import com.endshop.job.EndshopJob;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * 弱点 HUD 覆盖层 - 在暴露弱点的敌人头上显示弱点标记
 */
public class WeakPointOverlay implements LayeredDraw.Layer {

    // 客户端缓存的弱点暴露数据（由 WeakPointExposePacket 更新）
    private static final java.util.Map<Integer, Long> exposedEntities = new java.util.HashMap<>();
    private static final java.util.Map<Integer, Integer> exposedDurations = new java.util.HashMap<>();

    /**
     * 更新弱点暴露状态
     */
    public static void updateExposure(int entityId, boolean exposed, int duration) {
        Minecraft mc = Minecraft.getInstance();
        if (exposed) {
            exposedEntities.put(entityId, mc.level != null ? mc.level.getGameTime() : 0);
            exposedDurations.put(entityId, duration);
        } else {
            exposedEntities.remove(entityId);
            exposedDurations.remove(entityId);
        }
    }

    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.EXPERIENCE_BAR, 
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(EndshopJob.MODID, "weak_point"), 
            new WeakPointOverlay());
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;

        long gameTime = mc.level.getGameTime();

        // 清理过期条目
        exposedEntities.entrySet().removeIf(entry -> {
            int duration = exposedDurations.getOrDefault(entry.getKey(), 100);
            return gameTime - entry.getValue() > duration;
        });

        if (exposedEntities.isEmpty()) return;

        // 渲染屏幕上可见的弱点标记
        for (LivingEntity entity : mc.level.getEntitiesOfClass(LivingEntity.class, 
                mc.player.getBoundingBox().inflate(30.0))) {
            
            int entityId = entity.getId();
            if (!exposedEntities.containsKey(entityId)) continue;

            long exposeStart = exposedEntities.get(entityId);
            int duration = exposedDurations.getOrDefault(entityId, 100);
            float progress = (float)(gameTime - exposeStart) / duration;

            // 脉冲效果
            float pulse = 0.7f + 0.3f * (float)Math.sin(gameTime * 0.2);
            int alpha = (int)(255 * pulse * (1.0f - progress * 0.5f));

            // 渲染弱点标记
            double screenX = entity.getX() - mc.cameraEntity.getX();
            double screenY = entity.getY() + entity.getBbHeight() + 0.3 - mc.cameraEntity.getEyeY();
            double screenZ = entity.getZ() - mc.cameraEntity.getZ();

            // 只在面向玩家时显示
            float yaw = mc.cameraEntity.getYRot();
            float pitch = mc.cameraEntity.getXRot();
            double cosYaw = Math.cos(Math.toRadians(yaw + 90));
            double sinYaw = Math.sin(Math.toRadians(yaw + 90));
            double cosPitch = Math.cos(Math.toRadians(pitch));
            double sinPitch = Math.sin(Math.toRadians(pitch));

            double projectedX = screenX * cosYaw + screenZ * sinYaw;
            double projectedY = screenY * cosPitch - (screenX * sinYaw * sinPitch + screenZ * cosYaw * sinPitch);
            double projectedZ = screenX * (-sinYaw) * cosPitch + screenZ * cosYaw * cosPitch + screenY * sinPitch;

            if (projectedZ > 0 && projectedX > -1 && projectedX < 1) {
                int windowWidth = mc.getWindow().getGuiScaledWidth();
                int windowHeight = mc.getWindow().getGuiScaledHeight();
                int sx = (int)((windowWidth / 2.0 + projectedX * windowWidth * 0.5));
                int sy = (int)((windowHeight / 2.0 - projectedY * windowHeight * 0.5));

                // 弱点图标（菱形）
                int color = 0xFF3333 | ((alpha & 0xFF) << 24);
                renderDiamondIcon(graphics, sx, sy, color);

                // "WEAK POINT" 文字
                if (progress < 0.3f) {
                    String text = "WEAK POINT";
                    graphics.drawCenteredString(mc.font, text, sx, sy - 14, 
                        0xFF5555 | ((int)(alpha * 0.8) << 24));
                }
            }
        }
    }

    private void renderDiamondIcon(GuiGraphics graphics, int cx, int cy, int color) {
        int size = 6;
        // 简单的菱形用 fill 实现
        for (int dy = -size; dy <= size; dy++) {
            int width = size - Math.abs(dy);
            graphics.fill(cx - width, cy + dy, cx + width + 1, cy + dy + 1, color);
        }
    }
}
