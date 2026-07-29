package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * <p>Packaged the request parameters for the interface:
 * "cn.caijiajia.accountingoperation.controller.ManualDeductionController#repaymentTrial(RepaymentTrialReq)".</p>
 *
 * @author Gintoki-97
 * @version 2019-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = Constants.Service.REPAYMENT_TRIAL_REQUEST_AO)
public class RepaymentTrialReq {

    /*
     * Error message
     */
    private static final String ERROR_MSG_ORDER_NO = "订单号不能为空";
    private static final String ERROR_MSG_BILL_DATE = "账期无效";
    private static final String ERROR_MSG_BUSINESS_TYPE = "业务类型不能为空";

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

    /*
     * Pattern
     */
    private static final String PATTERN_BILL_DATE = "\\d{6}";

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

    @Pattern(regexp = PATTERN_BILL_DATE, message = ERROR_MSG_BILL_DATE)
    @ApiModelProperty(API_MSG_BILL_DATE)
    private String billDate;

    @NotBlank(message = ERROR_MSG_BUSINESS_TYPE)
    @ApiModelProperty(API_MSG_BUSINESS_TYPE)
    private String businessType;

    @ApiModelProperty(API_MSG_CAL_TYPE)
    private String calType;

    @ApiModelProperty(API_MSG_CHANNEL)
    private String channel;
}