package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@XStreamAlias("xml")
public class WechatTransferQueryParam extends WechatBaseParam{

    //随机字符串
    @XStreamAlias("nonce_str")
    private String nonceStr;

    //签名
    @XStreamAlias("sign")
    private String sign;

    //商户订单号
    @XStreamAlias("partner_trade_no")
    private String partnerTradeNo;

    //商户号
    @XStreamAlias("mch_id")
    private String mchId;

    //商户号的appid
    @XStreamAlias("appid")
    private String appid;
}
