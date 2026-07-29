package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.kuaiyu.ManualFeeInfo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.loanutil.bo.CardBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;
import java.util.Map;

/**
 * <p>Packaged the request parameters for the interface:
 * "cn.caijiajia.accountingoperation.controller.ManualDeductionController#manualDeduction(ManualDeductionReq)".</p>
 *
 * @author Gintoki-97
 * @version 2019-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(description = Constants.Service.MANUAL_DEDUCT_REQUEST_AO)
public class ManualDeductionReq {

    /*
     * Error message
     */
    private static final String ERROR_MSG_ORDER_NO = "订单号(orderNo)不能为空";
    private static final String ERROR_MSG_DEDUCT_AMOUNT = "扣款金额无效";
    private static final String ERROR_MSG_STAGE_PLAN_LIST = "分期计划号不能为空";
    private static final String ERROR_MSG_OPERATOR = "操作人不能为空";
    private static final String ERROR_MSG_DEDUCT_CARD_ID = "扣款卡 ID 不能为空";
    private static final String ERROR_MSG_BUSINESS_TYPE = "业务类型不能为空";
    private static final String ERROR_MSG_BILL_DATE = "账期无效";

    /*
     * API document message
     */
    private static final String API_MSG_CUSTOMER_NO = "客户号";
    private static final String API_MSG_CALCULATE_TYPE = "计算类型";
    private static final String API_MSG_ORDER_NO = "订单号";
    private static final String API_MSG_DEDUCT_AMOUNT = "扣款金额";
    private static final String API_MSG_OPERATOR = "操作人";
    private static final String API_MSG_DEDUCT_CARD_ID = "扣款卡 ID";
    private static final String API_MSG_DEDUCT_CARD_NO = "扣款卡卡号";
    private static final String API_MSG_STAGE_PLAN_NO_LIST = "分期计划号列表";
    private static final String API_MSG_BIZ_TYPE = "业务类型";
    private static final String API_MSG_BILL_DATE = "账单日期";
    private static final String API_MSG_ALLOCATION_TAG = "分摊标记";

    /*
     * Pattern
     */
    private static final String PATTERN_BILL_DATE = "\\d{6}";

    @ApiModelProperty(API_MSG_CUSTOMER_NO)
    private String customerNo;

    /**
     * Calculate type of current request, it just have two values: REPAY（应还欠款试算）, REST（剩余欠款试算）
     * It could be found in cn.caijiajia.loanutil.enums.TrialCalType in "loan" system.
     */
    @ApiModelProperty(API_MSG_CALCULATE_TYPE)
    private String calType;

    @NotBlank(message = ERROR_MSG_ORDER_NO)
    @ApiModelProperty(API_MSG_ORDER_NO)
    private String orderNo;

    @NotNull(message = ERROR_MSG_DEDUCT_AMOUNT)
    @Min(value = 0, message = ERROR_MSG_DEDUCT_AMOUNT)
    @ApiModelProperty(API_MSG_DEDUCT_AMOUNT)
    private Integer deductAmount;

    @NotBlank(message = ERROR_MSG_OPERATOR)
    @ApiModelProperty(API_MSG_OPERATOR)
    private String operator;

    @NotBlank(message = ERROR_MSG_DEDUCT_CARD_ID)
    @ApiModelProperty(API_MSG_DEDUCT_CARD_ID)
    private String deductCardId;

    @ApiModelProperty(API_MSG_DEDUCT_CARD_NO)
    private String deductCardNo;

    @NotBlank(message = ERROR_MSG_BUSINESS_TYPE)
    @ApiModelProperty(API_MSG_BIZ_TYPE)
    private String businessType;

    @Pattern(regexp = PATTERN_BILL_DATE, message = ERROR_MSG_BILL_DATE)
    @ApiModelProperty(API_MSG_BILL_DATE)
    private String billDate;

    @ApiModelProperty(API_MSG_ALLOCATION_TAG)
    private Boolean allocationTag;

    @ApiModelProperty(API_MSG_STAGE_PLAN_NO_LIST)
    private List<String> stagePlanNoList;

    @ApiModelProperty("快鱼分期期数")
    private List<Integer> stageNos;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("快鱼费用信息")
    private List<ManualFeeInfo> manualFeeInfos;

    @ApiModelProperty("是否为新试算")
    private Boolean newFlag = false;

    @ApiModelProperty("订单维度是否为新试算")
    private Map<String, Boolean> orderNoTrialMap;

}