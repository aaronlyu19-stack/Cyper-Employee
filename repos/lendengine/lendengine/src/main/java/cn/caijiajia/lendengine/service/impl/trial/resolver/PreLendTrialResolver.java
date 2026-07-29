package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.feecalculator.common.bo.EqualPrincipalAndEqualFee;
import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendingTrialResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.bo.StagePlanDom;
import cn.caijiajia.lendengine.client.delegator.FeeCalculatorDelegator;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.service.trial.resolver.ITrialResolver;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预借款试算
 *
 * @Auther: houjun
 * @Date: 2018/5/17 16:59
 * @Description:
 */
@Service("preLendTrialResolver")
public class PreLendTrialResolver extends TrialResolverBase implements ITrialResolver {

    @Autowired
    private FeeCalculatorDelegator feeCalculatorDelegator;

    @Override
    public TrialOutput trial(TrialInput input) throws CjjServerException {
        Args.notNull(input, "trialInput");
        Args.notNull(input.getFeeRate(), "feeRate");

        // 重资产预借款需要校验. 轻资产预借款 和 指定走还呗试算的轻资产不需要校验
        if (LendTypeCode.isPreLoan(input.getLendType())) {
            Args.notNull(input.getCalculationMethod(), "calculationMethod");
        }
        input.validate();

        TrialOutput output = new TrialOutput();

        //构建请求参数
        EqualPrincipalAndEqualFee equalPrincipalAndEqualFee = new EqualPrincipalAndEqualFee();
        equalPrincipalAndEqualFee.setMultiple(new BigDecimal(1));
        Map<RateType, BigDecimal> rate = new HashMap<>();
        rate.put(RateType.YearRate, input.getFeeRate());
        equalPrincipalAndEqualFee.setTotalStage(input.getStage());
        equalPrincipalAndEqualFee.setPrincipal(input.getLendAmount());
        equalPrincipalAndEqualFee.setRate(rate);
        equalPrincipalAndEqualFee.setAnnualFeeRate(input.getFeeRate());

        List<LendingTrialReq.LendingTrial> lendingTrials = new ArrayList<>();
        LendingTrialReq.LendingTrial lendingTrial = new LendingTrialReq.LendingTrial();
        lendingTrial.setEqualPrincipalAndEqualFee(equalPrincipalAndEqualFee);
        // 重资产预借款按照上游传参试算
        if (LendTypeCode.isPreLoan(input.getLendType())) {
            lendingTrial.setType(CalculationMethodEnum.valueOf(input.getCalculationMethod()));
        } else {
            if (LendTypeCode.isLightPreLoan(input.getLendType())) {
                loanMapService.lightPreLoan(input.getUid(), input.getBizSerial());
            }
            lendingTrial.setType(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE);
        }
        lendingTrials.add(lendingTrial);

        Coupon coupon = getCouponLoanReq(input);
        LendingTrialReq lendingTrialReq = LendingTrialReq.builder().coupon(coupon).lendingTrials(lendingTrials).reqSerial(input.getBizSerial()).uid(input.getUid()).build();

        LendingTrialResp lendingTrialResp = feeCalculatorDelegator.getLendTrial(lendingTrialReq);

        //分期信息
        List<StagePlanDom> planInfos = new ArrayList<>();
        for (LendingTrialResp.LendPlanTrial stagePlan : lendingTrialResp.getTrialPlans()) {
            StagePlanDom result = new StagePlanDom();
            result.setRepayAmount(stagePlan.getTotalAmount());
            result.setLendAmount(stagePlan.getPrincipal());
            result.setFee(stagePlan.getFee());
            result.setPreferential(stagePlan.getOriginalFee() - stagePlan.getFee());
            result.setRepayDate(stagePlan.getRepaymentDate());
            result.setRepayDateStr(LendengineCommonUtils.getDateStr(result.getRepayDate(), "yyyy.MM.dd"));
            planInfos.add(result);
        }
        output.setStagePlans(planInfos);
        //取年化利率
        setAnnualYearRate(planInfos, output, input);

        output.aggTotal();

        return output;
    }
}
