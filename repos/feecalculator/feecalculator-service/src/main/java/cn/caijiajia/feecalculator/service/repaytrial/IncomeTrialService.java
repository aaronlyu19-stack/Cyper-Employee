package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeDetailByDeduct;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeOrderTrial;
import cn.caijiajia.feecalculator.common.resp.repay.IncomePlanTrial;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-05-08 13:46
 */
public interface IncomeTrialService {

    /**
     * 入账试算
     * @param incomeTrialReq
     * @param originalOrderMap
     * @return
     */
    List<IncomeDetailByDeduct> incomeTrial(IncomeTrialReq incomeTrialReq, Map<String, RepayTrialOrder> originalOrderMap);


    /**
     * 获取成分金额
     */
    default Integer getComponentAmount(OrdersInfo.PlanInfo originalPlan, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case PRINCIPAL:
                return originalPlan.getPrincipal();
            case FEE:
                return originalPlan.getFee();
            case WARRANTY_FEE:
                return originalPlan.getWarrantyFee();
            case INTEREST:
                return originalPlan.getInterest();
            case LATE_FEE:
                return originalPlan.getLateFee();
            case EARLY_SETTLE_FEE:
                return originalPlan.getPrepaymentFee();
            case COMPOUND_INTEREST:
                return originalPlan.getCompoundInterest();
            case AMOUNT:
                return originalPlan.getAmount();
            default:
                return 0;
        }
    }

    /**
     * 获取成分剩余金额
     */
    default Integer getComponentLeftAmount(OrdersInfo.PlanInfo originalPlan, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case PRINCIPAL:
                return originalPlan.getLeftPrincipal();
            case FEE:
                return originalPlan.getLeftFee();
            case WARRANTY_FEE:
                return originalPlan.getLeftWarrantyFee();
            case INTEREST:
                return originalPlan.getLeftInterest();
            case LATE_FEE:
                return originalPlan.getLeftLateFee();
            case EARLY_SETTLE_FEE:
                return originalPlan.getLeftPrepaymentFee();
            case COMPOUND_INTEREST:
                return originalPlan.getLeftCompoundInterest();
            case AMOUNT:
                return originalPlan.getLeftAmount();
            default:
                return 0;
        }
    }

    /**
     * 构造分期成分变动对象
     * @param preValue
     * @param preLeftValue
     * @param postValue
     * @param postLeftValue
     * @param repayCouponDownValue
     * @param repayCouponReverseValue
     * @param reduceValue
     * @param repayValue
     * @param checkChanged
     * @return
     */
    default AdjustAmountInfoBo getAdjustAmountInfoBo(Integer preValue, Integer preLeftValue, int postValue, int postLeftValue
            , int repayCouponDownValue, int repayCouponReverseValue, int reduceValue, int repayValue, boolean checkChanged) {
        AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
        adjustAmountInfoBo.setPreValue(preValue);
        adjustAmountInfoBo.setPostValue(postValue);
        adjustAmountInfoBo.setChangeValue(postValue - preValue);

        adjustAmountInfoBo.setPreLeftValue(preLeftValue);
        adjustAmountInfoBo.setPostLeftValue(postLeftValue);
        adjustAmountInfoBo.setChangeLeftValue(postLeftValue - preLeftValue);

        adjustAmountInfoBo.setRepayCouponDownValue(repayCouponDownValue);
        adjustAmountInfoBo.setRepayCouponReverseValue(repayCouponReverseValue);

        adjustAmountInfoBo.setReduceValue(reduceValue);
        adjustAmountInfoBo.setRepayValue(repayValue);

        if(checkChanged && isComponentNotChange(adjustAmountInfoBo)) {
            return null;
        }

        return adjustAmountInfoBo;
    }

    /**
     * 成分金额未变化
     * @param adjustAmountInfoBo
     * @return
     */
    default boolean isComponentNotChange(AdjustAmountInfoBo adjustAmountInfoBo) {
        if(adjustAmountInfoBo.getChangeValue() == 0
                && adjustAmountInfoBo.getChangeLeftValue() ==0
                && adjustAmountInfoBo.getRepayCouponDownValue() == 0
                && adjustAmountInfoBo.getRepayCouponReverseValue() == 0
                && adjustAmountInfoBo.getReduceValue() == 0
                && adjustAmountInfoBo.getRepayValue() == 0){
            return true;
        }
        return false;
    }


    /**
     * 订单试算结果
     * @param repayTrialOrder
     * @param originalPlanList
     * @param incomePlanTrialList
     * @return
     */
    default IncomeOrderTrial buildIncomeOrderTrial(RepayTrialOrder repayTrialOrder, List<OrdersInfo.PlanInfo> originalPlanList, List<IncomePlanTrial> incomePlanTrialList) {
        IncomeOrderTrial incomeOrderTrial = new IncomeOrderTrial();
        incomeOrderTrial.setBillCycle(repayTrialOrder.getBillCycle());
        incomeOrderTrial.setOrderNo(repayTrialOrder.getOrderNo());
        incomeOrderTrial.setIncomePlanTrial(incomePlanTrialList);

        int amount = 0;
        int leftAmount = 0;
        int repayAmount = 0;

        for (IncomePlanTrial incomePlanTrial : incomePlanTrialList){
            amount += incomePlanTrial.getAmount();
            leftAmount += incomePlanTrial.getLeftAmount();
            repayAmount += incomePlanTrial.getRepayAmount();
        }

        List<Integer> repayPlanStages = incomePlanTrialList.stream()
                .map(IncomePlanTrial::getStageNo)
                .collect(Collectors.toList());

        List<OrdersInfo.PlanInfo> notRepayPlans = getNotExistPlanInfos(originalPlanList, repayPlanStages);

        if(CollectionUtils.isNotEmpty(notRepayPlans)){
            amount += notRepayPlans.stream().mapToInt(OrdersInfo.PlanInfo::getAmount).sum();
            leftAmount += notRepayPlans.stream().mapToInt(OrdersInfo.PlanInfo::getLeftAmount).sum();
        }

        incomeOrderTrial.setAmount(amount);
        incomeOrderTrial.setLeftAmount(leftAmount);
        incomeOrderTrial.setRepayAmount(repayAmount);
        return incomeOrderTrial;
    }

    default List<OrdersInfo.PlanInfo> getNotExistPlanInfos(List<OrdersInfo.PlanInfo> originalPlanList, List<Integer> repayPlanStages) {
        return originalPlanList.stream()
                .filter(planInfo -> !repayPlanStages.contains(planInfo.getStageNo()) && planInfo.getLeftAmount() > 0)
                .collect(Collectors.toList());
    }

}
