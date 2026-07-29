package cn.caijiajia.feecalculator.service.v2.coupon.impl;

import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.v2.coupon.LendCouponService;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.productconfig.common.bo.Coupon;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author yinjiaqi
 * @Date 2021/1/7 17:25
 */
@Service
public class InterestCouponServiceImpl implements LendCouponService {

    @Override
    public List<TrialStagePlan> trialStagePlansAndCoupon(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo) {
        Coupon coupon = loanTrialBo.getCoupon();
        return interestCoupon(coupon.fenValue(), trialStagePlans, loanTrialBo);
    }

    private List<TrialStagePlan> interestCoupon(Integer couponValue, List<TrialStagePlan> lendTrialList, LoanTrialBo loanTrialBo) {
        List<BalanceComponentEnum> couponEffectiveBalance = LendCouponService.getBalanceComponentEnums(loanTrialBo.getCoupon(), loanTrialBo.getLendRule());
        return lendTrialList.stream().map(trialStagePlan -> {
            TrialStagePlan newPlans = new TrialStagePlan();
            BeanCopyUtil.copy(trialStagePlan, newPlans);
            // 利息抵用券只抵扣首期金额
            if (newPlans.getStageNo() == 1) {
                if (CalcPlanService.existWarrantyFee(loanTrialBo.getLendRule()) && couponEffectiveBalance.contains(BalanceComponentEnum.WARRANTY_FEE)) {
                    int adjustValue = Integer.min(newPlans.getWarrantyFee(), couponValue);
                    int value = newPlans.getWarrantyFee() - adjustValue;
                    newPlans.setWarrantyFee(value);
                    newPlans.setCouponWarrantyFee(adjustValue);
                } else {
                    int adjustValue = Integer.min(newPlans.getInterest(), couponValue);
                    int value = newPlans.getInterest() - adjustValue;
                    newPlans.setInterest(value);
                    newPlans.setCouponInterest(adjustValue);
                }
            }
            return newPlans;
        }).collect(Collectors.toList());
    }
}
