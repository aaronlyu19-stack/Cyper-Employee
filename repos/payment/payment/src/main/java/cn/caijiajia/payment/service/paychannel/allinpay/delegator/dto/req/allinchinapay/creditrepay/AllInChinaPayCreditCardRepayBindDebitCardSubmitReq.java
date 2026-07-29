package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInChinaPayCreditCardRepayBindDebitCardSubmitReq extends AllInChinaPayCreditCardRepayBaseReq {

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
     * 借记卡卡号
     */
    @NotBlank(message = "debitCardNo 不能为空")
    private String debitCardNo;

    /**
     * 手机号
     */
    @NotBlank(message = "mobile 不能为空")
    private String mobile;

    /**
     * 返回前端页面路径
     */
    @NotBlank(message = "frontUrl 不能为空")
    private String frontUrl;
}
