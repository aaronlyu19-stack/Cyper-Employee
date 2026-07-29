package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.loan.common.req.order.OrderInfo;
import cn.caijiajia.loanutil.bo.CardBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@ApiModel(description = Constants.Service.REPAYMENT_TRIAL_RESPONSE_ORDER_INFO_AO)
public class OrderInfoBo extends OrderInfo {

    /*
     * API document message
     */
    private static final String API_MSG_TOTAL = "本次应还小计";
    private static final String API_MSG_REPAYMENT_TYPE = "还款类型，预留给还享花的字段";
    private static final String API_MSG_LEFT_WARRANTY_FEE = "当前订单本次应还担保费";
    private static final String API_MSG_LEFT_EARLY_SETTLE_FEE = "当前订单本次应还提前结清手续费";
    private static final String API_MSG_TOTAL_AMOUNT = "当前订单的本次应还总金额";
    private static final String API_MSG_MERCHANT_FEE = "当前订单的服务费总额";
    private static final String API_MSG_LEFT_MERCHANT_FEE = "当前订单本次应还服务费总额";
    private static final String API_MSG_ANY_REPAY_FLAG = "随借随还特殊扣款标记（此标记标识订单不允许部分分期扣款）";
    private static final String API_MSG_DEBIT_CARD_LIST = "扣款卡列表";
    private static final String API_MSG_FUNDS_DEFAULT_DEBIT_CARD = "资方下默认扣款卡";
    private static final String API_MSG_SUPPORT_PART_DEDUCTION = "支持部分扣款";
    private static final String API_MSG_DIFFERENCE_AMOUNT = "资方试算应还款额和loan试算应还款差值";

    @ApiModelProperty(API_MSG_REPAYMENT_TYPE)
    private String repaymentType;

    @ApiModelProperty(API_MSG_TOTAL_AMOUNT)
    private Integer totalAmount;

    @ApiModelProperty(API_MSG_LEFT_WARRANTY_FEE)
    private Integer leftWarrantyFee;

    @ApiModelProperty(API_MSG_LEFT_EARLY_SETTLE_FEE)
    private Integer leftEarlySettleFee;

    @ApiModelProperty(API_MSG_MERCHANT_FEE)
    private Integer merchantFee;

    @ApiModelProperty(API_MSG_LEFT_MERCHANT_FEE)
    private Integer leftMerchantFee;

    @ApiModelProperty(API_MSG_TOTAL)
    private Integer total;

    @ApiModelProperty(API_MSG_ANY_REPAY_FLAG)
    private Boolean anyRepayFlag;

    @ApiModelProperty("是否置灰")
    private Boolean grayFlag;

    @ApiModelProperty(API_MSG_DEBIT_CARD_LIST)
    private List<CardBo> debitCardList;

    @ApiModelProperty(API_MSG_FUNDS_DEFAULT_DEBIT_CARD)
    private CardBo fundsDefaultDebitgCard;

    /**
     * 资方试算应还款总额 - loan订单中（所有分期剩余利息 + 剩余本金 + 剩余保费）
     */
    @ApiModelProperty(API_MSG_DIFFERENCE_AMOUNT)
    private Integer differenceAmount = 0;

    @ApiModelProperty(API_MSG_SUPPORT_PART_DEDUCTION)
    private Boolean supportPartDeduction;

    @ApiModelProperty("是否可以手动输入金额")
    private Boolean supportManualInputAmount;

    @Data
    @EqualsAndHashCode(callSuper = true)
    @NoArgsConstructor
    public class PlanInfoBo extends PlanInfo {

        private static final String API_MSG_EARLY_SETTLE_FEE = "当前分期提前结清手续费";

        @ApiModelProperty(API_MSG_REPAYMENT_TYPE)
        private String repaymentType;

        @ApiModelProperty(API_MSG_TOTAL)
        private Integer total;

        @ApiModelProperty(API_MSG_EARLY_SETTLE_FEE)
        private Integer leftEarlySettleFee;
    }
}