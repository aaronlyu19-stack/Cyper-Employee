package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ManualDeductionQueryInput {

    /*
     * API document message
     */
    private static final String API_MSG_UID = "用户 ID";
    private static final String API_MSG_NAME = "用户姓名";
    private static final String API_MSG_CUSTOMER_NO = "客户号";
    private static final String API_MSG_IDENTIFICATION_NO = "身份证号";
    private static final String API_MSG_MOBILE = "手机号";
    private static final String API_MSG_CARD_NO = "扣款卡卡号";
    private static final String API_MSG_ORDER_NO = "订单号";
    private static final String API_MSG_OPERATOR = "操作人";
    private static final String API_MSG_DEDUCTION_STATUS = "扣款状态";
    private static final String API_MSG_START_DATE = "扣款日期上限";
    private static final String API_MSG_END_DATE = "扣款日期下限";
    private static final String API_MSG_CHANNEL = "扣款通道";
    private static final String API_MSG_BILL_DATE = "账期";
    private static final String API_MSG_CARD_ID = "扣款卡 ID";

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

    @ApiModelProperty(API_MSG_ORDER_NO)
    private String orderNo;

    @ApiModelProperty(API_MSG_OPERATOR)
    private String operator;

    @ApiModelProperty(API_MSG_DEDUCTION_STATUS)
    private String status;

    @ApiModelProperty(API_MSG_START_DATE)
    private String startDate;

    @ApiModelProperty(API_MSG_END_DATE)
    private String endDate;

    @ApiModelProperty(API_MSG_BILL_DATE)
    private String billDate;

    @ApiModelProperty(API_MSG_CHANNEL)
    private String channel;

    @ApiModelProperty(API_MSG_CARD_ID)
    private String cardId;

    // Pagination

    private Integer currentPage;

    private Integer pageSize;
}
