package cn.caijiajia.payment.bo.baidupay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.TreeMap;

/**
 * Created by LiLinZhi on 2018/3/27.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaiduRequestBo {

    /**
     * 商户Id
     */
    private String merchantId;

    /**
     * 密钥
     */
    private String signKey;

    /**
     * 请求超时时间
     */
    private Integer timeout;

    /**
     * 请求URL
     */
    private String requestUrl;

    private TreeMap<String, String> baseParamMap;

    private TreeMap<String, String> creditParamMap;

    /**
     * 付款银行账号，百度代付付款银行账号
     */
    private String payorBankNo;

    /**
     * 付款银行编码，百度代付付款银行编码
     */
    private String payorBankNoCode;

}
