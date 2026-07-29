package cn.caijiajia.accountingoperation.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * @author yuyizhao
 */
@Setter
@Getter
public class RefundLoanRepaidBo {
    private String orderNo;
    private String uid;
    private String name;
    private String identificationNo;
    private String debitCard;
    private String mobile;
    private String bank;
    private String bankName;
    private String payee;
    private String businessType;
    private int repaidPrincipal;
    private int repaidFee;
    private int repaidWarrantyFee;
    private int repaidPrepaymentFee;
    private int repaidLateFee;
    private int repaidInterest;
    private int repaidAmcFee;

    //提前结清应退金额
    private int rebateRefundableAmount;
    //提前结清已退金额
    private int rebateRefundedAmount;

    private int compensateRefundedAmount;

    /**
     * 已结清分期优惠返现应退金额
     */
    int schdTotRebateAmt;

    /**
     * 已结清分期优惠返现已退金额
     */
    int rebatedAmt;

}
