package cn.caijiajia.payment.domain.bo.common.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@XStreamAlias("xml")
public class WechatTransferParam extends WechatBaseParam{


    //商户账号
    @NotBlank
    @XStreamAlias("mch_appid")
    private String mchAppid;

    //商户号
    @NotBlank
    @XStreamAlias("mchid")
    private String mchid;

    //设备号
    @XStreamAlias("device_info")
    private String deviceInfo;

    //随机字符串
    @NotBlank
    @XStreamAlias("nonce_str")
    private String nonceStr;

    //签名
    @NotBlank
    @XStreamAlias("sign")
    private String sign;

    //商户订单号
    @NotBlank
    @XStreamAlias("partner_trade_no")
    private String partnerTradeNo;

    //用户openid
    @NotBlank
    @XStreamAlias("openid")
    private String openid;

    //校验用户姓名选项
    @NotBlank
    @XStreamAlias("check_name")
    private String checkName;

    //收款用户姓名
    @XStreamAlias("re_user_name")
    private String reUserName;

    //金额
    @NotNull
    @XStreamAlias("amount")
    private Integer amount;

    //企业付款描述信息
    @NotBlank
    @XStreamAlias("desc")
    private String desc;

    //Ip地址
    @NotBlank
    @XStreamAlias("spbill_create_ip")
    private String spbillCreateIp;
}
