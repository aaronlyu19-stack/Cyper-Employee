package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.impl;

import cn.caijiajia.feecalculator.common.bo.config.PrincipalEarlySettleConfig;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.BizFlowEarlySettleTrialService;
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
 * @date 2021-02-23 11:08
 */
@Service
public class BizFlowEarlySettleTrialByTacImpl implements BizFlowEarlySettleTrialService {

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

        //计算提前结清手续费
        PrincipalEarlySettleConfig principalEarlySettleConfig = orderBo.getRepayTrialOrderConfigs().getPrincipalEarlySettleConfig();

        int tacFee = getTacFee(orderBo.getPrincipal(), earlySettleStage, principalEarlySettleConfig);

        //订单剩余息费
        int totalLeftAmount = orderBo.getOriginalStagePlanList()
                .stream()
                .mapToInt(planInfo -> {
                    int leftFee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.FEE).getPostLeftValue(), 0) : 0;
                    int leftWarrantyFee = planInfo.getAdjustAmountInfoBo().containsKey(ComponentsEnum.WARRANTY_FEE)
                            ? ObjectUtils.defaultIfNull(planInfo.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE).getPostLeftValue(), 0) : 0;
                    return leftFee + leftWarrantyFee;
                })
                .sum();

        //提前结清总应收
        int needRepayMount = Math.min(tacFee+fee+warrantyFee, totalLeftAmount);

        //提前结清手续费
        int earlySettleFee = needRepayMount - fee - warrantyFee;

        //分配金额
        distribute(orderBo.getRepayStagePlanList(), fee, warrantyFee, earlySettleFee);
    }

    public int getTacFee(int principal, int earlySettleStage, PrincipalEarlySettleConfig principalEarlySettleConfig) {
        if(principalEarlySettleConfig == null) {
            throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), "未读到本金法提前结清配置");
        }

        BigDecimal earlySettleFeeRate = null;

        for (PrincipalEarlySettleConfig.FeeRateConfig feeRateConfig : principalEarlySettleConfig.getFeeRateConfigs()) {
            if(feeRateConfig.getStartStage() <= earlySettleStage && earlySettleStage <= feeRateConfig.getEndStage()) {
                earlySettleFeeRate = feeRateConfig.getPercent();
                break;
            }
        }

        if(earlySettleFeeRate == null) {
            throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), "本金法提前结清未匹配到提前结清手续费费率规则");
        }

        //直销提前结清费
        return new BigDecimal(principal).multiply(earlySettleFeeRate)
                .divide(new BigDecimal(100), 0, RoundingMode.HALF_UP)
                .intValue();
    }
}
