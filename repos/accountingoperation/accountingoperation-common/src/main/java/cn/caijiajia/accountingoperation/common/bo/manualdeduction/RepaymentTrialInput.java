package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentTrialInput {

    /*
     * API document message
     */
    private static final String API_MSG_UID = "用户 ID";
    private static final String API_MSG_NAME = "用户姓名";
    private static final String API_MSG_CUSTOMER_NO = "客户号";
    private static final String API_MSG_IDENTIFICATION_NO = "身份证号";
    private static final String API_MSG_MOBILE = "手机号";
    private static final String API_MSG_ORDER_NO = "订单号";
    private static final String API_MSG_EXCEED_STATUS = "逾期状态";
    private static final String API_MSG_TRIAL_DATE = "试算日期";
    private static final String API_MSG_BILL_DATE = "账单日期";
    private static final String API_MSG_BUSINESS_TYPE = "业务类型";
    private static final String API_MSG_CAL_TYPE = "（REPAY: 应还欠款试算，过滤 trialDate；REST: 剩余欠款试算，不过滤 trialDate；）";
    private static final String API_MSG_CHANNEL = "业务类型";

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

    @ApiModelProperty(API_MSG_ORDER_NO)
    private String orderNo;

    @ApiModelProperty(API_MSG_EXCEED_STATUS)
    private String exceedStatus;

    @ApiModelProperty(API_MSG_TRIAL_DATE)
    private String trialDate;

    @ApiModelProperty(API_MSG_BILL_DATE)
    private String billDate;

    @ApiModelProperty(API_MSG_BUSINESS_TYPE)
    private String businessType;

    @ApiModelProperty(API_MSG_CAL_TYPE)
    private String calType;

    @ApiModelProperty(API_MSG_CHANNEL)
    private String channel;
}