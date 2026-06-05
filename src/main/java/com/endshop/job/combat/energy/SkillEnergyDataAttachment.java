package com.endshop.job.combat.energy;

import com.endshop.job.EndshopJob;
import com.endshop.job.item.weapon.WeaponType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 玩家战术能量数据附件 - 使用新的战术能量系统
 */
public class SkillEnergyDataAttachment implements INBTSerializable<CompoundTag> {
    
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = 
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EndshopJob.MODID);
    
    public static final Supplier<AttachmentType<SkillEnergyDataAttachment>> SKILL_ENERGY_DATA = 
        ATTACHMENT_TYPES.register("skill_energy_data", () -> 
            AttachmentType.serializable(() -> new SkillEnergyDataAttachment())
                .build()
        );
    
    private TacticalEnergySystem tactialEnergySystem;
    
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
    
    /**
     * 获取玩家的战术能量数据
     */
    public static SkillEnergyDataAttachment get(Player player) {
        return player.getData(SKILL_ENERGY_DATA.get());
    }
    
    public SkillEnergyDataAttachment() {
        this.tactialEnergySystem = new TacticalEnergySystem();
    }
    
    /**
     * 获取战术能量系统
     */
    public TacticalEnergySystem getTacticalEnergySystem() {
        return tactialEnergySystem;
    }
    
    /**
     * 每tick更新能量恢复
     */
    public void tick() {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.tick();
        }
    }
    
    /**
     * 消耗能量释放战技
     * @return 是否成功
     */
    public boolean consumeForSkill() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.consumeForSkill();
        }
        return false;
    }
    
    /**
     * 重击命中时恢复能量
     */
    public void onHeavyAttackHit() {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.onHeavyAttackHit();
        }
    }
    
    /**
     * 完美闪避时恢复能量
     */
    public void onPerfectDodge() {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.onPerfectDodge();
        }
    }
    
    /**
     * 获取当前能量值（0-3）
     */
    public float getCurrentEnergy() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.getCurrentEnergy();
        }
        return 0;
    }
    
    /**
     * 获取当前能量格数（0-3）
     */
    public int getEnergyBars() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.getEnergyBars();
        }
        return 0;
    }
    
    /**
     * 获取能量百分比
     */
    public float getEnergyPercent() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.getEnergyPercent();
        }
        return 0;
    }
    
    /**
     * 检查是否可以释放战技
     */
    public boolean canUseSkill() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.canUseSkill();
        }
        return false;
    }

    // ===== 新增委托方法 =====

    /**
     * 战技执行命中时恢复0.5格能量
     */
    public void onExecutionHit() {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.restoreSkillEnergy(0.5f);
        }
    }

    /**
     * 弹反成功时恢复0.5格能量
     */
    public void onParrySuccess() {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.restoreSkillEnergy(0.5f);
        }
    }

    /**
     * 弱点击中时恢复0.3格能量
     */
    public void onWeakPointHit() {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.restoreSkillEnergy(0.3f);
        }
    }

    /**
     * 获取当前武器类型的能量恢复倍率
     */
    public float getRegenMultiplier(WeaponType weaponType) {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.setWeaponType(weaponType);
            return tactialEnergySystem.getRegenMultiplier();
        }
        return 1.0f;
    }

    /**
     * 设置武器类型（影响能量恢复速率）
     */
    public void setWeaponType(WeaponType type) {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.setWeaponType(type);
        }
    }

    /**
     * 增加终极能量
     */
    public void addUltimateEnergy(float amount) {
        if (tactialEnergySystem != null) {
            tactialEnergySystem.addUltimateEnergy(amount);
        }
    }

    /**
     * 获取终极能量值
     */
    public float getUltimateEnergy() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.getUltimateEnergy();
        }
        return 0;
    }

    /**
     * 获取终极能量百分比
     */
    public float getUltimateEnergyPercent() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.getUltimateEnergyPercent();
        }
        return 0;
    }

    /**
     * 检查终极能量是否已满
     */
    public boolean isUltimateReady() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.isUltimateReady();
        }
        return false;
    }

    /**
     * 消耗终结能量释放大招（不扣技力）
     */
    public boolean consumeUltimateEnergy() {
        if (tactialEnergySystem != null) {
            return tactialEnergySystem.consumeUltimateEnergy();
        }
        return false;
    }
    
    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (tactialEnergySystem != null) {
            tag.put("tacticalEnergy", tactialEnergySystem.saveToNBT());
        }
        return tag;
    }
    
    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains("tacticalEnergy")) {
            this.tactialEnergySystem = new TacticalEnergySystem();
            this.tactialEnergySystem.loadFromNBT(tag.getCompound("tacticalEnergy"));
        }
    }
}
