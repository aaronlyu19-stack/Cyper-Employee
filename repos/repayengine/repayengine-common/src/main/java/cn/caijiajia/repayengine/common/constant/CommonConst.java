package cn.caijiajia.repayengine.common.constant;

/**
 * @desc：TODO
 * @date：2019-07-20 14:35
 * @author：lujie
 */
public class CommonConst {

    public static final String REPAY_ENGINE = "repayengine";

    public static final String TOUTIAO_CHANNEL = "LIANLIANPAY_TT";


    public static final String BIZ_SERIAL = "bizSerial";
    //资产包常量
    public static final String ASSET_ID_FOCUS_LOAN_ZHX = "FOCUS_LOAN_ZHX";
    public static final String ASSET_ID_DADI_CCICBANK = "CCICBANK";
    public static final String ASSET_ID_DADI_HNTRUST = "HNTRUST";
    public static final String ASSET_ID_DADI_FBBANK = "FBBANK";
    public static final String ASSET_ID_ZYXF_BANK_FR = "ZYXFBANK_FR";


    public static final String REPAYENGINE_NA = "NA";

    public static final String PAYMENT = "PAYMENT";
    public static final String DOCKING = "DOCKING";


    public static final String PAYMENT_SPLIT_DEDUCT = "PaymentSplitDeduct";
    public static final String PAYMENT_ALL_DEDUCT = "PaymentAllDeduct";
    public static final String DOCKING_ALL_DEDUCT = "DockingAllDeduct";
    public static final String DOCKING_DEDUCT_PRINCIPAL_FEE_EARLYSETTLE = "DockingDeductPrincipalFeeEarlySettle";
    public static final String DOCKING_DEDUCT_PRINCIPAL_FEE = "DockingDeductPrincipalFee";

    public static final String BOTH_SIDES_REPAYTRIAL = "BothSidesRepayTrial";
    public static final String DADI_ASSET_REPAY_TRIAL = "dadiAssetTrial";
    public static final String DADI_ASSET_REPAY_TRIAL_V2 = "dadiAssetTrialV2";
    public static final String FEE_CALCULATOR_REPAY_TRIAL_V2 = "fcRepayTrialV2";
    public static final String FEE_CALCULATOR_REPAY_TRIAL_V3 = "fcRepayTrialV3";

    public static final String H5_APPLY = "H5_APPLY";
    public static final String H5_MICROCREDIT = "H5_MICROCREDIT";
    /**
     * 还款申请扩展字段中，tag字段key
     */
    public static final String REPAY_TAG = "tag";
    public static final String EXT_REPAY_TYPE = "extRepayType";

    /**
     * 通用分隔符
     */
    public static final String CHAR_SEPARATOR_BAR = "-";
    public static final String CHAR_SEPARATOR_UNDER_BAR = "_";
    public static final String CHAR_SEPARATOR_VERTICAL_LINE = "|";
    public static final String CHAR_SEPARATOR_DELIMITER = "@";
    /**
     * 通用分隔符
     */
    public static final String BIZ_CODE_END_BAR_BK = "_BK";
    /**
     * 策略异常时支付宝兜底扣 bizCode
     */
    public static final String BIZ_CODE_ALI_PAY_BK = "ALI_PAY_BK";
    public static final String BIZ_CODE_WECHAT_PAY_BK = "WECHAT_PAY";
    public static final String SHUHE = "SHUHE";
    public static final String HOLD = "HOLD";
    public static final String NORMAL = "NORMAL";

    /**
     * BizFlow Facts字段
     */
    public static final String BIZ_FACTS_KEY_DEDUCT_BILL_SPLIT_FINISHED = "SplitFinished";

    public static final String BIZ_FACTS_KEY_REPAY_CHANNEL_BY_ROUTE = "repayChannelByRoute";
    public static final String BIZ_FACTS_KEY_REPAY_CHANNEL_DECISION_FINISHED = "repayChannelDecisionFinished";
    public static final String BIZ_FACTS_KEY_REPAY_CATEGORY = "RepayCategory";
    public static final String BIZ_FACTS_KEY_DEDUCT_FINISHED = "DeductFinished";
    public static final String BIZ_FACTS_KEY_USE_DEDUCT_SPLIT_FLOW = "UseDeductSplitFlow";
    public static final String BIZ_FACTS_KEY_REPAYMENT_FINISHED = "RepaymentFinished";
    public static final String BIZ_FACTS_KEY_REPAY_TRIAL_STRATEGY = "RepaytrialStrategy";
    public static final String BIZ_FACTS_KEY_DEDUCT_CHANNEL = "DeductChannel";
    public static final String BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_TYPE = "DeductBillType";
    public static final String BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_NO = "CurrentDeductBillNo";
    public static final String BIZ_FACTS_KEY_CURRENT_REPAYMENT_BILL_NO = "CurrentRepaymentBillNo";
    public static final String BIZ_FACTS_KEY_CURRENT_REPAYMENT_BASE_BILL_NO = "CurrentRepaymentBaseBillNo";
    public static final String BIZ_FACTS_KEY_DOCKING_ONLY_INCOME = "dockingOnlyIncome";
    public static final String BIZ_FACTS_KEY_THREE_PARTY_SPLIT_ACCOUNT = "isThreeSplitAccount";
    public static final String BIZ_FACTS_KEY_PAYMENT_DEDUCT_FOR_FAILED = "isPaymentDeductForFailed";
    public static final String BIZ_FACTS_KEY_INCOME_FINISHED = "IncomeFinished";
    public static final String BIZ_FACTS_KEY_FUND_ERALY_INCOME = "FundEarlyIncome";

    public static final String BIZ_FACTS_KEY_DCP_EARLY_REPAY_CURR_PLAN = "earlyRepayCurrPlan";//DCP 提前还当期灰度参数

    /**
     * 获取资方订单接口，扩展字段新增参数
     * 扣款流水号，目前只用于中原分润
     * 主动还款即deductBillNo，批扣回灌由资金组传传递过来，支付工具号。
     */
    public static final String REPAY_BIZ_SERIAL = "repayBizSerial";

    /**
     * 还款申请扩展字段中，此次还款各分期成分金额
     * 目前只用于中原分润
     */
    public static final String STAGE_PLAN_COMPONENT_LIST = "stagePlanComponentList";

    /**
     * 默认标准失败code
     */
    public static final String DEFAULT_STANDART_CODE = "P999999";


    public static final String AUTH_CODE = "authCode";

    public static final String STATUS = "status";
    public static final String MSG = "msg";
    public static final String DEVMSG = "devMsg";
    public static final String EXTEND = "extend";
    public static final String CODE = "code";
    public static final String WECHAT_PARAMS = "weChatParams";
    public static final String THIRD_PAY_PARAMS = "thirdPayParams";

    public static final String FREE_REPAY = "freeRepay";

    public static final String FLAG_N = "N";
    public static final String FLAG_Y = "Y";

    public static final String REPAY = "repay";
    public static final String REFUND = "refund";
    public static final String REBATE = "rebate";
    public static final String REPAY_WAY = "repayWay";
    public static final String AMOUNT = "AMOUNT";

    /****************动态视图埋点节点编号  start*****************/
    public static final String FLOWTRANCE_DEAL_REPAY = "11003";//处理还款

    public static final String FLOWTRANCE_DEAL_REPAY_APPLY = "11503";//受理还款
    public static final String FLOWTRANCE_DEAL_REPAY_DEDUCT = "11504";//执行扣款
    public static final String FLOWTRANCE_DEAL_REPAY_INCOME = "11505";//执行入账
    public static final String FLOWTRANCE_DEAL_REPAY_REFUND = "11506";//执行返现
    public static final String FLOWTRANCE_DEAL_REPAY_MESSAGE = "11507";//消息触达通知

    public static final String FLOWTRANCE_DEAL_REPAY_APPLY_RECORD = "11603";//生成还款记录
    public static final String FLOWTRANCE_DEAL_REPAY_APPLY_REPAYMENT_BILL = "11604";//生成还款单
    public static final String FLOWTRANCE_DEAL_REPAY_APPLY_REPAY_TRIAL = "11605";//执行还款试算
    public static final String FLOWTRANCE_DEAL_REPAY_APPLY_TRIAL_INTERRUPT = "11606";//中断，试算金额和还款金额不一致
    public static final String FLOWTRANCE_DEAL_REPAY_APPLY_STRATEGY = "11609";//执行扣款渠道选择策略
    public static final String FLOWTRANCE_DEAL_REPAY_APPLY_DEDUCT_BILL = "11610";//生成扣款单


    public static final String FLOWTRANCE_DEAL_REPAY_DEDUCT_SELECT = "11703";//(系统)筛选扣款单
    public static final String FLOWTRANCE_DEAL_REPAY_DEDUCT_SPLIT_TRIAL = "11704";//执行清分试算
    public static final String FLOWTRANCE_DEAL_REPAY_DEDUCT_BOTTOM_BILL = "11707";//生成兜底扣款单
    public static final String FLOWTRANCE_DEAL_REPAY_DEDUCT_RESULT_NOTICE = "11710";//扣款记账，通知台账

    public static final String FLOWTRANCE_DEAL_REPAY_REFUND_REFUND = "12003";//执行结清返现
    public static final String FLOWTRANCE_DEAL_REPAY_REFUND_REBATE = "12004";//执行优惠返现

    public static final String FLOWTRANCE_DEAL_REPAY_REFUND_REFUND_BILL = "12104";//生成结清返现单
    public static final String FLOWTRANCE_DEAL_REPAY_REFUND_REFUND_EVENT = "12106";//执行结清返现出款

    public static final String FLOWTRANCE_DEAL_REPAY_REFUND_REBATE_BILL = "12203";//生成优惠返现单
    public static final String FLOWTRANCE_DEAL_REPAY_REFUND_REBATE_EVENT = "12204";//执行优惠返现出款

    public static final String FLOWTRANCE_DEAL_REPAY_MESSAGE_SEND = "12303";//发送还款结果消息

    /****************动态视图埋点节点编号  end*****************/



    public static final String GRAY_FLAG = "GRAY_FLAG";
    public static final String V4_FLOW = "V4_FLOW";


    //扣款失败使用策略转换话术bizflow标识
    public static final String DEDUCT_FAIL_MSG_GRAY_FLAG = "failMsgFlag";


    //迁移新客户中心，灰度配置常量key
    public static final String CARD = "card";
    public static final String PERSONAS = "personas";



    //助贷平台默认值，数禾
    public static final String LOAN_SUBJECT_DEFAULT = "SHKJ";
    public static final String LOAN_SUBJECT = "loanSubject";



    public static final String SPLIT_PROFITS_TYPE_THIRD_PARTY = "THIRD_PARTY";
    public static final String SPLIT_PROFITS_TYPE_FOUR_PARTY = "FOUR_PARTY";
    public static final String CHANNEL = "channel";

    public static final String CHANNEL_REPAY_SERIAL = "channelRepaySerial";
    public static final String WRITE_OFF_DT = "writeoffDt";


    private CommonConst() {
    }
}
