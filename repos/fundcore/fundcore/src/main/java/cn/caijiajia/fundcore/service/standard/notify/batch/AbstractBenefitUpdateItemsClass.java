package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.repay.BenefitDuePlanChangeBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public abstract class AbstractBenefitUpdateItemsClass {
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingSyncPlanService clearingSyncPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;

    /**
     * 获取应还成份变更
     * from NotifyResultBo
     *
     * @param stageOrder
     * @param repayPlanList
     */
    protected List<BenefitDuePlanChangeBo> getChangeList(List<RepayPlanStoreResult.RepayPlan> repayPlanList, StageOrder stageOrder) {

        ArrayList<BenefitDuePlanChangeBo> benefitDuePlanChangeBos = new ArrayList<>();
        for (RepayPlanStoreResult.RepayPlan repayPlan : repayPlanList) {
            BenefitDuePlanChangeBo benefitDuePlanChangeBo = new BenefitDuePlanChangeBo();
            benefitDuePlanChangeBo.setLoanNo(stageOrder.getLoanReceiptNo());
            benefitDuePlanChangeBo.setStageOrderNo(stageOrder.getStageOrderNo());
            benefitDuePlanChangeBo.setStageNo(repayPlan.getStageNo());
            benefitDuePlanChangeBo.setDueAmountItem(getAmountItem(repayPlan));
            benefitDuePlanChangeBos.add(benefitDuePlanChangeBo);
        }
        return benefitDuePlanChangeBos;
    }

    protected RepayPlanAmountItemBo getAmountItem(RepayPlanStoreResult.RepayPlan repayPlan) {
        return RepayPlanAmountItemBo.builder()
                .principal(checkOrDefault(repayPlan.getPrincipal()))
                .interest(checkOrDefault(repayPlan.getInterest()))
                .penalty(checkOrDefault(repayPlan.getDamageFee()))
                .totalAmount(checkOrDefault(repayPlan.getTotalAmount()))
                .fee(checkOrDefault(repayPlan.getFee()))
                .charge(checkOrDefault(repayPlan.getWarrantyFee()))
                .breachEarlySettle(checkOrDefault(repayPlan.getBreachEarlySettle()))
                .reduAmount(checkOrDefault(repayPlan.getReduAmount()))
                .breachOverdue(checkOrDefault(repayPlan.getOverFee()))
                .build();
    }

    /**
     * 检测是否存在还款计划
     * 不存在则同步
     *
     * @param stageOrder
     * @param stage
     */
    protected RepayPlanItemBo checkAndSyncPlan(StageOrder stageOrder, int stage) {
        RepayPlanItemBo origRepayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        if (origRepayPlan == null) {
            clearingSyncPlanService.syncPlan(ClearingSyncPlanContext.builder().stageOrder(stageOrder).build());
            return repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        }
        return origRepayPlan;
    }

    protected void updateRepayPlan(RepayPlanItemBo repayPlanItemBo, RepayPlanItemBo origRepayPlan) {
        clearingRepayRepository.updateRepayPlanByDueAdjust(repayPlanItemBo, origRepayPlan);
    }

    protected boolean checkUnChangeRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        return ClearingCompareHelper.checkIfChangeRepayPlan(currentRepayPlan, origRepayPlan, ClearingCompareHelper.COMPARE_REPAY_SUCCESS);

    }

    protected static Integer checkOrDefault(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }
}
