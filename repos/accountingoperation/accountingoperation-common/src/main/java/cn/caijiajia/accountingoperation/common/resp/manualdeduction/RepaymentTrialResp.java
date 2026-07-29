package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.kuaiyu.ManualFeeInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.LoanFeeTrailBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.OrderInfoBo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.loanutil.bo.CardBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = Constants.Service.REPAYMENT_TRIAL_RESPONSE_AO)
public class RepaymentTrialResp {

    /*
     * API document message
     */
    private static final String API_MSG_CUSTOMER_NO = "客户号";
    private static final String API_MSG_NAME = "用户名";
    private static final String API_MSG_IDENTIFICATION_NO = "身份证号";
    private static final String API_MSG_MOBILE = "手机号";
    private static final String API_MSG_DEFAULT_DEBIT_CARD_ID = "默认扣款卡 ID";
    private static final String API_MSG_DEFAULT_DEBIT_CARD_NO = "默认扣款卡号";
    private static final String API_MSG_UID = "用户 ID";
    private static final String API_MSG_LEFT_AMOUNT = "本次试算应还总额，应还试算金额以此字段为准";
    private static final String API_MSG_TOTAL_AMOUNT = "全部应还总额";
    private static final String API_MSG_LEFT_PRINCIPAL = "本金总额";
    private static final String API_MSG_LEFT_FEE = "手续费总额";
    private static final String API_MSG_LEFT_LATE_FEE = "滞纳金总额";
    private static final String API_MSG_LEFT_INTEREST = "罚息总额";
    private static final String API_MSG_LEFT_WARRANTY = "担保费总额";
    private static final String API_MSG_EARLY_SETTLE_FEE = "提前结清手续费总额";
    private static final String API_MSG_MERCHANT_FEE = "服务费总额";
    private static final String API_MSG_ORDER_INFO_LIST = "订单详情列表";
    private static final String API_MSG_DEBIT_CARD_LIST = "扣款卡列表";
    private static final String API_MSG_DIFFERENCE_AMOUNT = "资方试算应还款额和loan试算应还款差值";
    private static final String API_MSG_LOAN_FEE_TRAIL_LIST = "试算服务费列表";

    @ApiModelProperty(API_MSG_CUSTOMER_NO)
    private String customerNo;

    @ApiModelProperty(API_MSG_NAME)
    private String name;

    @ApiModelProperty(API_MSG_IDENTIFICATION_NO)
    private String identificationNo;

    @ApiModelProperty(API_MSG_MOBILE)
    private String mobile;

    @ApiModelProperty(API_MSG_DEFAULT_DEBIT_CARD_ID)
    private String defaultDebitCardId;

    @ApiModelProperty(API_MSG_DEFAULT_DEBIT_CARD_NO)
    private String defaultDebitCardNo;

    @ApiModelProperty(API_MSG_UID)
    private String uid;

    @ApiModelProperty(API_MSG_LEFT_AMOUNT)
    private Integer leftAmount;

    @ApiModelProperty(API_MSG_TOTAL_AMOUNT)
    private Integer totalAmount;

    @ApiModelProperty(API_MSG_LEFT_PRINCIPAL)
    private Integer leftPrincipal;

    @ApiModelProperty(API_MSG_LEFT_FEE)
    private Integer leftFee;

    @ApiModelProperty(API_MSG_LEFT_LATE_FEE)
    private Integer leftLateFee;

    @ApiModelProperty(API_MSG_LEFT_INTEREST)
    private Integer leftInterest;

    @ApiModelProperty(API_MSG_LEFT_WARRANTY)
    private Integer leftWarranty;

    @ApiModelProperty(API_MSG_EARLY_SETTLE_FEE)
    private Integer leftEarlySettleFee;

    @ApiModelProperty(API_MSG_ORDER_INFO_LIST)
    private List<OrderInfoBo> orderInfoList;

//    @ApiModelProperty(API_MSG_DEBIT_CARD_LIST)
//    private List<CardBo> debitCardList;

    @ApiModelProperty(API_MSG_LOAN_FEE_TRAIL_LIST)
    private List<LoanFeeTrailBo> loanFeeTrailList;

    @ApiModelProperty("快鱼费用信息")
    private List<ManualFeeInfo> manualFeeInfos;

    @ApiModelProperty("服务费扣款卡列表")
    private List<CardBo> debitCardList;

    @ApiModelProperty("是否为新试算")
    private Boolean newFlag = false;

    @ApiModelProperty("订单维度是否为新试算")
    private Map<String, Boolean> orderNoTrialMap;

}