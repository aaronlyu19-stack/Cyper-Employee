package cn.caijiajia.paymentengine.service.constants;

/**
 * @description: 决策路由参数
 * @author: wuqingwu
 * @create: 2021/12/01 16:14
 */
public class RouteFactConstants {

    /**
     * 输入项
     */
    public static final String BIND_CARD_SCENE_CODE= "sceneCode";//场景码
    public static final String BIND_CARD_SUB_SCENE_CODE = "subSceneCode";//子场景码
    public static final String BIND_CARD_TRANS_TYPE = "transType";//交易类型
    public static final String BIND_CARD_SUB_TRANS_TYPE = "subTransType";//子交易类型
    public static final String BIND_CARD_ASSET_BANK = "assetBank";//资金方
    public static final String BIND_CARD_ASSET_ID = "assetId";//资金包
    public static final String BIND_CARD_PROTOCOL_PAYMENT_CONFIG = "protocolPaymentConfig";//资方要求协议支付
    public static final String BIND_CARD_PAYMENT_SIGN_CHANNEL = "paymentSignChannel";//指定签约通道
    public static final String BIND_CARD_DOCKING_SINGED = "dockingSigned";//资金渠道是否已签约
    public static final String BIND_CARD_ASSET_REPAY_CARD_CONFIG = "assetRepayCardConfig";//资方是否支持设置默认还款卡
    public static final String BIND_CARD_ASSET_TYPE = "assetType";//资产类型

    /**
     * 输出项
     */
    public static final String BIND_CARD_DECISION_RESULT = "decisionResult";
    public static final String BIND_CARD_BIND_CARD_TRANS_CHANNEL = "transChannel";
    public static final String BIND_CARD_IS_PAYMENT_DEFAULT_CARD = "isPaymentDefaultCard";
    public static final String BIND_CARD_IS_DOCKING_DEFAULT_CARD = "isDockingDefaultCard";
}
