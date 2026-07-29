package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * 代付方式
 */
@Getter
public enum MerchPayWayEnum {

    INTERCEPT("出款拦截,对公,银企直联"),
    MERGE("合并,对公,银企直联"),
    MERGE_PAY("合并支付针对 MERGE 操作的交易进行合并付款,对公,银企直联"),
    AGENT_PAYMENT("直接代发代扣,对私,银企直连"),
    DIRECT_PAYMENT("直接支付,对公,银企直连"),
    PAYMENT("支付,对公,对私,银行卡支付"),
    ALIPAY("支付宝,对私"),
    REFUND("退款"),
    CLOUD_PAYMENT("云账户代付"),
    JOINT_PAYMENT("联合代付,多资金方联合付款"),
    ;

    private String desc;

    MerchPayWayEnum(String desc) {
        this.desc = desc;
    }
}
