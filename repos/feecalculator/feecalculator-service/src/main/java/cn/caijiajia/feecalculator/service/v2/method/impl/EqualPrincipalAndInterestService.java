package cn.caijiajia.feecalculator.service.v2.method.impl;

import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.CalcTrialPlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanDetail;
import cn.caijiajia.feecalculator.service.v2.method.RepayMethodService;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2020/5/9 14:46
 */
@Service
public class EqualPrincipalAndInterestService implements RepayMethodService {

    @Override
    public List<TrialPlanDetail> trialPlans(CalcTrialPlanBo calcTrialPlanBo) {

        // 每月还款总额
        BigDecimal stageAmount = FunctionTools.calPMT(calcTrialPlanBo.getAnnualFeeRate(), calcTrialPlanBo.getPrincipal(), calcTrialPlanBo.getStage());

        BigDecimal monthRate = FunctionTools.toMonthFeeRate(calcTrialPlanBo.getAnnualFeeRate());

        List<TrialPlanDetail> trialPlans = Lists.newArrayList();

        Integer leftPrincipal = calcTrialPlanBo.getPrincipal();
        BigDecimal interestThisStage;
        BigDecimal currentStagePrincipal;
        for (int stage = 1; stage <= calcTrialPlanBo.getStage(); stage++) {
            interestThisStage = BigDecimal.valueOf(leftPrincipal).multiply(monthRate).setScale(0, BigDecimal.ROUND_HALF_UP);
            currentStagePrincipal = stageAmount.subtract(interestThisStage).setScale(0, BigDecimal.ROUND_HALF_UP);

            TrialPlanDetail trialPlanDetail = new TrialPlanDetail();
            trialPlanDetail.setStageNo(stage);
            trialPlanDetail.setInterest(interestThisStage.intValue());
            if (stage != calcTrialPlanBo.getStage()) {
                trialPlanDetail.setPrincipal(currentStagePrincipal.intValue());
            } else {
                trialPlanDetail.setPrincipal(leftPrincipal);
            }
            // 剩余本金
            leftPrincipal -= currentStagePrincipal.intValue();
            Date repaymentDate = new DateTime(calcTrialPlanBo.getLendDate()).plusMonths(stage).toDate();
            trialPlanDetail.setRepaymentDate(repaymentDate);
            trialPlans.add(trialPlanDetail);
        }
        return trialPlans;
    }

}
