package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@XStreamAlias("xml")
public class WechatTransferResult extends WechatBaseResult{

    //商户appid
    @XStreamAlias("mch_appid")
    private String mchAppid;

    //商户号
    @XStreamAlias("mchid")
    private String mchId;

    //设备号
    @XStreamAlias("device_info")
    private String deviceInfo;

    //随机字符串
    @XStreamAlias("nonce_str")
    private String nonceStr;

    //错误代码
    @XStreamAlias("err_code")
    private String errCode;

    //错误代码描述
    @XStreamAlias("err_code_des")
    private String errCodeDes;

    //微信订单号
    @XStreamAlias("payment_no")
    private String paymentNo;

    //微信支付成功时间
    @XStreamAlias("payment_time")
    private String paymentTime;


}
