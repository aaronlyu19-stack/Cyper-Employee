package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInChinaPayCreditCardRepaySubmitReq extends AllInChinaPayCreditCardRepayBaseReq {

    /**
     * 交易号
     */
    @NotBlank(message = "tradeNo 不能为空")
    private String tradeNo;

    /**
     * 会员Id
     */
    @NotBlank(message = "memberId 不能为空")
    private String memberId;

    /**
     * 金额
     */
    @NotNull(message = "amount 不能为空")
    private Long amount;

    /**
     * 信用卡卡号
     */
    @NotBlank(message = "creditCardNo 不能为空")
    private String creditCardNo;

    /**
     * 借记卡卡号
     */
    @NotBlank(message = "debitCardNo 不能为空")
    private String debitCardNo;
}
