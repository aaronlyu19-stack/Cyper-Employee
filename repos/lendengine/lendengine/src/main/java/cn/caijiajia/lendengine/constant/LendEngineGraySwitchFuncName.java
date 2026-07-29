package cn.caijiajia.lendengine.constant;

/**
 * 灰度上线开关功能名称
 */
public class LendEngineGraySwitchFuncName {

    //审核灰度切换
    public static final String AUDIT_SWITCH = "auditSwitch";

    /**
     * 从bankgateway过滤资方支持卡逻辑开关，true-走新逻辑，false-走老逻辑
     */
    public static final String FILTER_BANKGATEWAY_SUPPORT_CARDS_V2_SWITCH = "filterBankGatewaySupportCardsV2Switch";

    // 闪付走paymentCore开关
    public static final String FLASH_PAY_SWITCH = "flashPaySwitch";

    // userloan下线开关
    public static final String USER_LOAN_OFFLINE_SWITCH = "userLoanOfflineSwitch";

    // adlink不再调用开关
    public static final String ADLINK_NOT_USE_SWITCH = "adlinkNotUseSwitch";

    //通过消息分发event开关
    public static final String EVENT_IDS_SWITCH = "eventIdsSwitch";
}