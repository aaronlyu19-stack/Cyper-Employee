package cn.caijiajia.accountingoperation.constant;

import lombok.Getter;

/**
 * 挂销账交易子类型
 */
@Getter
public enum ChargeSubTypeEnum {
    //挂帐交易子类型
    BANK_DIRECT("BANK_DIRECT", "system", "银企直连"),
    BATCH_CHARGE_UP_WORK("BATCH_CHARGE_UP_WORK", "work", "批量挂帐工单"),
    REPAY_REVERSE_WORK("REPAY_REVERSE_WORK", "work", "还款冲销工单"),
    MAGIC_LAMP_CHARG_UP("MAGIC_LAMP_CHARG_UP", "system", "神灯还款入账差异处理"),
    //销账交易子类型
    OFFLINE_REPAY_WORK("OFFLINE_REPAY_WORK", "work", "线下还款工单"),
    OFFLINE_REPAY_ORDER("OFFLINE_REPAY_ORDER", "system", "线下还款预约"),
    MANUAL_CHARGE_OFF_WORK("MANUAL_CHARGE_OFF_WORK", "work", "人工销账工单"),
    OVERPAY_REFUND_WORK("OVERPAY_REFUND_WORK", "work", "溢缴款退款工单"),
    MAGIC_LAMP_CHARG_OFF("MAGIC_LAMP_CHARG_OFF", "work", "神灯还款入账差异处理"),
    ;

    private String key;
    /**来源*/
    private String from;
    private String desc;

    ChargeSubTypeEnum(String key, String from, String desc) {
        this.key = key;
        this.from = from;
        this.desc = desc;
    }
}
