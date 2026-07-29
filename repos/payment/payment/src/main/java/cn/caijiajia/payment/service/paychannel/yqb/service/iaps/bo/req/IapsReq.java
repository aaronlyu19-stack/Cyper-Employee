package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 平安付互联网收单系统
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IapsReq {
    /**
     * 版本号，枚举类型，接口版本号不能低于1.0.0
     * 目前为1.0.0
     */
    private String version;
    /**
     * 枚举类型，目前支持的包括GBK、UTF-8等
     */
    private String charset;
    /**
     * 签名方法，枚举类型，在交易应答中该域内容应与交易请求一致。
     * 目前支持的签名算法包括SHA-256、RSA。
     */
    private String signMethod;
    /**
     * 签名信息，采用特定签名算法对交易过程中的关键信息和合作密钥进行签名，具有防篡改和防抵赖的特性。
     */
    private String signature;
    /**
     * 交易类型
     */
    private String transType;
    /**
     * 加密的银行卡号
     */
    private String bankEnc;
    /**
     * 银行预留手机
     */
    private String telephone;
    /**
     * 用户证件号码
     */
    private String customerIdNo;
    /**
     * 用户姓名
     */
    private String customerName;
    /**
     * 卡类型
     */
    private String cardType;
    /**
     * 信用卡CVN
     */
    private String bankCvn;
    /**
     * 有效年
     */
    private String expiredYear;
    /**
     * 有效月
     */
    private String expiredMonth;
    /**
     * 商户号
     */
    private String merchantId;
    /**
     * 商户流水号
     */
    private String merchantSeqNo;
    /**
     * 商户保留域
     */
    private String merReserved;

}
