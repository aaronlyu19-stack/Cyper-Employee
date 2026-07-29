package cn.caijiajia.repayengine.service.constants;

/**
 * @author liMingLiang
 * @date 2020/9/9
 */
public class RouteFactConstants {

    //入参
    public static final String ASSET_BANK = "assetBank";
    public static final String ASSET_ID = "assetId";
    public static final String UID = "uid";
    public static final String DEDUCT_CHANNEL_PAY_TYPE = "payType";//支付方式
    public static final String ORDER_CHANNEL = "orderChannel";//订单所属渠道
    @Deprecated
    public static final String DEDUCT_CHANNEL_IS_CLAIMED = "isClaimed";//是否已理赔
    public static final String DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS = "isDownByPlanComponents";//利息是否有调减
    public static final String DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_ALL_COMPONENTS = "isDownByPlanAllComponents";//任一成分是否有调减
    public static final String DEDUCT_CHANNEL_IS_ASSET_PAY_OFF = "isAssetPayOff";//资方是否结清
    public static final String DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS = "isOverdueLimitDays";//逾期天数是否超过宽限期
    public static final String DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_TIME = "isOverdueLimitTime";//是否超过切扣时间点
    public static final String DEDUCT_CHANNEL_CUT_DEDUCT = "cutDeduct";//是否超过切扣时间(day+time)  该参数添加后isOverdueLimitDays、isOverdueLimitTime可下线
    public static final String DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY = "isAllAmountRepay";//是否全额还款
    public static final String DEDUCT_CHANNEL_IS_IN_DARK_TIME = "isInDarkTime";//系统时间是否在还款黑暗期内
    public static final String DEDUCT_CHANNEL_BUSINESS_TYPE= "businessType";//订单层级-业务类型
    public static final String DEDUCT_CHANNEL_ORDER_NO = "orderNo";//订单号，bf调用标签使用
    public static final String DEDUCT_CHANNEL_REPAY_WAY = "repayWay";//还款方式
    public static final String DEDUCT_CHANNEL_IS_PACK_REPAY = "isPackRepay";//是否打包还款
    public static final String DEDUCT_CHANNEL_COMPENSATOR = "compensator";//兜底方，资金配置中心-新算费配置-兜底方
    public static final String DEDUCT_CHANNEL_DEDUCT_WAY = "deductWay";//扣款方式，资金配置中心-还款环节-扣款方式
    public static final String DEDUCT_CHANNEL_IS_EARLY_SETTLE = "isEarlySettle";//是否提前结清
    public static final String DEDUCT_CHANNEL_IS_WORK_DAY = "isWorkDay";//是否是工作日
    public static final String DEDUCT_CHANNEL_PROJECT_IS_END = "projectEnd";//项目是否结束
    public static final String DEDUCT_CHANNEL_IS_BOTH_WARRANTYFEE_ORDER = "isBothWarrantyFeeOrder";//是否为双保费订单
    public static final String DEDUCT_CHANNEL_INCLUDE_ORDER_NUM = "includeOrderNum";//含订单数量，账期制使用
    public static final String DEDUCT_CHANNEL_IS_INCLUDE_OVER_PAY = "isIncludeOverPay";//是否包含溢缴款、优惠券等支付方式
    public static final String DEDUCT_CHANNEL_FUND_TAG = "fundTag";//资金标签，DCP提前还当期添加，目前只使用于账期制
    public static final String DEDUCT_CHANNEL_REPAY_TXN_MODEL_LIST = "repayTxnModelList";//还款模式列表
    public static final String DEDUCT_CHANNEL_REPAY_SCENE_LIST = "repaySceneList";//还款场景列表
    public static final String DEDUCT_CHANNEL_DEDUCT_FLAG = "deductFlag";//扣款标识，兴业异常8k+笔订单处理添加该参数
    public static final String DEDUCT_CHANNEL_DEDUCT_COMPONENT = "deductComponent";//资金配置中心-基础配置，资方扣款成分fundDeductionPart
    public static final String DEDUCT_CHANNEL_FUND_ATTRIBUTE = "fundAttribute";//资金配置中心-资金方属性(eg:"bank": "银行类","entrust": "信托类")
    public static final String DEDUCT_CHANNEL_PROTOCOL_PAYMENT_CONFIG = "protocolPaymentConfig";//资金配置中心-放款环节，是否要求协议支付protocolPaymentConfig
    public static final String DEDUCT_CHANNEL_CARD_FUND_SIGNED = "cardFundSigned";//银行卡支付时该卡是否资方已签约
    public static final String DEDUCT_CHANNEL_AMC_CODE = "amcCode";//AMC机构代码
    //出参
    public static final String DEDUCT_CHANNEL_DECISION_RESULT = "decisionResult";//策略结果
    public static final String DEDUCT_CHANNEL_PAYMENT_DEDUCT_SUPPORTED = "isPaymentDeductForFailed";//扣款失败后是否payment兜底扣款
    public static final String DEDUCT_CHANNEL_PAYMENT_DDK_BIZCODE = "ddkBizCode";//payment兜底扣款时bizCode
    public static final String DEDUCT_CHANNEL_THREE_PARTY_SPLIT_ACCOUNT = "isThreeSplitAccount";//是否三方分账标识
    public static final String DEDUCT_CHANNEL_SPLIT_PROFITS_TYPE = "splitProfitsType";//分账方式: THIRD_PARTY三方，FOUR_PARTY四方
    public static final String DEDUCT_CHANNEL_CAN_SPLIT = "canSplit";//是否可限额拆单
    public static final String DEDUCT_CHANNEL_NEED_FUND_CHECK_DEDUCT = "needFundCheckDeduct";//是否需要资方校验扣款


    public static final String DEDUCT_CHANNEL_PRINCIPAL_REPAY_CHANNEL = "principalRepayChannel";//本金扣款渠道
    public static final String DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE = "principalBizCode";//本金扣款bizCode
    public static final String DEDUCT_CHANNEL_PRINCIPAL_DEDUCT_SEQ_NO = "principalDeductSeqNo";//本金扣款顺序号
    public static final String DEDUCT_CHANNEL_FEE_REPAY_CHANNEL = "feeRepayChannel";//利息扣款渠道
    public static final String DEDUCT_CHANNEL_FEE_BIZ_CODE = "feeBizCode";//利息扣款bizCode
    public static final String DEDUCT_CHANNEL_FEE_DEDUCT_SEQ_NO = "feeDeductSeqNo";//利息扣款顺序号
    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_REPAY_CHANNEL = "warrantyFeeRepayChannel";//担保费扣款渠道
    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_BIZ_CODE = "warrantyFeeBizCode";//担保费扣款bizCode
    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_DEDUCT_SEQ_NO = "warrantyFeeDeductSeqNo";//担保费扣款顺序号
    public static final String DEDUCT_CHANNEL_EARLY_SETTLE_FEE_REPAY_CHANNEL = "earlySettleFeeRepayChannel";//提前结清手续费扣款渠道
    public static final String DEDUCT_CHANNEL_EARLY_SETTLE_FEE_BIZ_CODE = "earlySettleFeeBizCode";//提前结清手续费扣款bizCode
    public static final String DEDUCT_CHANNEL_EARLY_SETTLE_FEE_DEDUCT_SEQ_NO = "earlySettleFeeDeductSeqNo";//提前结清手续费扣款顺序号
    public static final String DEDUCT_CHANNEL_LATE_FEE_REPAY_CHANNEL = "lateFeeRepayChannel";//滞纳金扣款渠道
    public static final String DEDUCT_CHANNEL_LATE_FEE_BIZ_CODE = "lateFeeBizCode";//滞纳金扣款bizCode
    public static final String DEDUCT_CHANNEL_LATE_FEE_DEDUCT_SEQ_NO = "lateFeeDeductSeqNo";//滞纳金扣款顺序号
    public static final String DEDUCT_CHANNEL_INTEREST_REPAY_CHANNEL = "interestRepayChannel";//罚息扣款渠道
    public static final String DEDUCT_CHANNEL_INTEREST_BIZ_CODE = "interestBizCode";//罚息扣款bizCode
    public static final String DEDUCT_CHANNEL_INTEREST_DEDUCT_SEQ_NO = "interestDeductSeqNo";//罚息扣款顺序号

    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_IN_REPAY_CHANNEL = "warrantyFeeInRepayChannel";//24以内担保费扣款渠道
    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_IN_BIZ_CODE = "warrantyFeeInBizCode";//24以内担保费扣款bizCode
    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_IN_DEDUCT_SEQ_NO = "warrantyFeeInDeductSeqNo";//24以内担保费扣款顺序号

    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_OUT_REPAY_CHANNEL = "warrantyFeeOutRepayChannel";//超24担保费扣款渠道
    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_OUT_BIZ_CODE = "warrantyFeeOutBizCode";//超24担保费扣款bizCode
    public static final String DEDUCT_CHANNEL_WARRANTY_FEE_OUT_DEDUCT_SEQ_NO = "warrantyFeeOutDeductSeqNo";//超24担保费扣款顺序号

    public static final String DEDUCT_CHANNEL_FUND_DEDUCT_REPAY_CHANNEL = "fundDeductRepayChannel";//资方扣款渠道
    public static final String DEDUCT_CHANNEL_FUND_DEDUCT_BIZ_CODE = "fundDeductBizCode";//资方扣款bizCode
    public static final String DEDUCT_CHANNEL_FUND_DEDUCT_SEQ_NO = "fundDeductSeqNo";//资方扣款顺序号

    public static final String DEDUCT_CHANNEL_PAYMENT_DEDUCT_REPAY_CHANNEL = "paymentDeductRepayChannel";//数禾扣款渠道
    public static final String DEDUCT_CHANNEL_PAYMENT_DEDUCT_BIZ_CODE = "paymentDeductBizCode";//数禾扣款bizCode
    public static final String DEDUCT_CHANNEL_PAYMENT_DEDUCT_SEQ_NO = "paymentDeductSeqNo";//数禾扣款顺序号



    private RouteFactConstants() {
    }
/*******************************账期制还款模式策略 start*****************************************************************************/
    //入参
//    public static final String ASSET_BANK = "assetBank";
//    public static final String ASSET_ID = "assetId";
//    public static final String UID = "uid";
    public static final String STRATEGY_PARAM_PAY_TYPE = "payType";//支付方式
    public static final String STRATEGY_PARAM_REPAY_WAY = "repayWay";//还款方式
    public static final String STRATEGY_PARAM_PLAN_LIST = "planInfoList";//分期列表
//    public static final String DEDUCT_CHANNEL_DEDUCT_WAY = "deductWay";//扣款方式，资金配置中心-还款环节-扣款方式
    //出参

    public static final String STRATEGY_PARAM_REPAYMENT_BILL_LIST = "repaymentBillList";//还款单列表

/*******************************账期制还款模式策略 end*****************************************************************************/


    /*******************************扣款渠道策略 start*****************************************************************************/
    //出参

    public static final String STRATEGY_PARAM_DEDUCT_BILL_LIST = "deductBillList";//扣款单列表

    /*******************************扣款渠道策略 end*****************************************************************************/



    /*******************************扣款失败话术转换策略 start*****************************************************************************/
    //入参
    public static final String STRATEGY_PARAM_SOURCE_DEDUCT_FAIL_MSG = "sourceMessage";//原始扣款失败原因
    public static final String STRATEGY_PARAM_SOURCE_DEDUCT_BANK_NAME = "deductBankName";//扣款银行名称
    //出参
    public static final String STRATEGY_PARAM_DEDUCT_STANDARD_MESSAGE = "standardMessage";//标准话术
    public static final String STRATEGY_PARAM_DEDUCT_STANDARD_CODE = "standardCode";//标准失败码

    /*******************************扣款失败话术转换策略 end*****************************************************************************/

}
