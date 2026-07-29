package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord;

import cn.caijiajia.feecalculator.common.constant.EarlySettleFeeRuleEnum;
import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.impl.*;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-12-07 10:34
 */
@Service
public class BizFlowEarlySettleFactory {

    @Autowired
    private BizFlowEarlySettleTrialByAprImpl earlySettleTrialByApr;

    @Autowired
    private BizFlowEarlySettleTrialByDayImpl earlySettleTrialByDay;

    @Autowired
    private BizFlowEarlySettleTrialByFullImpl earlySettleTrialByFull;

    @Autowired
    private BizFlowEarlySettleTrialByIrrImpl earlySettleTrialByIrr;

    @Autowired
    private BizFlowEarlySettleTrialByTacImpl earlySettleTrialByTac;


    private BizFlowEarlySettleTrialService getEarlySettleTrialMethord(EarlySettleFeeRuleEnum earlySettleFeeRuleEnum) {
        switch (earlySettleFeeRuleEnum) {
            case EARLY_SETTLE_BY_APR:
                return earlySettleTrialByApr;
            case EARLY_SETTLE_BY_DAY:
                return earlySettleTrialByDay;
            case EARLY_SETTLE_BY_FULL:
                return earlySettleTrialByFull;
            case EARLY_SETTLE_BY_HIGHEST_IRR:
                return earlySettleTrialByIrr;
            case EARLY_SETTLE_BY_TAC:
                return earlySettleTrialByTac;
            default:
                return earlySettleTrialByFull;
        }
    }

    @Deprecated
    public List<StagePlanInfoBo> earlySettleTrial(List<OrderInfoBo> orderBoList, Date repayDate, int repayAmount
            , boolean isBill, List<StagePlanInfoBo> repayPlanBoList) {
        orderBoList.forEach(orderBo -> orderBo.setEarlySettleType(EarlySettleTypeEnum.NOT_EARLY_SETTLE));

        List<StagePlanInfoBo> earlySettlePlan = Lists.newArrayList();

        for (OrderInfoBo order : orderBoList) {
            if (!isEarlySettleOrder(order, repayDate)) {
                continue;
            }

            OrderInfoBo orderBo = BeanCopyUtil.depthCopy(order, OrderInfoBo.class);

            BizFlowEarlySettleTrialService earlySettleTrialService = getEarlySettleTrialMethord(orderBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule());
            earlySettleTrialService.earlySettleTrial(isBill, repayDate, orderBo);

            //订单提前结清减免后待还金额
            int needRepayAmount = orderBo.getRepayStagePlanList()
                    .stream()
                    .mapToInt(planBo -> planBo.getAdjustAmountInfoBo()
                            .values()
                            .stream()
                            .mapToInt(AdjustAmountInfoBo::getPostLeftValue)
                            .sum())
                    .sum();
            //需还本息金额
            int needRepayPrincipalAndFee =orderBo.getRepayStagePlanList()
                    .stream()
                    .mapToInt(planBo -> {
                        int leftPrincipal = planBo.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL).getPostLeftValue();
                        int leftFee =  planBo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.FEE) ?
                                planBo.getAdjustAmountInfoBo().get(ComponentsEnum.FEE).getPostLeftValue() : 0;
                        return leftPrincipal + leftFee;
                    })
                    .sum();

            if(orderBo.getRepayTrialOrderConfigs().getBankEarlySettleInfo() != null) {
                orderBo.getRepayTrialOrderConfigs().setEarlySettleJudgeTypeEnum(EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE);
            }

            EarlySettleTypeEnum earlySettleType = judgeEarlySettleType(orderBo.getRepayTrialOrderConfigs().getEarlySettleJudgeTypeEnum(), repayAmount, needRepayAmount, needRepayPrincipalAndFee);
            if (earlySettleType == EarlySettleTypeEnum.NOT_EARLY_SETTLE) {
                continue;
            }

            repayAmount -= needRepayAmount;

            order.setEarlySettleType(earlySettleType);

            earlySettlePlan.addAll(orderBo.getRepayStagePlanList());
        }

        if(CollectionUtils.isEmpty(earlySettlePlan)) {
            return repayPlanBoList;
        }

        List<String> earlySettlePlanNo = earlySettlePlan.stream()
                .map(StagePlanInfoBo::getStagePlanNo)
                .collect(Collectors.toList());

        repayPlanBoList = repayPlanBoList.stream()
                .filter(plan -> !earlySettlePlanNo.contains(plan.getStagePlanNo()))
                .collect(Collectors.toList());

        earlySettlePlan.addAll(repayPlanBoList);

        return earlySettlePlan;
    }

    private EarlySettleTypeEnum judgeEarlySettleType(EarlySettleJudgeTypeEnum earlySettleJudgeType, int repayAmount, int needRepayAmount, int needRepayPrincipalAndFee) {
        if (repayAmount < needRepayPrincipalAndFee) {
            return EarlySettleTypeEnum.NOT_EARLY_SETTLE;
        }

        switch (earlySettleJudgeType) {
            case PRINCIPAL_AND_FEE:
                if(repayAmount < needRepayAmount) {
                    return EarlySettleTypeEnum.PRINCIPAL_AND_FEE_EARLY_SETTLE;
                }else {
                    return EarlySettleTypeEnum.ALL_EARLY_SETTLE;
                }
            case ALL:
                return EarlySettleTypeEnum.ALL_EARLY_SETTLE;
            default:
                return EarlySettleTypeEnum.NOT_EARLY_SETTLE;
        }
    }

    public static Boolean isEarlySettleOrder(OrderInfoBo orderBo, Date repayDate) {
        return isEarlySettleOrder(orderBo.getRepayStagePlanList(), orderBo.getOriginalStagePlanList(), orderBo.getTotalStage(), repayDate);
    }

    public static Boolean isEarlySettleOrder(List<StagePlanInfoBo> repayStagePlans, List<StagePlanInfoBo> originalStagePlanList, int totalStage, Date repayDate) {
        //原始分期按分期号从小到大排序
        originalStagePlanList.sort(Comparator.comparing(StagePlanInfoBo::getStageNo));
        //最后一期
        StagePlanInfoBo lastPlan = originalStagePlanList.get(totalStage - 1);

        if(!lastPlan.getRepaymentDate().after(repayDate)) {
            return false;
        }
        //还款的分期
        List<Integer> repayStageNos = repayStagePlans
                .stream()
                .map(StagePlanInfoBo::getStageNo)
                .collect(Collectors.toList());
        //未包含最后一期
        if (!repayStageNos.contains(lastPlan.getStageNo())) {
            return false;
        }
        List<StagePlanInfoBo> exceedRepayPlan = originalStagePlanList.stream()
                .filter(stagePlanBo -> repayStageNos.contains(stagePlanBo.getStageNo()) && stagePlanBo.getRepaymentDate().before(repayDate))
                .filter(planBo -> !isPlanPayOff(planBo.getAdjustAmountInfoBo()))
                .collect(Collectors.toList());
        //还款分期有逾期
        if (CollectionUtils.isNotEmpty(exceedRepayPlan)) {
            return false;
        }
        //有提前结清手续费的分期
        List<StagePlanInfoBo> earlySettlePlan = repayStagePlans
                .stream()
                .filter(stagePlanInfoBo -> stagePlanInfoBo.getComponentAmountMap() != null && stagePlanInfoBo.getComponentAmountMap().containsKey(ComponentsEnum.EARLY_SETTLE_FEE))
                .filter(stagePlanBo -> stagePlanBo.getComponentAmountMap().get(ComponentsEnum.EARLY_SETTLE_FEE).getAmount() > 0)
                .collect(Collectors.toList());
        return !CollectionUtils.isNotEmpty(earlySettlePlan);
    }

    /**
     * 分期是否结清判断
     * @param adjustAmountInfoBo
     * @return
     */
    private static boolean isPlanPayOff(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo) {
        for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : adjustAmountInfoBo.entrySet()) {
            AdjustAmountInfoBo amountInfoBo = entry.getValue();
            if(amountInfoBo.getPostLeftValue() > 0) {
                return false;
            }
        }
        return true;
    }

}
