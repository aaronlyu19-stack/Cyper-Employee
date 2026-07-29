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
public class AllInChinaPayCreditCardRepayBindDebitCardResultReq extends AllInChinaPayCreditCardRepayBaseReq {

    /**
     * 提交时交易号
     */
    @NotBlank(message = "srcTradeNo 不能为空")
    private String srcTradeNo;
}
