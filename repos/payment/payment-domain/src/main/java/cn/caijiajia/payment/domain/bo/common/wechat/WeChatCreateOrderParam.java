package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by qmac on 17/4/7.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@XStreamAlias("xml")
public class WeChatCreateOrderParam {

    @XStreamAlias("appid")
    private String appId;

    @XStreamAlias("mch_id")
    private String mchId;

    @XStreamAlias("device_info")
    private String deviceInfo;

    @XStreamAlias("nonce_str")
    private String nonceStr;

    @XStreamAlias("sign")
    private String sign;

    @XStreamAlias("body")
    private String body;

    @XStreamAlias("out_trade_no")
    private String outTradeNo;

    @XStreamAlias("total_fee")
    private int totalFee;

    @XStreamAlias("spbill_create_ip")
    private String spBillCreateIp;

    @XStreamAlias("time_start")
    private String createdAt;

    @XStreamAlias("time_expire")
    private String expiredAt;

    @XStreamAlias("notify_url")
    private String notifyUrl;

    @XStreamAlias("trade_type")
    private String tradeType = "app";

    @XStreamAlias("limit_pay")
    private String limitPay = "no_credit";

    /**
     * trade_type=JSAPI(微信小程序)，此参数必传，用户在商户appid下的唯一标识, 目前使用在微信小程序场景
     */
    @XStreamAlias("openid")
    private String openid;
}
