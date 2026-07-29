package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-11-22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditCardRepaySubmitReq {

    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 交易执行时刻
     */
    @NotNull(message = "submitTime 不能为空")
    private Date submitTime;

    /**
     * 银行卡或存折上的所有人姓名
     */
    @NotBlank(message = "userName 不能为空")
    private String userName;

    /**
     * 转出方借记卡号码
     */
    @NotBlank(message = "srcDebitCardNo 不能为空")
    private String srcDebitCardNo;

    /**
     * 转入方信用卡号码
     */
    @NotBlank(message = "targetCreditCardNo 不能为空")
    private String targetCreditCardNo;

    /**
     * 转出方借记卡银行名称
     */
    private String srcDebitCardBankName;

    /**
     * 转入方信用卡银行名称
     */
    private String targetCreditCardBankName;

    /**
     * 借记卡扣款金额
     */
    @NotNull(message = "debitDeductAmount 不能为空")
    private Integer debitDeductAmount;

    /**
     * 信用卡还款金额
     */
    @NotNull(message = "creditRepayAmount 不能为空")
    private Integer creditRepayAmount;

    /**
     * 身份证号
     */
    @NotBlank(message = "idNo 不能为空")
    private String idNo;
}
