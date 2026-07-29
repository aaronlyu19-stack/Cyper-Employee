package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ManualDeductionQueryBo {

    /*
     * API document message
     */
    private static final String API_MSG_UID = "用户 ID";
    private static final String API_MSG_DEDUCTION_DATE = "扣款日期";
    private static final String API_MSG_DEDUCTION_TIME = "扣款时间";
    private static final String API_MSG_NAME = "用户姓名";
    private static final String API_MSG_IDENTIFICATION_NO = "身份证号";
    private static final String API_MSG_MOBILE = "手机号";
    private static final String API_MSG_ORDER_NO = "订单号";
    private static final String API_MSG_CARD_NO = "扣款卡卡号";
    private static final String API_MSG_CARD_BANK = "扣款卡所属银行";
    private static final String API_MSG_DEDUCTION_AMOUNT = "扣款金额";
    private static final String API_MSG_DEDUCTION_STATUS = "扣款状态";
    private static final String API_MSG_DEDUCTION_MSG = "扣款信息";
    private static final String API_MSG_OPERATOR = "操作人";
    private static final String API_MSG_CHANNEL = "扣款通道";

    private static final String API_MSG_CUSTOMER_NO = "客户号";

    @ApiModelProperty(API_MSG_UID)
    private String uid;

    @ApiModelProperty(API_MSG_NAME)
    private String name;

    @ApiModelProperty(API_MSG_CUSTOMER_NO)
    private String customerNo;

    @ApiModelProperty(API_MSG_IDENTIFICATION_NO)
    private String identificationNo;

    @ApiModelProperty(API_MSG_MOBILE)
    private String mobile;

    @ApiModelProperty(API_MSG_CARD_NO)
    private String cardNo;

    @ApiModelProperty(API_MSG_CARD_BANK)
    private String bankName;

    @ApiModelProperty(API_MSG_ORDER_NO)
    private String orderNo;

    @ApiModelProperty(API_MSG_OPERATOR)
    private String operator;

    @ApiModelProperty(API_MSG_DEDUCTION_AMOUNT)
    private Integer deductionAmount;

    @ApiModelProperty(API_MSG_DEDUCTION_STATUS)
    private String deductionStatus;

    @ApiModelProperty(API_MSG_DEDUCTION_MSG)
    private String message;

    @ApiModelProperty(API_MSG_DEDUCTION_DATE)
    private String deductionDate;

    @ApiModelProperty(API_MSG_DEDUCTION_TIME)
    private String deductionTime;

    @ApiModelProperty(API_MSG_CHANNEL)
    private String channel;
}
