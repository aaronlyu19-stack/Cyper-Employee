package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.allinchinapay.creditrepay;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@Data
public class AllInChinaPayCreditCardRepayBaseReq {

    /**
     * 商户号
     */
    @NotBlank(message = "merchantId 不能为空")
    private String merchantId;
}
