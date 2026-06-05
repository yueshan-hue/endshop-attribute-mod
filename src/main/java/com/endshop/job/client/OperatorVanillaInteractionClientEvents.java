package com.endshop.job.client;

import com.endshop.job.EndshopJob;
import com.endshop.job.entity.EndshopEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.endshop.job.network.OpenOperatorInventoryPacket;
import com.endshop.job.network.OperatorBlockActionPacket;
import com.endshop.job.network.RangedAttackPacket;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * 接管干员时的原版交互：左键近战、右键远程；潜行时左键挖方块、右键放方块/交互，E 开干员背包。
 */
@EventBusSubscriber(modid = EndshopJob.MODID, value = Dist.CLIENT)
public final class OperatorVanillaInteractionClientEvents {

    private OperatorVanillaInteractionClientEvents() {}

    @Nullable
    private static BlockPos lastDigPos;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientTickPre(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!shouldHandleVanillaInteraction(mc) || !isBlockInteractionMode(mc)) {
            clearDigState();
            return;
        }

        MultiPlayerGameMode gameMode = mc.gameMode;
        if (gameMode == null || mc.player == null) {
            return;
        }

        if (!mc.options.keyAttack.isDown()) {
            if (lastDigPos != null) {
                PacketDistributor.sendToServer(OperatorBlockActionPacket.stopDestroy());
                gameMode.stopDestroyBlock();
                lastDigPos = null;
            }
            return;
        }

        BlockHitResult blockHit = pickBlockHit(mc);
        if (blockHit.getType() == HitResult.Type.MISS
            || mc.level.getBlockState(blockHit.getBlockPos()).isAir()) {
            if (lastDigPos != null) {
                PacketDistributor.sendToServer(OperatorBlockActionPacket.abortDestroy());
                gameMode.stopDestroyBlock();
                lastDigPos = null;
            }
            return;
        }

        BlockPos pos = blockHit.getBlockPos();
        Direction direction = blockHit.getDirection();
        if (lastDigPos == null || !lastDigPos.equals(pos)) {
            if (lastDigPos != null) {
                PacketDistributor.sendToServer(OperatorBlockActionPacket.abortDestroy());
            }
            PacketDistributor.sendToServer(OperatorBlockActionPacket.startDestroy(pos, direction));
            gameMode.startDestroyBlock(pos, direction);
            lastDigPos = pos.immutable();
        } else {
            gameMode.continueDestroyBlock(pos, direction);
        }
    }

    private static void clearDigState() {
        lastDigPos = null;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (!shouldHandleVanillaInteraction(mc)) {
            return;
        }

        if (event.getKeyMapping() == mc.options.keyInventory) {
            event.setCanceled(true);
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.endshop.job.network.OpenOperatorInventoryPacket());
            return;
        }

        if (event.getKeyMapping() == mc.options.keyAttack && !isBlockInteractionMode(mc)) {
            event.setCanceled(true);
        }

        if (event.getKeyMapping() == mc.options.keyUse && ZhuangFangyiClientHelper.canUseElectricBolt(mc)
            && !isBlockInteractionMode(mc)) {
            event.setCanceled(true);
            sendRangedAttackPacket(mc);
            return;
        }
    }

    private static void sendRangedAttackPacket(Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        float yRot = mc.player.getYRot();
        float xRot = mc.player.getXRot();
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new RangedAttackPacket(yRot, xRot));
    }

    static BlockHitResult pickBlockHit(Minecraft mc) {
        Entity camera = mc.player;
        float partialTick = 1.0F;
        double reach = mc.player.blockInteractionRange();
        Vec3 eye = camera.getEyePosition(partialTick);
        Vec3 end = eye.add(camera.getViewVector(partialTick).scale(reach));
        return mc.level.clip(new ClipContext(
            eye,
            end,
            ClipContext.Block.OUTLINE,
            ClipContext.Fluid.NONE,
            camera
        ));
    }

    static HitResult pickInteractionHit(Minecraft mc) {
        Entity camera = mc.player;
        float partialTick = 1.0F;
        double blockReach = mc.player.blockInteractionRange();
        double entityReach = mc.player.entityInteractionRange();
        double reach = Math.max(blockReach, entityReach);
        Vec3 eye = camera.getEyePosition(partialTick);
        Vec3 look = camera.getViewVector(partialTick);
        Vec3 end = eye.add(look.scale(reach));

        BlockHitResult blockHit = mc.level.clip(new ClipContext(
            eye,
            end,
            ClipContext.Block.OUTLINE,
            ClipContext.Fluid.NONE,
            camera
        ));
        double blockDistSqr = blockHit.getType() == HitResult.Type.MISS
            ? Double.MAX_VALUE
            : eye.distanceToSqr(blockHit.getLocation());

        if (entityReach > 0.0D) {
            AABB searchArea = camera.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0D);
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                camera,
                eye,
                end,
                searchArea,
                candidate -> canTargetForInteraction(mc, candidate),
                entityReach * entityReach
            );
            if (entityHit != null && eye.distanceToSqr(entityHit.getLocation()) < blockDistSqr) {
                return entityHit;
            }
        }
        return blockHit;
    }

    private static boolean canTargetForInteraction(Minecraft mc, Entity candidate) {
        if (!candidate.isPickable() || candidate.isSpectator()) {
            return false;
        }
        if (candidate == mc.player) {
            return false;
        }
        if (candidate instanceof EndshopEntity endshopEntity
            && endshopEntity.getId() == OperatorControlClientState.getControlledEntityId()) {
            return false;
        }
        return true;
    }

    private static boolean targetsBreakableBlock(Minecraft mc) {
        BlockHitResult blockHit = pickBlockHit(mc);
        return blockHit.getType() != HitResult.Type.MISS
            && !mc.level.getBlockState(blockHit.getBlockPos()).isAir();
    }

    static boolean isBlockInteractionMode(Minecraft mc) {
        return mc.player != null && mc.player.isShiftKeyDown();
    }

    static boolean shouldHandleVanillaInteraction(Minecraft mc) {
        if (mc.player == null || mc.level == null || mc.screen != null) {
            return false;
        }
        if (!OperatorControlClientState.isControlling()) {
            return false;
        }
        return !(ZhuangFangyiUltimateClientState.isActive() && ZhuangFangyiUltimateClientState.canControl());
    }

    static boolean shouldRouteToVanillaInteraction(Minecraft mc, boolean attackButton) {
        if (!shouldHandleVanillaInteraction(mc) || !isBlockInteractionMode(mc)) {
            return false;
        }
        if (attackButton) {
            return targetsBreakableBlock(mc);
        }
        HitResult hit = pickInteractionHit(mc);
        if (hit instanceof BlockHitResult blockHit) {
            return !mc.level.getBlockState(blockHit.getBlockPos()).isAir();
        }
        if (hit instanceof EntityHitResult) {
            return true;
        }
        return false;
    }
}

