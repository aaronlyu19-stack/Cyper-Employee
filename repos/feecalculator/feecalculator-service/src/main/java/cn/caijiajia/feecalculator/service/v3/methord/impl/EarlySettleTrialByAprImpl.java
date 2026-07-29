package cn.caijiajia.feecalculator.service.v3.methord.impl;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.service.v3.methord.EarlySettleTrialService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-12-07 16:50
 */
@Service
public class EarlySettleTrialByAprImpl implements EarlySettleTrialService {

    @Override
    public void earlySettleTrial(boolean isBill, Date repayDate, OrderBo orderBo) {
        BigDecimal monthFeeRate = orderBo.getRepayTrialOrderConfigs().getHighestIrr().divide(new BigDecimal(12), 15, RoundingMode.HALF_UP);
        //提前结清的分期
        int earlySettleStage = getEarlySettleStageNo(orderBo, repayDate);
        //占用天数
        int usedDays = getUseDay(orderBo, repayDate, earlySettleStage);
        //apr挡板金额
        int maxAmount = new BigDecimal(orderBo.getPrincipal()).multiply(monthFeeRate).multiply(new BigDecimal(earlySettleStage)).setScale(0, RoundingMode.HALF_UP).intValue();
        //已到期息费
        int repayAmount = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(planInfo -> planInfo.getStageNo() < earlySettleStage)
                .mapToInt(planInfo -> {
                    int fee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.FEE).getPostValue(), 0) : 0;
                    int warrantyFee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.WARRANTY_FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE).getPostValue(), 0) : 0;
                    return fee + warrantyFee;
                })
                .sum();

        //提前结清未还本金
        int notRepayPrincipal = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(planInfo -> planInfo.getStageNo() >= earlySettleStage)
                .mapToInt(plan -> plan.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL).getPostValue())
                .sum();
        //结清当期资方利息
        int feeByDay = getFeeByCapitalIrr(orderBo, usedDays, notRepayPrincipal);

        //订单剩余息费
        int totalLeftAmount = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(planInfo -> planInfo.getStageNo() >= earlySettleStage)
                .mapToInt(planInfo -> {
                    int fee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.FEE).getPostLeftValue(), 0) : 0;
                    int warrantyFee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.WARRANTY_FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue(), 0) : 0;
                    return fee + warrantyFee;
                })
                .sum();
        //挡板-已到期与未到期息费取小
        int amount = Math.min(maxAmount - repayAmount, totalLeftAmount);
        //结清应收
        int needRepayAmount = Math.max(amount, feeByDay);

        //当前提前结清的分期
        StagePlanBo earlySettlePlan = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(stagePlanBo -> stagePlanBo.getStageNo() == earlySettleStage)
                .collect(Collectors.toList())
                .get(0);

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = earlySettlePlan.getAdjustAmountInfoBo();

        //提前结清当期剩余利息
        int earlySettlePlanLeftFee = adjustAmountInfoBo.containsKey(ComponentsEnum.FEE) ?
                ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.FEE).getPostLeftValue(), 0) : 0;
        int earlySettlePlanLeftWarrantyFee = adjustAmountInfoBo.containsKey(ComponentsEnum.WARRANTY_FEE) ?
                ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue(), 0) : 0;
        //利息
        int fee = Math.min(feeByDay, earlySettlePlanLeftFee);
        if(fee < 0){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "提前结清就算利息为负");
        }
        //保费
        int warrantyFee = Math.min(needRepayAmount - fee, earlySettlePlanLeftWarrantyFee) < 0 ? 0 : Math.min(needRepayAmount - fee, earlySettlePlanLeftWarrantyFee);

        //提前结清手续费
        int earlySettleFee = needRepayAmount - fee - warrantyFee;

        int originalEarlySettleFee = Math.min(feeByDay, adjustAmountInfoBo.containsKey(ComponentsEnum.EARLY_SETTLE_FEE) ?
                ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.EARLY_SETTLE_FEE).getPostLeftValue(), 0) : 0);

        if(originalEarlySettleFee > 0){
            earlySettleFee = 0;
        }
        //分配金额
        distributeFee(earlySettleFee, fee + warrantyFee, orderBo.getRepayStagePlanList());
        distributeFeeNotReduce(fee, orderBo.getRepayStagePlanList());
    }
}
