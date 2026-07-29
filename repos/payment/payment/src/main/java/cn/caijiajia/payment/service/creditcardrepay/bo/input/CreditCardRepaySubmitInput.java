package cn.caijiajia.payment.service.creditcardrepay.bo.input;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 平安壹钱包信用卡还款提交
 *
 * @author liMingLiang
 * @date 2019-01-14
 */
@Data
public class CreditCardRepaySubmitInput {

    private String uid;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 还款金额「单位分」
     */
    private int amount;

    @NotBlank
    private String debitCardNo;

    @NotBlank
    private String creditCardNo;
}
