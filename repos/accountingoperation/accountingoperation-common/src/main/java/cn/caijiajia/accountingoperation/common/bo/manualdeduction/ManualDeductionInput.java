package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.kuaiyu.ManualFeeInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ManualDeductionInput {

    /*
     * API document message
     */
    private static final String API_MSG_CUSTOMER_NO = "客户号";
    private static final String API_MSG_CALCULATE_TYPE = "计算类型";
    private static final String API_MSG_ORDER_NO = "订单号";
    private static final String API_MSG_DEDUCT_AMOUNT = "扣款金额";
    private static final String API_MSG_TOTAL_AMOUNT = "本次扣款应扣总金额";
    private static final String API_MSG_OPERATOR = "操作人";
    private static final String API_MSG_DEDUCT_CARD_ID = "扣款卡 ID";
    private static final String API_MSG_DEDUCT_CARD_NO = "扣款卡卡号";
    private static final String API_MSG_STAGE_PLAN_NO_LIST = "分期计划号列表";
    private static final String API_MSG_BIZ_TYPE = "业务类型";
    private static final String API_MSG_BILL_DATE = "账单日期";
    private static final String API_MSG_ALLOCATION_TAG = "分摊标记";

    private static final String API_MSG_BIZ_SERIAL = "扣款流⽔号，由 AO 负责生成记录";
    private static final String API_MSG_UID = "被扣款用户 ID";
    private static final String API_MSG_DEDUCT_DETAIL = "扣款详情 JSON";
    private static final String API_MSG_HANDLE_STATUS = "tradeorder 处理状态";
    private static final String API_MSG_SUBMIT_TRADE_NO = "tradeorder 扣款提交编号";

    @ApiModelProperty(API_MSG_CUSTOMER_NO)
    private String customerNo;

    @ApiModelProperty(API_MSG_CALCULATE_TYPE)
    private String calType;

    @ApiModelProperty(API_MSG_ORDER_NO)
    private String orderNo;

    @ApiModelProperty(API_MSG_DEDUCT_AMOUNT)
    private Integer deductAmount;

    @ApiModelProperty(API_MSG_TOTAL_AMOUNT)
    private Integer totalAmount;

    @ApiModelProperty(API_MSG_OPERATOR)
    private String operator;

    @ApiModelProperty(API_MSG_DEDUCT_CARD_ID)
    private String deductCardId;

    @ApiModelProperty(API_MSG_DEDUCT_CARD_NO)
    private String deductCardNo;

    @ApiModelProperty(API_MSG_BIZ_TYPE)
    private String businessType;

    @ApiModelProperty(API_MSG_BILL_DATE)
    private String billDate;

    /**
     * <p>对于携带此标记的订单，后台需要将总金额，按照所还分期的顺序
     * 逐个分摊，切掉多余的分期。</p>
     * <p>因为带有此标记的订单还款金额可以被修改（调低），需要保证提
     * 交到下游系统的扣款分期列表与每个分期的扣款金额能对上，如果金额
     * 调整后不做分摊处理，下游系统会报错。</p>
     */
    @ApiModelProperty(API_MSG_ALLOCATION_TAG)
    private Boolean allocationTag;

    @ApiModelProperty(API_MSG_STAGE_PLAN_NO_LIST)
    private List<String> stagePlanNoList;

    @ApiModelProperty("快鱼分期期数")
    private List<Integer> stageNos;

    // Database needed

    @ApiModelProperty(API_MSG_BIZ_SERIAL)
    private String bizSerial;

    @ApiModelProperty(API_MSG_DEDUCT_CARD_ID)
    private String uid;

    @ApiModelProperty(API_MSG_DEDUCT_CARD_ID)
    private String deductDetail;

    @ApiModelProperty(API_MSG_HANDLE_STATUS)
    private String handleStatus;

    @ApiModelProperty(API_MSG_SUBMIT_TRADE_NO)
    private String submitTradeNo;

    @ApiModelProperty("是否可以手动输入金额")
    private Boolean supportManualInputAmount;

    @ApiModelProperty("快鱼费用信息")
    private List<ManualFeeInfo> manualFeeInfos;

    @ApiModelProperty("是否为新试算")
    private Boolean newFlag = false;

    @ApiModelProperty("订单维度是否为新试算")
    private Map<String, Boolean> orderNoTrialMap;

    @ApiModelProperty("调用方-区分老人工扣款新老逻辑")
    private String caller;

}