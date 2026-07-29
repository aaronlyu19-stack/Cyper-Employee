package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.ExtraTrialPlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanExtraFeeTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanExtraFeeTrialResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 基于切线和原始试算结果，模拟额外费用试算
 */
@Service
public class LoanExtraFeeTrialService {

    /**
     * 基于切线和原始试算结果，模拟额外费用试算
     *
     * @param loanExtraFeeTrialReq  原始试算条件
     * @return                      包含额外费用的试算计划
     */
    public LoanExtraFeeTrialResp loanExtraFeeTrial(LoanExtraFeeTrialReq loanExtraFeeTrialReq) {
        LoanTrialResp origTrialResult = loanExtraFeeTrialReq.getOrigTrialResult();
        int cutPointPmt = FunctionTools.formatBigDecimal2Tnt(FunctionTools.calPMT(loanExtraFeeTrialReq.getCutPoint(), origTrialResult.getPrincipal(), origTrialResult.getTotalStage()));
        // 试算计划模拟
        List<ExtraTrialPlan> trialStagePlans = getExtraTrialPlans(origTrialResult, cutPointPmt);
        return LoanExtraFeeTrialResp.builder()
                .trialStagePlans(trialStagePlans)
                .principal(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getPrincipal())).sum())
                .totalInterest(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getInterest())).sum())
                .totalWarrantyFee(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getWarrantyFee())).sum())
                .totalExtraFee(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getExtraFee())).sum())
                .totalAmount(trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getTotalAmount())).sum())
                .discountAmount(
                        trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getCouponInterest())).sum()
                                + trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getCouponWarrantyFee())).sum()
                                + trialStagePlans.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getCouponExtraFee())).sum()
                )
                .build();
    }

    private static List<ExtraTrialPlan> getExtraTrialPlans(LoanTrialResp origTrialResult, int cutPointPmt) {
        return origTrialResult.getTrialStagePlans().stream().map(trialPlan -> {
            // 计算额外费用
            int originalExtraFee = trialPlan.getOriginalTotalAmount() - cutPointPmt;
            // 重算保费
            int newOriginalWarranty = cutPointPmt - IntegerUtil.add(trialPlan.getPrincipal(), trialPlan.getOriginalInterest());
            int newOriginalInterest = trialPlan.getOriginalInterest();
            if (newOriginalWarranty < 0) {
                // 重算利息
                newOriginalInterest += newOriginalWarranty;
                newOriginalInterest = Math.max(newOriginalInterest, 0);
                newOriginalWarranty = 0;
            }
            int leftCouponAmt = IntegerUtil.add(trialPlan.getCouponInterest(), trialPlan.getCouponWarrantyFee(), trialPlan.getCouponAmcFee());
            // 优先抵扣额外费用
            int couponExtraFee = Math.min(leftCouponAmt, originalExtraFee);
            leftCouponAmt -= couponExtraFee;
            // 再抵扣担保费
            int newCouponWarranty = Math.min(leftCouponAmt, newOriginalWarranty);
            leftCouponAmt -= newCouponWarranty;
            // 再抵扣利息
            int newCouponInterest = Math.min(leftCouponAmt, newOriginalInterest);
            // 重算各成分应还金额
            int extraFee = originalExtraFee - couponExtraFee;
            int newWarranty = newOriginalWarranty - newCouponWarranty;
            int newInterest = newOriginalInterest - newCouponInterest;
            return ExtraTrialPlan.builder()
                    .stageNo(trialPlan.getStageNo())
                    .principal(trialPlan.getPrincipal())
                    .interest(newInterest)
                    .originalInterest(newOriginalInterest)
                    .couponInterest(newCouponInterest)
                    .warrantyFee(newWarranty)
                    .originalWarrantyFee(newOriginalWarranty)
                    .couponWarrantyFee(newCouponWarranty)
                    .extraFee(extraFee)
                    .originalExtraFee(originalExtraFee)
                    .couponExtraFee(couponExtraFee)
                    .build();
        }).collect(Collectors.toList());
    }

}