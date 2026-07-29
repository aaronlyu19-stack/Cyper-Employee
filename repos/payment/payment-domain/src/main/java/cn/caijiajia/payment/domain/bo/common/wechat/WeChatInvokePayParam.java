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
public class WeChatInvokePayParam {

    @XStreamAlias("appid")
    private String appId;

    @XStreamAlias("partnerid")
    private String partnerId;

    @XStreamAlias("prepayid")
    private String prepayId;

    @XStreamAlias("package")
    private String packageStr = "Sign=WXPay";

    @XStreamAlias("noncestr")
    private String nonceStr;

    @XStreamAlias("timestamp")
    private String timestamp;

    @XStreamAlias("sign")
    private String sign;
}
