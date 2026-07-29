package cn.caijiajia.payment.service.paychannel.yqb.bo;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-02-20
 */
@Data
public class YqbBaseConfig {
    /**
     * AES密钥
     */
    private String aesKey;
    /**
     * 商户KEY
     */
    private String signMerchantKey;
    /**
     * 签约用商户号
     */
    private String signMerchantId;
    /**
     * 还款用商户号
     */
    private String repayMerchantId;
    /**
     * 数据来源
     */
    private String signCoOperCode;
    /**
     * 发起渠道
     */
    private String signChannel;

    private String rsaPrivateKey;

    private String rsaPublicKey;

    private String hashKey;

    private String systemId;
}
