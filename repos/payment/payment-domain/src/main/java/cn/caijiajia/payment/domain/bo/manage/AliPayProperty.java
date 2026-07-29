package cn.caijiajia.payment.domain.bo.manage;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 支付宝商户信息
 */
@Data
public class AliPayProperty {
    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    /**
     * 渠道公钥
     */
    @NotBlank(message = "appId 不能为空")
    private String appId;

}
