package com.endshop.job.network;

import com.endshop.job.EndshopJob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = EndshopJob.MODID)
public class ModNetwork {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        
        // ===== 基础系统数据包 =====
        
        // 注册 客户端→服务端 的设置职业包
        registrar.playToServer(
                SetJobPacket.TYPE,
                SetJobPacket.CODEC,
                SetJobPacket::handle
        );
        
        // 注册 服务端→客户端 的技能数据同步包
        registrar.playToClient(
                SyncSkillDataPacket.TYPE,
                SyncSkillDataPacket.CODEC,
                SyncSkillDataPacket::handle
        );
        
        // 注册 服务端→客户端 的职业数据同步包
        registrar.playToClient(
                SyncJobPacket.TYPE,
                SyncJobPacket.CODEC,
                SyncJobPacket::handle
        );
        
        // 注册 服务端→客户端 的属性数据同步包
        registrar.playToClient(
                SyncAttributePacket.TYPE,
                SyncAttributePacket.CODEC,
                SyncAttributePacket::handle
        );
        
        // 注册 客户端→服务端 的使用技能包
        registrar.playToServer(
                UseSkillPacket.TYPE,
                UseSkillPacket.CODEC,
                UseSkillPacket::handle
        );
        
        // 注册 客户端→服务端 的装备技能包
        registrar.playToServer(
                EquipSkillPacket.TYPE,
                EquipSkillPacket.CODEC,
                EquipSkillPacket::handle
        );
        
        // 注册 服务端→客户端 的干员列表同步包
        registrar.playToClient(
                SyncOperatorListPacket.TYPE,
                SyncOperatorListPacket.CODEC,
                SyncOperatorListPacket::handle
        );
        
        // 注册 客户端→服务端 的召唤干员包
        registrar.playToServer(
                SummonOperatorPacket.TYPE,
                SummonOperatorPacket.CODEC,
                SummonOperatorPacket::handle
        );
        
        // 注册 客户端→服务端 的干员退场包
        registrar.playToServer(
                DismissOperatorPacket.TYPE,
                DismissOperatorPacket.CODEC,
                DismissOperatorPacket::handle
        );
        
        // 注册 客户端→服务端 的干员控制包
        registrar.playToServer(
                OperatorControlPayload.TYPE,
                OperatorControlPayload.CODEC,
                OperatorControlPayload::handle
        );
        
        // 注册 服务端→客户端 的符文槽同步包
        registrar.playToClient(
                RuneSocketSyncPayload.TYPE,
                RuneSocketSyncPayload.STREAM_CODEC,
                RuneSocketSyncPayload::handle
        );
        
        // ===== 无人机与精英化系统 =====
        
        // 注册召唤无人机数据包（客户端 -> 服务端）
        registrar.playToServer(
            SummonDronePayload.TYPE,
            SummonDronePayload.CODEC,
            SummonDronePayload::handle
        );
        
        // 注册射击指令数据包（客户端 -> 服务端）
        registrar.playToServer(
            DroneShootPayload.TYPE,
            DroneShootPayload.CODEC,
            DroneShootPayload::handle
        );

        // 注册精英化请求包（客户端 -> 服务端）
        registrar.playToServer(
            EliteOperatorPayload.TYPE,
            EliteOperatorPayload.CODEC,
            EliteOperatorPayload::handle
        );

        // 注册抽卡请求包（客户端 -> 服务端）
        registrar.playToServer(
            GachaPullPayload.TYPE,
            GachaPullPayload.CODEC,
            GachaPullPayload::handle
        );

        // 注册符文镶嵌/提取包（客户端 -> 服务端）
        registrar.playToServer(
            RuneSocketPayload.TYPE,
            RuneSocketPayload.CODEC,
            RuneSocketPayload::handle
        );

        // 注册宝石镶嵌/提取包（客户端 -> 服务端）
        registrar.playToServer(
            GemSocketPayload.TYPE,
            GemSocketPayload.CODEC,
            GemSocketPayload::handle
        );

        // 注册天赋树点击包（客户端 -> 服务端）
        registrar.playToServer(
            TalentTreeClickPayload.TYPE,
            TalentTreeClickPayload.CODEC,
            TalentTreeClickPayload::handle
        );
        
        // 注册天赋数据同步包（服务端 -> 客户端）
        registrar.playToClient(
            TalentSyncPayload.TYPE,
            TalentSyncPayload.STREAM_CODEC,
            TalentSyncPayload::handle
        );

        // ===== 战斗系统数据包 =====
        
        // 注册战术能量同步包（服务端 -> 客户端）
        registrar.playToClient(
            TacticalEnergySyncPacket.TYPE,
            TacticalEnergySyncPacket.CODEC,
            TacticalEnergySyncPacket.handle
        );
        
        // 注册连击攻击包（客户端 -> 服务端）
        registrar.playToServer(
            ComboAttackPacket.TYPE,
            ComboAttackPacket.CODEC,
            ComboAttackPacket.HANDLE
        );
        
        // 注册闪避包（客户端 -> 服务端）
        registrar.playToServer(
            DodgePacket.TYPE,
            DodgePacket.CODEC,
            DodgePacket.handle
        );
        
        // 注册切换队员包（客户端 -> 服务端）
        registrar.playToServer(
            SwitchMemberPacket.TYPE,
            SwitchMemberPacket.CODEC,
            SwitchMemberPacket.handle
        );
        
        // 注册连携攻击包（客户端 -> 服务端）
        registrar.playToServer(
            ChainAttackPacket.TYPE,
            ChainAttackPacket.CODEC,
            ChainAttackPacket.handle
        );
        
        // 注册重击包（客户端 -> 服务端）
        registrar.playToServer(
            HeavyAttackPacket.TYPE,
            HeavyAttackPacket.CODEC,
            HeavyAttackPacket.handle
        );

        registrar.playToServer(
            RangedAttackPacket.TYPE,
            RangedAttackPacket.CODEC,
            RangedAttackPacket.HANDLE
        );
        
        // 注册弹反包（客户端 -> 服务端）
        registrar.playToServer(
            ParryPacket.TYPE,
            ParryPacket.CODEC,
            ParryPacket.handle
        );
        
        // 注册反击包（客户端 -> 服务端）
        registrar.playToServer(
            CounterAttackPacket.TYPE,
            CounterAttackPacket.CODEC,
            CounterAttackPacket.handle
        );
        
        // 注册终结技激活包（客户端 -> 服务端）
        registrar.playToServer(
            UltimateActivatePacket.TYPE,
            UltimateActivatePacket.CODEC,
            UltimateActivatePacket.handle
        );
        
        // 注册视角切换包（服务端 -> 客户端）
        registrar.playToClient(
            CameraSwitchPacket.TYPE,
            CameraSwitchPacket.CODEC,
            CameraSwitchPacket.handle
        );

        // 注册干员视角切换包（客户端 -> 服务端）
        registrar.playToServer(
            OperatorViewTogglePacket.TYPE,
            OperatorViewTogglePacket.CODEC,
            OperatorViewTogglePacket.HANDLE
        );

        // 注册干员接管状态同步包（服务端 -> 客户端）
        registrar.playToClient(
            OperatorControlSyncPacket.TYPE,
            OperatorControlSyncPacket.CODEC,
            OperatorControlSyncPacket.HANDLE
        );

        registrar.playToClient(
            TianliHezhenSyncPacket.TYPE,
            TianliHezhenSyncPacket.CODEC,
            TianliHezhenSyncPacket.HANDLE
        );

        registrar.playToServer(
            OperatorControlInputPacket.TYPE,
            OperatorControlInputPacket.CODEC,
            OperatorControlInputPacket.HANDLE
        );

        registrar.playToServer(
            OpenOperatorInventoryPacket.TYPE,
            OpenOperatorInventoryPacket.CODEC,
            OpenOperatorInventoryPacket.HANDLE
        );

        registrar.playToServer(
            OperatorBlockActionPacket.TYPE,
            OperatorBlockActionPacket.CODEC,
            OperatorBlockActionPacket.HANDLE
        );
        
        // ===== 新战斗系统数据包 =====
        
        // 注册命中反馈包（服务端 -> 客户端）
        registrar.playToClient(
            HitFeedbackPacket.TYPE,
            HitFeedbackPacket.CODEC,
            HitFeedbackPacket.handle
        );
        
        // 注册战斗评分同步包（服务端 -> 客户端）
        registrar.playToClient(
            CombatScoreSyncPacket.TYPE,
            CombatScoreSyncPacket.CODEC,
            CombatScoreSyncPacket.handle
        );
        
        // 注册弱点暴露包（服务端 -> 客户端）
        registrar.playToClient(
            WeakPointExposePacket.TYPE,
            WeakPointExposePacket.CODEC,
            WeakPointExposePacket.handle
        );
        
        // 注册弹反结果包（服务端 -> 客户端）
        registrar.playToClient(
            ParryResultPacket.TYPE,
            ParryResultPacket.CODEC,
            ParryResultPacket.handle
        );
        
        // 注册终结技请求包（客户端 -> 服务端）
        registrar.playToServer(
            ExecutionPacket.TYPE,
            ExecutionPacket.CODEC,
            ExecutionPacket.handle
        );
        
        // ===== 通行证系统数据包 =====
        
        // 注册打开通行证界面包（服务端 -> 客户端）
        registrar.playToClient(
            OpenBattlePassScreenPayload.TYPE,
            OpenBattlePassScreenPayload.CODEC,
            OpenBattlePassScreenPayload::handle
        );
    }
}
