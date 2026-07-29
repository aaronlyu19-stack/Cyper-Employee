package cn.caijiajia.fundcore.enums.repay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author huchen
 */

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum DeductChannelEnums {
    BAIDUFULLCARDPAY("度小满"),
    CHINAPAY("银联支付"),
    JDPAY("京东支付"),
    FUIOUPAY("富友支付"),
    WeChat("微信支付"),
    NowPay("支付宝"),
    CMBCPAY("银企直联"),
    KUAIQIANPAY("快钱支付"),
    BAOFOOPAY("宝付支付"),
    ALLINPAY("通联支付"),
    LIANLIANPAY("连连支付"),
    CPCNPAY("中金支付"),
    YEEPAY("易宝支付"),
    BESTPAY("翼支付"),
    ALIPAY("支付宝"),
    OFFLINE_REPAY("对公还款");

    private String name;
}
