package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 垫资户余额查询
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantAmountResp {
    /**
     * 接口版本号
     */
    private String version;
    /**
     * 响应编码
     */
    private String respCode;
    /**
     * 响应信息
     */
    private String memo;
    /**
     * 签名方法
     */
    private String signMethod;
    /**
     * 签名信息
     */
    private String signature;
    /**
     * 签名字段串
     */
    private String respSignaturePlaintext;
    /**
     * 商户号
     */
    private String merchantNo;
    /**
     * 商户现金户余额
     */
    private BigDecimal cashAccount;
    /**
     * 商户付款户余额
     */
    private BigDecimal paymentAccount;
    /**
     * 商户结算户余额
     */
    private BigDecimal settlementAccount;
}
