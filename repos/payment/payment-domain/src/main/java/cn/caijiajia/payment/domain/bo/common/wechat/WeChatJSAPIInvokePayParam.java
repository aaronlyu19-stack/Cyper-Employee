package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 微信内H5调起支付，目前使用在JSAPI支付场景
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WeChatJSAPIInvokePayParam {

    /**
     * 公众号id
     */
    @XStreamAlias("appId")
    private String appId;

    /**
     * 时间戳
     */
    @XStreamAlias("timeStamp")
    private String timestamp;

    /**
     * 随机字符串,不长于32位
     */
    @XStreamAlias("nonceStr")
    private String nonceStr;

    /**
     * 订单详情扩展字符串
     */
    @XStreamAlias("package")
    private String packageStr = "prepay_id=";

    /**
     * 签名方式
     */
    @XStreamAlias("signType")
    private String signType = "MD5";

    /**
     * 签名
     */
    @XStreamAlias("paySign")
    private String sign;

}

