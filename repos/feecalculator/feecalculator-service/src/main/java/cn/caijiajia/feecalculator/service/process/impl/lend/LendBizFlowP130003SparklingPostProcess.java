package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.sparkling.constant.SparklingFact;
import cn.caijiajia.feecalculator.common.sparkling.output.lend.LendSparklingResp;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogUtil;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.process.AbstractLendBizFlowService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 调用sparkling
 */
@Slf4j
@Component("LendBizFlowP130003")
public class LendBizFlowP130003SparklingPostProcess extends AbstractLendBizFlowService {
    @Autowired
    private Configs configs;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    public ProcessResult process(ProcessContext<LoanTrialContext> context) {
        JSONObject output = (JSONObject)context.getFacts().get(SparklingFact.OUTPUT_FACT);

        LendSparklingResp lendSparklingResp = output.getObject(SparklingFact.LEND_FACT, LendSparklingResp.class);

        check(lendSparklingResp);

        List<TrialStagePlan> trialStagePlanList = lendSparklingResp.getTrialPlans();
        LogUtil.log(log, configs.getLogFlag().getLendSparkingOut(), "lendSparkingOut", output);
        context.getRequestParam().setTrialStagePlans(trialStagePlanList);

        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.LEND_TRIAL_SPARKLING_TIME_CONSUME, context.getRequestParam().getLoanTrialBo(), context.getRequestParam().getSparklingStartTime().getTime());

        buildLoanTrialBo(context, lendSparklingResp);

        return createSuccessProcessResult();
    }

    private void check(LendSparklingResp lendSparklingResp) {
        if (lendSparklingResp.getExt() != null && lendSparklingResp.getExt().getRespCode() != 0) {
            throw new CjjClientException(lendSparklingResp.getExt().getRespCode(), lendSparklingResp.getExt().getRespDesc());
        }
    }

    private void buildLoanTrialBo(ProcessContext<LoanTrialContext> context, LendSparklingResp lendSparklingResp) {
        LoanTrialBo loanTrialBo = context.getRequestParam().getLoanTrialBo();
        BigDecimal calcAnnualFeeRate = lendSparklingResp.getCalcAnnualFeeRate();
        loanTrialBo.setCalcAnnualFeeRate(calcAnnualFeeRate);
        SettleConfigs settleConfigs = ObjectUtils.defaultIfNull(loanTrialBo.getLoanConfigs().getSettleConfigs(), new SettleConfigs());
        settleConfigs.setCouponEffectiveType(lendSparklingResp.getCouponEffectiveType());

        loanTrialBo.getLoanConfigs().setSettleConfigs(settleConfigs);
    }

    @Override
    public String getName() {
        return BizFlowNodeEnum.lendSparklingPostServiceProcess.name();
    }

}
