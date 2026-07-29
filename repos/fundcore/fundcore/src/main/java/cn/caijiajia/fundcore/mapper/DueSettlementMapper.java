package cn.caijiajia.fundcore.mapper;

import cn.caijiajia.fundcore.bo.duesettlement.DueSettlementBo;
import cn.caijiajia.fundcore.domain.StagePlan;

import java.util.List;

/**
 * 应结查询mapper
 * @author zengxiaojie
 */
public interface DueSettlementMapper {

    /**
     * 获取待计算分期期数，存在一个订单逾期多期，需要取逾期最早期
     * @param dueSettlementBo
     * @return
     */
    List<StagePlan> getDueSettleStageNo(DueSettlementBo dueSettlementBo);

    /**
     * 获取待计算分期期数，用户切扣日后已还款
     * @param dueSettlementBo
     * @return
     */
    List<StagePlan> getDueSettleHbPayOffStageNo(DueSettlementBo dueSettlementBo);

    /**
     * 捞取数据时候，已经触发了实代偿或实回购
     * @param dueSettlementBo
     * @return
     */
    List<StagePlan> getDueSettleFundPayOffStageNo(DueSettlementBo dueSettlementBo);

    /**
     * 获取应结阶段计划
     * @return
     */
    StagePlan getDueSettlementStagePlan(DueSettlementBo dueSettlementBo);

}
