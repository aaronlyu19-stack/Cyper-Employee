package cn.caijiajia.feecalculator.service.v2.coupon.impl;

import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.CouponUseConditions;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.v2.coupon.LendCouponService;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.bo.Coupon;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static java.util.Comparator.comparing;

@Service
public class InterestReduceCouponServiceImpl implements LendCouponService {
    @Override
    public List<TrialStagePlan> trialStagePlansAndCoupon(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo) {
        Coupon coupon = loanTrialBo.getCoupon();
        CouponUseConditions couponUserConditions = LendCouponService.transferUserConditions(coupon.getUseConditions());

        CjjClientPreconditions.checkNotNull(couponUserConditions);
        CjjClientPreconditions.checkNotNull(couponUserConditions.getOfferPeriodsType());
        CjjClientPreconditions.checkNotNull(couponUserConditions.getOfferPeriods());
        CjjClientPreconditions.checkNotNull(couponUserConditions.getOfferType());

        // 按优惠期数类型排序
        sortPlansByOfferType(trialStagePlans, couponUserConditions.getOfferPeriodsType());

        List<TrialStagePlan> couponPlans = getCouponPlans(trialStagePlans, loanTrialBo, coupon.fenValue(),
                couponUserConditions);

        couponPlans.sort(comparing(TrialStagePlan::getStageNo));
//        return mergeTrialPlans(trialStagePlans, couponPlans, loanTrialBo.getLendRule());
        return couponPlans;

    }

    private List<TrialStagePlan> getCouponPlans(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo,
                                                int couponVal, CouponUseConditions couponUserConditions) {
        List<TrialStagePlan> couponPlans = Lists.newArrayList();
        List<BalanceComponentEnum> balanceComponentEnums = LendCouponService.getBalanceComponentEnums(loanTrialBo.getCoupon(), loanTrialBo.getLendRule());

        for (int i = 0; i < loanTrialBo.getTotalStage(); i++) {
            TrialStagePlan trialStagePlan = trialStagePlans.get(i);
            TrialStagePlan couponPlan = new TrialStagePlan();
            BeanCopyUtil.copy(trialStagePlan,couponPlan);
            if (i < couponUserConditions.getOfferPeriods()) {
                int discountInterest = discountInterest(couponVal, couponUserConditions, trialStagePlan);

                if (balanceComponentEnums.contains(BalanceComponentEnum.WARRANTY_FEE)) {
                    int adjustValue = IntegerUtil.min(couponPlan.getWarrantyFee(), discountInterest);
                    int value = IntegerUtil.subtract(adjustValue, couponPlan.getWarrantyFee());
                    couponPlan.setWarrantyFee(value);
                    couponPlan.setCouponWarrantyFee(adjustValue);
                    discountInterest -= adjustValue;
                }
                if (balanceComponentEnums.contains(BalanceComponentEnum.FEE)) {
                    int adjustValue = IntegerUtil.min(couponPlan.getInterest(), discountInterest);
                    int value = IntegerUtil.subtract(adjustValue, couponPlan.getInterest());
                    couponPlan.setInterest(value);
                    couponPlan.setCouponInterest(adjustValue);
                }
            }
            couponPlans.add(couponPlan);
        }
        return couponPlans;
    }

    private int discountInterest(int couponVal, CouponUseConditions couponUserConditions, TrialStagePlan trialStagePlan) {
        int val = IntegerUtil.add(trialStagePlan.getInterest(), trialStagePlan.getWarrantyFee());
        int discountInterest;
        switch (couponUserConditions.getOfferType()) {
            case RATECUT:// 息费直减:
                discountInterest = Math.min(val, couponVal);
                break;
            case RATEOUT:
                CjjClientPreconditions.checkNotNull(couponUserConditions.getDiscountRatioValue());
                CjjClientPreconditions.checkNotNull(couponUserConditions.getRedeemAmtMaxLimit());
                // 按比例折扣金额
                int discountVal = FunctionTools.formatBigDecimal2Tnt(
                        FunctionTools.divide100(couponUserConditions.getDiscountRatioValue())
                                .multiply(BigDecimal.valueOf(val)));
                // 券单期最大优惠面额
                int maxDiscountVal = FunctionTools.formatBigDecimal2Tnt(new BigDecimal(couponUserConditions.getRedeemAmtMaxLimit())
                        .multiply(FunctionTools.ONE_HUNDRED));
                discountInterest = Math.min(discountVal, maxDiscountVal);
                break;
            default:
                throw new CjjClientException();
        }
        return discountInterest;
    }

    private void sortPlansByOfferType(List<TrialStagePlan> trialStagePlans, CouponUseConditions.OfferPeriodsType offerPeriodsType) {
        switch (offerPeriodsType) {
            case FRONT:
                trialStagePlans.sort(comparing(TrialStagePlan::getStageNo));
                break;
            case BACK:
                trialStagePlans.sort((o1, o2) -> o2.getStageNo().compareTo(o1.getStageNo()));
                break;
            default:
                CjjClientPreconditions.fail();
        }
    }

}
