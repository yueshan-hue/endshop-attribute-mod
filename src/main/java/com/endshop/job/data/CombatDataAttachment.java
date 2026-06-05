package com.endshop.job.data;

import com.endshop.job.EndshopJob;
import com.endshop.job.combat.ComboSystem;
import com.endshop.job.combat.ImbalanceSystem;
import com.endshop.job.combat.ArmorBreakSystem;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 战斗数据附件 - 存储实体的连击、失衡和碎甲系统
 */
public class CombatDataAttachment implements INBTSerializable<CompoundTag> {
    
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<CombatDataAttachment>> COMBAT_DATA = 
        ATTACHMENT_TYPES.register("combat_data", () -> 
            AttachmentType.serializable(() -> new CombatDataAttachment())
                .build()
        );
    
    /**
     * 注册附件类型
     */
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    private ComboSystem comboSystem;
    private ImbalanceSystem imbalanceSystem;
    private ArmorBreakSystem armorBreakSystem;
    
    // 终结技系统字段
    private float ultimateEnergy = 0.0f;           // 当前终结能量
    private static final float MAX_ULTIMATE_ENERGY = 100.0f;  // 最大终结能量
    private boolean isUltimateReady = false;          // 终结技是否就绪
    private int ultimateCooldown = 0;                 // 终结技冷却时间
    
    // 攻击取消相关字段
    private boolean isAttacking = false;           // 是否正在攻击
    private int attackTimeRemaining = 0;            // 攻击剩余时间（tick）
    private int attackTotalDuration = 10;           // 攻击总持续时间
    private boolean canCancelAttack = true;          // 是否可取消攻击
    private int rangedAttackCooldown = 0;           // 远程攻击冷却（tick）

    // 处决系统相关字段
    private int executionCooldown = 0;              // 处决冷却时间（tick）
    private static final int EXECUTION_COOLDOWN_MAX = 60; // 处决冷却3秒

    /**
     * 获取或创建实体的战斗数据附件
     */
    public static CombatDataAttachment get(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(COMBAT_DATA.get());
    }
    
    public CombatDataAttachment() {
        this.comboSystem = new ComboSystem();
        this.imbalanceSystem = new ImbalanceSystem();
        this.armorBreakSystem = new ArmorBreakSystem();
    }
    
    /**
     * 开始攻击（设置攻击状态）
     * @param duration 攻击持续时间（tick）
     */
    public void startAttack(int duration) {
        this.isAttacking = true;
        this.attackTimeRemaining = duration;
        this.attackTotalDuration = duration;
        // 前50%时间可取消，后50%不可取消
        this.canCancelAttack = true;
    }
    
    /**
     * 取消攻击（仅在可取消窗口内有效）
     * @return 是否成功取消
     */
    public boolean cancelAttack() {
        if (!isAttacking || !canCancelAttack) {
            return false;
        }
        
        isAttacking = false;
        attackTimeRemaining = 0;
        EndshopJob.LOGGER.debug("[攻击取消] 攻击已被取消");
        return true;
    }

    /**
     * 强制取消攻击（闪避/技能取消，无视取消窗口）
     * @return 是否成功取消
     */
    public boolean forceCancelAttack() {
        if (!isAttacking) {
            return false;
        }
        
        isAttacking = false;
        attackTimeRemaining = 0;
        EndshopJob.LOGGER.debug("[攻击取消] 攻击被强制取消（闪避/技能）");
        return true;
    }
    
    /**
     * 检查是否正在攻击
     */
    public boolean isAttacking() {
        return isAttacking;
    }

    /**
     * 尝试发动远程攻击（与近战攻击状态独立，避免右键被近战锁死）
     */
    public boolean tryRangedAttack(int cooldownTicks) {
        if (rangedAttackCooldown > 0) {
            return false;
        }
        rangedAttackCooldown = cooldownTicks;
        return true;
    }
    
    /**
     * 检查是否可以取消攻击
     */
    public boolean canCancelAttack() {
        return canCancelAttack && isAttacking;
    }
    
    /**
     * 获取攻击进度（0.0-1.0）
     */
    public float getAttackProgress() {
        if (!isAttacking || attackTotalDuration == 0) {
            return 0.0f;
        }
        return 1.0f - ((float) attackTimeRemaining / attackTotalDuration);
    }
    
    /**
     * Tick更新攻击状态
     */
    private void tickAttackState() {
        if (rangedAttackCooldown > 0) {
            rangedAttackCooldown--;
        }

        if (isAttacking) {
            attackTimeRemaining--;
            
            // 更新可取消状态（前50%可取消）
            if (attackTimeRemaining > attackTotalDuration * 0.5) {
                canCancelAttack = true;
            } else {
                canCancelAttack = false;
            }
            
            // 攻击结束
            if (attackTimeRemaining <= 0) {
                isAttacking = false;
                attackTimeRemaining = 0;
            }
        }
    }
    
    /**
     * 获取连击系统
     */
    public ComboSystem getComboSystem() {
        return comboSystem;
    }
    
    /**
     * 获取失衡系统
     */
    public ImbalanceSystem getImbalanceSystem() {
        return imbalanceSystem;
    }
    
    /**
     * 获取碎甲系统
     */
    public ArmorBreakSystem getArmorBreakSystem() {
        return armorBreakSystem;
    }
    
    // ==================== 终结技系统 ====================
    
    /**
     * 获取当前终结能量
     */
    public float getUltimateEnergy() {
        return ultimateEnergy;
    }
    
    /**
     * 获取最大终结能量
     */
    public float getMaxUltimateEnergy() {
        return MAX_ULTIMATE_ENERGY;
    }
    
    /**
     * 获取终结能量百分比
     */
    public float getUltimateEnergyPercent() {
        return ultimateEnergy / MAX_ULTIMATE_ENERGY;
    }
    
    /**
     * 添加终结能量（攻击/闪避/元素反应时）
     */
    public void addUltimateEnergy(float amount) {
        if (isUltimateReady || ultimateCooldown > 0) {
            return; // 终结技就绪或冷却中，不再积累能量
        }
        
        ultimateEnergy = Math.min(MAX_ULTIMATE_ENERGY, ultimateEnergy + amount);
        isUltimateReady = ultimateEnergy >= MAX_ULTIMATE_ENERGY;
        
        EndshopJob.LOGGER.debug("[终结技] 能量更新: {}/{}", ultimateEnergy, MAX_ULTIMATE_ENERGY);
    }
    
    /**
     * 攻击时积累能量
     */
    public void onAttack() {
        addUltimateEnergy(2.0f);
    }
    
    /**
     * 闪避时积累能量
     */
    public void onDodge() {
        addUltimateEnergy(5.0f);
    }
    
    /**
     * 完美闪避时积累能量
     */
    public void onPerfectDodge() {
        addUltimateEnergy(10.0f);
    }
    
    /**
     * 元素反应时积累能量
     */
    public void onElementalReaction() {
        addUltimateEnergy(10.0f);
    }
    
    /**
     * 检查终结技是否就绪
     */
    public boolean isUltimateReady() {
        return isUltimateReady;
    }
    
    /**
     * 获取终结技冷却剩余tick
     */
    public int getUltimateCooldown() {
        return ultimateCooldown;
    }
    
    /**
     * 使用终结技
     * @return 是否成功释放
     */
    public boolean useUltimate(net.minecraft.world.entity.player.Player player) {
        if (!isUltimateReady || ultimateCooldown > 0) {
            return false;
        }
        
        // 消耗所有能量
        ultimateEnergy = 0.0f;
        isUltimateReady = false;
        ultimateCooldown = 100; // 5秒冷却（20tick/秒）
        
        // 释放终结技效果
        activateUltimate(player);
        
        EndshopJob.LOGGER.info("[终结技] {} 释放了终结技！", player.getName().getString());
        
        return true;
    }
    
    /**
     * 激活终结技效果（按武器类型区分）
     */
    private void activateUltimate(net.minecraft.world.entity.player.Player player) {
        // 获取当前武器类型
        var mainHand = player.getMainHandItem();
        var weaponType = (mainHand.getItem() instanceof com.endshop.job.item.weapon.WeaponItem wi) 
            ? wi.getWeaponType() : null;

        float baseDamage = (float) player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);

        switch (weaponType) {
            case SINGLE_SWORD -> ultimateSingleSword(player, baseDamage);
            case TWO_HANDED_SWORD -> ultimateTwoHandedSword(player, baseDamage);
            case PISTOL -> ultimatePistol(player, baseDamage);
            case CASTING_UNIT -> ultimateCastingUnit(player, baseDamage);
            case POLEARM -> ultimatePolearm(player, baseDamage);
            case AXE -> ultimateAxe(player, baseDamage);
            case PICKAXE, SHOVEL, HOE -> ultimateDefault(player, baseDamage);
            case null -> ultimateDefault(player, baseDamage);
        }

        // 终结技期间短暂无敌
        player.invulnerableTime = 40; // 2秒无敌

        EndshopJob.LOGGER.info("[终结技] {} 释放了{}终结技！", 
            player.getName().getString(), 
            weaponType != null ? weaponType.getName() : "默认");
    }

    /** 单手剑：多段快速斩击（5次 × 1x 伤害） */
    private void ultimateSingleSword(net.minecraft.world.entity.player.Player player, float baseDamage) {
        float damage = baseDamage * 1.0f;
        for (net.minecraft.world.entity.LivingEntity entity : player.level().getEntitiesOfClass(
            net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(5.0))) {
            if (entity != player && !entity.isAlliedTo(player)) {
                for (int i = 0; i < 5; i++) {
                    entity.hurt(player.damageSources().playerAttack(player), damage);
                }
            }
        }
    }

    /** 双手剑：单次大范围重击（1次 5x 伤害 + 击退） */
    private void ultimateTwoHandedSword(net.minecraft.world.entity.player.Player player, float baseDamage) {
        float damage = baseDamage * 5.0f;
        for (net.minecraft.world.entity.LivingEntity entity : player.level().getEntitiesOfClass(
            net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(8.0))) {
            if (entity != player && !entity.isAlliedTo(player)) {
                entity.hurt(player.damageSources().playerAttack(player), damage);
                entity.knockback(2.0f, 
                    player.getX() - entity.getX(), player.getZ() - entity.getZ());
            }
        }
    }

    /** 手铳：弹幕射击（多次远程攻击） */
    private void ultimatePistol(net.minecraft.world.entity.player.Player player, float baseDamage) {
        float damage = baseDamage * 1.2f;
        for (net.minecraft.world.entity.LivingEntity entity : player.level().getEntitiesOfClass(
            net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(15.0))) {
            if (entity != player && !entity.isAlliedTo(player)) {
                for (int i = 0; i < 8; i++) {
                    entity.hurt(player.damageSources().playerAttack(player), damage);
                }
            }
        }
    }

    /** 施术单元：大范围元素爆发 */
    private void ultimateCastingUnit(net.minecraft.world.entity.player.Player player, float baseDamage) {
        float damage = baseDamage * 3.0f;
        for (net.minecraft.world.entity.LivingEntity entity : player.level().getEntitiesOfClass(
            net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(12.0))) {
            if (entity != player && !entity.isAlliedTo(player)) {
                entity.hurt(player.damageSources().playerAttack(player), damage);
                entity.setRemainingFireTicks(100); // 5秒燃烧 (20 ticks/秒)
            }
        }
    }

    /** 长柄武器：旋风斩（360度 + 击飞） */
    private void ultimatePolearm(net.minecraft.world.entity.player.Player player, float baseDamage) {
        float damage = baseDamage * 2.5f;
        for (net.minecraft.world.entity.LivingEntity entity : player.level().getEntitiesOfClass(
            net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(10.0))) {
            if (entity != player && !entity.isAlliedTo(player)) {
                entity.hurt(player.damageSources().playerAttack(player), damage);
                entity.knockback(3.0f,
                    entity.getX() - player.getX(), entity.getZ() - player.getZ());
            }
        }
    }

    /** 斧：狂暴连斩 */
    private void ultimateAxe(net.minecraft.world.entity.player.Player player, float baseDamage) {
        float damage = baseDamage * 2.0f;
        for (net.minecraft.world.entity.LivingEntity entity : player.level().getEntitiesOfClass(
            net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(6.0))) {
            if (entity != player && !entity.isAlliedTo(player)) {
                for (int i = 0; i < 6; i++) {
                    entity.hurt(player.damageSources().playerAttack(player), damage);
                }
                entity.knockback(1.5f,
                    player.getX() - entity.getX(), player.getZ() - entity.getZ());
            }
        }
    }

    /** 默认终结技（工具类或无武器） */
    private void ultimateDefault(net.minecraft.world.entity.player.Player player, float baseDamage) {
        float damage = baseDamage * 3.0f;
        for (net.minecraft.world.entity.LivingEntity entity : player.level().getEntitiesOfClass(
            net.minecraft.world.entity.LivingEntity.class, player.getBoundingBox().inflate(10.0))) {
            if (entity != player && !entity.isAlliedTo(player)) {
                entity.hurt(player.damageSources().playerAttack(player), damage);
            }
        }
    }
    
    /**
     * 获取当前能量槽数量（0-5，用于HUD显示）
     */
    public int getUltimateEnergyBars() {
        return (int) (getUltimateEnergyPercent() * 5.0f);
    }

    // ==================== 处决冷却系统 ====================

    /**
     * 检查处决是否在冷却中
     */
    public boolean isExecutionOnCooldown() {
        return executionCooldown > 0;
    }

    /**
     * 设置处决冷却
     */
    public void setExecutionCooldown(int ticks) {
        this.executionCooldown = Math.min(ticks, EXECUTION_COOLDOWN_MAX);
    }

    /**
     * 获取处决冷却剩余tick
     */
    public int getExecutionCooldown() {
        return executionCooldown;
    }

    /**
     * Tick更新
     */
    public void tick(net.minecraft.world.entity.LivingEntity entity) {
        int currentTick = (int) entity.level().getGameTime();
        
        // 更新攻击状态
        tickAttackState();
        
        // 更新处决冷却
        if (executionCooldown > 0) {
            executionCooldown--;
        }
        
        // 更新连击系统（仅玩家）- ComboSystem不需要tick，只在攻击时更新
        // if (entity instanceof net.minecraft.world.entity.player.Player player) {
        //     comboSystem.tick(player, currentTick);
        // }
        
        // 更新失衡系统
        imbalanceSystem.tick(entity, currentTick);
        
        // 更新碎甲系统
        armorBreakSystem.tick(entity, currentTick);
        
        // 更新终结技冷却
        if (ultimateCooldown > 0) {
            ultimateCooldown--;
            if (ultimateCooldown <= 0) {
                EndshopJob.LOGGER.debug("[终结技] 冷却结束，可以再次积累能量");
            }
        }
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.put("ComboSystem", comboSystem.saveToNBT(new CompoundTag()));
        tag.put("ImbalanceSystem", imbalanceSystem.saveToNBT(new CompoundTag()));
        tag.put("ArmorBreakSystem", armorBreakSystem.saveToNBT(new CompoundTag()));
        
        // 保存终结技数据
        CompoundTag ultimateTag = new CompoundTag();
        ultimateTag.putFloat("ultimateEnergy", ultimateEnergy);
        ultimateTag.putBoolean("isUltimateReady", isUltimateReady);
        ultimateTag.putInt("ultimateCooldown", ultimateCooldown);
        tag.put("UltimateSystem", ultimateTag);
        
        // 保存处决冷却数据
        tag.putInt("executionCooldown", executionCooldown);
        
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("ComboSystem")) {
            comboSystem.loadFromNBT(tag.getCompound("ComboSystem"));
        }
        if (tag.contains("ImbalanceSystem")) {
            imbalanceSystem.loadFromNBT(tag.getCompound("ImbalanceSystem"));
        }
        if (tag.contains("ArmorBreakSystem")) {
            armorBreakSystem.loadFromNBT(tag.getCompound("ArmorBreakSystem"));
        }
        
        // 加载终结技数据
        if (tag.contains("UltimateSystem")) {
            CompoundTag ultimateTag = tag.getCompound("UltimateSystem");
            ultimateEnergy = ultimateTag.getFloat("ultimateEnergy");
            isUltimateReady = ultimateTag.getBoolean("isUltimateReady");
            ultimateCooldown = ultimateTag.getInt("ultimateCooldown");
        }
        
        // 加载处决冷却数据
        if (tag.contains("executionCooldown")) {
            executionCooldown = tag.getInt("executionCooldown");
        }
    }
}
