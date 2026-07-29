package cn.caijiajia.repayengine.service.constants;

public class Constant {

    /**
     * 统一灰度使用，请勿随意修改
     */
    //还享花3.3.0版本
    public static final String REPAYENGINE_APPLY_SUBMIT_ENJOYPAY_V3_3_0 = "Ve3.3.0";
    // 重资产订单制3.0.0版本
    public static final String REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_ORDER_V3_0_0 = "Vr3.0.0";
    // 重资产3.0.1版本
    public static final String REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V3_0_1 = "Vh3.0.1";
    // 重资产3.1.0版本
    public static final String REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V3_1_0 = "Vh3.1.0";
    // 重资产4.0.0版本
    public static final String REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V4_0_0 = "Vh4.0.0";
    // 轻资产3.0.1版本
    public static final String REPAYENGINE_APPLY_SUBMIT_LIGHTASSET_V3_1_0 = "Vl3.1.0";
    // 轻资产同步还款3.2.0版本
    public static final String REPAYENGINE_APPLY_SUBMIT_LIGHTASSET_V3_2_0 = "Vl3.2.0";

    public static final String REPAYENGINE_REPAYAPPLY_HEAVY_ASSET_VR3_0_0 = "RepayEngine_RepayApply_HeavyAssert_Vr3.0.0";
    public static final String REPAYENGINE_REPAYHANDLE_HEAVY_ASSET_VR3_0_0 = "RepayEngine_RepayHandle_HeavyAssert_Vr3.0.0";

    public static final String REPAYENGINE_REPAYAPPLY_ENJOYPAY_VE3_3_0 = "RepayEngine_RepayApply_EnjoyPay_Ve3.3.0";
    public static final String REPAYENGINE_REPAYHANDLE_ENJOYPAY_VE3_3_0 = "RepayEngine_RepayHandle_EnjoyPay_Ve3.3.0";

    public static final String REPAYENGINE_REPAYAPPLY_HEAVY_ASSET_VH3_0_1 = "RepayEngine_RepayApply_HeavyAsset_Vh3.0.1";
    public static final String REPAYENGINE_REPAYHANDLE_HEAVY_ASSET_VH3_0_1 = "RepayEngine_RepayHandle_HeavyAsset_Vh3.0.1";
    public static final String REPAYENGINE_REPAYHANDLE_HEAVY_ASSET_BATCHINCOME_VH3_0_1 = "RepayEngine_RepayHandle_HeavyAsset_BatchIncome_Vh3.0.1";

    public static final String REPAYENGINE_REPAYAPPLY_HEAVY_ASSET_VH3_1_0 = "RepayEngine_RepayApply_HeavyAssert_Vh3.1.0";
    public static final String REPAYENGINE_REPAYHANDLE_HEAVY_ASSET_VH3_1_0 = "RepayEngine_RepayHandle_HeavyAssert_Vh3.1.0";

    public static final String REPAYENGINE_REPAYAPPLY_LIGHT_ASSET_VL3_1_0 = "RepayEngine_RepayApply_LightAsset_Vl3.1.0";
    public static final String REPAYENGINE_REPAYHANDLE_LIGHT_ASSET_VL3_1_0 = "RepayEngine_RepayHandle_LightAsset_Vl3.1.0";
    public static final String REPAYENGINE_REPAYHANDLE_LIGHT_ASSET_BATCHINCOME_VL3_1_0 = "RepayEngine_RepayHandle_LightAsset_BatchIncome_Vl3.1.0";

    public static final String REPAYENGINE_REPAY_LIGHT_ASSET_VL3_2_0 = "repayengine_repay_light_asset_vl3.2.0";


    public static final String REPAYENGINE_GRAY_VERSION_KEY = "grayVersion";
    public static final String REPAYENGINE_GRAY_TAG_KEY = "grayTag";
    public static final String REPAYENGINE_STAGE_ORDER_KEY = "stageOrder";
    public static final String REPAYENGINE_UPDATE_MULTI_BILL_REPAY_KEY = "UpdateMultiBillRepay";


    /**
     * 轻资产资金配置属性值 fundconfig
     */
    public static final String ASSET_TYPE = "assetType";
    public static final String LIGHT_ASSET = "lightAsset";
    public static final String HEAVY_ASSET = "heavyAsset";
    public static final String ENJOY_PAY = "enjoyPay";

    public static final String ANY_REPAY_FUND_CONF_DEFAULT_REFUND_FLAG = "defaultRefundFlag";
    public static final String ANY_REPAY_FUND_CONF_DEFAULT_REFUND_RULE = "defRefundRule";
    public static final String ANY_REPAY_FUND_CONF_FUNDER_FEERATE_LIMIT = "funderFeeRateLimit";
    public static final String ANY_REPAY_FUND_CONF_MIN_REFUND_LIMIT = "minRefundLimit";
    public static final String ANY_REPAY_FUND_CONF_DEFAULT_EARLY_SETTLE_FEE_FEE_RULE = "defaultFeeRule";
    public static final String PAY_ITEM_EXINFO_BSNK_NAME = "bankName";


    /**
     * 快鱼查询魔方数据key值
     */

    public static final String THREAD_SLEEP_OPEN_SWITCH_KEY = "threadSleepOpenSwitch";

    public static final String THREAD_SLEEP_OPEN_SWITCH_DEFAULT = "false";

    public static final String THREAD_SLEEP_OPEN_SWITCH_TRUE = "true";

    public static final String THREAD_SLEEP_TIME_KEY = "threadSleepTime";

    public static final String THREAD_SLEEP_TIME = "300";

    public static final String GRAY_ROUTE_OLD_ALL = "oldAll";

    public static final String GRAY_ROUTE_NEW_ALL = "newAll";

    public static final String MIDDLE_LINE_SPLIT_CHAR = "-";

    /**
     * 还款单二次拆分后新还款单号 = 首次还款单 + REPAYMENT_BILL_NO_MIDDLE_LINE_SPLIT_CHAR + 还款单序号
     */
    public static final String REPAYMENT_BILL_NO_MIDDLE_LINE_SPLIT_CHAR = "_";
    /**
     * （本次还款）减免金额
     */
    public static final String REPAY_DEDUCTED_AMOUNT = "repayDeductedAmount";
    /**
     * 消息名
     */
    public static final String EVENT_MESSAGE_SENDER_KEY = "msgTopic";
    /**
     * 消息路由
     */
    public static final String EVENT_MESSAGE_SENDER_ROUTE_KEY = "routeKey";
    /**
     * 消息体
     */
    public static final String EVENT_MESSAGE_SENDER_BODY = "msgBody";


    public static final String BILL_CYCLE = "billCycle";
    public static final String BILL_N0_LIST = "billNoList";
    public static final String SCENE_CODE = "sceneCode";

    public static final String MUTIL_BANK_BIZ_CODE = "ENJOYPAY_ALIPAY";
    public static final String PAY_TYPE = "payType";
    public static final String ACCEPT = "accept";
    public static final String REFUSED = "refused";
    public static final String CHARGE_UP_RECORD = "chargeUpRecord";
    //试算模式
    public static final String TRIAL_MODE = "trialMode";

    //按照资方回灌明细试算
    public static final String RECHARGE_TRIAL = "RECHARGE_TRIAL";

    /**
     * 轻资产同步还款验码相关扩展字段key
     */
    public static final String EXT_VERIFY_REQUIRED = "verifyRequired";
    public static final String EXT_VERIFY_MOBILE = "verifyMobile";
    public static final String EXT_VERIFY_COMPLETED = "verifyCompleted";
    public static final String EXT_REPAY_SYNC = "repay_sync";

    /**
     * 灰度UID前缀全量标识
     */
    public static final String GRAY_UID_PREFIX_ALL = "ALL";
}
