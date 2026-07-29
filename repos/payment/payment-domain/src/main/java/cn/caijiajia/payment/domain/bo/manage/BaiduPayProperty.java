package cn.caijiajia.payment.domain.bo.manage;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-06-17
 */
@Data
public class BaiduPayProperty {
    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;
    /**
     * 签名秘钥
     */
    @NotBlank(message = "signKey 不能为空")
    private String signKey;

    /**
     * 付款银行账号，百度代付付款银行账号
     */
    private String payorBankNo;

    /**
     * 付款银行编码，百度代付付款银行编码
     */
    private String payorBankNoCode;

}
