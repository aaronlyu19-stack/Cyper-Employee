package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.constant.ErrorCodeUtil;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.RepayOutputBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.domain.bo.LogMonitorBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogUtil;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RepaySparkingValidationService {
    @Autowired
    private Configs configs;
    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * @param bizSerial
     * @param repayOutputBo
     * @param deductRepayPlan
     * @param trialDeducts
     */
    public void validateSparking(String bizSerial, RepayOutputBo repayOutputBo, Map<String, List<StagePlanInfoBo>> deductRepayPlan, List<TrialDeductBo> trialDeducts) {
        Map<String, TrialDeductBo> map = trialDeducts.stream()
                .collect(Collectors.toMap(TrialDeductBo::getBizSerial, Function.identity()));
        for (Map.Entry<String, List<StagePlanInfoBo>> entry : deductRepayPlan.entrySet()) {
            String bizKey = entry.getKey();
            validateDeduct(bizSerial, bizKey, deductRepayPlan.get(bizKey), map, repayOutputBo);
        }

    }

    public void validateDeduct(String logId, String bizKey, List<StagePlanInfoBo> planInfoBos, Map<String, TrialDeductBo> map, RepayOutputBo repayOutputBo) {
        try {
            //校验扣款单
            ErrorCodeUtil.sparkingError(map.containsKey(bizKey), ErrorCode.SPARKING_DEDUCT_ERR);

            //校验还款金额
            TrialDeductBo trialDeductBo = map.get(bizKey);
            long sum = sumTotalRepay(planInfoBos);
            ErrorCodeUtil.sparkingError(sum <= trialDeductBo.getTrialAmount(), ErrorCode.SPARKING_DEDUCT_INCOME_AMT_ERR);
        } catch (Throwable ex) {
            //sparkling入账金额和扣款单金额不一致
            LogMonitorBo monitorBo = LogMonitorBo.builder()
                    .bizKey(LogMonitorKeyEnum.REPAY_INCOME_AND_DEDUCT_AMOUNT_NOT_MATCH.getKey())
                    .desc(LogMonitorKeyEnum.REPAY_INCOME_AND_DEDUCT_AMOUNT_NOT_MATCH.getDesc())
                    .ext(JSON.toJSONString(repayOutputBo.getOrderInfo()))
                    .build();
            logMonitorService.logMonitor(monitorBo);

            LogUtil.log(log, configs.getLogFlag().getRepayValidationLog(), LogUtil.logKey("validateDeductError", logId), "");
            throw ex;
        }

        try {
            validatePlan(planInfoBos);
        } catch (Throwable ex) {
            //sparkling成分值校验异常
            LogMonitorBo monitorBo = LogMonitorBo.builder()
                    .bizKey(LogMonitorKeyEnum.REPAY_TRIAL_DEDUCT_INCOME_VALUE_ERROR.getKey())
                    .desc(LogMonitorKeyEnum.REPAY_TRIAL_DEDUCT_INCOME_VALUE_ERROR.getDesc())
                    .ext(JSON.toJSONString(repayOutputBo.getOrderInfo()))
                    .build();
            logMonitorService.logMonitor(monitorBo);

            LogUtil.logBase64(log, configs.getLogFlag().getRepayValidationLog(), LogUtil.logKey("validatePlanError", logId), planInfoBos);
            throw ex;
        }

    }

    public void validatePlan(List<StagePlanInfoBo> planInfoBos) {
        for (StagePlanInfoBo planInfoBo : planInfoBos) {
            validatePlan(planInfoBo);
        }
    }

    /**
     * 试算结果校验:
     *
     * 1.入账场景：
     * - 扣款 ！= 入账
     *
     * @param repaymentDetailByDeducts  入账明细
     * @param initTrialDeducts          扣款信息
     * @param trialScene                试算场景
     */
    public void validateIncomeResult(List<RepaymentDetailByDeduct> repaymentDetailByDeducts, List<TrialDeductBo> initTrialDeducts, String trialScene) {
        // 入账场景通用校验
        if (TrialSceneEnum.INCOME.name().equals(trialScene)) {
            initTrialDeducts.forEach(trialDeductBo -> {
                Optional<RepaymentDetailByDeduct> incomeDetailOptional = repaymentDetailByDeducts.stream().filter(e-> e.getBizSerial().equals(trialDeductBo.getBizSerial())).findFirst();
                if (!incomeDetailOptional.isPresent()) {
                    String ext = "扣款单未入账：" + trialDeductBo.getBizSerial();
                    logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_TRIAL_DEDUCT_NOT_INCOME, ext);
                    return;
                }
                RepaymentDetailByDeduct incomeDetail = incomeDetailOptional.get();
                int sumIncomeAmt = incomeDetail.getRepaymentOrderInfos().stream().mapToInt(orderIncome -> IntegerUtil.nullToZeroInt(orderIncome.getRepayAmount())).sum();
                if (sumIncomeAmt != trialDeductBo.getTrialAmount()) {
                    String ext = String.format("%s 扣款和入账不一致，扣款金额: %s，入账金额：%s", trialDeductBo.getBizSerial(), trialDeductBo.getTrialAmount(), sumIncomeAmt);
                    logMonitorService.logMonitor(LogMonitorKeyEnum.INCOME_TRIAL_DEDUCT_AMOUNT_MUCH, ext);
                }
            });
        }

    }

    private int sumTotalRepay(List<StagePlanInfoBo> planInfoBos) {
        int sum = 0;
        for (StagePlanInfoBo planInfoBo : planInfoBos) {
            for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : planInfoBo.getAdjustAmountInfoBo().entrySet()) {
                ComponentsEnum key = entry.getKey();
                if (key != ComponentsEnum.AMOUNT) {
                    sum = sum + planInfoBo.getAdjustAmountInfoBo().get(key).getRepayValue();
                }
            }
        }
        return sum;
    }

    private void validatePlan(StagePlanInfoBo planInfoBo) {
        Map<ComponentsEnum, AdjustAmountInfoBo> map = planInfoBo.getAdjustAmountInfoBo();
        //校验必须有AMOUT
        ErrorCodeUtil.sparkingError(map.containsKey(ComponentsEnum.AMOUNT), ErrorCode.SPARKING_AMT_ERR);
        planInfoBo.getAdjustAmountInfoBo().forEach(
                (componentsEnum, infoBo) -> validateAmount(infoBo, planInfoBo.getStagePlanNo(), componentsEnum.name()));

        //双保费验证
        if (planInfoBo.getSubAdjustAmountInfoBo() != null) {
            planInfoBo.getSubAdjustAmountInfoBo().forEach(
                    (subComponentsEnum, adjustAmountInfoBo) -> validateAmount(adjustAmountInfoBo, planInfoBo.getStagePlanNo(), subComponentsEnum.name()));
            //主成分与子成分校验
            AdjustAmountInfoBo wFee = planInfoBo.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE);
            AdjustAmountInfoBo wFeeIn = planInfoBo.getSubAdjustAmountInfoBo().get(SubComponentsEnum.WARRANTY_FEE_IN);
            AdjustAmountInfoBo wFeeOut = planInfoBo.getSubAdjustAmountInfoBo().get(SubComponentsEnum.WARRANTY_FEE_OUT);
            if (wFee != null && (!wFeeIn.empty() || !wFeeOut.empty())) {
                ErrorCodeUtil.sparkingError(wFee.getPreValue() == wFeeIn.getPreValue() + wFeeOut.getPreValue(), ErrorCode.SPARKING_SUB_COM_ERR);
                ErrorCodeUtil.sparkingError(wFee.getReduceValue() == wFeeIn.getReduceValue() + wFeeOut.getReduceValue(), ErrorCode.SPARKING_SUB_COM_ERR);
                ErrorCodeUtil.sparkingError(wFee.getRepayValue() == wFeeIn.getRepayValue() + wFeeOut.getRepayValue(), ErrorCode.SPARKING_SUB_COM_ERR);
            }
        }
    }

    public void validateAmount(AdjustAmountInfoBo amt, String stagePlanNo, String component) {
        ErrorCodeUtil.sparkingError(amt.getPreValue() >= 0, ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，应还前值为负,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getPostValue() >= 0, ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，应还后值为负,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getPreLeftValue() >= 0, ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，剩余未还前值为负,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getPostLeftValue() >= 0, ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，剩余未还后值为负,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getRepayValue() >= 0, ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，本次实还为负,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getPreRebateValue() >= 0, ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，应返现前值为负,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getPostRebateValue() >= 0, ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，应返现后值为负,val:%s"));
        //校验成分恒等
        ErrorCodeUtil.sparkingError(amt.getPostValue() - amt.getPreValue() == amt.getChangeValue(), ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，应还金额不平,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getPostLeftValue() - amt.getPreLeftValue() == amt.getChangeLeftValue(), ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，剩余未还金额不平,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getPreValue() - amt.getPostValue() == amt.getReduceValue() + amt.getRepayCouponDownValue(), ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，剩余未还金额不平,val:%s"));
        ErrorCodeUtil.sparkingError(amt.getRepayValue() + amt.getReduceValue() + amt.getRepayCouponDownValue()
                == amt.getPreLeftValue() - amt.getPostLeftValue(), ErrorCode.SPARKING_COM_ERR, getFormat(amt, stagePlanNo, component, "stagePlanNo:%s,component:%s,sparkling计算结果异常，应还、未还金额不平,val:%s"));
    }

    private String getFormat(AdjustAmountInfoBo amt, String stagePlanNo, String component, String s) {
        return String.format(s, stagePlanNo, component, JSONObject.toJSONString(amt));
    }

}
