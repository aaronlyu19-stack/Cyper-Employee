package cn.caijiajia.payment.service.creditcardrepay.bo.output;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 平安壹钱包协议支付签约
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CreditCardPreSignCardOutput extends CreditCardBaseOutput {
    /**
     * 是否需要验证动码，可null
     */
    private Boolean verifyVcode;
    /**
     * 短信验证流水号，可为null，但是当需要验动码时，该字段不可null
     */
    private String seqNo;

    /**
     * 扩展信息
     */
    private String extend;
}
