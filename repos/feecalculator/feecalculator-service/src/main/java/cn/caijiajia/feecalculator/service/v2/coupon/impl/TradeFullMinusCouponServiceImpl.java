package cn.caijiajia.feecalculator.service.v2.coupon.impl;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.CouponUseConditions;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.v2.coupon.LendCouponService;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.bo.Coupon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TradeFullMinusCouponServiceImpl implements LendCouponService {

    @Autowired
    private CalcPlanService calcPlanService;

    @Override
    public List<TrialStagePlan> trialStagePlansAndCoupon(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo) {
        Coupon coupon = loanTrialBo.getCoupon();
        CjjClientPreconditions.checkNotNull(coupon, ErrorCode.ERR_LEND_TRIAL_ACCOUNT_CONFIG.getValue());
        Integer principal = reCalcPrincipal(loanTrialBo.getPrincipal(),coupon.getUseConditions());
        LoanTrialBo couponTrialBo = new LoanTrialBo();
        BeanCopyUtil.copy(loanTrialBo, couponTrialBo);
        couponTrialBo.setPrincipal(principal);
        return calcPlanService.getTrialStagePlans(couponTrialBo);
    }

    /**
     * 计算券后本金(负数取0)
     * @param principal
     * @param useConditions
     * @return
     */
    private Integer reCalcPrincipal(Integer principal, String useConditions) {
        CouponUseConditions couponUseCondition = LendCouponService.transferUserConditions(useConditions);
        CjjClientPreconditions.checkNotNull(couponUseCondition.getFenToYuanValue());
        int reduceVal = couponUseCondition.getFenToYuanValue().multiply(FunctionTools.ONE_HUNDRED).intValue();
        int realPrincipal = IntegerUtil.subtract(reduceVal, principal);
        return Math.max(realPrincipal, 0);
    }

}
