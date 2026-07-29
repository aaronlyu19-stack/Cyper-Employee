package cn.caijiajia.feecalculator.service.rtngoodstrial.impl;

import cn.caijiajia.feecalculator.common.v2.bo.AmountComp;
import cn.caijiajia.feecalculator.common.v2.bo.RtnGoodsStagePlanDom;
import cn.caijiajia.feecalculator.common.v2.bo.StagePlanChangedAmountComp;
import cn.caijiajia.feecalculator.service.rtngoodstrial.IRtnGoodsTrialService;
import cn.caijiajia.feecalculator.service.rtngoodstrial.RtnGoodsTrailInput;
import cn.caijiajia.feecalculator.service.rtngoodstrial.RtnGoodsTrialOutput;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * @Auther: houjun
 * @Date: 2020/5/10 10:51
 * @Description:
 */
@Service
public class RtnGoodsTrialServiceImpl implements IRtnGoodsTrialService {
    @Override
    public RtnGoodsTrialOutput rtnGoodsTrial(RtnGoodsTrailInput rtnGoodsTrailInput) {
        frontByCoupon(rtnGoodsTrailInput);

        int loanRtnGoodsPrincipal = calcLoanRtnAmt(rtnGoodsTrailInput);
        rtnGoodsTrailInput.setLoanRtnGoodsPrincipal(loanRtnGoodsPrincipal);

        Objects.requireNonNull(rtnGoodsTrailInput);
        rtnGoodsTrailInput.valid();
        rtnGoodsTrailInput.init();

        RtnGoodsTrialOutput output = new RtnGoodsTrialOutput();
        output.setAllReturn(rtnGoodsTrailInput.isAllReturn());
        output.setLoanRtnGoodsPrincipal(loanRtnGoodsPrincipal);
        output.setMarketRtnGoodsAmt(rtnGoodsTrailInput.getApplyRtnGoodsPrincipal() - loanRtnGoodsPrincipal);

        if (rtnGoodsTrailInput.isAllReturn()) {
            allReturn(rtnGoodsTrailInput, output);
        } else {
            partReturn(rtnGoodsTrailInput, output);
        }

        output.removeUnchangedAmountComp();
        return output;
    }

    void partReturn(RtnGoodsTrailInput rtnGoodsTrailInput, RtnGoodsTrialOutput output) {
        rtnGoodsTrailInput.shrinkPlans(output);

        //退货本金
        Integer applyRefundAmount = rtnGoodsTrailInput.getLoanRtnGoodsPrincipal();
        //实际需要退款本金
        int needRefundBackAmount = Math.max(applyRefundAmount - rtnGoodsTrailInput.totalLeftPrincipal(), 0);
        //需要调减的本金
        int needAdjustLessAmount = applyRefundAmount - needRefundBackAmount;
        //需要减免的利息
        Integer needReducingFee = rtnGoodsTrailInput.calcNeedReturnFee();
        Integer needReducingWarrantyFee = rtnGoodsTrailInput.calcNeedReturnWarrantyFee();

        for (RtnGoodsStagePlanDom stagePlanDom : rtnGoodsTrailInput.getStagePlanDomList()) {
            StagePlanChangedAmountComp changedAmountComp = output.getOrInitChangedAmountComp(stagePlanDom.getStageNo());

            if (stagePlanDom.canReturnFee(rtnGoodsTrailInput.getApplyRtnGoodsDay())) {//退货日的最近一个分期
                if (needReducingFee > 0) {
                    Integer adjustLessFee = Math.min(needReducingFee, stagePlanDom.getLeftAmountComp().getFee());
                    changedAmountComp.adjustLeftFeeForRtn(-adjustLessFee);
                    needReducingFee = needReducingFee - adjustLessFee;
                }

                if(needReducingWarrantyFee > 0) {
                    Integer adjustLessWarrantyFee = Math.min(needReducingWarrantyFee, stagePlanDom.getLeftAmountComp().getWarrantyFee());
                    changedAmountComp.adjustLeftWarrantyFeeForRtn(-adjustLessWarrantyFee);
                    needReducingWarrantyFee = needReducingWarrantyFee - adjustLessWarrantyFee;
                }
            }

            if (needAdjustLessAmount > 0) { //调减本金
                int adjustLessPrincipal = Math.min(needAdjustLessAmount, stagePlanDom.getLeftAmountComp().getPrincipal());
                changedAmountComp.adjustLeftPrincipalForRtn(-adjustLessPrincipal);
                needAdjustLessAmount = needAdjustLessAmount - adjustLessPrincipal;

            }

            if (needRefundBackAmount > 0) { //需要退回金额
                int refundAmount = Math.min(needRefundBackAmount, stagePlanDom.canRefundAmount());
                changedAmountComp.addRefundAmountForRtn(refundAmount);
                needRefundBackAmount = needRefundBackAmount - refundAmount;
            }

        }
    }

    void allReturn(RtnGoodsTrailInput rtnGoodsTrailInput, RtnGoodsTrialOutput output) {
        int applyRefundAmount = rtnGoodsTrailInput.getLoanRtnGoodsPrincipal();
        int needRefundBackAmount = Math.max(applyRefundAmount - rtnGoodsTrailInput.totalLeftPrincipal(), 0);

        for (RtnGoodsStagePlanDom stagePlanDom : rtnGoodsTrailInput.getStagePlanDomList()) {
            // 未还本金调减,已还本金退款,未逾期利息减至0(未还部分),其他成分不变
            StagePlanChangedAmountComp changedAmountComp = output.getOrInitChangedAmountComp(stagePlanDom.getStageNo());
            //未还本金调减
            changedAmountComp.adjustLeftPrincipalForRtn(-stagePlanDom.getLeftAmountComp().getPrincipal());
            //未逾期剩余利息调减
            if (!stagePlanDom.isOverDue(rtnGoodsTrailInput.getApplyRtnGoodsDay())) {
                // 剩余未还、退货调整
                changedAmountComp.adjustLeftFeeForRtn(-stagePlanDom.getLeftAmountComp().getFee());
                changedAmountComp.adjustLeftWarrantyFeeForRtn(-stagePlanDom.getLeftAmountComp().getWarrantyFee());
                // 优惠券相关数据退货调整
                if (!stagePlanDom.isPayOff()) {
                    rtnGoodsTrailInput.couponRefund(stagePlanDom, changedAmountComp);
                    changedAmountComp.adjustLeftFeeForRtn(-stagePlanDom.getCouponAmountComp().getFee());
                    changedAmountComp.adjustLeftWarrantyFeeForRtn(-stagePlanDom.getCouponAmountComp().getWarrantyFee());
                }
            }

            if (needRefundBackAmount > 0) {
                //已还本金退款
                int leftPayOffPrincipal = stagePlanDom.canRefundAmount();
                int refundAmount = Math.min(needRefundBackAmount, leftPayOffPrincipal);
                changedAmountComp.addRefundAmountForRtn(refundAmount);
                needRefundBackAmount = needRefundBackAmount - refundAmount;
            }

        }
    }

    /**
     * 优惠券退货逻辑处理，后续如果老券废弃或逻辑统一，此处代码可以删除
     * @param rtnGoodsTrailInput
     */
    static void frontByCoupon(RtnGoodsTrailInput rtnGoodsTrailInput) {
        if (rtnGoodsTrailInput.getLendCoupon() == null || rtnGoodsTrailInput.getLendCoupon().getCouponTypeEnum() != CouponTypeEnum.YHQ_INTEREST) {
            rtnGoodsTrailInput.getStagePlanDomList().forEach(e->{
                e.setCouponAmountComp(new AmountComp());
                e.setRebateAmountComp(new AmountComp());
                e.setRebatedAmountComp(new AmountComp());
            });
        }
    }

    /**
     * 计算借据真实退货金额
     *
     * 借据退货金额 = 退货申请金额 * （借款总金额 / 借据实际本金）(去尾，差异放在最后一次退货处理)
     * 若 本次退货后，总申请退货金额 = 借款总金额，则借据也应全部退货
     * @param rtnGoodsTrailInput
     * @return
     */
    private int calcLoanRtnAmt(RtnGoodsTrailInput rtnGoodsTrailInput) {
        // 借款交易申请金额
        Integer applyLoanPrincipal = rtnGoodsTrailInput.getApplyLoanPrincipal();
        // 历史已申请退货总金额
        Integer allApplyRtnGoodsPrincipal = rtnGoodsTrailInput.getAllApplyRtnGoodsPrincipal();
        // 本次申请退货金额
        int applyRtnGoodsPrincipal = rtnGoodsTrailInput.getApplyRtnGoodsPrincipal();

        if (allApplyRtnGoodsPrincipal == null || applyLoanPrincipal == null) {
            return applyRtnGoodsPrincipal;
        }

        // 借据总本金
        int loanPrincipal = rtnGoodsTrailInput.totalPrincipal();
        // 借据已退本金
        int totalReturnedPrincipal = rtnGoodsTrailInput.totalReturnedAmount();
        // 借据剩余可退本金
        int leftRtnPrincipal = loanPrincipal - totalReturnedPrincipal;

        if (allApplyRtnGoodsPrincipal + applyRtnGoodsPrincipal == applyLoanPrincipal) {
            // 说明本次为全部退货，需将借据剩余金额全部退掉
            return leftRtnPrincipal;
        }

        int loanRtnPrincipal = BigDecimal.valueOf(applyRtnGoodsPrincipal)
                .multiply(BigDecimal.valueOf(loanPrincipal))
                .divide(BigDecimal.valueOf(applyLoanPrincipal), RoundingMode.UP)
                .intValue();
        return Integer.min(loanRtnPrincipal, leftRtnPrincipal);
    }

}
