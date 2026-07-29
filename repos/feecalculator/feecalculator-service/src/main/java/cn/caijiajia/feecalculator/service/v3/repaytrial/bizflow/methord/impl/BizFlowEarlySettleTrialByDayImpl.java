package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.impl;

import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.BizFlowEarlySettleTrialService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-12-07 16:50
 */
@Service
public class BizFlowEarlySettleTrialByDayImpl implements BizFlowEarlySettleTrialService {

    @Override
    public void earlySettleTrial(boolean isBill, Date repayDate, OrderInfoBo orderBo) {
        int earlySettleStage = getEarlySettleStageNo(orderBo, repayDate);
        //占用天数
        int usedDays = getUseDay(orderBo, repayDate, earlySettleStage);

        int totalPrincipal = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(stagePlanBo -> stagePlanBo.getStageNo() >= earlySettleStage)
                .mapToInt(stagePlanBo -> stagePlanBo.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL).getPostValue())
                .sum();

        //对客定价按日计息应收息费
        Integer amountByDay = FunctionTools.calcFeeByDay(totalPrincipal, orderBo.getAnnualFeeRate(), usedDays);

        StagePlanInfoBo earlySettlePlan = orderBo.getOriginalStagePlanList()
                .stream()
                .filter(stagePlanBo -> stagePlanBo.getStageNo() == earlySettleStage)
                .collect(Collectors.toList())
                .get(0);

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = earlySettlePlan.getAdjustAmountInfoBo();

        //按资金成本计算应收利息
        int feeByDay = getFeeByCapitalIrr(orderBo, usedDays, totalPrincipal);

        //利息
        int fee = Math.min(feeByDay, adjustAmountInfoBo.containsKey(ComponentsEnum.FEE) ? ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.FEE).getPostLeftValue(), 0) : 0);
        //保费
        int warrantyFee = Math.min(amountByDay - feeByDay, adjustAmountInfoBo.containsKey(ComponentsEnum.WARRANTY_FEE) ? ObjectUtils.defaultIfNull(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue(), 0) : 0);

        if(warrantyFee < 0){
            warrantyFee = 0;
        }

        //分配金额
        distribute(orderBo.getRepayStagePlanList(), fee, warrantyFee, 0);

    }
}
