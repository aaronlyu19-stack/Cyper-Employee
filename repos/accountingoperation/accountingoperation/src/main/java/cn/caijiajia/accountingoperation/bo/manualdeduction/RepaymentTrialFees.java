package cn.caijiajia.accountingoperation.bo.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * This class used to store the total fees for current
 * repayment trail, summary of data for each stage plan.
 *
 * @author Gintoki-97
 * @version 2019-03-06
 */
@Data
public class RepaymentTrialFees {

    /*
     * API document message
     */
    private static final String API_MSG_TOTAL_LEFT_AMOUNT = "分期应还总金额";
    private static final String API_MSG_TOTAL_AMOUNT = "本次应还总金额";
    private static final String API_MSG_TOTAL_PRINCIPAL = "本金总额";
    private static final String API_MSG_TOTAL_FEE = "手续费总额";
    private static final String API_MSG_TOTAL_WARRANTY_FEE = "担保费总额";
    private static final String API_MSG_TOTAL_INTEREST = "罚息总额";
    private static final String API_MSG_TOTAL_LATE_FEE = "滞纳金总额";
    private static final String API_MSG_TOTAL_EARLY_SETTLE_FEE = "提前结清手续费总额";
    private static final String API_MSG_TOTAL_MERCHANT_FEE = "服务费总额";

    @ApiModelProperty(API_MSG_TOTAL_LEFT_AMOUNT)
    private int totalLeftAmount;

    @ApiModelProperty(API_MSG_TOTAL_AMOUNT)
    private int totalAmount;

    @ApiModelProperty(API_MSG_TOTAL_PRINCIPAL)
    private int totalPrincipal;

    @ApiModelProperty(API_MSG_TOTAL_FEE)
    private int totalFee;

    @ApiModelProperty(API_MSG_TOTAL_WARRANTY_FEE)
    private int totalWarrantyFee;

    @ApiModelProperty(API_MSG_TOTAL_INTEREST)
    private int totalInterest;

    @ApiModelProperty(API_MSG_TOTAL_LATE_FEE)
    private int totalLateFee;

    @ApiModelProperty(API_MSG_TOTAL_EARLY_SETTLE_FEE)
    private int totalEarlySettleFee;

    @ApiModelProperty(API_MSG_TOTAL_MERCHANT_FEE)
    private int totalMerchantFee;

    public RepaymentTrialFees appendTotalLeftAmount(Integer leftAmount) {
        this.totalLeftAmount += (leftAmount == null ? 0 : leftAmount);
        return this;
    }

    public RepaymentTrialFees appendTotalAmount(Integer amount) {
        this.totalAmount += (amount == null ? 0 : amount);
        return this;
    }

    public RepaymentTrialFees appendTotalPrincipal(Integer principal) {
        this.totalPrincipal += (principal == null ? 0 : principal);
        return this;
    }

    public RepaymentTrialFees appendTotalFee(Integer fee) {
        this.totalFee += (fee == null ? 0 : fee);
        return this;
    }

    public RepaymentTrialFees appendTotalWarrantyFee(Integer warrantyFee) {
        this.totalWarrantyFee += (warrantyFee == null ? 0 : warrantyFee);
        return this;
    }

    public RepaymentTrialFees appendTotalInterest(Integer interest) {
        this.totalInterest += (interest == null ? 0 : interest);
        return this;
    }

    public RepaymentTrialFees appendTotalLateFee(Integer lateFee) {
        this.totalLateFee += (lateFee == null ? 0 : lateFee);
        return this;
    }

    public RepaymentTrialFees appendTotalEarlySettleFee(Integer earlySettleFee) {
        this.totalEarlySettleFee += (earlySettleFee == null ? 0 : earlySettleFee);
        return this;
    }

    public RepaymentTrialFees appendTotalMerchantFee(Integer merchantFee) {
        this.totalMerchantFee += (merchantFee == null ? 0 : merchantFee);
        return this;
    }
}