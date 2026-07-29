package cn.caijiajia.payment.common.constant;

import lombok.Getter;

public enum BizFlowKeyCode {
    @Deprecated
    USER_PAY("payment_repay_apply", "还款申请"),
    @Deprecated
    USER_PAY_V2("payment_repay_apply_v2", "还款申请V2"),
    @Deprecated
    MERCH_PAY_CMBC("payment_merch_pay_cmbc", "代付银企直联"),

    PAY_CHANNEL_ROUTER("payment_pay_channel_router", "支付渠道路由"),
    PAY_CHANNEL_ROUTER_V2("Payment_ChannelRouter_V1.0.0", "支付渠道路由V2"),
    CONTRACT_SIGN_CHANNEL_ROUTER("payment_contract_sign_channel_router", "协议签约渠道路由"),
    BANK_CARD_AUTHENTICATION_CHANNEL_ROUTER("payment_bank_card_authentication_channel_router", "银行卡鉴权渠道路由"),
    CHANNEL_SUPPORT_BANK_NAME_LIST("channel_support_bank_name_list", "渠道支持的银行名称列表"),
    USER_PAY_V1("Payment_UserPay_V1.0.0", "代收流程"),
    USER_PAY_CHANNEL_PAY("Payment_UserPay_Pay_Channel_V1.0.0", "渠道代收流程"),

    MERCH_PAY("Payment_MerchPay_V3.0.0", "代付流程"),
    MERCH_PAY_CHANNEL_ROUTER("Payment_MerchPay_ChannelRouter_V3.0.0", "代付渠道路由"),
    MERCH_PAY_CHANNEL_PAY("Payment_MerchPay_ChannelPay_V3.0.0", "渠道代付流程"),

    APPROVAL_PROCESS("Payment_Approval_Process_V1.0.0", "审批流"),

    /**
     * 主流程 ------------------------------ begin
     */
    USER_PAY_V3("PF-tradebizPayment_UserPay_V1.0.0_migrate", "代收流程"),
    PAYMENT_USERPAY_LEDGER_ACCOUNT("PF-tradebizPayment_UserPay_Ledger_Account_V1.0.0_migrate", "代收成功后分账流程"),
    MERCH_PAY_V2("PF-tradebizPayment_MerchPay_V3.0.0_migrate", "代付流程"),
    CHANNEL_SUPPORT_BANK_NAME_LIST_V2("PF-tradebizchannel_support_bank_name_list_migrate", "渠道支持的银行名称列表"),
    CONTRACT_SIGN_CHANNEL_ROUTER_V2("PF-tradebizpayment_contract_sign_channel_router_migrate", "协议签约渠道路由"),
    RE_SIGN_CONTRACT_DECISION("PF-tradebiz-payment_sign_contract_invalid_strategy", "协议签约打重新签约标策略"),
    BANK_CARD_AUTHENTICATION_CHANNEL_ROUTER_V2("PF-tradebizpayment_bank_card_authentication_channel_router_migrate", "协议签约渠道路由"),
    PAY_CHANNEL_ROUTER_V3("PF-tradebizpayment_pay_channel_router_migrate", "支付渠道路由"),
    /**
     * 主流程 ------------------------------ end
     */


    APPLY_OPEN_ACCOUNT("PF-tradebiz-payment_apply_open_account", "支付账户开户流程"),
    APPLY_UPDATE_ACCOUNT("PF-tradebiz-payment_apply_update_account", "支付账户更改账户流程"),
    ;
    @Getter
    private String bizKey;
    @Getter
    private String desc;

    BizFlowKeyCode(String bizKey, String desc) {
        this.bizKey = bizKey;
        this.desc = desc;
    }
}
