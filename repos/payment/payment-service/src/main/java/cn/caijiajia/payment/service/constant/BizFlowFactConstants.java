package cn.caijiajia.payment.service.constant;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.NotifyWayEnum;

/**
 * bizflow 流程 fact 常量
 */
public class BizFlowFactConstants {

    public static final String UID = "uid";

    /**
     * 银行名称
     */
    public static final String BANK_NAME = "bankName";

    /**
     * card id
     */
    public static final String CARD_ID = "cardId";


    /**
     * 订单号
     */
    public static final String ORDER_INFO_STAGE_ORDER_NO = "order";

    /**
     * 订单，资金方ID
     */
    public static final String ORDER_INFO_BANK = "bank";

    /**
     * 订单，资金宝ID
     */
    public static final String ORDER_INFO_ASSET = "asset";

    /**
     * 订单所属 api 渠道
     */
    public static final String ORDER_INFO_API_CHANNEL = "apiChannel";

    /**
     * 业务code
     */
    public static final String BIZ_CODE = "bizCode";

    /**
     * 还款场景
     */
    public static final String REPAY_SCENE = "repayScene";

    /**
     * 外部指定交易渠道
     */
    public static final String DESIGNATED_CHANNEL = "designatedChannel";

    /**
     * 卡类型 {@link CardTypeEnum}
     */
    public static final String BANK_CARD_TYPE = "bankCardType";

    /**
     * 指定渠道列表
     */
    public static final String DESIGNATE_CHANNEL_LIST = "designateChannelList";

    /**
     * 协议签约成功渠道列表
     */
    public static final String SIGN_CONTRACT_SUCCESS_CHANNEL_LIST = "signContractSuccessChannelList";

    /**
     * 付款金额，单位：元
     */
    public static final String PAY_AMOUNT = "payAmount";

    /**
     * 策略输出结果
     */
    public static final String STRATEGY_OUTPUT_DECISION_RESULT = "decisionResult";

    /**
     * 策略执行结果
     */
    public static final String STRATEGY_OUTPUT_DECISION_RESULT_CONDITION = "strategyDecisionResult";
    /**
     * 策略输出结果枚举值-策略执行成功
     */
    public static final String STRATEGY_OUTPUT_DECISION_RESULT_VALUE_ENUM_ACCEPT = "accept";
    /**
     * 策略输出结果枚举值-策略执行拒绝
     */
    public static final String STRATEGY_OUTPUT_DECISION_RESULT_VALUE_ENUM_REJECT = "reject";

    /**
     * 策略输出结果code
     */
    public static final String STRATEGY_OUTPUT_DECISION_CODE = "decisionCode";

    /**
     * 策略输出结果描述
     */
    public static final String STRATEGY_OUTPUT_DECISION_MESSAGE = "decisionMessage";

    /**
     * 策略输出可用渠道列表，demo："BESTPAY,BAIDUFULLCARDCONTRACTPAY,BAIDUFULLCARDPAY,CPCNPAY,ALLINCONTRACTPAY"
     */
    public static final String STRATEGY_OUTPUT_AVAILABLE_CHANNELS = "availableChannels";

    /**
     * 策略输出可用渠道列表，demo：CMBCPAY
     */
    public static final String STRATEGY_OUTPUT_AVAILABLE_CHANNEL = "availableChannel";

    /**
     * 策略输出渠道费率信息，demo："{BESTPAY=0,BAIDUFULLCARDCONTRACTPAY=0.17,BAIDUFULLCARDPAY=0.17,CPCNPAY=0.19,ALLINCONTRACTPAY=0.19}"
     */
    public static final String STRATEGY_OUTPUT_CHANNEL_COST_INFO = "channelCostInfo";

    /**
     * 是否使用默认配置参数，value：true：使用默认配置，false：不默认配置
     */
    public static final String ROUTER_PROCESS_USE_DEFAULT_CONFIG = "useDefaultConfig";

    /**
     * 可用渠道数量
     */
    public static final String CHANNEL_LIST_SIZE = "channelListSize";

    /**
     * 参数是否合法，value：true：合法，false：不合法
     */
    public static final String PARAM_ILLEGAL = "paramIllegal";

    /**
     * 渠道交易结果
     */
    public static final String CHANNEL_TRANS_RESULT = "channelTransResult";

    /**
     * 策略入参：bizCode 可用渠道列表
     */
    public static final String BIZ_CODE_CHANNEL_LIST_REQUEST = "bizCodeChannelList";

    /**
     * 策略入参：账户类型，TO_C（对公）、TO_P（对私）
     */
    public static final String ACCOUNT_TYPE_REQUEST = "accountType";

    /**
     * 策略入参：审批标记：0-不需要审批，1-审批
     */
    public static final String APPROVAL_PROCESS_FLAG_REQUEST = "approvalProcessFlag";

    /**
     * 交易备注信息
     */
    public static final String TRANS_REMARK = "transRemark";

    /**
     * 策略入参：交易创建时间，yyyy-MM-dd HH:mm:ss
     */
    public static final String CREATED_AT_REQUEST = "createdAt";

    /**
     * 支付工具{@link cn.caijiajia.payment.common.constant.PayToolEnum}
     */
    public static final String PAY_TOOL_ENUM = "payToolEnum";

    /**
     * 代付账户信息
     */
    public static final String MERCH_PAY_CHANNEL_ACCOUNT_INFO = "merchPayChannelAccountInfo";

    /**
     * 策略响应：审批流key，如果为空则表示不需要审批
     */
    public static final String APPROVAL_PROCESS_KEY_RESPONSE = "approvalProcessKey";

    /**
     * 审批流发起uid
     */
    public static final String APPROVAL_PROCESS_START_UID_RESPONSE = "approvalProcessStartUid";

    /**
     * 审批流标题
     */
    public static final String APPROVAL_PROCESS_TITLE_RESPONSE = "approvalProcessTitle";

    /**
     * 审批流程任务描述
     */
    public static final String APPROVAL_PROCESS_DESCRIPTION_RESPONSE = "approvalProcessDescription";

    /**
     * 任务简要说明（用于移动端显示）
     */
    public static final String APPROVAL_PROCESS_SUMMARY_RESPONSE = "approvalProcessSummary";

    /**
     * 策略响应 代付方式
     * 枚举值：默认为：PAYMENT(支付)
     *
     * INTERCEPT(拦截)
     *
     * MERGE(合并支付)
     *
     * AGENT_PAYMENT(直接代发代扣)
     *
     * DIRECT_PAYMENT(直接支付)
     *
     * PAYMENT(支付)
     */
    public static final String MERCH_PAY_WAY_RESPONSE = "merchPayWay";

    /**
     * 拦截结果
     * {@link cn.caijiajia.payment.common.constant.inner.TransResultStatus#FAILED}
     * {@link cn.caijiajia.payment.common.constant.inner.TransResultStatus#SUCCESS}
     */
    public static final String INTERCEPT_RESULT_STATUS = "interceptResultStatus";

    /**
     * 通知方式 {@link NotifyWayEnum}
     */
    public static final String NOTIFY_WAY = "notifyWay";

    /**
     * 策略响应:策略中配置的阈值
     */
    public static final String THRESHOLD_VALUE_RESPONSE = "thresholdValue";

    /**
     * bpm中展示的触发审批的原因
     */
    public static final String APPROVAL_PROCESS_REASON = "reason";

    /**
     * 审批结果
     * APPROVED：通过
     * REJECTED：拒绝
     */
    public static final String APPROVAL_PROCESS_RESULT_CONDITION = "approvalProcessResult";

    /**
     * 是否需要审批，true：需要，false：不需要
     */
    public static final String NEED_APPROVAL_PROCESS_CONDITION = "needApprovalProcess";

    /**
     * 是否需要查询账户余额，true：需要，false：不需要
     */
    public static final String NEED_QUERY_ACCOUNT_BALANCE = "needQueryAccountBalance";

    // 审批结果拒绝
    public static final String APPROVAL_PROCESS_RESULT_REJECTED = "REJECTED";

    // 审批结果成功
    public static final String APPROVAL_PROCESS_RESULT_APPROVED = "APPROVED";

    /**
     * 需要开户标记，true：需要，false：不需要
     * 使用场景：代付主流程
     */
    public static final String NEED_OPEN_ACCOUNT = "needOpenAccount";

    // 业务模式编码，使用场景 招行云直连 付款
    public static final String BUS_MOD = "busMod";

    // 付款方来源，使用场景：异名结算（策略可能输出：UPSTREAM_DEF，表示上游定义传入支付渠道、商户号）
    public static final String PAY_SOURCE = "paySource";

    // 支付渠道，上游传入时使用
    public static final String PAY_CHANNEL_REQUEST = "payChannel";

    // 助贷方
    public static final String COLLABORATIVE_ENTITY = "collaborativeEntity";

    // 主体类型
    public static final String ENTITY_TYPE = "entityType";

    // 退款也会调用策略路由，需要补充退款参数
    public static final String TRANS_TYPE = "transType";

    // 商户号
    public static final String ORIGIN_MERCHANT_ID = "originMerchantId";

    // 交易日期
    public static final String ORIGIN_TRANS_DATE = "originTransDate";

    // 账户余额
    public static final String ACCOUNT_BALANCE = "accountBalance";

    // 正向交易渠道
    public static final String ORIGIN_PAY_CHANNEL = "originPayChannel";

}