package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
public enum PayChannelEnum {
    /**
     * PayChannel
     */
    ALLINPAY("通联支付"),
    JDPAY("京东支付"),
    BAOFOOPAY("宝付支付"),
    BAOFOOPAYZL("宝付直联"),
    KUAIQIANPAY("快钱支付"),
    BAIDUFULLCARDPAY("百度全卡支付"),
    LIANLIANPAY("连连支付"),
    CPCNPAY("中金支付"),
    YEEPAY("易宝支付"),
    BESTPAY("翼支付"),
    CHINAPAY_PAY("银联电子商务"),
    ALIPAY("支付宝"),
    CMBCPAY("招行支付"),
    CMBCYZLPAY("招行云直联支付"),
    CBSPAY("招行CBS支付"),
    WYZXPAY("网银在线"),
    WEIXINPAY("微信支付-WEIXINPAY"),
    DXMPAY("度小满"),
    YZHPAY("云账户"),
    CHINAPAY("银联"),
    XLPAY("信联支付"),
    FUYOUPAY("富友支付"),
    FUYOUPAYJL("富友间联"),
    PingAnPay("平安付"),
    SUNINGPAY("苏宁支付"),
    SUNINGPAYZL("苏宁直联"),
    SMBPAYCL("苏商清分"),
    WEIXINSMBPAY("苏商微信"),

    WeChat("微信支付"),
    NowPay("现在支付"),
    ;

    @Getter
    private String caption;

    PayChannelEnum(String caption) {
        this.caption = caption;
    }
}
