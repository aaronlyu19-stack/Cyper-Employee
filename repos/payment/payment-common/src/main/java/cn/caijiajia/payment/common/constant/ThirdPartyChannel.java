/**
 *
 */
package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * @author gogogo
 */
@Getter
public enum ThirdPartyChannel {
    /**
     * ThirdPartyChannel
     */
    CHINAPAY("银联支付"),
    JDPAY("京东支付"),
    FUIOUPAY("富友支付"),
    WeChat("微信支付"),
    BAIDUFULLCARDPAY("百度全卡支付"),
    NowPay("支付宝"),
    CMBCPAY("银企直联"),
    CMBCYZLPAY("招行云直联支付"),
    CBSPAY("招行CBS支付"),
    KUAIQIANPAY("快钱支付"),
    BAOFOOPAY("宝付支付"),
    BAOFOOPAYZL("宝付直联"),
    ALLINPAY("通联支付"),
    LIANLIANPAY("连连支付"),
    CPCNPAY("中金支付"),
    YEEPAY("易宝支付"),
    BESTPAY("翼支付"),
    ALIPAY("支付宝"),
    WEIXINPAY("微信支付-WEIXINPAY"),
    WYZXPAY("网银在线"),
    FUYOUPAY("富友支付"),
    FUYOUPAYJL("富友间联"),
    DXMPAY("度小满"),
    YZHPAY("云账户"),
    XLPAY("信联支付"),
    PingAnPay("平安付"),
    SUNINGPAY("苏宁支付"),
    SUNINGPAYZL("苏宁直联"),

    /**
     * 协议支付
     */
    BAOFOOCONTRACTPAY("宝付协议支付"),
    BAOFOOZLCONTRACTPAY("宝付直联协议支付"),
    ALLINCONTRACTPAY("通联协议支付"),
    LIANLIANPAYCONTRACTPAY("连连协议支付"),
    CPCNCONTRACTPAY("中金协议支付"),
    BAIDUFULLCARDCONTRACTPAY("百度协议支付"),
    JDCONTRACTPAY("京东协议支付"),
    YEECONTRACTPAY("易宝协议支付"),
    ALIPAY_SDK("支付宝 SDK 支付"),
    WEIXINPAY_SDK("微信 SDK 支付，默认为裸代收"),
    ALIPAY_API("支付宝 API 支付"),
    WYZXCONTRACTPAY("网银在线"),
    DXMCONTRACTPAY("度小满协议支付"),
    XLCONTRACTPAY("信联协议支付"),
    FUYOUCONTRACTPAY("富友协议支付"),
    FUYOUJLCONTRACTPAY("富友间联协议支付"),
    SUNINGCONTRACTPAY("苏宁支付"),
    SUNINGZLCONTRACTPAY("苏宁直联协议支付"),

    /**
     * 废弃
     */
    WeChatPay("微信支付(仅帝王计划适用)"),
    WECHATPAY("微信支付-仅查询对账结果用"),
    FUIOUCONTRACTPAY("富友协议支付-已废弃"),
    FOCUSLOAN("小贷支付-已废弃"),
    BAIDUPROXYPAY("百度支付-已废弃");

    private String caption;

    ThirdPartyChannel(String caption) {
        this.caption = caption;
    }
}
