package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * <p>Contains the request parameters for the interface:
 * "cn.caijiajia.tradeorder.controller.RepaymentController#repaymentByRepayengine",
 * some of the parameter has the default value in "Manual Deduct" service.</p>
 *
 * <p>The original request parameters entity class could be found in the:
 * "cn.caijiajia.repayengine.common.req.RepayApplySubmitReq" class in
 * "tradeorder" system.</p>
 *
 * @author Gintoki-97
 * @version 2019-02-22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = Constants.Service.REPAY_APPLY_SUBMIT_REQUEST_TRADEORDER)
public class RepayApplySubmitReq {

    /*
     * Error message
     */
    private static final String ERROR_MSG_UID = "用户 ID(uid) 不能为空";
    private static final String ERROR_MSG_REQUEST_SOURCE = "请求来源(requestSource)不能为空";
    private static final String ERROR_MSG_REPAY_AMOUNT = "还款金额(repayAmount)不能为空";
    private static final String ERROR_MSG_PAY_AMOUNT = "单次支付金额(payAmount)不能为空";
    private static final String ERROR_MSG_ORDER_NO = "订单号(orderNo)不能为空";
    private static final String ERROR_MSG_STAGE_PLAN_NO = "分期订单号(stagePlanNo)不能为空";
    private static final String ERROR_MSG_STAGE_PLAN_AMOUNT = "分期计划金额(stagePlanAmount)不能为空";

    /*
     * API document message
     */
    private static final String API_MSG_REQUEST_SOURCE = "请求来源";
    private static final String API_MSG_BIZ_SERIAL = "扣款流⽔号，由 AO 负责生成记录";
    private static final String API_MSG_REPAY_AMOUNT = "还款金额（单位分）";
    private static final String API_MSG_REPAY_TYPE = "还款类型";
    private static final String API_MSG_REPAY_WAY = "还款方式";
    private static final String API_MSG_STAGE_PLAN_LIST = "还款分期列表";
    private static final String API_MSG_PAY_LIST = "支付信息列表";
    private static final String API_MSG_PAY_TYPE = "支付方式类型";
    private static final String API_MSG_PAY_INSTRUMENT_NO = "支付方式号码，根据PayType的不同，该字段有不同的含义";
    private static final String API_MSG_PAY_AMOUNT = "单次支付金额（单位分）";
    private static final String API_MSG_ORDER_NO = "订单号";
    private static final String API_MSG_STAGE_PLAN_NO = "分期订单号";
    private static final String API_MSG_STAGE_PLAN_AMOUNT = "单个分期计划金额（单位分）";


    @NotBlank(message = ERROR_MSG_UID)
    private String uid;

    @NotBlank(message = ERROR_MSG_REQUEST_SOURCE)
    @ApiModelProperty(API_MSG_REQUEST_SOURCE)
    private String requestSource = Constants.REQUEST_SOURCE;

    /**
     * The 'tradeorder' system required this field to ensure that the field should be unique and unrepeatable commit.
     */
    @ApiModelProperty(API_MSG_BIZ_SERIAL)
    private String bizSerial;

    @NotNull(message = ERROR_MSG_REPAY_AMOUNT)
    @ApiModelProperty(API_MSG_REPAY_AMOUNT)
    private Integer repayAmount;

    /**
     * The repayment type, in "manual deduct" service this field is always "BY_STAGE_PLAN"（根据分期维度还款）.
     * It could be found in cn.caijiajia.repayengine.common.bo.repaysubmit.RepayType in "tradeorder" system.
     */
    @ApiModelProperty(API_MSG_REPAY_TYPE)
    private String repayType;

    /**
     * The repayment way, in "manual deduct" service this field is always "MANUAL_DEDUCT"（人工扣款）.
     * It could be found in cn.caijiajia.repayengine.common.bo.repaysubmit.RepayWay in "tradeorder" system.
     */
    //
    @ApiModelProperty(API_MSG_REPAY_WAY)
    private String repayWay;

    @ApiModelProperty(API_MSG_STAGE_PLAN_LIST)
    private List<StagePlanItem> stagePlanItemList;

    @ApiModelProperty(API_MSG_PAY_LIST)
    private List<PayItem> payItemList;

    /**
     * 扩展信息
     */
    private Map<String, String> extInfoMap;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PayItem {

        /**
         * The pay type, in "manual deduct" service this field is always "DEBIT_CARD"（银行卡扣款）.
         * It could be found in cn.caijiajia.repayengine.common.bo.repaysubmit.PayType in "tradeorder" system.
         */
        @ApiModelProperty(API_MSG_PAY_TYPE)
        private String payType = Constants.PAY_TYPE_DEBIT_CARD;

        /**
         * In "manual deduct" service this field is means bank card no（银行卡号）.
         */
        @ApiModelProperty(API_MSG_PAY_INSTRUMENT_NO)
        private String payInstrumentNo;

        /**
         * Amount paid in a single pay item
         */
        @NotNull(message = ERROR_MSG_PAY_AMOUNT)
        @ApiModelProperty(API_MSG_PAY_AMOUNT)
        private Integer payAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanItem {

        @NotBlank(message = ERROR_MSG_ORDER_NO)
        @ApiModelProperty(API_MSG_ORDER_NO)
        private String orderNo;

        @NotBlank(message = ERROR_MSG_STAGE_PLAN_NO)
        @ApiModelProperty(API_MSG_STAGE_PLAN_NO)
        private String stagePlanNo;

        @NotNull(message = ERROR_MSG_STAGE_PLAN_AMOUNT)
        @ApiModelProperty(API_MSG_STAGE_PLAN_AMOUNT)
        private Integer amount;
    }
}