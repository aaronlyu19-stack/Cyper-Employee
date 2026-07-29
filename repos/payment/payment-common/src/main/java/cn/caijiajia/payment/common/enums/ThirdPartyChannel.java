/**
 *
 */
package cn.caijiajia.payment.common.enums;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import com.google.common.collect.Sets;

import java.util.Set;

/**
 * @author gogogo
 */
public enum ThirdPartyChannel {
    /**
     * ThirdPartyChannel
     */
    CHINAPAY("chinaPayImpl", 0, "银联支付", "CHINAPAY"),
    JDPAY("JDPayImpl", 0, "京东支付", "JDPAY"),
    FUIOUPAY("fuiouPayImpl", 0, "富友支付", "FUIOUPAY"),
    WeChat("weChatImpl", 0, "微信支付", "WeChat"),
    BAIDUFULLCARDPAY("baiduFullCardPayImpl", 0, "百度全卡支付", "BAIDUFULLCARDPAY"),
    NowPay("nowPayImpl", 0, "支付宝", "NowPay"),
    CMBCPAY("CMBCPayImpl", 0, "银企直联", "CMBCPAY"),
    CMBCYZLPAY("", 0, "招行云直联", "CMBCYZLPAY"),
    CBSPAY("", 0, "招行CBS支付", "CBSPAY"),
    KUAIQIANPAY("kuaiQianPayImpl", 0, "快钱支付", "KUAIQIANPAY"),
    BAOFOOPAY("baofooPayImpl", 0, "宝付支付", "BAOFOOPAY"),
    BAOFOOPAYZL("baofooPayImpl", 0, "宝付直联", "BAOFOOPAYZL"),
    ALLINPAY("allinPayImpl", 0, "通联支付", "ALLINPAY"),
    LIANLIANPAY("lianLianPayImpl", 0, "连连支付", "LIANLIANPAY"),
    CPCNPAY("cpcnPayImpl", 0, "中金支付", "CPCNPAY"),
    YEEPAY("yeePayImpl", 0, "易宝支付", "YEEPAY"),
    BESTPAY("bestPayImpl", 0, "翼支付", "BESTPAY"),
    ALIPAY("", 0, "支付宝", "ALIPAY"),
    WEIXINPAY("", 0, "微信支付-WEIXINPAY", "WEIXINPAY"),
    WYZXPAY("", 0, "网银在线", "WYZXPAY"),
    FUYOUPAY("", 0, "富友支付", "FUYOUPAY"),
    FUYOUPAYJL("", 0, "富友间联", "FUYOUPAYJL"),
    DXMPAY("", 0, "度小满", "DXMPAY"),
    XLPAY("", 0, "信联支付", "XLPAY"),
    YZHPAY("", 0, "云账户", "YZHPAY"),
    PingAnPay("", 0, "平安付", "PingAnPay"),
    SUNINGPAY("", 0, "苏宁支付", "SUNINGPAY"),
    SUNINGPAYZL("", 0, "苏宁直联", "SUNINGPAYZL"),
    SMBPAYCL("", 0, "苏商清分", "SMBPAYCL"),
    WEIXINSMBPAY("", 0, "微信支付-WEIXINPAY,苏商银行渠道", "WEIXINSMBPAY"),



    /**
     * 协议支付
     */
    BAOFOOCONTRACTPAY("baofooContractPayImpl", 1, "宝付协议支付", "BAOFOOPAY"),
    BAOFOOZLCONTRACTPAY("baofooZLContractPayImpl", 1, "宝付直联协议支付", "BAOFOOPAYZL"),
    ALLINCONTRACTPAY("allinPayContractPayImpl", 1, "通联协议支付", "ALLINPAY"),
    LIANLIANPAYCONTRACTPAY("lianLianPayContractPayImpl", 1, "连连协议支付", "LIANLIANPAY"),
    CPCNCONTRACTPAY("cpcnContractPayImpl", 1, "中金协议支付", "CPCNPAY"),
    BAIDUFULLCARDCONTRACTPAY("baiduPayContractPayServiceImpl", 1, "度小满协议支付", "BAIDUFULLCARDPAY"),
    JDCONTRACTPAY("jdContractPayImpl", 1, "京东协议支付", "JDPAY"),
    YEECONTRACTPAY("yeeContractPayImpl", 1, "易宝协议支付", "YEEPAY"),
    ALIPAY_SDK("", 0, "支付宝 SDK 支付", "ALIPAY"),
    WEIXINPAY_SDK("", 0, "微信d SDK 支付，默认为裸代收", "WEIXINPAY"),
    ALIPAY_API("aliContractPayImpl", 1, "支付宝 API 支付", "ALIPAY"),
    WYZXCONTRACTPAY("wyzxContractPayImpl", 1, "网银在线", "WYZXPAY"),
    DXMCONTRACTPAY("dxmContractPayImpl", 1, "度小满协议支付", "DXMPAY"),
    XLCONTRACTPAY("xlContractPayImpl", 1, "信联协议支付", "XLPAY"),
    FUYOUCONTRACTPAY("fuYouContractPayImpl", 1, "富友支付", "FUYOUPAY"),
    FUYOUJLCONTRACTPAY("fuYouJLContractPayImpl", 1, "富友间联", "FUYOUPAYJL"),
    SUNINGCONTRACTPAY("suNingContractPayImpl", 1, "苏宁协议支付", "SUNINGPAY"),
    SUNINGZLCONTRACTPAY("suNingZLContractPayImpl", 1, "苏宁直联协议支付", "SUNINGPAYZL"),


    /**
     * 废弃
     */
    WeChatPay("", 0, "微信支付(仅帝王计划适用)", "WeChatPay"),
    WECHATPAY("", 0, "微信支付-仅查询对账结果用", "WECHATPAY"),
    FUIOUCONTRACTPAY("fuiouContractPayImpl", 1, "富友协议支付-已废弃", "FUIOUPAY"),
    FOCUSLOAN("", 0, "小贷支付-已废弃", "FOCUSLOAN"),
    BAIDUPROXYPAY("", 0, "百度支付-已废弃", "BAIDUPROXYPAY");

    private static final Set<ThirdPartyChannel> DISABLED_CHANNEL_SET = Sets.newHashSet(FUIOUCONTRACTPAY, FOCUSLOAN, BAIDUPROXYPAY, WECHATPAY);

    private String implName;

    private Integer flag;

    private String caption;

    /**
     * {@link PayChannelEnum} 值对应
     */
    private String channelCode;

    ThirdPartyChannel(String implName, Integer flag, String caption) {
        this.implName = implName;
        this.flag = flag;
        this.caption = caption;
    }

    ThirdPartyChannel(String implName, Integer flag, String caption, String channelCode) {
        this.implName = implName;
        this.flag = flag;
        this.caption = caption;
        this.channelCode = channelCode;
    }

    public String getImplName() {
        return implName;
    }

    public Integer getFlag() {
        return flag;
    }

    public String getCaption() {
        return caption;
    }

    public boolean isSupportContract() {
        return flag == 1;
    }

    public boolean isEnabled() {
        return !DISABLED_CHANNEL_SET.contains(this);
    }

    public ThirdPartyChannel getChannelCode() {
        if (flag > 0) {
            return ThirdPartyChannel.valueOf(this.channelCode);
        }
        if (ThirdPartyChannel.WEIXINPAY_SDK.equals(this)) {
            return ThirdPartyChannel.valueOf(ThirdPartyChannel.WEIXINPAY_SDK.channelCode);
        }
        return this;
    }

    public static boolean isSdkChannel(ThirdPartyChannel thirdPartyChannel) {

        if (ThirdPartyChannel.ALIPAY_SDK.equals(thirdPartyChannel)
                || ThirdPartyChannel.WEIXINPAY_SDK.equals(thirdPartyChannel)
                || ThirdPartyChannel.WEIXINSMBPAY.equals(thirdPartyChannel)) {
            return true;
        }

        return false;
    }
}
