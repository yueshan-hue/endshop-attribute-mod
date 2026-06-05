package com.endshop.job.item.weapon;

import com.endshop.job.EndshopJob;
import com.endshop.job.affix.AttributeAffix;
import com.endshop.job.attribute.ModAttributes;
import com.endshop.job.client.gui.rune.RuneSocketMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;

import java.util.*;

/**
 * 武器物品类 - 支持符文镶嵌槽、主词条和副词条
 */
public class WeaponItem extends Item {

    private final WeaponType weaponType;
    private final int baseAttack;
    private final int socketCount;
    private final float attackSpeed;
    private final List<PrimaryAffix> primaryAffixes;
    private final List<AttributeAffix> affixes;

    /**
     * 基础构造函数（无词条）
     */
    public WeaponItem(Properties properties, WeaponType weaponType, int baseAttack, int socketCount, float attackSpeed) {
        this(properties, weaponType, baseAttack, socketCount, attackSpeed, Collections.emptyList(), Collections.emptyList());
    }

    /**
     * 带副词条的构造函数（兼容旧代码）
     */
    public WeaponItem(Properties properties, WeaponType weaponType, int baseAttack, int socketCount, 
                      float attackSpeed, List<AttributeAffix> affixes) {
        this(properties, weaponType, baseAttack, socketCount, attackSpeed, Collections.emptyList(), affixes);
    }

    /**
     * 带主词条和副词条的完整构造函数
     */
    public WeaponItem(Properties properties, WeaponType weaponType, int baseAttack, int socketCount,
                      float attackSpeed, List<PrimaryAffix> primaryAffixes, List<AttributeAffix> affixes) {
        super(properties.stacksTo(1).durability(500 + baseAttack * 10));
        this.weaponType = weaponType;
        this.baseAttack = baseAttack;
        this.socketCount = socketCount;
        this.attackSpeed = attackSpeed;
        this.primaryAffixes = primaryAffixes != null ? new ArrayList<>(primaryAffixes) : new ArrayList<>();
        this.affixes = affixes != null ? new ArrayList<>(affixes) : new ArrayList<>();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
        tooltipComponents.add(Component.literal(Component.translatable("item.endshopattribute.weapon.tooltip.type").getString() + weaponType.getName()));
        tooltipComponents.add(Component.literal(Component.translatable("item.endshopattribute.weapon.tooltip.attack").getString() + baseAttack));
        tooltipComponents.add(Component.literal(Component.translatable("item.endshopattribute.weapon.tooltip.speed").getString() + String.format("%.1f", attackSpeed)));

        // 显示符文槽
        List<String> socketedRunes = getSocketedRunes(stack);
        if (socketCount > 0) {
            tooltipComponents.add(Component.literal(Component.translatable("item.endshopattribute.weapon.tooltip.sockets").getString() + socketCount));
            if (socketedRunes.isEmpty()) {
                tooltipComponents.add(Component.translatable("item.endshopattribute.weapon.socket.empty"));
            } else {
                for (String rune : socketedRunes) {
                    tooltipComponents.add(Component.literal("  §7- §f" + rune));
                }
            }
        }

        // 显示武器等级
        int itemLevel = getItemLevel(stack);
        if (itemLevel > 0) {
            tooltipComponents.add(Component.literal(Component.translatable("item.endshopattribute.weapon.socket.level").getString() + ": " + itemLevel));
        }

        // 显示宝石槽信息
        tooltipComponents.addAll(com.endshop.job.item.gem.GemSocketSystem.buildSocketTooltip(stack));

        // 显示副词条
        if (!primaryAffixes.isEmpty()) {
            for (PrimaryAffix primary : primaryAffixes) {
                tooltipComponents.add(Component.literal("\u00a7b\u25c6 ").append(
                    Component.literal(primary.getDescription()).setStyle(Style.EMPTY.withColor(0x55FFFF))
                ));
            }
        }
        if (!affixes.isEmpty()) {
            for (AttributeAffix affix : affixes) {
                String affixName = getAffixDisplayName(affix);
                double value = affix.getMappedValue(affix.getMinValue());
                tooltipComponents.add(Component.literal("§a+").append(
                    Component.literal(String.format("%.1f %s", value, affixName)).setStyle(Style.EMPTY.withColor(0x55FF55))
                ));
            }
        }
    }

    /**
     * 获取武器攻击力
     */
    public int getBaseAttack() {
        return baseAttack;
    }

    /**
     * 获取攻击速度
     */
    public float getAttackSpeed() {
        return attackSpeed;
    }

    /**
     * 获取符文槽数量
     */
    public int getSocketCount() {
        return socketCount;
    }

    /**
     * 获取武器类型
     */
    public WeaponType getWeaponType() {
        return weaponType;
    }

    /**
     * 获取副词条列表
     */
    public List<AttributeAffix> getAffixes() {
        return Collections.unmodifiableList(affixes);
    }

    /**
     * 获取主词条列表
     */
    public List<PrimaryAffix> getPrimaryAffixes() {
        return Collections.unmodifiableList(primaryAffixes);
    }

    /**
     * 获取副词条显示名称
     */
    private String getAffixDisplayName(AttributeAffix affix) {
        var attr = affix.getAttributeHolder();
        if (attr.unwrapKey().equals(Attributes.ATTACK_DAMAGE.unwrapKey())) return "攻击伤害";
        if (attr.unwrapKey().equals(Attributes.ATTACK_SPEED.unwrapKey())) return "攻击速度";
        if (attr.unwrapKey().equals(Attributes.ARMOR.unwrapKey())) return "护甲";
        if (attr.unwrapKey().equals(Attributes.MOVEMENT_SPEED.unwrapKey())) return "移动速度";
        if (attr.unwrapKey().equals(Attributes.MAX_HEALTH.unwrapKey())) return "最大生命";
        if (attr.unwrapKey().equals(Attributes.ARMOR_TOUGHNESS.unwrapKey())) return "护甲韧性";
        if (attr.unwrapKey().equals(Attributes.KNOCKBACK_RESISTANCE.unwrapKey())) return "击退抗性";
        if (attr.unwrapKey().equals(Attributes.LUCK.unwrapKey())) return "幸运";
        if (attr.unwrapKey().equals(ModAttributes.CRITICAL_HIT_CHANCE.unwrapKey())) return "暴击率";
        return attr.value().getDescriptionId();
    }

    // ==================== 符文槽相关 ====================

    public static record SocketResult(boolean success, String message, String runeCode, ItemStack runeItem) {}

    /**
     * 从 NBT 读取符文代码列表
     */
    public static List<String> getSocketedRunes(ItemStack stack) {
        var tag = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, 
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (tag.isEmpty()) return new ArrayList<>();
        net.minecraft.nbt.ListTag list = tag.getList("socketed_runes", net.minecraft.nbt.Tag.TAG_STRING);
        List<String> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getString(i));
        }
        return result;
    }

    /**
     * 将符文代码列表写入 NBT
     */
    private static void setSocketedRunes(ItemStack stack, List<String> runes) {
        var customData = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, 
                net.minecraft.world.item.component.CustomData.EMPTY);
        net.minecraft.nbt.CompoundTag tag = customData.copyTag();
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (String s : runes) {
            list.add(net.minecraft.nbt.StringTag.valueOf(s));
        }
        tag.put("socketed_runes", list);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, 
                net.minecraft.world.item.component.CustomData.of(tag));
    }

    /**
     * 镶嵌符文到指定槽位
     */
    public static SocketResult socketRune(ItemStack stack, int slot, String runeCode) {
        List<String> runes = getSocketedRunes(stack);
        int maxSlots = (stack.getItem() instanceof WeaponItem wi) ? wi.getSocketCount() : 4;
        if (slot < 0 || slot >= maxSlots) {
            return new SocketResult(false, "无效的槽位", null, ItemStack.EMPTY);
        }
        while (runes.size() <= slot) {
            runes.add("");
        }
        if (!runes.get(slot).isEmpty()) {
            return new SocketResult(false, "该槽位已有符文", null, ItemStack.EMPTY);
        }
        runes.set(slot, runeCode);
        setSocketedRunes(stack, runes);
        return new SocketResult(true, "镶嵌成功", runeCode, ItemStack.EMPTY);
    }

    /**
     * 从指定槽位提取符文
     */
    public static SocketResult extractRune(ItemStack stack, int slot) {
        List<String> runes = getSocketedRunes(stack);
        if (slot < 0 || slot >= runes.size()) {
            return new SocketResult(false, "无效的槽位", null, ItemStack.EMPTY);
        }
        String runeCode = runes.get(slot);
        if (runeCode == null || runeCode.isEmpty()) {
            return new SocketResult(false, "该槽位没有符文", null, ItemStack.EMPTY);
        }
        ItemStack runeItem = com.endshop.job.item.rune.RuneItem.createRuneItem(runeCode);
        runes.set(slot, "");
        setSocketedRunes(stack, runes);
        return new SocketResult(true, "提取成功", runeCode, runeItem);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 10 + baseAttack / 2;
    }

    /**
     * 获取物品等级（基于附魔和词缀）
     */
    public int getItemLevel(ItemStack stack) {
        return baseAttack / 5 + 1;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ItemStack weapon = player.getItemInHand(hand);
            
            // 打开符文镶嵌界面
            serverPlayer.openMenu(new net.minecraft.world.MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("gui.endshopattribute.rune_socket.title");
                }
                
                @Override
                public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, Player p) {
                    return new RuneSocketMenu(id, inv);
                }
            }, buf -> {});  // 空数据包
            
            EndshopJob.LOGGER.info("[符文] 玩家 {} 打开符文镶嵌界面", player.getName().getString());
        }
        
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
