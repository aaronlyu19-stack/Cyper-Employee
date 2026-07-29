package cn.caijiajia.feecalculator.service.rtngoodstrial;

import cn.caijiajia.feecalculator.common.v2.bo.RtnGoodsStagePlanDom;
import cn.caijiajia.feecalculator.common.v2.bo.StagePlanChangedAmountComp;
import cn.caijiajia.productconfig.common.bo.Coupon;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.time.DateUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: houjun
 * @Date: 2020/5/10 10:50
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RtnGoodsTrailInput {
    private String orderNo;
    private String bank;
    private String assetId;
    private String product;
    @ApiModelProperty("订单借款优惠券信息")
    private Coupon lendCoupon;
    private List<RtnGoodsStagePlanDom> stagePlanDomList;
    @ApiModelProperty("申请退货金额")
    private Integer applyRtnGoodsPrincipal;
    // 借据退货金额
    private Integer loanRtnGoodsPrincipal;
    private Integer totalStage;
    private Date applyRtnGoodsDay;

    private Integer applyLoanPrincipal;
    private Integer allApplyRtnGoodsPrincipal;

    public void valid() {
        if (!totalStage.equals(stagePlanDomList.size())) {
            throw new IllegalArgumentException("传入的分期数与总分期不一致");
        }
        if (loanRtnGoodsPrincipal.compareTo(totalPrincipal()) > 0) {
            throw new IllegalArgumentException(String.format("退货金额[%s]大于订单本金[%s]",loanRtnGoodsPrincipal,totalPrincipal()));
        }
    }

    public void init() {
        sortStagePlan();
        applyRtnGoodsDay = DateUtils.truncate(applyRtnGoodsDay, Calendar.DATE);
        stagePlanDomList.forEach(stagePlanDom -> stagePlanDom.setRepaymentDay(DateUtils.truncate(stagePlanDom.getRepaymentDay(), Calendar.DATE)));
    }


    public Integer totalPrincipal() {
        return stagePlanDomList.stream().mapToInt(stagePlan -> stagePlan.getAmountComp().getPrincipal()).sum();
    }


    public int totalReturnedAmount() {
        return stagePlanDomList.stream().mapToInt(stagePlan -> stagePlan.getReturnedAmountComp().getPrincipal()).sum();
    }


    public int totalLeftPrincipal() {
        return stagePlanDomList.stream().mapToInt(stagePlan -> stagePlan.getLeftAmountComp().getPrincipal()).sum();
    }

    /**
     * 确保分期按照从小到大排序
     */
    private void sortStagePlan() {
        stagePlanDomList.sort(Comparator.comparingInt(RtnGoodsStagePlanDom::getStageNo));
    }

    public RtnGoodsStagePlanDom getNearUnPayOffStagePlan() {
        return stagePlanDomList.stream()
                .filter(stagePlanDom -> applyRtnGoodsDay.before(stagePlanDom.getRepaymentDay()))
                .filter(stagePlanDom -> !stagePlanDom.isPayOff()).min(Comparator.comparingInt(RtnGoodsStagePlanDom::getStageNo)).orElse(null);
    }

    public RtnGoodsStagePlanDom getNearPayOffStagePlan() {
        return stagePlanDomList.stream()
                .filter(stagePlanDom -> applyRtnGoodsDay.before(stagePlanDom.getRepaymentDay()))
                .filter(RtnGoodsStagePlanDom::isPayOff).min(Comparator.comparingInt(RtnGoodsStagePlanDom::getStageNo)).orElse(null);
    }

    private RtnGoodsStagePlanDom fetchByStageNo(Integer stageNo) {
        if (stagePlanDomList == null) {
            return null;
        }
        return stagePlanDomList.stream().filter(comp -> comp.getStageNo().equals(stageNo)).findFirst().orElse(null);
    }

    private RtnGoodsStagePlanDom getRefundDayStagePlan() {
        return stagePlanDomList.stream().filter(stagePlanDom -> stagePlanDom.isRepaymentDayRefund(applyRtnGoodsDay)).findFirst().orElse(null);
    }


    public boolean isAllReturn() {
        return loanRtnGoodsPrincipal + totalReturnedAmount() >= totalPrincipal();
    }

    /**
     * 部分退货减免利息计算
     *
     * @return min(未逾期利息,未逾期利息 * 退货金额/未逾期本金)
     */
    public Integer calcNeedReturnFee() {
        List<RtnGoodsStagePlanDom> unOverdueStagePlan = stagePlanDomList.stream()
                .filter(this::isNotPayOffAndNotOverdue)
                .collect(Collectors.toList());
        if (unOverdueStagePlan.isEmpty()) {
            return 0;
        }

        int unOverduePrincipal = unOverdueStagePlan.stream().mapToInt(stagePlan -> stagePlan.getAmountComp().getPrincipal()).sum();
        int unOverdueFee = calcUnOverdueFee(getNearUnPayOffStagePlan(), getRefundDayStagePlan());
        int reducingFee = new BigDecimal(loanRtnGoodsPrincipal).multiply(new BigDecimal(unOverdueFee)).divide(new BigDecimal(unOverduePrincipal), 0, RoundingMode.HALF_UP).intValue();

        return Math.min(reducingFee, unOverdueFee);

    }

    public Integer calcNeedReturnWarrantyFee() {
        List<RtnGoodsStagePlanDom> unOverdueStagePlan = stagePlanDomList.stream()
                .filter(this::isNotPayOffAndNotOverdue)
                .collect(Collectors.toList());
        if (unOverdueStagePlan.isEmpty()) {
            return 0;
        }

        int unOverdueWarrantyFee = calcUnOverdueWarrantyFee(getNearUnPayOffStagePlan(), getRefundDayStagePlan());

        int unOverduePrincipal = unOverdueStagePlan.stream().mapToInt(stagePlan -> stagePlan.getAmountComp().getPrincipal()).sum();

        int reducingWarrantyFee = new BigDecimal(loanRtnGoodsPrincipal).multiply(new BigDecimal(unOverdueWarrantyFee)).divide(new BigDecimal(unOverduePrincipal), 0, RoundingMode.HALF_UP).intValue();

        return Math.min(reducingWarrantyFee, unOverdueWarrantyFee);

    }

    private boolean isNotPayOffAndNotOverdue(RtnGoodsStagePlanDom stagePlanDom) {
        return !stagePlanDom.isPayOff()
                && !stagePlanDom.isReducePlan()
                && (stagePlanDom.isRepaymentDayRefund(applyRtnGoodsDay)
                || applyRtnGoodsDay.before(stagePlanDom.getRepaymentDay()));
    }

    private int calcUnOverdueFee(RtnGoodsStagePlanDom nearStagePlan, RtnGoodsStagePlanDom refundDayStagePlan) {
        int unOverdueFee = 0;
        if (nearStagePlan != null) {
            unOverdueFee = unOverdueFee + nearStagePlan.getAmountComp().getFee();
        }
        if (refundDayStagePlan != null) {
            unOverdueFee = unOverdueFee + refundDayStagePlan.getAmountComp().getFee();
        }
        return unOverdueFee;
    }

    private int calcUnOverdueWarrantyFee(RtnGoodsStagePlanDom nearStagePlan, RtnGoodsStagePlanDom refundDayStagePlan) {
        int unOverdueWarrantyFee = 0;
        if (nearStagePlan != null) {
            unOverdueWarrantyFee = unOverdueWarrantyFee + nearStagePlan.getAmountComp().getWarrantyFee();
        }
        if (refundDayStagePlan != null) {
            unOverdueWarrantyFee = unOverdueWarrantyFee + refundDayStagePlan.getAmountComp().getWarrantyFee();
        }
        return unOverdueWarrantyFee;
    }

    /**
     * 缩期
     * @param output
     */
    public void shrinkPlans(RtnGoodsTrialOutput output) {
        Objects.requireNonNull(output);

        RtnGoodsStagePlanDom nearUnPayOffStagePlan = getNearUnPayOffStagePlan();
        if (nearUnPayOffStagePlan == null) {
            return;
        }

        for (RtnGoodsStagePlanDom stagePlanDom : getStagePlanDomList()) {
            StagePlanChangedAmountComp changedAmountComp = output.getOrInitChangedAmountComp(stagePlanDom.getStageNo());
            // 优惠券相关数据退货调整
            couponRefund(stagePlanDom, changedAmountComp);

            if (Objects.equals(nearUnPayOffStagePlan.getStageNo(), stagePlanDom.getStageNo())) {//退货日的最近一个分期
                Integer adjustMorePrincipal = totalLeftPriceAfterNearPlan(getStagePlanDomList(), nearUnPayOffStagePlan);
                changedAmountComp.getAdjustAmountComp().setPrincipal(adjustMorePrincipal);
                changedAmountComp.adjustLeftPrincipalForRtn(adjustMorePrincipal);
                RtnGoodsStagePlanDom nearPayOffStagePlan = getNearPayOffStagePlan();
                if (nearPayOffStagePlan!=null && applyRtnGoodsDay.before(nearPayOffStagePlan.getRepaymentDay())) {
                    changedAmountComp.setAdjustRepaymentDay(nearPayOffStagePlan.getRepaymentDay());
                    //该场景，对应利息也调减为0
                    changedAmountComp.getAdjustAmountComp().setFee(-stagePlanDom.getLeftAmountComp().getFee() - stagePlanDom.getCouponAmountComp().getFee());
                    changedAmountComp.getAdjustLeftAmountComp().setFee(-stagePlanDom.getLeftAmountComp().getFee()- stagePlanDom.getCouponAmountComp().getFee());
                    changedAmountComp.getAdjustAmountComp().setWarrantyFee(-stagePlanDom.getLeftAmountComp().getWarrantyFee() - stagePlanDom.getCouponAmountComp().getWarrantyFee());
                    changedAmountComp.getAdjustLeftAmountComp().setWarrantyFee(-stagePlanDom.getLeftAmountComp().getWarrantyFee() - stagePlanDom.getCouponAmountComp().getWarrantyFee());
                    stagePlanDom.getAmountComp().setFee(0);
                    stagePlanDom.getLeftAmountComp().setFee(0);
                    stagePlanDom.getAmountComp().setWarrantyFee(0);
                    stagePlanDom.getLeftAmountComp().setWarrantyFee(0);
                }

                stagePlanDom.getAmountComp().addPrincipal(adjustMorePrincipal);
                stagePlanDom.getLeftAmountComp().addPrincipal(adjustMorePrincipal);
            } else if (stagePlanDom.getStageNo() > nearUnPayOffStagePlan.getStageNo()) {
                //退货日最近一个分期的后续分期本金和利息都调减至0
                changedAmountComp.getAdjustAmountComp().setFee(-stagePlanDom.getLeftAmountComp().getFee());
                changedAmountComp.getAdjustAmountComp().setWarrantyFee(-stagePlanDom.getLeftAmountComp().getWarrantyFee());
                changedAmountComp.getAdjustAmountComp().setPrincipal(-stagePlanDom.getLeftAmountComp().getPrincipal());
                changedAmountComp.getAdjustLeftAmountComp().setFee(-stagePlanDom.getLeftAmountComp().getFee());
                changedAmountComp.getAdjustLeftAmountComp().setWarrantyFee(-stagePlanDom.getLeftAmountComp().getWarrantyFee());
                changedAmountComp.getAdjustLeftAmountComp().setPrincipal(-stagePlanDom.getLeftAmountComp().getPrincipal());


                stagePlanDom.getAmountComp().addPrincipal(-stagePlanDom.getLeftAmountComp().getPrincipal());
                stagePlanDom.getAmountComp().addFee(-stagePlanDom.getLeftAmountComp().getFee());
                stagePlanDom.getAmountComp().addWarrantyFee(-stagePlanDom.getLeftAmountComp().getWarrantyFee());
                stagePlanDom.getLeftAmountComp().setPrincipal(0);
                stagePlanDom.getLeftAmountComp().setFee(0);
                stagePlanDom.getLeftAmountComp().setWarrantyFee(0);
                //继续下一个分期判断
            }
        }

    }

    private Integer totalLeftPriceAfterNearPlan(List<RtnGoodsStagePlanDom> stagePlanDomList, RtnGoodsStagePlanDom nearStagePlan) {
        if (nearStagePlan == null) {
            return 0;
        }

        int value = 0;
        for (RtnGoodsStagePlanDom planDom : stagePlanDomList) {
            if (planDom.getStageNo() > nearStagePlan.getStageNo()) {
                value = value + planDom.getLeftAmountComp().getPrincipal();
            }
        }

        return value;
    }

    public void couponRefund(RtnGoodsStagePlanDom stagePlanDom, StagePlanChangedAmountComp changedAmountComp) {
        // 优惠调减 应还调增
        changedAmountComp.adjustCouponFeeForRtn(-stagePlanDom.getCouponAmountComp().getFee());
        changedAmountComp.adjustCouponWarrantyFeeForRtn(-stagePlanDom.getCouponAmountComp().getWarrantyFee());
        // 返现调减
        changedAmountComp.adjustRebateFeeForRtn(-stagePlanDom.canReduceRebateFee());
        changedAmountComp.adjustRebateWarrantyFeeForRtn(-stagePlanDom.canReduceRebateWarrantyFee());
    }
}
