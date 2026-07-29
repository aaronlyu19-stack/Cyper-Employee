package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2019/9/3
 */
public enum PayGwAppId {
    /**
     * payGwAppId
     */
    LIAN_LIAN_PAY("lianlianpay", "连连支付"),
    NOW_PAY("nowpay", "现在支付"),
    ALLIN_PAY("allinpay", "通联支付"),
    ALLIN_CHINA_PAY("allinpay.chinapay", "通联银联支付"),
    JD_PAY("jdpay", "京东支付"),
    FUIOU_PAY("fuioupay", "富友支付"),
    CHINA_PAY("chinapay", "银联支付"),
    BAO_FOO_PAY("baofoopay", "宝付支付"),
    CMBC_PAY("cmbc_pay", "招商银行银企直联"),
    PING_AN_YQB("pingan_yqb", "平安壹钱包"),
    BAIDU_DXM_PAY("baidu_dxmpay", "百度度小满支付"),
    KUAI_QIAN_PAY("kuaiqian_pay", "快钱支付"),
    WECHAT_PAY("wechat_pay", "微信支付"),
    ;

    @Getter
    private final String appId;

    @Getter
    private final String appName;

    PayGwAppId(String appId, String appName) {
        this.appId = appId;
        this.appName = appName;
    }
}
