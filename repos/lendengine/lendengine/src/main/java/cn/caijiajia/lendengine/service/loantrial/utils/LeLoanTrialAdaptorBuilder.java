package cn.caijiajia.lendengine.service.loantrial.utils;

import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.productconfig.common.resp.LendTrialResp;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
public class LeLoanTrialAdaptorBuilder {

    private LeLoanTrialAdaptorBuilder() {
    }

    public static LoanTrialResp buildLoanTrialResp(LeLoanTrialResp resp) {
        LoanTrialResp loanTrialResp = new LoanTrialResp();
        loanTrialResp.setFeeRate(resp.getActualFeeRate());
        loanTrialResp.setOriginFeeRate(resp.getAnnualFeeRate());
        loanTrialResp.setCalculationIRR(NumberArithmeticUtils.safeMultiply(resp.getActualAnnualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED));
        loanTrialResp.setMonthFeeRate(NumberArithmeticUtils.safeMultiply(resp.getActualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED));
        loanTrialResp.setCustomerIRR(NumberArithmeticUtils.safeMultiply(resp.getAnnualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED));
        loanTrialResp.setDiscountAmount(resp.getDiscountAmount());
        loanTrialResp.setTotalCutInterestRates(resp.getTotalCutInterestRates());

        loanTrialResp.setTrialPlans(buildLendTrialRespList(resp.getTrialStagePlanForTrialRespList()));
        return loanTrialResp;
    }

    private static List<LendTrialResp> buildLendTrialRespList(List<TrialStagePlanForTrialResp> trialStagePlans) {
        if (CollectionUtils.isEmpty(trialStagePlans)) {
            return Lists.newArrayList();
        }
        return trialStagePlans.stream().map(item -> {
            LendTrialResp lendTrialResp = LendTrialResp.builder()
                    .principal(NumberArithmeticUtils.safeAdd(item.getAdjustPrincipal(), item.getPrincipal()))
                    .originalFee(item.getOriginalInterest())
                    .fee(NumberArithmeticUtils.safeAdd(item.getAdjustInterest(), item.getInterest()))
                    .warrantyFee(NumberArithmeticUtils.safeAdd(item.getWarrantyFee(), item.getAdjustWarrantyFee()))
                    .repayDay(item.getRepaymentDate())
                    .cutInterestRates(item.getCutInterestRates())
                    .originalWarrantyFee(item.getOriginalWarrantyFee())
                    .build();
            lendTrialResp.setDeductAmount(
                    ObjectUtils.defaultIfNull(lendTrialResp.getOriginalFee(), 0) -
                            ObjectUtils.defaultIfNull(lendTrialResp.getFee(), 0) +
                            ObjectUtils.defaultIfNull(lendTrialResp.getOriginalWarrantyFee(), 0) -
                            ObjectUtils.defaultIfNull(lendTrialResp.getWarrantyFee(), 0));
            return lendTrialResp;
        }).collect(Collectors.toList());
    }
}

