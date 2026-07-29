package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 垫资户余额查询
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MerchantAmountReq {

    /**
     * 接口版本号，固定
     */
    private String version = "1.0.0";
    /**
     * 签名方法，固定
     */
    private String signMethod = "RSA";
    /**
     * 加签后的字符串
     */
    private String signature;
    /**
     * 商户号
     */
    private String merchantNo;
}
