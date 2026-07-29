package cn.caijiajia.fundcore.service.standard.bo;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.repay.BatchDeductAmountItemBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 通知
 * 包括：批扣通知、放还款回调通知
 *
 * @author zengxiaojie
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotifyResultBo extends RepayResult {

    private String type;

    /**
     * 还款计划列表
     */
    private List<RepayPlanStoreResult.RepayPlan> repayPlanList;

    /**
     * 批扣流程插入的trans_log bizSerial
     */
    private String transLogBizSerial;

    /**
     * 组装的本次变更 还款 成分集合
     */
    List<BatchDeductAmountItemBo> batchDeductAmountItemBoList;

}
