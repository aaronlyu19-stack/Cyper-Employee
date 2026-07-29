package cn.caijiajia.feecalculator.service.v2.coupon.impl;

import cn.caijiajia.feecalculator.common.bo.config.AmountItemChangeBo;
import cn.caijiajia.feecalculator.common.bo.config.PenaltyConfigs;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.CouponUseConditions;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.v2.coupon.LendCouponService;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FreeCouponServiceImpl implements LendCouponService {

    @Override
    public List<TrialStagePlan> trialStagePlansAndCoupon(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo) {
        List<BalanceComponentEnum> couponEffectiveBalance = LendCouponService.getBalanceComponentEnums(loanTrialBo.getCoupon(), loanTrialBo.getLendRule());

        int freeDays = getFreeDays(loanTrialBo.getCoupon());
        setFreeFeeConfigs(loanTrialBo, freeDays, couponEffectiveBalance);

        return trialStagePlans.stream().map(trialStagePlan -> {
            if (trialStagePlan.getStageNo() == 1) {
                Date firstRepaymentDate = trialStagePlan.getRepaymentDate();
                int firstStageCalcFeeDays = DateUtil.getDiffDays(loanTrialBo.getLendDate(), firstRepaymentDate);
                int reduceInterest = getCouponVal(trialStagePlan.getInterest(), freeDays, firstStageCalcFeeDays);
                int reduceWarranty = getCouponVal(trialStagePlan.getWarrantyFee(), freeDays, firstStageCalcFeeDays);
                TrialStagePlan firstTrialPlanCoupon = new TrialStagePlan();
                BeanCopyUtil.copy(trialStagePlan,firstTrialPlanCoupon);
                if (couponEffectiveBalance.contains(BalanceComponentEnum.FEE)) {
                    firstTrialPlanCoupon.setCouponInterest(reduceInterest);
                    firstTrialPlanCoupon.setInterest(IntegerUtil.subtract(reduceInterest, trialStagePlan.getInterest()));
                }
                if (couponEffectiveBalance.contains(BalanceComponentEnum.WARRANTY_FEE)) {
                    firstTrialPlanCoupon.setCouponWarrantyFee(reduceWarranty);
                    firstTrialPlanCoupon.setWarrantyFee(IntegerUtil.subtract(reduceWarranty, trialStagePlan.getWarrantyFee()));
                }
                return firstTrialPlanCoupon;
            } else {
                return trialStagePlan;
            }
        }).collect(Collectors.toList());
    }

    public void setFreeFeeConfigs(LoanTrialBo loanTrialBo, int freeDays, List<BalanceComponentEnum> couponEffectiveBalance) {
        AmountItemChangeBo amountItemChangeBo = AmountItemChangeBo.builder()
                .stageCycle(AmountItemChangeBo.StageCycle.DAY)
                .valType(AmountItemChangeBo.ValType.COUPON)
                .val(freeDays)
                .componentsEnumList(couponEffectiveBalance.stream().map(coupon -> ComponentsEnum.valueOf(coupon.name()))
                        .collect(Collectors.toList()))
                .build();

        SettleConfigs settleConfigs = ObjectUtils.defaultIfNull(loanTrialBo.getLoanConfigs().getSettleConfigs(), new SettleConfigs());
        settleConfigs.setFreeFeeBo(amountItemChangeBo);
        PenaltyConfigs penaltyConfigs = ObjectUtils.defaultIfNull(loanTrialBo.getLoanConfigs().getPenaltyConfigs(), new PenaltyConfigs());
        penaltyConfigs.setRollBackFeeBo(amountItemChangeBo);

        loanTrialBo.getLoanConfigs().setSettleConfigs(settleConfigs);
        loanTrialBo.getLoanConfigs().setPenaltyConfigs(penaltyConfigs);
    }

    private int getCouponVal(Integer val, int freeDays, int firstStageCalcFeeDays) {
        if (val == null) {
            return 0;
        }
        return Math.min(val, BigDecimal.valueOf(val)
                .multiply(BigDecimal.valueOf(freeDays))
                .divide(BigDecimal.valueOf(firstStageCalcFeeDays), RoundingMode.HALF_UP)
                .intValue());
    }

    public int getFreeDays(Coupon coupon) {
        CouponUseConditions couponUseConditions = LendCouponService.transferUserConditions(coupon.getUseConditions());
        CjjClientPreconditions.checkNotNull(couponUseConditions.getFreeDays());
        return couponUseConditions.getFreeDays();
    }
}
