package cn.caijiajia.feecalculator.service.interest.impl;

import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.feecalculator.common.util.coupon.RateUtils.getRate;

/**
 * Created by wangzhiwei on 17/9/7.
 */
@Slf4j
@Service
public class EqualPrincipalAndFeeService implements CalculationMethod {

    /**
     * 每月偿还利息
     * 每月偿还本息=〔贷款本金×月利率×(1＋月利率)＾还款月数〕÷〔(1＋月利率)＾还款月数-1〕
     */
    private Map<Integer, BigDecimal> calcPerStageInterests(Integer principal, BigDecimal monthlyTotalAmount, BigDecimal monthlyRate, int stageCount) {
        Map<Integer, BigDecimal> result = new HashMap<>();
        BigDecimal interestThisStage;
        BigDecimal leftPrincipal = new BigDecimal(principal);
        BigDecimal currentStagePrincipal;
        for (int stage = 1; stage < stageCount + 1; stage++) {
            interestThisStage = leftPrincipal.multiply(monthlyRate).setScale(0, BigDecimal.ROUND_HALF_UP);
            currentStagePrincipal = monthlyTotalAmount.subtract(interestThisStage).setScale(0, BigDecimal.ROUND_HALF_UP);
            leftPrincipal = leftPrincipal.subtract(currentStagePrincipal).setScale(0, BigDecimal.ROUND_HALF_UP);
            result.put(stage, interestThisStage);
        }
        return result;
    }

    /**
     * 每月偿还本息
     * 每月偿还本息=〔贷款本金×月利率×(1＋月利率)＾还款月数〕÷〔(1＋月利率)＾还款月数-1〕
     */
    private BigDecimal calcPerStageAmount(Integer principal, BigDecimal monthlyRate, int totalMonth) {
        if (monthlyRate.setScale(10, RoundingMode.HALF_UP).equals(BigDecimal.ZERO.setScale(10, RoundingMode.HALF_UP))) {
            return new BigDecimal(principal);
        }

        BigDecimal dividend =
                new BigDecimal(principal)
                        .multiply(monthlyRate)
                        .multiply((monthlyRate.add(new BigDecimal(1))).pow(totalMonth));

        BigDecimal divisor =
                monthlyRate.add(new BigDecimal(1)).pow(totalMonth)
                        .subtract(new BigDecimal(1));
        return dividend
                .divide(divisor, 2, BigDecimal.ROUND_HALF_UP);
    }

    @Override
    public List<LendTrialResp> getLendTrialList(LendTrialReq lendTrialReq) {
        List<LendTrialResp> lendTrialResps = Lists.newArrayList();
        BigDecimal monthlyFeeRate = getRate(lendTrialReq.getRate());
        //如果对客利率和资方利率均不为空，则对客利率不应该低于对资利率
        BigDecimal perStageAmount =
                calcPerStageAmount(lendTrialReq.getPrincipal(), monthlyFeeRate, lendTrialReq.getTotalStage());
        Map<Integer, BigDecimal> perStageInterests = calcPerStageInterests(lendTrialReq.getPrincipal(), perStageAmount, monthlyFeeRate, lendTrialReq.getTotalStage());

        DateTime dateTime = lendTrialReq.getLendDate() == null ? DateTime.now() : new DateTime(lendTrialReq.getLendDate());
        for (int stage = 1; stage < lendTrialReq.getTotalStage() + 1; stage++) {
            int perStagePrincipal = perStageAmount
                    .setScale(0, BigDecimal.ROUND_HALF_UP)
                    .subtract(perStageInterests.get(stage).setScale(0, BigDecimal.ROUND_HALF_UP))
                    .intValue();
            int perStageInterest = perStageInterests.get(stage).setScale(0, BigDecimal.ROUND_HALF_UP)
                    .intValue();
            Date date = dateTime.plusMonths(stage).minusDays(1).toDate();
            LendTrialResp lendTrialResp = LendTrialResp.builder()
                    .principal(perStagePrincipal)
                    .fee(perStageInterest)
                    // 扣除卡券优惠之前的利息
                    .originalFee(perStageInterest)
                    .totalAmt(perStagePrincipal + perStageInterest)
                    .stage(stage)
                    .repayDay(date)
                    .build();
            lendTrialResps.add(lendTrialResp);
        }
        recalculateLastStage(lendTrialResps, lendTrialReq);
        checkPostCalcConstraints(lendTrialReq, lendTrialResps);
        return lendTrialResps;
    }

    @Override
    public CalculationMethodEnum fitMethodName() {
        return CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE;
    }

    private void recalculateLastStage(List<LendTrialResp> lendTrialResps, LendTrialReq lendTrialReq) {
        LendTrialResp lendTrialResp = lendTrialResps.get(lendTrialResps.size() - 1);
        Integer lastPrincipal = 0;
        for (int i = 0; i < lendTrialReq.getTotalStage() - 1; i++) {
            lastPrincipal += lendTrialResps.get(i).getPrincipal();
        }
        lendTrialResp.setPrincipal(lendTrialReq.getPrincipal() - lastPrincipal);
        lendTrialResp.setTotalAmt(lendTrialResp.getPrincipal() + lendTrialResp.getFee());
    }
}
