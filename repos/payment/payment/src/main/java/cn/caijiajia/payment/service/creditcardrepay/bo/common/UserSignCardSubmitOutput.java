package cn.caijiajia.payment.service.creditcardrepay.bo.common;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019-01-15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserSignCardSubmitOutput extends UserBaseOutput {
    /**
     * 是否需要验证动码，可null
     */
    private Boolean verifyVcode;
    /**
     * 动码流水号
     */
    private String seqNo;
}
