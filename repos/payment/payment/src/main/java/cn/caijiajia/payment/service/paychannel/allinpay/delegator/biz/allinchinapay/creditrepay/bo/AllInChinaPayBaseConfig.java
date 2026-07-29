package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.bo;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/12/3
 */
@Data
public class AllInChinaPayBaseConfig {

    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    /**
     * 公钥
     */
    @NotBlank(message = "publicKey 不能为空")
    private String publicKey;

    /**
     * 私钥
     */
    @NotBlank(message = "privateKey 不能为空")
    private String privateKey;

    /**
     * 商户key
     */
    @NotBlank(message = "merchantKey 不能为空")
    private String merchantKey;

    /**
     * 返回前端页面路径
     */
    @NotBlank(message = "frontUrl 不能为空")
    private String frontUrl;
}
