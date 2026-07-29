package cn.caijiajia.payment.common.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class WechatTransferReq {

    //bizCode 标识企业打钱到零钱接口 bizCode为 wechatChange
    private String bizCode;

    //uid
    @NotBlank
    private String uid;

    //商户订单号
    @NotBlank
    private String bizSerial;

    //企业公众号partnerAppId
    private String partnerAppId;

    //用户openid
    @NotBlank
    private String openId;

    //校验用户姓名选项
    @NotBlank
    private String checkName;

    //收款用户姓名
    private String reUserName;

    //金额
    @NotNull
    private Integer amount;

    //企业付款描述信息
    @NotBlank
    private String desc;

    //Ip地址
    @NotBlank
    private String clientIp;

    /**
     * 交易来源
     */
    private String transactionChannelSource;
}
