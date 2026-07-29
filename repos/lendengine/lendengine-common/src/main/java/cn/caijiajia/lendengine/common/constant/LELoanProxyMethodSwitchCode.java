package cn.caijiajia.lendengine.common.constant;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;
import lombok.Getter;

public enum LELoanProxyMethodSwitchCode implements IFunSwitch {

    GET_STAGE_ORDERS_SWITCH("getStageOrders", false),
    GET_ORDERS_INFO_SWITCH("getOrdersInfo", false),
    GET_LEND_ITEM_VALUES_SWITCH("getLendItemValues", false),
    GET_PLAN_INFO_SWITCH("getPlanInfo", false),

    GET_ORDERS_COUNT_SWITCH("getOrdersCount", false),
    GET_LEND_INPUT_PARAMS_SWITCH("getLendInputParams", false),
    GET_STAGE_ORDER_BY_ORDER_NO_SWITCH("getStageOrderByOrderNo", false),
    GET_STAGE_ORDER_BY_UID_AND_ORDER_NO_SWITCH("getStageOrderByUidAndOrderNo", false),
    GET_STAGE_PLANS_SWITCH("getStagePlans", false),

    QUERY_ACCOUNTS_SWITCH("queryAccounts", false),
    GET_CUSTOMER_BY_UID_SWITCH("getCustomerByUid", false),

    FEE_CALCULATORTRAIL_SWITCH("feeCalculatorTrail", false),
    ;


    @Getter
    private final String funName;

    @Getter
    private final Boolean signal;


    LELoanProxyMethodSwitchCode(String funName, Boolean signal) {
        this.funName = funName;
        this.signal = signal;
    }


}
