package cn.caijiajia.repayengine.service.route.decisionroute;

import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.util.NumberUtils;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/9/9
 */
public class DecisionRouteFactCreator {

    private DecisionRouteFactCreator() {
    }

    /**
     * 计算是否是部分还款,返回true为部分还款，非全额还款，false为非部分还款，全额还款
     * 此处部分还款的逻辑：历史上该分期进行过成功的还款，再次还款时均为部分还款
     */
    public static boolean calcPartRepayByPlanAmount(List<StagePlanItem> stagePlanItemList, boolean isEarlySettle, int repayAmount) {
        boolean partRepay = stagePlanItemList.stream().anyMatch(plan -> intValue(plan.getPlanTotalAmount()) != intValue(plan.getLeftAmount()));
        if (partRepay) {
            return true;
        }
        if (isEarlySettle) {
            return false;
        }
        int leftAmountAllPlan = stagePlanItemList.stream().mapToInt(plan -> intValue(plan.getLeftAmount())).sum();
        if (leftAmountAllPlan != repayAmount) {
            return true;
        }
        return false;
    }
    /**
     * 默认未调减，满足特定调减置为调减
     */
    public static boolean calcDownAllAmount(StageOrderWrapper.StagePlan stagePlanItem) {
        if (stagePlanItem == null) {
            return false;
        }
        if (notZero(stagePlanItem.getWorkOrderPrincipalDownAmount()) //本金调减
                || notZero(stagePlanItem.getWorkOrderFeeDownAmount()) //利息调减
                || notZero(stagePlanItem.getWorkOrderWarrantyFeeDownAmount()) //担保费调减
                || notZero(stagePlanItem.getWorkOrderInterestDownAmount()) //罚息调减
                || notZero(stagePlanItem.getWorkOrderLateFeeDownAmount()) //滞纳金调减
                || notZero(stagePlanItem.getWorkOrderEarlySettleFeeDownAmount())) { //提前结清手续费调减
            return true;
        }
        return false;
    }
    public static boolean calcDownAmountForStagePlan(StageOrderWrapper.StagePlan stagePlan) {
        if (stagePlan == null) {
            return false;
        }
        if (notZero(stagePlan.getWorkOrderFeeDownAmount())) {
            return true;
        }
        return false;
    }

    /**
     * 默认未调减，满足特定调减置为调减
     */
    public static boolean calcDownAmountForStagePlan(StagePlanItem stagePlanItem) {
        if (stagePlanItem == null) {
            return false;
        }
        if (notZero(stagePlanItem.getWorkOrderFeeDownAmount())) {
            return true;
        }
        return false;
    }
    /**
     * 默认未调减，满足特定调减置为调减
     */
    public static boolean calcDownAllAmount(StagePlanItem stagePlanItem) {
        if (stagePlanItem == null) {
            return false;
        }
        if (notZero(stagePlanItem.getWorkOrderPrincipalDownAmount()) //本金调减
                || notZero(stagePlanItem.getWorkOrderFeeDownAmount()) //利息调减
                || notZero(stagePlanItem.getWorkOrderWarrantyFeeDownAmount()) //担保费调减
                || notZero(stagePlanItem.getWorkOrderAmcFeeDownAmount()) //资产管理咨询费调减
                || notZero(stagePlanItem.getWorkOrderInterestDownAmount()) //罚息调减
                || notZero(stagePlanItem.getWorkOrderLateFeeDownAmount()) //滞纳金调减
                || notZero(stagePlanItem.getWorkOrderEarlySettleFeeDownAmount())) { //提前结清手续费调减
            return true;
        }
        return false;
    }

    private static boolean notZero(Integer amount) {
        return intValue(amount) != 0;
    }

    public static int intValue(Number value) {
        return NumberUtils.intValue(value);
    }
}
