package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.allinchinapay.creditrepay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInChinaPayCreditCardRepayBindCardResultInnerReq extends AllInChinaPayCreditCardRepayBaseInnerReq {

    /**
     * 会员Id
     */
    @NotBlank(message = "bindTradeNo 不能为空")
    @JSONField(name = "bindTradeNo")
    private String srcTradeNo;

}
