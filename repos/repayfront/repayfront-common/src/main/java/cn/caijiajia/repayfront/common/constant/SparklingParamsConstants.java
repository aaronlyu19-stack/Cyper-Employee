package cn.caijiajia.repayfront.common.constant;


import java.util.List;

/**
 * @description: 策略出入参
 * @author: wuqingwu
 * @create: 2023/06/07 13:57
 */
public class SparklingParamsConstants {

    public static final String DEDUCT_CHANNEL_DECISION_RESULT = "decisionResult";//策略结果k
    public static final String ACCEPT = "accept";//策略结果kv

    /********************************还款工具检查  支付方式展示策略  start*******************************************/
    //入参
    public static final String UID = "uid";
    public static final String CURRENT_MAX_EXCEED_STATUS = "currentMaxExceedStatus";//用户最大逾期状态
    public static final String REPAY_CATEGORY = "repayCategory";
    public static final String ASSET_ID_LIST = "assetIdList";//资金包列表
    public static final String ASSET_TYPE_LIST = "assetTypeList";//资金包轻重属性列表
    public static final String SUPPORT_PAYMENT_DEDUCT = "supportPaymentDeduct";//是否支持payment兜底扣  资金配置中心-还款环节 对资结清前是否支持兜底扣(fundSettlePocketDeduction),所有资金包都支持则为1，否则为0
    public static final String IN_ALIPAY_WHITE = "inAliPayWhite";//是否在支付宝白名单
    public static final String REPAY_AMOUNT = "repayAmount";//还款金额 分
    public static final String FAILED_MSG = "failedMsg";//当前还款失败原因
    public static final String FAILED_CODE = "failedCode";//当前还款失败code
    public static final String REPAY_RESOURCE = "repayResource";//还款来源渠道
    public static final String SUPPORT_ALI_PAY = "supportAliPay";//资金配置中心是否支持支付宝支付  所有订单全部满足才可以为 true
    public static final String SUPPORT_WECHAT_PAY = "supportWeChatPay";//资金配置中心是否支持微信支付   所有订单全部满足才可以为 true
    public static final String SUPPORT_ALI_SIGN = "supportAliSign";//资金配置中心是否支持支付宝签约  任一订单全部满足才可以为 true
    public static final String SUPPORT_WECHAT_SIGN = "supportWeChatSign";//资金配置中心是否支持微信签约   所有订单全部满足才可以为 true
    public static final String REPAY_ENTRANCE = "repayEntrance";//进入还款入口
    public static final String BUSINESS_TYPE_LIST = "businessTypeList";//资产类型
    public static final String OVER_PAY_BALANCE = "overPayBalance";//还享花溢缴款帐户金额 分
    public static final String REVENUE_MODEL_LIST = "revenueModelList";//资金配置中心-基础信息  收益模式	revenueModel
    public static final String APP_VERSION = "appVersion";//APP版本号
    public static final String OFFLINE_PACKAGE_VERSION = "offlinePackageVersion";//离线包版本号
    public static final String APP_MODEL = "appModel";//APP型号
    public static final String USABLE_CARD_NUM = "usableCardNum";//可用卡数量
    public static final String SUPPORT_PAY_TYPE_LIST = "supportPayTypeList";//强要求支持得支付方式列表
    public static final String ALREADY_ALI_SIGN = "alreadyAliSign";// 是否已完成支付宝签约 true

    //出参
    public static final String PAY_TYPE_LIST = "payTypeList";//支付方式列表
    public static final String RECOMMEND_SET_FOLD = "recommendSetFold";//推荐支付方式是否收起
    public static final String OTHER_SET_FOLD = "otherSetFold";//其他支付方式是否收起

    /********************************还款工具检查  支付方式展示策略  end*******************************************/

    /********************************还款校验规则 策略(黑暗期)  start*******************************************/
    //入参
//    public static final String UID = "uid";
    public static final String BANK = "bank";//资方
    public static final String ASSET_ID = "assetId";//资金包
    public static final String PRODUCT_CD = "productCd";//订单产品代码
    public static final String ORDER_TYPE = "orderType";//订单类型，账期制 BILL、分期制 STAGE
    public static final String ORDER_NO = "orderNo";//订单号
    public static final String PLAN_NO_LIST = "planNoList";//分期号列表
    public static final String BILL_NO = "billNo";//账期号
//    public static final String SUPPORT_PAYMENT_DEDUCT = "supportPaymentDeduct";//是否支持payment兜底扣  资金配置中心-还款环节 对资结清前是否支持兜底扣(fundSettlePocketDeduction),所有资金包都支持则为1，否则为0

    public static final String CLEAR_REPAY = "clearRepay";//是否结清
    public static final String EARLY_CLEAR_REPAY = "earlyClearRepay";//是否提前结清
    public static final String PART_REPAY = "partRepay";//是否部分还款

    //出参
    public static final String ORDER_INFO_LIST = "orderInfoList";//订单信息列表
    public static final String REFUSED_FLAG = "refusedFlag";//置灰标识

    /********************************还款校验规则 策略(黑暗期)  end*******************************************/


    /********************************结清挽留页展示策略  start*******************************************/
    //入参
//    public static final String UID = "uid";
//    public static final String ORDER_NO = "orderNo";//订单号
//    public static final String CURRENT_MAX_EXCEED_STATUS = "currentMaxExceedStatus";//用户最大逾期状态

    public static final String ORDER_EXCEED_STATUS = "orderExceedStatus";//订单逾期状态
    public static final String COUPON_TYPE = "couponType";//订单使用的优惠券类型
    public static final String BUSINESS_TYPE = "businessType";//订单业务类型
    public static final String BLOCK_CODE_LIST = "blockCodeList";//管制码
    public static final String CONTAIN_CLEAR_EARLY_FEE = "containClearEarlyFee";//提前收取结清违约金
    public static final String EARLY_SETTLE_FEE = "earlySettleFee";//提前结清违约金
    public static final String ORDER_REBATE_AMT = "orderRebateAmt";//整笔订单优惠金额
    public static final String ACTUAL_REBATE_AMT = "actualRebateAmt";//当前优惠失效金额


    //出参
    public static final String EARLY_SETTLE_PAGE_TYPE = "earlySettlePageType";//结清挽留展示类型
    public static final String SHOW_EARLY_SETTLE_FEE = "showEarlySettleFee";//是否展示结清违约金
    /********************************结清挽留页展示策略  end*******************************************/
}
