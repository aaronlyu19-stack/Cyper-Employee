package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.constant.LoanCalcType;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.configs.BankExtraConfigs;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.process.AbstractLendBizFlowService;
import cn.caijiajia.feecalculator.service.v2.adjust.AdjustOneInterestService;
import cn.caijiajia.feecalculator.service.v2.coupon.CouponServiceV2;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanTrialService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Component("calcPlansServiceProcess")
public class LendBizFlowP130001CalcPlansProcess extends AbstractLendBizFlowService {

    @Autowired
    private CouponServiceV2 couponService;
    @Autowired
    private AdjustOneInterestService adjustOneInterestService;
    @Autowired
    private CalcPlanService calcPlanService;
    @Autowired
    private Configs configs;
    @Autowired
    private LoanTrialService loanTrialService;

    @Override
    public ProcessResult process(ProcessContext<LoanTrialContext> processContext) {

        LoanTrialBo loanTrialBo = processContext.getRequestParam().getLoanTrialBo();

        extraDealByBank(loanTrialBo);

        // 计算还款计划
        List<TrialStagePlan> trialStagePlans = calcPlanService.getTrialStagePlans(loanTrialBo);
        // 优惠券计算逻辑
        List<TrialStagePlan> trialStagePlansAndCoupon = couponService.calcTrialStagePlansAndCoupon(trialStagePlans, loanTrialBo);
        // 减一日息、备用金
        List<TrialStagePlan> trialStagePlansAndAdjust = adjustOneInterestService.calcTrialPlansAndAdjust(loanTrialBo, trialStagePlansAndCoupon);

        //计算降息金额
        cutInterestRates(loanTrialBo,trialStagePlansAndAdjust);

        LoanTrialResp loanTrialResp = loanTrialService.buildLoanTrialResp(loanTrialBo, trialStagePlansAndAdjust);
        processContext.getRequestParam().setLoanTrialResp(loanTrialResp);
        return createSuccessProcessResult();
    }

    /**
     * bank维度特殊处理
     * -- 西藏信托收费上限
     * <p>
     * {
     * "CCICBANK": {
     * "rateUpperLimit": {
     * "value": 0.24,
     * "valType": "APR"
     * }
     * }
     * }
     *
     * @param loanTrialBo
     */
    private void extraDealByBank(LoanTrialBo loanTrialBo) {
        Map<String, BankExtraConfigs> bankExtraConfigsMap = configs.getExtraDealByBank();
        if (bankExtraConfigsMap == null || bankExtraConfigsMap.get(loanTrialBo.getBank()) == null
                || bankExtraConfigsMap.get(loanTrialBo.getBank()).getRateUpperLimit() == null) {
            return;
        }
        BankExtraConfigs.RateUpperLimit rateUpperLimit = bankExtraConfigsMap.get(loanTrialBo.getBank())
                .getRateUpperLimit();
        BigDecimal upperRate = rateUpperLimit.getValue();
        if (LoanCalcType.APR.name().equals(rateUpperLimit.getValType())) {
            upperRate = FunctionTools.aprToIRR(upperRate, loanTrialBo.getTotalStage()).setScale(6, RoundingMode.HALF_UP);
        }
        loanTrialBo.setCalcAnnualFeeRate(loanTrialBo.getCalcAnnualFeeRate().min(upperRate));
    }

    @Override
    public String getName() {
        return BizFlowNodeEnum.calcPlansServiceProcess.getDesc();
    }

    /**
     * 计算降息金额
     * @param trialStagePlansAndAdjust
     */
    private void cutInterestRates(LoanTrialBo loanTrialBo,List<TrialStagePlan> trialStagePlansAndAdjust){
        if(CollectionUtils.isNotEmpty(loanTrialBo.getBankStagePlans())){
            return;
        }
        LoanTrialBo cutInterestRates = new LoanTrialBo();
        BeanCopyUtil.copy(loanTrialBo, cutInterestRates);

        cutInterestRates.setBankStagePlans(null);
        cutInterestRates.setCalcAnnualFeeRate(configs.getDefaultAnnualFeeRate());
        cutInterestRates.setAnnualFeeRate(configs.getDefaultAnnualFeeRate());

        List<TrialStagePlan> trialStagePlans = calcPlanService.getTrialStagePlans(cutInterestRates);
        trialStagePlansAndAdjust.forEach(e -> trialStagePlans.forEach(e1 -> {
            if (e1.getStageNo().equals(e.getStageNo())) {
                e.setCutInterestRates(Math.max(e1.getTotalAmount() - e.getOriginalTotalAmount(),0));
            }
        }));
    }

}
