package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.EarlySettleFeeRuleEnum;
import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.service.v3.methord.EarlySettleFactory;
import cn.caijiajia.feecalculator.service.v3.methord.EarlySettleTrialService;
import cn.caijiajia.feecalculator.service.v3.methord.impl.*;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.ComponentsAdjustService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-04-14.
 */
@Service
public class OrderComponentsAdjustServiceImpl implements ComponentsAdjustService {

    @Autowired
    private EarlySettleTrialByAprImpl earlySettleTrialByApr;

    @Autowired
    private EarlySettleTrialByDayImpl earlySettleTrialByDay;

    @Autowired
    private EarlySettleTrialByFullImpl earlySettleTrialByFull;

    @Autowired
    private EarlySettleTrialByIrrImpl earlySettleTrialByIrr;

    @Autowired
    private EarlySettleTrialByTacImpl earlySettleTrialByTac;

    public static final String COMPONENT_ADJUST = "componentsAdjust";


    @Override
    public String getRepayTrialType() {
        return RepayTrialTypeEnum.INNER_COMPUTE.name().concat("_").concat(COMPONENT_ADJUST);
    }

    @Override
    public OrderBo doComponentsAdjust(OrderBo orderBo, int repayAmount, Date repayDate, boolean isBill,List<String> earlySettleOrderNo) {
        orderBo.setNeedRepayAmount(0);
        if (!EarlySettleFactory.isEarlySettleOrder(orderBo, repayDate)) {
            return orderBo;
        }

        List<StagePlanBo> stagePlanBoList = orderBo.getRepayStagePlanList()
                .stream()
                .sorted(Comparator.comparing(StagePlanBo::getStageNo))
                .collect(Collectors.toList());

        orderBo.setRepayStagePlanList(stagePlanBoList);

        EarlySettleTrialService earlySettleTrialService = getEarlySettleTrialMethord(orderBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule());
        earlySettleTrialService.earlySettleTrial(isBill, repayDate, orderBo);

        //需还本息金额
        int needRepayPrincipalAndFee = orderBo.getRepayStagePlanList()
                .stream()
                .mapToInt(planBo -> {
                    int leftPrincipal = planBo.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL).getPostLeftValue();
                    int leftFee = planBo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.FEE) ?
                            planBo.getAdjustAmountInfoBo().get(ComponentsEnum.FEE).getPostLeftValue() : 0;
                    return leftPrincipal + leftFee;
                })
                .sum();

        //订单提前结清减免后待还金额
        int needRepayAmount = orderBo.getRepayStagePlanList()
                .stream()
                .mapToInt(planBo -> planBo.getAdjustAmountInfoBo()
                        .values()
                        .stream()
                        .mapToInt(AdjustAmountInfoBo::getPostLeftValue)
                        .sum())
                .sum();

        if (orderBo.getRepayTrialOrderConfigs().getBankEarlySettleInfo() != null) {
            orderBo.getRepayTrialOrderConfigs().setEarlySettleJudgeTypeEnum(EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE);
        }

        switch (orderBo.getRepayTrialOrderConfigs().getEarlySettleJudgeTypeEnum()) {
            case PRINCIPAL_AND_FEE:
                if (repayAmount < needRepayPrincipalAndFee) {
                    //不是提前结清
                    return orderBo;
                } else if (repayAmount < needRepayAmount) {
                    orderBo.setEarlySettleType(EarlySettleTypeEnum.PRINCIPAL_AND_FEE_EARLY_SETTLE);
                } else {
                    orderBo.setEarlySettleType(EarlySettleTypeEnum.ALL_EARLY_SETTLE);
                }
                break;
            case ALL:
                if (repayAmount < needRepayAmount) {
                    //不是提前结清
                    return orderBo;
                } else {
                    orderBo.setEarlySettleType(EarlySettleTypeEnum.ALL_EARLY_SETTLE);
                }
                break;
            default:
                if (repayAmount < needRepayAmount) {
                    //不是提前结清
                    return orderBo;
                }
        }
        orderBo.setNeedRepayAmount(needRepayAmount);
        earlySettleOrderNo.add(orderBo.getOrderNo());
        return orderBo;
    }

    private EarlySettleTrialService getEarlySettleTrialMethord(EarlySettleFeeRuleEnum earlySettleFeeRuleEnum) {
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
}
