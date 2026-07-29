package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpFirstReasonType;
import cn.caijiajia.accountingoperation.domain.RefundCompensationOrder;
import cn.caijiajia.accountingoperation.domain.RefundCompensationOrderLog;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.Date;

/**
 * @author yuyizhao
 */
@Setter
@Getter
@Slf4j
public class RefundCompensationBo {
    /*** 数据库的金额 ***/
    private RefundCompensationOrder compensationOrder;
    /*** 数据库的金额 ***/
    private RefundCompensationOrderLog compensationOrderLog;
    /*** Loan实时计算的金额 ***/
    private RefundLoanRepaidBo loanRepaidBo;
    /*** RE提前结清退款状态 ***/
    private RefundStatus reRefundStatus;

    /*** 客户还款已退金额 ***/
    private int repayRefundedAmount;
    /*** 客户还款可退金额 ***/
    private int repayRefundableAmount;
    /*** 还款返现已退金额 ***/
    private int rebateRefundedAmount;
    /*** 还款返现可退金额 ***/
    private int rebateRefundableAmount;

    //优惠券返现已退
    private int couponRefundedAmount;

    //优惠券返现可退
    private int couponRefundableAmount;

    private String uid;

    /**
     * 是否归档
     */
    private Boolean isHbaseSource;

    /***
     * 计算可退和实退
     */
//    public void calculate() {
//        repayRefundedAmount = calculateRepayRefundedAmount();
//        repayRefundableAmount = calculateRepayRefundableAmount();
//        rebateRefundedAmount = calculateRebateRefundedAmount();
//        rebateRefundableAmount = calculateRebateRefundableAmount();
//    }

    /**
     * 客户还款可退金额
     */
//    private int calculateRepayRefundableAmount() {
//        //（已还利息+已还担保费+已还提前结清手续费+已还违约金+已还罚息-客户还款已退金额（人工AO退款-还款返现应退金额（提前结清应退金额)
//        int sum = 0;
//        sum += AmountUtil.null2Zero(loanRepaidBo.getRepaidFee());
//        sum += AmountUtil.null2Zero(loanRepaidBo.getRepaidWarrantyFee());
//        sum += AmountUtil.null2Zero(loanRepaidBo.getRepaidPrepaymentFee());
//        sum += AmountUtil.null2Zero(loanRepaidBo.getRepaidLateFee());
//        sum += AmountUtil.null2Zero(loanRepaidBo.getRepaidInterest());
//        sum -= repayRefundedAmount;
//        sum -= loanRepaidBo.getRebateRefundableAmount();
//        if(sum < 0){
//            log.info("repayRefundedAmount={} rebateRefundableAmount={}",repayRefundedAmount,
//                    loanRepaidBo.getRebateRefundableAmount());
//        }
//        Checker.checkArgument(sum >= 0, "客户还款可退金额计算结果异常");
//        return sum;
//    }


    /**
     * 客户还款已退金额
     */
    private int calculateRepayRefundedAmount() {
        return loanRepaidBo.getCompensateRefundedAmount();
    }

    /**
     * 还款返现可退金额
     */
//    private int calculateRebateRefundableAmount() {
//        //应退（提前结清应退）-已退(提前结清） - AO已退金额
//        int sum = loanRepaidBo.getRebateRefundableAmount();
//        sum -= rebateRefundedAmount;
//        if(sum < 0){
//            log.info("RebateRefundableAmount={} rebateRefundedAmount={}",loanRepaidBo.getRebateRefundableAmount(),
//                    rebateRefundedAmount);
//        }
//        Checker.checkArgument(sum >= 0, "客户还款可退金额计算结果异常");
//        return sum;
//    }

    /**
     * 还款返现已退金额
     */
    private int calculateRebateRefundedAmount() {
        return loanRepaidBo.getRebateRefundedAmount();
    }

    public void check(RefundChargeUpFirstReasonType firstReasonType, int refundAmount) {
        log.info("firstReasonType = {}, refundAmount = {}", JSON.toJSONString(firstReasonType), refundAmount);
        if (firstReasonType == RefundChargeUpFirstReasonType.REFUND_REMITTANCE) {
            //loan提前结清应退金额>0 且 Loan提前结清已退金额=0
            boolean result = loanRepaidBo.getRebateRefundableAmount() > 0
                    && loanRepaidBo.getRebateRefundedAmount() == 0;
            Checker.checkArgument(result, "不允许还款返现退款，可能还款返现正在退款中或已退款");
            //退款金额=loan提前结清应退金额
            Checker.checkArgument(refundAmount == rebateRefundableAmount, "退票重汇—还款返现退款，则退款金额必须等于还款返现可退金额");
        } else if(firstReasonType == RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE){
            log.info("refundAmount = {}, couponRefundableAmount = {}", refundAmount, couponRefundableAmount);
            // 优惠返现重汇
            Checker.checkAndThrowException(refundAmount > couponRefundableAmount, "优惠返现重汇,退款金额不能大于优惠返现可退金额");
        } else {
            log.info("refundAmount = {}, repayRefundableAmount = {}", refundAmount, repayRefundableAmount);
            Checker.checkArgument(refundAmount <= repayRefundableAmount, "退款金额不能大于客户还款可退金额");
        }
    }

    public boolean calculateRefundable() {
        return compensationOrder == null || StringUtils.equalsIgnoreCase(compensationOrder.getRefundable(), Boolean.TRUE.toString());
    }

    public void updateOrderAndLog(String refundNo, RefundChargeUpFirstReasonType firstReasonType, int refundAmount) {
        if (compensationOrder == null) {
            compensationOrder = new RefundCompensationOrder();
            compensationOrder.setOrderNo(loanRepaidBo.getOrderNo());
            compensationOrder.setCreatedAt(new Date());
            compensationOrder.setRepayRefundedAmount(0);
            compensationOrder.setRebateRefundedAmount(0);
        }
        updateRefundedAmount(firstReasonType, refundAmount);
        compensationOrderLog = new RefundCompensationOrderLog();
        BeanUtils.copyProperties(loanRepaidBo, compensationOrderLog);
        compensationOrderLog.setRefundNo(refundNo);
        if (reRefundStatus != null) {
            compensationOrderLog.setReRefundStatus(reRefundStatus.name());
        }
        compensationOrderLog.setRebateRefundableAmount(rebateRefundableAmount);
        compensationOrderLog.setRebateRefundedAmount(rebateRefundedAmount);
        compensationOrderLog.setRepayRefundableAmount(repayRefundableAmount);
        compensationOrderLog.setRepayRefundedAmount(repayRefundedAmount);
        compensationOrderLog.setUid(uid);
        compensationOrderLog.setAmount(refundAmount);
    }

    private void updateRefundedAmount(RefundChargeUpFirstReasonType firstReasonType, int refundAmount) {
        compensationOrder.setRefundable(Boolean.FALSE.toString());
        if (firstReasonType == RefundChargeUpFirstReasonType.REFUND_REMITTANCE) {
            compensationOrder.setRebateRefundedAmount(compensationOrder.getRebateRefundedAmount() + refundAmount);
        } else {
            compensationOrder.setRepayRefundedAmount(compensationOrder.getRepayRefundedAmount() + refundAmount);
        }
    }

    public void rollbackRefundedAmount(RefundChargeUpFirstReasonType firstReasonType, int refundAmount) {
        Checker.checkArgument(compensationOrder.getRefundable().equalsIgnoreCase(Boolean.FALSE.toString()), "补偿退款状态更新异常");
        compensationOrder.setRefundable(Boolean.TRUE.toString());
        if (firstReasonType == RefundChargeUpFirstReasonType.REFUND_REMITTANCE) {
            compensationOrder.setRebateRefundedAmount(compensationOrder.getRebateRefundedAmount() - refundAmount);
        } else {
            compensationOrder.setRepayRefundedAmount(compensationOrder.getRepayRefundedAmount() - refundAmount);
        }
        Checker.checkArgument(compensationOrder.getRepayRefundedAmount() >= 0
                && compensationOrder.getRepayRefundedAmount() >= 0, "补偿退款金额更新异常");
    }

    private boolean reRefundFailed() {
        return reRefundStatus != null && reRefundStatus == RefundStatus.REFUND_FAILED;
    }

}
