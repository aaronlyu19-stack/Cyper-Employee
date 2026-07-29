package cn.caijiajia.payment.domain.bo.manage;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-08-29
 */
@Data
public class LianLianPayProperty {
    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    /**
     * 渠道公钥
     */
    @NotBlank(message = "publicKey 不能为空")
    private String publicKey;

    /**
     * 商户私钥
     */
    @NotBlank(message = "privateKey 不能为空")
    private String privateKey;

}
